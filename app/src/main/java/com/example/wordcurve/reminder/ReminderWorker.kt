package com.example.wordcurve.reminder

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.wordcurve.WordCurveApplication

/** 每天运行一次：统计到期单词，有则发通知。 */
class ReminderWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val container = (applicationContext as WordCurveApplication).container
        return try {
            val due = container.repository.dueCount(System.currentTimeMillis())
            if (due > 0) NotificationHelper.showDueReminder(applicationContext, due)
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}
