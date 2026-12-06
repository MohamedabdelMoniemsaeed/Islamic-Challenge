package com.example.core.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class SunnahReminderReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent?) {
    val rawType = intent?.getStringExtra(SunnahRemindersManager.EXTRA_SUNNAH_TYPE) ?: return
    val type = SunnahReminderType.entries.find { it.name == rawType } ?: return

    val sunnahManager = SunnahRemindersManager(context)
    if (!sunnahManager.isEnabled(type)) return

    val notifManager = AppNotificationManager(context)
    if (notifManager.isNotificationsEnabled()) {
      sunnahManager.sendSunnahNotification(type, isArabic = notifManager.isSavedArabic())
    }
    // Schedule the next occurrence cleanly
    sunnahManager.scheduleReminder(type)
  }
}
