package com.saad.studymate.reminder

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.saad.studymate.MainActivity
import com.saad.studymate.R
import com.saad.studymate.data.DailyGoalProgress
import com.saad.studymate.data.StudyMateDatabase
import com.saad.studymate.widget.DailyStudyTargetWidget
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.Calendar

object DailyGoalReminder {
    const val CHANNEL_ID = "daily_goal_reminders"
    private const val REQUEST_CODE = 7301

    fun schedule(context: Context) {
        createChannel(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, DailyGoalReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val firstReminder = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 20)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1)
        }
        // Inexact repeating is battery-friendly and does not require exact-alarm access.
        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            firstReminder.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pendingIntent
        )
    }

    fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Daily study reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "A gentle reminder when today's planned study tasks are still incomplete."
            }
            (context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager)
                .createNotificationChannel(channel)
        }
    }
}

class DailyGoalReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val now = System.currentTimeMillis()
                val start = DailyGoalProgress.startOfDay(now)
                val end = DailyGoalProgress.addDays(start, 1)
                val tasks = StudyMateDatabase.get(context).taskDao().getDueBetween(start, end)
                val summary = DailyGoalProgress.summaryFor(tasks, now)

                if (summary.plannedCount > 0 && summary.pendingCount > 0 && notificationsAllowed(context)) {
                    DailyGoalReminder.createChannel(context)
                    val openApp = PendingIntent.getActivity(
                        context,
                        7302,
                        Intent(context, MainActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                        },
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                    val message = "${summary.pendingCount} of ${summary.plannedCount} planned tasks remain. Finish today's list to complete your daily goal."
                    val notification = NotificationCompat.Builder(context, DailyGoalReminder.CHANNEL_ID)
                        .setSmallIcon(R.drawable.ic_notification_study)
                        .setContentTitle("Your StudyMate daily goal")
                        .setContentText(message)
                        .setStyle(NotificationCompat.BigTextStyle().bigText(message))
                        .setContentIntent(openApp)
                        .setAutoCancel(true)
                        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                        .build()
                    runCatching { NotificationManagerCompat.from(context).notify(7303, notification) }
                }
                DailyStudyTargetWidget.refresh(context)
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun notificationsAllowed(context: Context): Boolean =
        Build.VERSION.SDK_INT < 33 || ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
}

class DailyGoalReminderBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action == Intent.ACTION_BOOT_COMPLETED) {
            DailyGoalReminder.schedule(context)
        }
    }
}
