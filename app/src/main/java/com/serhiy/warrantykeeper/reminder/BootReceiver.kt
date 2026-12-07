package com.serhiy.warrantykeeper.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.serhiy.warrantykeeper.data.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/** Alarms are cleared on reboot, so schedule them again. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val scheduler = ReminderScheduler(context)
                AppDatabase.get(context).dao().getAll().forEach { scheduler.schedule(it) }
            } finally {
                pending.finish()
            }
        }
    }
}
