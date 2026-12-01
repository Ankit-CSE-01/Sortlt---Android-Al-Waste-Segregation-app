package com.example.project.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.project.MainActivity
import com.example.project.R
import com.example.project.data.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

class EcoStreakReminderWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val prefs = UserPreferencesRepository(applicationContext)
        val reminderEnabled = prefs.streakReminderEnabled.first()
        if (!reminderEnabled) {
            return Result.success()
        }

        if (!EcoStreakNotifier.hasNotificationPermission(applicationContext)) {
            return Result.success()
        }

        val currentStreak = prefs.currentStreak.first()
        EcoStreakNotifier.showStreakNotification(applicationContext, currentStreak)
        return Result.success()
    }
}

object EcoStreakNotifier {
    const val CHANNEL_ID = "eco_streak_reminders"
    const val NOTIFICATION_ID = 1001
    const val UNIQUE_WORK_NAME = "daily_eco_streak_reminder"

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun ensureNotificationChannel(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Daily Eco-Streak Reminders",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Reminds you to keep your LPU daily recycling streak going."
        }
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        manager?.createNotificationChannel(channel)
    }

    fun showStreakNotification(context: Context, streakDays: Int) {
        if (!hasNotificationPermission(context)) return
        ensureNotificationChannel(context)

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = if (streakDays > 0) {
            "Keep your $streakDays-day Eco Streak alive!"
        } else {
            "Start your LPU Eco Streak today!"
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText("Scan and segregate 1 item today to earn recycling points for your LPU block.")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        } catch (_: SecurityException) {
            // Permission revoked between check and notify
        }
    }

    fun scheduleDailyReminder(context: Context) {
        ensureNotificationChannel(context)
        val request = PeriodicWorkRequestBuilder<EcoStreakReminderWorker>(
            24,
            TimeUnit.HOURS
        ).build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            UNIQUE_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    fun cancelDailyReminder(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(UNIQUE_WORK_NAME)
    }

    fun triggerImmediateReminder(context: Context) {
        ensureNotificationChannel(context)
        val request = OneTimeWorkRequestBuilder<EcoStreakReminderWorker>().build()
        WorkManager.getInstance(context).enqueue(request)
    }
}
