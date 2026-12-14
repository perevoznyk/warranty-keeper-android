package com.serhiy.warrantykeeper.reminder

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.serhiy.warrantykeeper.data.Warranty
import com.serhiy.warrantykeeper.data.expiryDate
import java.time.ZoneId

/**
 * Schedules one inexact alarm per item: 09:00 local time, [Warranty.reminderDays] days before
 * expiry. Inexact alarms need no special permission (unlike exact alarms on Android 12+).
 * Alarms are lost on reboot, app update and force-stop, so [scheduleAll] is called on those
 * events and at every app start.
 */
class ReminderScheduler(private val context: Context) {
    private val alarmManager = context.getSystemService(AlarmManager::class.java)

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

    fun scheduleAll(items: List<Warranty>) = items.forEach(::schedule)

    fun cancel(id: Long) {
        val existing = PendingIntent.getBroadcast(
            context, id.toInt(), Intent(context, ReminderReceiver::class.java),
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        ) ?: return
        alarmManager.cancel(existing)
        existing.cancel()
    }
}
