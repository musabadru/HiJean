
package com.musabadru.hijeans.core.data.reminders

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationManagerCompat

internal object HiJeanNotifications {

    const val DAILY_REMINDER_CHANNEL = "daily_reminder"
    const val STREAK_ALERT_CHANNEL = "streak_alert"

    const val DAILY_REMINDER_NOTIFICATION_ID = 1001
    const val STREAK_ALERT_NOTIFICATION_ID = 1002

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return

        val manager = context.getSystemService(NotificationManager::class.java) ?: return

        manager.createNotificationChannel(
            NotificationChannel(
                DAILY_REMINDER_CHANNEL,
                "Daily reminder",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply { description = "Nudges you when chores are still waiting" }
        )

        manager.createNotificationChannel(
            NotificationChannel(
                STREAK_ALERT_CHANNEL,
                "Streak alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply { description = "Warns you before your streak breaks" }
        )
    }

    fun areNotificationsEnabled(context: Context): Boolean =
        NotificationManagerCompat.from(context).areNotificationsEnabled()
}
