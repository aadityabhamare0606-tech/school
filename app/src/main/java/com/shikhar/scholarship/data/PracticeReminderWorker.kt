package com.shikhar.scholarship.data

import android.content.Context
import androidx.work.ListenableWorker
import androidx.work.Worker
import androidx.work.WorkerParameters
import kotlinx.coroutines.runBlocking

/** Daily practice reminder worker — runs at a set time each day. */
class PracticeReminderWorker(ctx: Context, params: WorkerParameters) : Worker(ctx, params) {
    override fun doWork(): Result {
        val context = applicationContext
        NotificationHelper.init(context)
        val store = Store(context)
        NotificationHelper.showPracticeReminder(context, store)
        return Result.success()
    }
}
