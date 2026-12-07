package com.serhiy.warrantykeeper.reminder

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.serhiy.warrantykeeper.data.Warranty
import com.serhiy.warrantykeeper.data.expiryDate
import java.time.ZoneId

class ReminderScheduler(private val context: Context) {
    private val alarmManager = context.getSystemService(AlarmManager::class.java)

    /** Schedules a notification at 09:00, [Warranty.reminderDays] days before expiry. */
    fun schedule(w: Warranty) {
        cancel(w.id)
        if (w.reminderDays <= 0) return
        val triggerAt = w.expiryDate()
            .minusDays(w.reminderDays.toLong())
            .atTime(9, 0)
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
        if (triggerAt <= System.currentTimeMillis()) return

        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(ReminderReceiver.EXTRA_ID, w.id)
            putExtra(ReminderReceiver.EXTRA_NAME, w.name)
            putExtra(ReminderReceiver.EXTRA_EXPIRY, w.expiryDate().toString())
        }
        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            triggerAt,
            PendingIntent.getBroadcast(
                context, w.id.toInt(), intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        )
    }

    fun cancel(id: Long) {
        val intent = Intent(context, ReminderReceiver::class.java)
        alarmManager.cancel(
            PendingIntent.getBroadcast(
                context, id.toInt(), intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        )
    }
}
