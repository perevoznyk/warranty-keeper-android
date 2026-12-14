package com.serhiy.warrantykeeper.reminder

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.serhiy.warrantykeeper.MainActivity
import com.serhiy.warrantykeeper.R
import com.serhiy.warrantykeeper.WarrantyApp
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

class ReminderReceiver : BroadcastReceiver() {
    @SuppressLint("MissingPermission") // guarded by areNotificationsEnabled()
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getLongExtra(EXTRA_ID, 0L)
        val name = intent.getStringExtra(EXTRA_NAME) ?: return
        val expiry = intent.getStringExtra(EXTRA_EXPIRY)
            ?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
        val date = expiry?.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))
        val text = if (date != null) "$name — warranty ends on $date" else name

        val manager = NotificationManagerCompat.from(context)
        if (!manager.areNotificationsEnabled()) return

        val open = PendingIntent.getActivity(
            context, id.toInt(),
            Intent(context, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val notification = NotificationCompat.Builder(context, WarrantyApp.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Warranty ending soon")
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
        manager.notify(id.toInt(), notification)
    }

    companion object {
        const val EXTRA_ID = "id"
        const val EXTRA_NAME = "name"
        const val EXTRA_EXPIRY = "expiry"
    }
}
