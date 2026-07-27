
package com.musabadru.hijeans.core.data.reminders

import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.musabadru.hijeans.core.domain.chores.ChoreRepository
import com.musabadru.hijeans.core.domain.chores.CompletionRepository
import com.musabadru.hijeans.core.domain.chores.ProgressRepository
import com.musabadru.hijeans.core.domain.chores.StreakCalculator
import com.musabadru.hijeans.core.settings.domain.SettingsManager
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@HiltWorker
internal class DailyReminderWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val choreRepository: ChoreRepository,
    private val completionRepository: CompletionRepository,
    private val progressRepository: ProgressRepository,
    private val settingsManager: SettingsManager,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val settings = settingsManager.getSettingsState()
        if (!settings.reminderEnabled) return Result.success()

        HiJeanNotifications.ensureChannels(applicationContext)
        if (!hasNotificationPermission()) return Result.success()

        val zone = ZoneId.systemDefault()
        val today = LocalDate.now(zone)
        val startOfToday = today.atStartOfDay(zone).toInstant()
        val startOfTomorrow = today.plusDays(1).atStartOfDay(zone).toInstant()

        val xpToday = completionRepository.observeCompletionsBetween(startOfToday, startOfTomorrow)
            .first()
            .sumOf { it.xpAwarded }

        if (xpToday >= settings.dailyGoalXp) return Result.success()

        val overdueCount = choreRepository.observeChoresDueBy(today).first().size
        if (overdueCount == 0) return Result.success()

        val progress = progressRepository.getProgress()
        val streakAtRisk = settings.streakAlertsEnabled &&
            StreakCalculator.isStreakAtRisk(progress, today)

        val (channel, notificationId, title, text) = if (streakAtRisk) {
            ReminderCopy(
                channel = HiJeanNotifications.STREAK_ALERT_CHANNEL,
                id = HiJeanNotifications.STREAK_ALERT_NOTIFICATION_ID,
                title = "🔥 Your ${progress.currentStreakDays}-day streak is at risk",
                text = "$overdueCount chore${if (overdueCount == 1) "" else "s"} still waiting today"
            )
        } else {
            ReminderCopy(
                channel = HiJeanNotifications.DAILY_REMINDER_CHANNEL,
                id = HiJeanNotifications.DAILY_REMINDER_NOTIFICATION_ID,
                title = "Chores are waiting",
                text = "$overdueCount chore${if (overdueCount == 1) "" else "s"} left to hit today's goal"
            )
        }

        showNotification(channel, notificationId, title, text)
        return Result.success()
    }

    private data class ReminderCopy(val channel: String, val id: Int, val title: String, val text: String)

    private fun hasNotificationPermission(): Boolean {
        if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.TIRAMISU) return true
        return ActivityCompat.checkSelfPermission(
            applicationContext,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun showNotification(channelId: String, notificationId: Int, title: String, text: String) {
        val launchIntent = applicationContext.packageManager
            .getLaunchIntentForPackage(applicationContext.packageName)
        val pendingIntent = launchIntent?.let {
            PendingIntent.getActivity(
                applicationContext, 0, it,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        val notification = NotificationCompat.Builder(applicationContext, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(text)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        runCatching {
            NotificationManagerCompat.from(applicationContext).notify(notificationId, notification)
        }
    }
}
