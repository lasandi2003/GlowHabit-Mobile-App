package com.example.GlowHabbit

import android.app.Application
import com.example.GlowHabbit.util.NotificationUtils

class MyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        NotificationUtils.createChannels(this)
    }
}
