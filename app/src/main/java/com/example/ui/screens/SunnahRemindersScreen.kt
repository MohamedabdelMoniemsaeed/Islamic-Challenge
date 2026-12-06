package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.adhan.PrayerTimesManager
import com.example.core.localization.AppLanguage
import com.example.core.notification.AppNotificationManager
import com.example.core.notification.SunnahReminderType
import com.example.core.notification.SunnahRemindersManager
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldLight
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SunnahRemindersScreen(
  language: AppLanguage,
  onBack: (() -> Unit)? = null
) {
  val isAr = language == AppLanguage.ARABIC
  val context = LocalContext.current
  val sunnahManager = remember { SunnahRemindersManager(context) }
  val appNotif = remember { AppNotificationManager(context) }
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()

  var kahfEnabled by remember { mutableStateOf(sunnahManager.isEnabled(SunnahReminderType.FRIDAY_KAHF)) }
  var monThuEnabled by remember { mutableStateOf(sunnahManager.isEnabled(SunnahReminderType.MONDAY_THURSDAY_FAST)) }
  var whiteDaysEnabled by remember { mutableStateOf(sunnahManager.isEnabled(SunnahReminderType.WHITE_DAYS_FAST)) }

  val upcoming = remember { sunnahManager.getUpcomingVirtuousDays() }
  val todayHijriStr = remember(isAr) {
    PrayerTimesManager.getHijriDateString(isArabic = isAr)
  }

  val notifPermLauncher = rememberLauncherForActivityResult(
    ActivityResultContracts.RequestPermission()
  ) {}

  fun ensureNotifPermissionIfNeeded(enabled: Boolean) {
    if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !appNotif.hasNotificationPermission()) {
      notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
  }

  Scaffold(
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    topBar = {
      CenterAlignedTopAppBar(
        title = {
          Text(
            text = if (isAr) "تذكير السنن والأيام الفاضلة" else "Sunnah & Virtuous Days",
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        },
        navigationIcon = {
          if (onBack != null) {
            IconButton(
              onClick = onBack,
              modifier = Modifier
                .size(48.dp)
                .testTag("sunnah_back_btn")
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = if (isAr) "الرجوع" else "Back"
              )
            }
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
      )
    },
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets(0, 0, 0, 0)
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
      contentAlignment = Alignment.TopCenter
    ) {
      LazyColumn(
        modifier = Modifier
          .fillMaxSize()
          .widthIn(max = 640.dp)
          .testTag("sunnah_reminders_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
      ) {
        // 1. Hijri Hero Header Card
        item {
          Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = EmeraldDeep),
            modifier = Modifier.fillMaxWidth()
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Surface(
                shape = CircleShape,
                color = GoldAccent.copy(alpha = 0.2f),
                modifier = Modifier.size(48.dp)
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = Icons.Filled.NightsStay,
                    contentDescription = null,
                    tint = GoldLight,
                    modifier = Modifier.size(26.dp)
                  )
                }
              }
              Spacer(modifier = Modifier.width(14.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = todayHijriStr,
                  color = GoldLight,
                  fontSize = 16.sp,
                  fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                  text = if (isAr) {
                    "تنبيهات تلقائية لسورة الكهف يوم الجمعة وصيام الإثنين والخميس والأيام البيض"
                  } else {
                    "Automatic reminders for Friday Surah Al-Kahf, Mon/Thu & White Days fasting"
                  },
                  color = Color.White.copy(alpha = 0.88f),
                  fontSize = 12.sp
                )
              }
            }
          }
        }

        // 2. Toggleable Sunnah Reminder Cards
        item {
          SunnahToggleCard(
            type = SunnahReminderType.FRIDAY_KAHF,
            title = if (isAr) "سورة الكهف والصلاة على النبي ﷺ (الجمعة)" else "Surah Al-Kahf & Friday Salawat",
            scheduleNote = if (isAr) {
              "يذكّرك كل جمعة الساعة ٩:٠٠ صباحاً • الموعد القادم: ${formatNextTrigger(sunnahManager.computeNextFridayKahfMillis(), true)}"
            } else {
              "Every Friday at 9:00 AM • Next: ${formatNextTrigger(sunnahManager.computeNextFridayKahfMillis(), false)}"
            },
            virtueNote = if (isAr) {
              "«من قرأ سورة الكهف في يوم الجمعة أضاء له من النور ما بين الجمعتين»."
            } else {
              "'Whoever reads Surah Al-Kahf on Friday will have light shine between the two Fridays.'"
            },
            checked = kahfEnabled,
            isArabic = isAr,
            switchTag = "sunnah_switch_kahf",
            testTag = "sunnah_test_kahf",
            onCheckedChange = { enabled ->
              ensureNotifPermissionIfNeeded(enabled)
              kahfEnabled = enabled
              sunnahManager.setEnabled(SunnahReminderType.FRIDAY_KAHF, enabled)
            },
            onSendTest = {
              sunnahManager.sendSunnahNotification(SunnahReminderType.FRIDAY_KAHF, isAr)
              scope.launch {
                snackbarHostState.showSnackbar(
                  if (isAr) "تم إرسال إشعار تجربة سورة الكهف" else "Sent Surah Al-Kahf test reminder"
                )
              }
            }
          )
        }

        item {
          SunnahToggleCard(
            type = SunnahReminderType.MONDAY_THURSDAY_FAST,
            title = if (isAr) "صيام الإثنين والخميس" else "Monday & Thursday Sunnah Fasting",
            scheduleNote = if (isAr) {
              "تذكير مساء الأحد والأربعاء الساعة ٨:٠٠ م • الموعد القادم: ${formatNextTrigger(sunnahManager.computeNextMonThuEveMillis().first, true)}"
            } else {
              "Sun & Wed evening at 8:00 PM • Next: ${formatNextTrigger(sunnahManager.computeNextMonThuEveMillis().first, false)}"
            },
            virtueNote = if (isAr) {
              "«تُعرض الأعمال يوم الإثنين والخميس فأحب أن يُعرض عملي وأنا صائم»."
            } else {
              "'Deeds are presented on Mondays and Thursdays, so I love that my deeds are presented while I am fasting.'"
            },
            checked = monThuEnabled,
            isArabic = isAr,
            switchTag = "sunnah_switch_mon_thu",
            testTag = "sunnah_test_mon_thu",
            onCheckedChange = { enabled ->
              ensureNotifPermissionIfNeeded(enabled)
              monThuEnabled = enabled
              sunnahManager.setEnabled(SunnahReminderType.MONDAY_THURSDAY_FAST, enabled)
            },
            onSendTest = {
              sunnahManager.sendSunnahNotification(SunnahReminderType.MONDAY_THURSDAY_FAST, isAr)
              scope.launch {
                snackbarHostState.showSnackbar(
                  if (isAr) "تم إرسال إشعار تجربة صيام الإثنين والخميس" else "Sent Mon/Thu test reminder"
                )
              }
            }
          )
        }

        item {
          SunnahToggleCard(
            type = SunnahReminderType.WHITE_DAYS_FAST,
            title = if (isAr) "صيام الأيام البيض (١٣، ١٤، ١٥ هجرياً)" else "White Days Fasting (13, 14, 15 Hijri)",
            scheduleNote = if (isAr) {
              "يذكّرك مساء يوم ١٢ هجري الساعة ٨:٠٠ م • الموعد القادم: ${formatNextTrigger(sunnahManager.computeNextWhiteDaysEveMillis(), true)}"
            } else {
              "Eve of 13th Hijri at 8:00 PM • Next: ${formatNextTrigger(sunnahManager.computeNextWhiteDaysEveMillis(), false)}"
            },
            virtueNote = if (isAr) {
              "«صيام ثلاثة أيام من كل شهر صيام الدهر، وأيام البيض صبيحة ثلاث عشرة وأربع عشرة وخمس عشرة»."
            } else {
              "'Fasting three days of every month (the 13th, 14th & 15th Hijri) is like fasting forever.'"
            },
            checked = whiteDaysEnabled,
            isArabic = isAr,
            switchTag = "sunnah_switch_white",
            testTag = "sunnah_test_white",
            onCheckedChange = { enabled ->
              ensureNotifPermissionIfNeeded(enabled)
              whiteDaysEnabled = enabled
              sunnahManager.setEnabled(SunnahReminderType.WHITE_DAYS_FAST, enabled)
            },
            onSendTest = {
              sunnahManager.sendSunnahNotification(SunnahReminderType.WHITE_DAYS_FAST, isAr)
              scope.launch {
                snackbarHostState.showSnackbar(
                  if (isAr) "تم إرسال إشعار تجربة الأيام البيض" else "Sent White Days test reminder"
                )
              }
            }
          )
        }

        // 3. Upcoming Virtuous Calendar Card
        item {
          Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(
              modifier = Modifier.padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Filled.CalendarMonth,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = if (isAr) "تقويم الأيام الفاضلة القادمة" else "Upcoming Virtuous Days",
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.primary
                )
              }
              HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
              upcoming.forEach { day ->
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(
                      imageVector = Icons.Filled.Star,
                      contentDescription = null,
                      tint = if (day.isTodayOrTomorrow) GoldAccent else MaterialTheme.colorScheme.primary,
                      modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                      text = if (isAr) day.titleAr else day.titleEn,
                      fontWeight = FontWeight.Bold,
                      fontSize = 13.sp
                    )
                  }
                  Text(
                    text = if (isAr) day.dateLabelAr else day.dateLabelEn,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                }
              }
            }
          }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
      }
    }
  }
}

@Composable
private fun SunnahToggleCard(
  type: SunnahReminderType,
  title: String,
  scheduleNote: String,
  virtueNote: String,
  checked: Boolean,
  isArabic: Boolean,
  switchTag: String,
  testTag: String,
  onCheckedChange: (Boolean) -> Unit,
  onSendTest: () -> Unit
) {
  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier = Modifier.fillMaxWidth()
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.weight(1f)
        )
        Switch(
          checked = checked,
          onCheckedChange = onCheckedChange,
          colors = SwitchDefaults.colors(
            checkedThumbColor = Color.White,
            checkedTrackColor = EmeraldPrimary
          ),
          modifier = Modifier.testTag(switchTag)
        )
      }

      Text(
        text = scheduleNote,
        style = MaterialTheme.typography.bodySmall,
        fontWeight = FontWeight.SemiBold,
        color = EmeraldPrimary
      )

      Text(
        text = virtueNote,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )

      OutlinedButton(
        onClick = onSendTest,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
          .fillMaxWidth()
          .height(44.dp)
          .testTag(testTag)
      ) {
        Icon(
          imageVector = Icons.Filled.NotificationsActive,
          contentDescription = null,
          modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = if (isArabic) "تجربة التنبيه الآن" else "Send Test Reminder",
          fontWeight = FontWeight.Bold,
          fontSize = 12.sp
        )
      }
    }
  }
}

private fun formatNextTrigger(millis: Long, isArabic: Boolean): String {
  val pattern = if (isArabic) "EEE d MMM" else "EEE, d MMM"
  return SimpleDateFormat(pattern, if (isArabic) Locale("ar") else Locale.US).format(Date(millis))
}
