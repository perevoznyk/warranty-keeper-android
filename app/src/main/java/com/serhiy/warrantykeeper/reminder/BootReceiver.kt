package com.serhiy.warrantykeeper.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.serhiy.warrantykeeper.data.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/** Alarms are cleared on reboot and when the app is updated, so schedule them again. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED &&
            intent.action != Intent.ACTION_MY_PACKAGE_REPLACED
        ) return
        val pending = goAsync()
        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            try {
                ReminderScheduler(appContext).scheduleAll(AppDatabase.get(appContext).dao().getAll())
            } finally {
                pending.finish()
            }
        }
    }
}
