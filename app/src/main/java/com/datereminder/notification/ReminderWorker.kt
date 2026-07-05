package com.datereminder.notification

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.datereminder.MainActivity
import com.datereminder.data.local.AppDatabase
import com.datereminder.data.repository.PreferencesManager
import com.datereminder.util.DateUtils
import java.util.concurrent.TimeUnit

class ReminderWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val db = AppDatabase.getInstance(applicationContext)
        val prefs = PreferencesManager(applicationContext)
        val userId = prefs.getUserId() ?: return Result.success()

        val dates = db.dateDao().getDatesByUserList(userId)
        val today = dates.filter { DateUtils.getDaysUntil(it.date) == 0 }
        val tomorrow = dates.filter { DateUtils.getDaysUntil(it.date) == 1 }
        val soon = dates.filter { DateUtils.getDaysUntil(it.date) in 2..3 }

        if (today.isEmpty() && tomorrow.isEmpty() && soon.isEmpty()) return Result.success()

        val title = "Date Reminder"
        val body = buildString {
            if (today.isNotEmpty()) {
                append("Today: ${today.joinToString(", ") { it.title }}")
            }
            if (tomorrow.isNotEmpty()) {
                if (isNotEmpty()) append(". ")
                append("Tomorrow: ${tomorrow.joinToString(", ") { it.title }}")
            }
            if (soon.isNotEmpty()) {
                if (isNotEmpty()) append(". ")
                append("Coming up: ${soon.joinToString(", ") { it.title }}")
            }
        }

        showNotification(title, body)
        return Result.success()
    }

    private fun showNotification(title: String, body: String) {
        val intent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            applicationContext, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(applicationContext, "reminders")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        val manager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(1001, notification)
    }

    companion object {
        private const val WORK_NAME = "date_reminder_check"

        fun schedule(context: Context) {
            val request = PeriodicWorkRequestBuilder<ReminderWorker>(1, TimeUnit.HOURS)
                .build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }
    }
}
