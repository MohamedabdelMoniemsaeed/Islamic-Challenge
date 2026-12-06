package com.example.core.notification

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.icu.util.IslamicCalendar
import android.os.Build
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class SunnahReminderType(
  val requestCode: Int,
  val notificationId: Int,
  val prefKey: String
) {
  FRIDAY_KAHF(7201, 2011, "sunnah_kahf_enabled"),
  MONDAY_THURSDAY_FAST(7202, 2012, "sunnah_mon_thu_enabled"),
  WHITE_DAYS_FAST(7203, 2013, "sunnah_white_days_enabled")
}

data class HijriYmd(val year: Int, val month: Int, val day: Int)

data class UpcomingVirtuousDay(
  val type: SunnahReminderType,
  val titleAr: String,
  val titleEn: String,
  val dateLabelAr: String,
  val dateLabelEn: String,
  val isTodayOrTomorrow: Boolean
)

class SunnahRemindersManager(private val context: Context) {

  companion object {
    private const val PREFS_NAME = "sunnah_reminders_prefs"
    const val EXTRA_SUNNAH_TYPE = "extra_sunnah_type"
  }

  private val prefs by lazy {
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
  }

  fun isEnabled(type: SunnahReminderType): Boolean {
    return prefs.getBoolean(type.prefKey, true)
  }

  fun setEnabled(type: SunnahReminderType, enabled: Boolean) {
    prefs.edit().putBoolean(type.prefKey, enabled).apply()
    if (enabled) {
      scheduleReminder(type)
    } else {
      cancelReminder(type)
    }
  }

  fun rescheduleAllEnabled() {
    SunnahReminderType.entries.forEach { type ->
      if (isEnabled(type)) {
        scheduleReminder(type)
      }
    }
  }

  fun getHijriYmd(timeMillis: Long): HijriYmd {
    try {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val localDate = java.time.Instant.ofEpochMilli(timeMillis)
          .atZone(java.time.ZoneId.systemDefault())
          .toLocalDate()
        val h = java.time.chrono.HijrahDate.from(localDate)
        return HijriYmd(
          year = h.get(java.time.temporal.ChronoField.YEAR),
          month = h.get(java.time.temporal.ChronoField.MONTH_OF_YEAR),
          day = h.get(java.time.temporal.ChronoField.DAY_OF_MONTH)
        )
      }
    } catch (_: Throwable) {}

    return try {
      val hijri = IslamicCalendar(android.icu.util.TimeZone.getDefault(), Locale.US)
      hijri.timeInMillis = timeMillis
      HijriYmd(
        year = hijri.get(IslamicCalendar.YEAR),
        month = hijri.get(IslamicCalendar.MONTH) + 1,
        day = hijri.get(IslamicCalendar.DAY_OF_MONTH)
      )
    } catch (_: Throwable) {
      val cal = Calendar.getInstance().apply { timeInMillis = timeMillis }
      HijriYmd(cal.get(Calendar.YEAR) - 579, cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH))
    }
  }

  /**
   * Computes next Friday at 09:00 AM strictly after [nowMillis] (+ 60s buffer).
   */
  fun computeNextFridayKahfMillis(nowMillis: Long = System.currentTimeMillis()): Long {
    val cal = Calendar.getInstance().apply {
      timeInMillis = nowMillis
      set(Calendar.HOUR_OF_DAY, 9)
      set(Calendar.MINUTE, 0)
      set(Calendar.SECOND, 0)
      set(Calendar.MILLISECOND, 0)
    }
    var guard = 0
    while (guard < 10 && (cal.get(Calendar.DAY_OF_WEEK) != Calendar.FRIDAY || cal.timeInMillis <= nowMillis + 60_000L)) {
      cal.add(Calendar.DAY_OF_YEAR, 1)
      guard++
    }
    return cal.timeInMillis
  }

  /**
   * Computes next Sunday or Wednesday evening at 20:00 (eve of Monday or Thursday fast).
   * Returns Pair(triggerMillis, targetFastingDayOfWeek).
   */
  fun computeNextMonThuEveMillis(nowMillis: Long = System.currentTimeMillis()): Pair<Long, Int> {
    val cal = Calendar.getInstance().apply {
      timeInMillis = nowMillis
      set(Calendar.HOUR_OF_DAY, 20)
      set(Calendar.MINUTE, 0)
      set(Calendar.SECOND, 0)
      set(Calendar.MILLISECOND, 0)
    }
    var guard = 0
    while (guard < 10) {
      val dow = cal.get(Calendar.DAY_OF_WEEK)
      val isEve = dow == Calendar.SUNDAY || dow == Calendar.WEDNESDAY
      if (isEve && cal.timeInMillis > nowMillis + 60_000L) {
        val targetFastDay = if (dow == Calendar.SUNDAY) Calendar.MONDAY else Calendar.THURSDAY
        return cal.timeInMillis to targetFastDay
      }
      cal.add(Calendar.DAY_OF_YEAR, 1)
      guard++
    }
    return cal.timeInMillis to Calendar.MONDAY
  }

  /**
   * Finds the next evening (20:00) on the 12th day of a Hijri month, reminding the user
   * that the White Days (13, 14, 15 Hijri) start tomorrow.
   */
  fun computeNextWhiteDaysEveMillis(nowMillis: Long = System.currentTimeMillis()): Long {
    val cal = Calendar.getInstance().apply {
      timeInMillis = nowMillis
      set(Calendar.HOUR_OF_DAY, 20)
      set(Calendar.MINUTE, 0)
      set(Calendar.SECOND, 0)
      set(Calendar.MILLISECOND, 0)
    }
    for (offset in 0..35) {
      val candidateMillis = cal.timeInMillis
      val hijri = getHijriYmd(candidateMillis)
      if (hijri.day == 12 && candidateMillis > nowMillis + 60_000L) {
        return candidateMillis
      }
      cal.add(Calendar.DAY_OF_YEAR, 1)
    }
    return cal.timeInMillis
  }

  fun computeNextTriggerMillis(
    type: SunnahReminderType,
    nowMillis: Long = System.currentTimeMillis()
  ): Long {
    return when (type) {
      SunnahReminderType.FRIDAY_KAHF -> computeNextFridayKahfMillis(nowMillis)
      SunnahReminderType.MONDAY_THURSDAY_FAST -> computeNextMonThuEveMillis(nowMillis).first
      SunnahReminderType.WHITE_DAYS_FAST -> computeNextWhiteDaysEveMillis(nowMillis)
    }
  }

  fun scheduleReminder(
    type: SunnahReminderType,
    nowMillis: Long = System.currentTimeMillis()
  ) {
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
    val triggerAt = computeNextTriggerMillis(type, nowMillis)
    val intent = Intent(context, SunnahReminderReceiver::class.java).apply {
      putExtra(EXTRA_SUNNAH_TYPE, type.name)
    }
    val pendingIntent = PendingIntent.getBroadcast(
      context,
      type.requestCode,
      intent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
    try {
      val notifMgr = AppNotificationManager(context)
      if (notifMgr.canScheduleExactAlarms()) {
        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
      } else {
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
      }
    } catch (_: Throwable) {
      try {
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
      } catch (_: Throwable) {}
    }
  }

  fun cancelReminder(type: SunnahReminderType) {
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
    val intent = Intent(context, SunnahReminderReceiver::class.java).apply {
      putExtra(EXTRA_SUNNAH_TYPE, type.name)
    }
    val pendingIntent = PendingIntent.getBroadcast(
      context,
      type.requestCode,
      intent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
    alarmManager.cancel(pendingIntent)
    pendingIntent.cancel()
  }

  fun sendSunnahNotification(type: SunnahReminderType, isArabic: Boolean) {
    val (title, message) = when (type) {
      SunnahReminderType.FRIDAY_KAHF -> {
        if (isArabic) {
          "🕌 جمعة مباركة • لا تنسَ سورة الكهف" to
            "أكثر من الصلاة على النبي ﷺ واقرأ سورة الكهف ليُضيء الله لك ما بين الجمعتين، وتحرَّ ساعة الإجابة."
        } else {
          "🕌 Blessed Friday • Surah Al-Kahf" to
            "Read Surah Al-Kahf today and send abundant Salawat upon the Prophet ﷺ."
        }
      }
      SunnahReminderType.MONDAY_THURSDAY_FAST -> {
        if (isArabic) {
          "🌙 تذكير بصيام سنة الغد (الإثنين / الخميس)" to
            "تُعرض الأعمال غداً على الله؛ استحضر نية صيام السنة تطوعاً واغتنم الأجر العظيم."
        } else {
          "🌙 Tomorrow is Monday/Thursday Sunnah Fast" to
            "Deeds are presented on Mondays and Thursdays — make your intention tonight to fast for reward."
        }
      }
      SunnahReminderType.WHITE_DAYS_FAST -> {
        if (isArabic) {
          "🌕 تذكير صيام الأيام البيض (١٣، ١٤، ١٥)" to
            "تبدأ غداً الأيام البيض الثلاثة من الشهر الهجري؛ صيامها يعدل صيام الدهر كله."
        } else {
          "🌕 Upcoming White Days Fast (13, 14, 15 Hijri)" to
            "The three White Days begin tomorrow! Fasting them is like fasting the whole month."
        }
      }
    }
    AppNotificationManager(context).sendNotification(
      title = title,
      message = message,
      notificationId = type.notificationId
    )
  }

  fun getUpcomingVirtuousDays(
    nowMillis: Long = System.currentTimeMillis()
  ): List<UpcomingVirtuousDay> {
    val fridayMs = computeNextFridayKahfMillis(nowMillis)
    val (monThuEveMs, fastDow) = computeNextMonThuEveMillis(nowMillis)
    val whiteEveMs = computeNextWhiteDaysEveMillis(nowMillis)

    val fmtAr = SimpleDateFormat("EEEE d MMMM", Locale("ar"))
    val fmtEn = SimpleDateFormat("EEE, d MMM", Locale.US)

    val fastDayMs = monThuEveMs + 12L * 3600_000L
    val whiteStartMs = whiteEveMs + 12L * 3600_000L

    val monThuTitleAr = if (fastDow == Calendar.MONDAY) "صيام سنة الإثنين" else "صيام سنة الخميس"
    val monThuTitleEn = if (fastDow == Calendar.MONDAY) "Monday Sunnah Fast" else "Thursday Sunnah Fast"

    val todayHijri = getHijriYmd(nowMillis)
    val isWhiteToday = todayHijri.day in 13..15

    return listOf(
      UpcomingVirtuousDay(
        type = SunnahReminderType.FRIDAY_KAHF,
        titleAr = "سورة الكهف وصلاة الجمعة",
        titleEn = "Friday & Surah Al-Kahf",
        dateLabelAr = fmtAr.format(Date(fridayMs)),
        dateLabelEn = fmtEn.format(Date(fridayMs)),
        isTodayOrTomorrow = (fridayMs - nowMillis) < 36L * 3600_000L
      ),
      UpcomingVirtuousDay(
        type = SunnahReminderType.MONDAY_THURSDAY_FAST,
        titleAr = monThuTitleAr,
        titleEn = monThuTitleEn,
        dateLabelAr = fmtAr.format(Date(fastDayMs)),
        dateLabelEn = fmtEn.format(Date(fastDayMs)),
        isTodayOrTomorrow = (monThuEveMs - nowMillis) < 36L * 3600_000L
      ),
      UpcomingVirtuousDay(
        type = SunnahReminderType.WHITE_DAYS_FAST,
        titleAr = if (isWhiteToday) "نحن في الأيام البيض الآن (${todayHijri.day} هـ)" else "الأيام البيض (١٣، ١٤، ١٥ هـ)",
        titleEn = if (isWhiteToday) "Today is a White Day (${todayHijri.day} Hijri)" else "White Days (13, 14, 15 Hijri)",
        dateLabelAr = if (isWhiteToday) "اليوم ${todayHijri.day} من الشهر الهجري" else "تبدأ ${fmtAr.format(Date(whiteStartMs))}",
        dateLabelEn = if (isWhiteToday) "Hijri day ${todayHijri.day}" else "Starts ${fmtEn.format(Date(whiteStartMs))}",
        isTodayOrTomorrow = isWhiteToday || (whiteEveMs - nowMillis) < 48L * 3600_000L
      )
    )
  }
}
