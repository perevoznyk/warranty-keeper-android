package com.serhiy.warrantykeeper

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager

class WarrantyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        val channel = NotificationChannel(
            CHANNEL_ID, "Warranty reminders", NotificationManager.IMPORTANCE_DEFAULT
        ).apply { description = "Reminders before a warranty expires" }
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    companion object {
        const val CHANNEL_ID = "warranty_expiry"
    }
}
