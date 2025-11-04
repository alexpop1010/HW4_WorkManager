package com.tapp.hw4workmanager

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.Worker
import androidx.work.WorkerParameters

class SimpleWorker(
    context: Context,
    params: WorkerParameters
) : Worker(context, params) {
    override fun doWork(): Result {
        val sendedText = inputData.getLong("minutes", 15L)
        showNotice(sendedText)


        return Result.success()
    }
    private fun showNotice(text: Long) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "channel",
                "Напоминания",
                NotificationManager.IMPORTANCE_HIGH
            )
            val manager = applicationContext.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
        val minutesText = applicationContext.resources.getQuantityString(
            R.plurals.text,
            text.toInt(),
            text
        )
        val noticeText = "Следующий запуск через "+ minutesText


        val notification = NotificationCompat.Builder(applicationContext, "channel")
            .setSmallIcon(android.R.drawable.ic_dialog_info)


            .setContentTitle("Напоминание")
            .setContentText(noticeText)
            .build()


        val manager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(1, notification)
    }
}