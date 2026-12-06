package com.example.core.tracker

import android.content.Context
import android.content.SharedPreferences
import com.example.core.adhan.PrayerName
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class PrayerLogStatus(
  val arLabel: String,
  val enLabel: String
) {
  NOT_LOGGED("لم يُسجّل", "Not Logged"),
  ON_TIME("في الوقت", "On Time"),
  CONGREGATION("في جماعة", "Congregation"),
  QADA_LATE("قضاء / متأخرة", "Qada / Late"),
  MISSED("فائتة", "Missed")
}

data class DailyPrayerSummary(
  val dateKey: String,
  val displayLabelAr: String,
  val displayLabelEn: String,
  val statuses: Map<PrayerName, PrayerLogStatus>,
  val completedCount: Int
)

object PrayerTrackerRepository {

  private const val PREFS_NAME = "prayer_tracker_prefs"
  private const val KEY_QADA_PREFIX = "qada_count_"
  private const val KEY_LOG_PREFIX = "log_"

  val TRACKED_PRAYERS: List<PrayerName> = listOf(
    PrayerName.FAJR,
    PrayerName.DHUHR,
    PrayerName.ASR,
    PrayerName.MAGHRIB,
    PrayerName.ISHA
  )

  private fun prefs(context: Context): SharedPreferences {
    return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
  }

  fun dateKeyForOffset(daysAgo: Int, nowMillis: Long = System.currentTimeMillis()): String {
    val cal = Calendar.getInstance().apply {
      timeInMillis = nowMillis
      add(Calendar.DAY_OF_YEAR, -daysAgo)
    }
    return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
  }

  fun formatDateDisplay(dateKey: String, isArabic: Boolean): String {
    return try {
      val parsed = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(dateKey) ?: return dateKey
      val todayKey = dateKeyForOffset(0)
      val yesterdayKey = dateKeyForOffset(1)
      when (dateKey) {
        todayKey -> if (isArabic) "اليوم" else "Today"
        yesterdayKey -> if (isArabic) "أمس" else "Yesterday"
        else -> {
          val pattern = if (isArabic) "EEE d MMM" else "EEE, d MMM"
          SimpleDateFormat(pattern, if (isArabic) Locale("ar") else Locale.US).format(parsed)
        }
      }
    } catch (_: Throwable) {
      dateKey
    }
  }

  fun getDayStatuses(context: Context, dateKey: String): Map<PrayerName, PrayerLogStatus> {
    val p = prefs(context)
    return TRACKED_PRAYERS.associateWith { prayer ->
      val saved = p.getString("${KEY_LOG_PREFIX}${dateKey}_${prayer.name}", null)
      PrayerLogStatus.entries.find { it.name == saved } ?: PrayerLogStatus.NOT_LOGGED
    }
  }

  /**
   * Updates a prayer's log status for [dateKey]. If transitioning to [PrayerLogStatus.MISSED]
   * from a non-missed state, automatically increments Qada backlog by 1; if transitioning away
   * from [PrayerLogStatus.MISSED] to an offered state, decrements Qada backlog if > 0.
   */
  fun setPrayerStatus(
    context: Context,
    dateKey: String,
    prayer: PrayerName,
    newStatus: PrayerLogStatus
  ): Map<PrayerName, PrayerLogStatus> {
    if (prayer !in TRACKED_PRAYERS) return getDayStatuses(context, dateKey)
    val p = prefs(context)
    val key = "${KEY_LOG_PREFIX}${dateKey}_${prayer.name}"
    val prevName = p.getString(key, null)
    val prevStatus = PrayerLogStatus.entries.find { it.name == prevName } ?: PrayerLogStatus.NOT_LOGGED

    p.edit().putString(key, newStatus.name).apply()

    if (prevStatus != PrayerLogStatus.MISSED && newStatus == PrayerLogStatus.MISSED) {
      adjustQadaCount(context, prayer, +1)
    } else if (prevStatus == PrayerLogStatus.MISSED &&
      (newStatus == PrayerLogStatus.ON_TIME || newStatus == PrayerLogStatus.CONGREGATION || newStatus == PrayerLogStatus.QADA_LATE)
    ) {
      adjustQadaCount(context, prayer, -1)
    }
    return getDayStatuses(context, dateKey)
  }

  fun getQadaCounts(context: Context): Map<PrayerName, Int> {
    val p = prefs(context)
    return TRACKED_PRAYERS.associateWith { prayer ->
      p.getInt("$KEY_QADA_PREFIX${prayer.name}", 0).coerceAtLeast(0)
    }
  }

  fun adjustQadaCount(context: Context, prayer: PrayerName, delta: Int): Map<PrayerName, Int> {
    if (prayer !in TRACKED_PRAYERS) return getQadaCounts(context)
    val p = prefs(context)
    val current = p.getInt("$KEY_QADA_PREFIX${prayer.name}", 0).coerceAtLeast(0)
    val updated = (current + delta).coerceAtLeast(0)
    p.edit().putInt("$KEY_QADA_PREFIX${prayer.name}", updated).apply()
    return getQadaCounts(context)
  }

  fun addMissedDaysToQada(context: Context, days: Int): Map<PrayerName, Int> {
    val safeDays = days.coerceIn(1, 3650)
    val p = prefs(context)
    val editor = p.edit()
    TRACKED_PRAYERS.forEach { prayer ->
      val current = p.getInt("$KEY_QADA_PREFIX${prayer.name}", 0).coerceAtLeast(0)
      editor.putInt("$KEY_QADA_PREFIX${prayer.name}", current + safeDays)
    }
    editor.apply()
    return getQadaCounts(context)
  }

  fun getTotalQadaRemaining(counts: Map<PrayerName, Int>): Int = counts.values.sum()

  fun getWeeklySummary(context: Context, nowMillis: Long = System.currentTimeMillis()): List<DailyPrayerSummary> {
    return (0 until 7).map { offset ->
      val key = dateKeyForOffset(offset, nowMillis)
      val statuses = getDayStatuses(context, key)
      val completed = statuses.values.count {
        it == PrayerLogStatus.ON_TIME || it == PrayerLogStatus.CONGREGATION || it == PrayerLogStatus.QADA_LATE
      }
      DailyPrayerSummary(
        dateKey = key,
        displayLabelAr = formatDateDisplay(key, true),
        displayLabelEn = formatDateDisplay(key, false),
        statuses = statuses,
        completedCount = completed
      )
    }
  }

  fun computeWeeklyAdherencePercent(weekly: List<DailyPrayerSummary>): Int {
    val totalPossible = weekly.size * TRACKED_PRAYERS.size
    if (totalPossible == 0) return 0
    val completed = weekly.sumOf { it.completedCount }
    return ((completed * 100f) / totalPossible).toInt().coerceIn(0, 100)
  }
}
