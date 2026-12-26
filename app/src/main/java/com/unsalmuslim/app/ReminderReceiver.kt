package com.unsalmuslim.app

import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        val set = intent.getStringExtra(Reminders.EXTRA_SET) ?: "morning"
        Reminders.ensureChannel(ctx)
        val title = if (set == "morning") "حان وقت أذكار الصباح" else "حان وقت أذكار المساء"
        val open = PendingIntent.getActivity(
            ctx, if (set == "morning") 11 else 12,
            Intent(ctx, MainActivity::class.java)
                .putExtra(MainActivity.EXTRA_OPEN, set)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val n = Notification.Builder(ctx, Reminders.CHANNEL)
            .setSmallIcon(R.drawable.ic_stat_uns)
            .setColor(0xFF1B3B3C.toInt())
            .setContentTitle(title)
            .setContentText("ذِكرٌ يُؤنِس القلب — اضغط للبدء")
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
        try {
            ctx.getSystemService(NotificationManager::class.java).notify(if (set == "morning") 1 else 2, n)
        } catch (_: SecurityException) { /* notifications not allowed */ }
        Reminders.scheduleOne(ctx, set) // same time tomorrow
    }
}
