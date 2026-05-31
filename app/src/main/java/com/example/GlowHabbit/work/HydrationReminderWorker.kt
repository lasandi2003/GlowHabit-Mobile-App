package com.example.GlowHabbit.work

import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.example.GlowHabbit.R
import com.example.GlowHabbit.util.NotificationUtils

class HydrationReminderWorker(appContext: Context, params: WorkerParameters)
    : Worker(appContext, params) {

    override fun doWork(): Result {
        val notif = NotificationCompat.Builder(applicationContext, NotificationUtils.CHANNEL_REMINDERS)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("Time to drink water 💧")
            .setContentText("Stay hydrated! Log your cups in GlowHabit.")
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(applicationContext).notify((0..9999).random(), notif)
        return Result.success()
    }

    companion object {
        const val WORK_TAG = "hydration_reminder"
    }
}
