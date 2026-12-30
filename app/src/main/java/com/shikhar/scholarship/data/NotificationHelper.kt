package com.shikhar.scholarship.data

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.shikhar.scholarship.R

/** Notification channel + helper for practice reminders. */
object NotificationHelper {
    private const val CHANNEL_ID = "shikhar_practice_reminder"
    private const val CHANNEL_NAME = "Practice Reminder"
    private const val NOTIF_ID = 1001

    fun init(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Daily reminder to practice scholarship papers"
                enableLights = true
                enableVibration = true
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    fun showPracticeReminder(context: Context, store: Store) {
        val todayCount = store.todayPracticeCount()
        val dailyGoal = store.dailyGoal.value
        val streak = store.streak.value

        val title = if (todayCount >= dailyGoal) {
            if (context.resources.configuration.locale.language == "mr") "दैनिक लक्ष्य पूर्ण झाला!" else "Daily goal complete!"
        } else {
            if (context.resources.configuration.locale.language == "mr") "सर्वाधीन सराव करा" else "Time to practise!"
        }

        val body = if (todayCount >= dailyGoal) {
            if (context.resources.configuration.locale.language == "mr") "आजचे लक्ष्य पूर्ण झाले आहे. शाबास!" else "You've met today's goal. Well done!"
        } else {
            val remaining = dailyGoal - todayCount
            if (context.resources.configuration.locale.language == "mr") "$remaining पेपर बाकी आहेत. स्ट्रीक: $streak दिवस" else "$remaining paper(s) left. Streak: $streak days"
        }

        val intent = Intent(context, com.shikhar.scholarship.ui.MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP

        val pendingIntent = android.app.PendingIntent.getActivity(
            context, 0, intent,
            android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))

        NotificationManagerCompat.from(context).notify(NOTIF_ID, builder.build())
    }

    fun cancelAll(context: Context) {
        NotificationManagerCompat.from(context).cancelAll()
    }
}
