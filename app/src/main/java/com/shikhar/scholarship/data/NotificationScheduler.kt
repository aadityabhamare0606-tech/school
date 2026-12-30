package com.shikhar.scholarship.data

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequest
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

/** Schedules daily practice reminder notifications. */
object NotificationScheduler {
    private const val WORKER_NAME = "daily_practice_reminder"

    fun schedule(context: Context) {
        val request = PeriodicWorkRequest.Builder(
            PracticeReminderWorker::class.java,
            24, TimeUnit.HOURS
        ).build()

        WorkManager.getInstance(context)
            .enqueueUniquePeriodicWork(WORKER_NAME, ExistingPeriodicWorkPolicy.KEEP, request)
    }

    fun cancel(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(WORKER_NAME)
    }
}
