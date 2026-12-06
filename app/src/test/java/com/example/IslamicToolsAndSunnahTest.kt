package com.example

import android.Manifest
import android.app.AlarmManager
import android.app.Application
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.core.adhan.PrayerName
import com.example.core.localization.AppLanguage
import com.example.core.notification.AppNotificationManager
import com.example.core.notification.SunnahReminderReceiver
import com.example.core.notification.SunnahReminderType
import com.example.core.notification.SunnahRemindersManager
import com.example.core.tracker.PrayerLogStatus
import com.example.core.tracker.PrayerTrackerRepository
import com.example.core.zakat.NisabStandard
import com.example.core.zakat.ZakatCalculator
import com.example.core.zakat.ZakatCurrency
import com.example.core.zakat.ZakatInput
import com.example.ui.screens.PrayerTrackerScreen
import com.example.ui.screens.SunnahRemindersScreen
import com.example.ui.screens.ZakatCalculatorScreen
import com.example.ui.theme.IslamicChallengeTheme
import java.util.Calendar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class IslamicToolsAndSunnahTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  private lateinit var context: Application

  @Before
  fun setup() {
    context = ApplicationProvider.getApplicationContext()
    context.getSharedPreferences("prayer_tracker_prefs", Context.MODE_PRIVATE).edit().clear().commit()
    context.getSharedPreferences("zakat_sadaqah_prefs", Context.MODE_PRIVATE).edit().clear().commit()
    context.getSharedPreferences("sunnah_reminders_prefs", Context.MODE_PRIVATE).edit().clear().commit()
    context.getSharedPreferences("app_notification_prefs", Context.MODE_PRIVATE).edit().clear().commit()
    Shadows.shadowOf(context).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
  }

  @Test
  fun `PrayerTrackerRepository tracks statuses updates Qada automatically and computes weekly adherence`() {
    val todayKey = PrayerTrackerRepository.dateKeyForOffset(0)
    PrayerTrackerRepository.setPrayerStatus(context, todayKey, PrayerName.FAJR, PrayerLogStatus.MISSED)
    assertEquals(1, PrayerTrackerRepository.getQadaCounts(context)[PrayerName.FAJR])

    // Transitioning FAJR from MISSED to ON_TIME decrements Qada back to 0
    PrayerTrackerRepository.setPrayerStatus(context, todayKey, PrayerName.FAJR, PrayerLogStatus.ON_TIME)
    assertEquals(0, PrayerTrackerRepository.getQadaCounts(context)[PrayerName.FAJR])

    PrayerTrackerRepository.setPrayerStatus(context, todayKey, PrayerName.DHUHR, PrayerLogStatus.CONGREGATION)
    PrayerTrackerRepository.setPrayerStatus(context, todayKey, PrayerName.ASR, PrayerLogStatus.QADA_LATE)

    // 3 prayers logged out of 35 in a 7-day window -> (3 * 100) / 35 = 8%
    val weekly = PrayerTrackerRepository.getWeeklySummary(context)
    assertEquals(7, weekly.size)
    assertEquals(3, weekly.first().completedCount)
    assertEquals(8, PrayerTrackerRepository.computeWeeklyAdherencePercent(weekly))

    val afterDayAdd = PrayerTrackerRepository.addMissedDaysToQada(context, 1)
    assertEquals(5, PrayerTrackerRepository.getTotalQadaRemaining(afterDayAdd))
  }

  @Test
  fun `ZakatCalculator converts gold karats deducts debts checks Nisab and persists charity ledger`() {
    val belowNisab = ZakatCalculator.calculate(
      ZakatInput(
        cashAndSavings = 1000.0,
        gold24kPricePerGram = 100.0,
        nisabStandard = NisabStandard.GOLD_85G
      )
    )
    assertFalse(belowNisab.isZakatDue)
    assertEquals(0.0, belowNisab.zakatAmount, 0.001)

    // Pure gold equivalent: 40g 24k + 24g 21k (21g) + 32g 18k (24g) = 85g exactly
    val goldResult = ZakatCalculator.calculate(
      ZakatInput(
        cashAndSavings = 5000.0,
        gold24kGrams = 40.0,
        gold21kGrams = 24.0,
        gold18kGrams = 32.0,
        dueDebts = 5000.0,
        gold24kPricePerGram = 100.0,
        nisabStandard = NisabStandard.GOLD_85G
      )
    )
    assertEquals(85.0, goldResult.pureGoldEquivalentGrams, 0.001)
    assertEquals(8500.0, goldResult.netZakatableWealth, 0.001)
    assertTrue(goldResult.isZakatDue)
    assertEquals(212.5, goldResult.zakatAmount, 0.001)

    // Silver Nisab (595g * 4 = 2380)
    val silverResult = ZakatCalculator.calculate(
      ZakatInput(
        cashAndSavings = 3000.0,
        silverPricePerGram = 4.0,
        nisabStandard = NisabStandard.SILVER_595G
      )
    )
    assertEquals(2380.0, silverResult.nisabThreshold, 0.001)
    assertTrue(silverResult.isZakatDue)
    assertEquals(75.0, silverResult.zakatAmount, 0.001)

    // Charity ledger persistence
    val added = ZakatCalculator.addCharityEntry(context, 250.0, ZakatCurrency.SAR, "كفالة يتيم", false)
    assertEquals(1, added.size)
    assertEquals(250.0, added.first().amount, 0.001)
    val afterDelete = ZakatCalculator.deleteCharityEntry(context, added.first().id)
    assertTrue(afterDelete.isEmpty())
  }

  @Test
  fun `SunnahRemindersManager computes accurate trigger timestamps and receiver posts notification`() {
    val manager = SunnahRemindersManager(context)
    val baseNow = Calendar.getInstance().apply {
      set(2026, Calendar.MAY, 11, 10, 0, 0) // Monday 10:00 AM
      set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    // Friday Al-Kahf at 09:00
    val nextKahf = manager.computeNextFridayKahfMillis(baseNow)
    val kahfCal = Calendar.getInstance().apply { timeInMillis = nextKahf }
    assertTrue(nextKahf > baseNow)
    assertEquals(Calendar.FRIDAY, kahfCal.get(Calendar.DAY_OF_WEEK))
    assertEquals(9, kahfCal.get(Calendar.HOUR_OF_DAY))

    // Mon/Thu eve (Sun or Wed 20:00)
    val (nextMonThuEve, targetFastDay) = manager.computeNextMonThuEveMillis(baseNow)
    val eveCal = Calendar.getInstance().apply { timeInMillis = nextMonThuEve }
    assertTrue(nextMonThuEve > baseNow)
    assertEquals(20, eveCal.get(Calendar.HOUR_OF_DAY))
    assertTrue(eveCal.get(Calendar.DAY_OF_WEEK) == Calendar.WEDNESDAY || eveCal.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY)
    assertTrue(targetFastDay == Calendar.THURSDAY || targetFastDay == Calendar.MONDAY)

    // White days eve -> Hijri day 12 at 20:00
    val nextWhiteEve = manager.computeNextWhiteDaysEveMillis(baseNow)
    val whiteCal = Calendar.getInstance().apply { timeInMillis = nextWhiteEve }
    assertTrue(nextWhiteEve > baseNow)
    assertEquals(20, whiteCal.get(Calendar.HOUR_OF_DAY))
    assertEquals(12, manager.getHijriYmd(nextWhiteEve).day)

    // Receiver fires notification and reschedules alarm
    val appNotif = AppNotificationManager(context)
    appNotif.saveNotificationPreferences(notificationsEnabled = true, hourlySalawatEnabled = false, isArabic = true)

    val intent = Intent(context, SunnahReminderReceiver::class.java).apply {
      putExtra(SunnahRemindersManager.EXTRA_SUNNAH_TYPE, SunnahReminderType.FRIDAY_KAHF.name)
    }
    SunnahReminderReceiver().onReceive(context, intent)

    val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    assertNotNull(Shadows.shadowOf(nm).getNotification(SunnahReminderType.FRIDAY_KAHF.notificationId))

    val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    assertNotNull(Shadows.shadowOf(am).nextScheduledAlarm)
  }

  @Test
  fun `PrayerTrackerScreen logs missed prayer and adds full missed day to Qada`() {
    composeTestRule.setContent {
      IslamicChallengeTheme {
        PrayerTrackerScreen(language = AppLanguage.ARABIC, onBack = {})
      }
    }

    composeTestRule.onNodeWithTag("log_FAJR_MISSED").performClick()
    composeTestRule.onNodeWithTag("tracker_total_qada_text").assertTextContains("1", substring = true)

    composeTestRule.onNodeWithTag("prayer_tracker_list")
      .performScrollToNode(hasTestTag("qada_add_full_day_btn"))
    composeTestRule.onNodeWithTag("qada_add_full_day_btn").performClick()

    assertEquals(6, PrayerTrackerRepository.getTotalQadaRemaining(PrayerTrackerRepository.getQadaCounts(context)))
  }

  @Test
  fun `ZakatCalculatorScreen calculates due Zakat and records charity entry`() {
    composeTestRule.setContent {
      IslamicChallengeTheme {
        ZakatCalculatorScreen(language = AppLanguage.ARABIC, onBack = {})
      }
    }

    composeTestRule.onNodeWithTag("zakat_calculator_list")
      .performScrollToNode(hasTestTag("zakat_cash_input"))
    composeTestRule.onNodeWithTag("zakat_cash_input").performTextInput("400000")

    composeTestRule.onNodeWithTag("zakat_calculator_list")
      .performScrollToNode(hasTestTag("zakat_due_amount_text"))
    composeTestRule.onNodeWithTag("zakat_due_amount_text").assertTextContains("10,000", substring = true)

    composeTestRule.onNodeWithTag("zakat_calculator_list")
      .performScrollToNode(hasTestTag("sadaqah_amount_input"))
    composeTestRule.onNodeWithTag("sadaqah_amount_input").performTextInput("500")
    composeTestRule.onNodeWithTag("zakat_calculator_list")
      .performScrollToNode(hasTestTag("sadaqah_add_btn"))
    composeTestRule.onNodeWithTag("sadaqah_add_btn").performClick()

    assertEquals(1, ZakatCalculator.loadCharityEntries(context).size)
  }

  @Test
  fun `SunnahRemindersScreen toggles preference and sends test notification`() {
    val manager = SunnahRemindersManager(context)
    composeTestRule.setContent {
      IslamicChallengeTheme {
        SunnahRemindersScreen(language = AppLanguage.ARABIC, onBack = {})
      }
    }

    composeTestRule.onNodeWithTag("sunnah_switch_kahf").assertIsDisplayed().performClick()
    assertFalse(manager.isEnabled(SunnahReminderType.FRIDAY_KAHF))
    composeTestRule.onNodeWithTag("sunnah_switch_kahf").performClick()
    assertTrue(manager.isEnabled(SunnahReminderType.FRIDAY_KAHF))

    composeTestRule.onNodeWithTag("sunnah_reminders_list")
      .performScrollToNode(hasTestTag("sunnah_test_kahf"))
    composeTestRule.onNodeWithTag("sunnah_test_kahf").performClick()

    val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    assertNotNull(Shadows.shadowOf(nm).getNotification(SunnahReminderType.FRIDAY_KAHF.notificationId))
  }
}
