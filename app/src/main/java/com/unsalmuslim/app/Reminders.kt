package com.unsalmuslim.app

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import java.util.Calendar

object Reminders {
    private const val PREFS = "uns_reminders"
    const val CHANNEL = "azkar_reminders"
    const val EXTRA_SET = "set"

    fun save(ctx: Context, on: Boolean, morning: String, evening: String) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean("on", on).putString("m", morning).putString("e", evening).apply()
    }

    fun saveLanguage(ctx: Context, lang: String) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString("lang", if (lang == "en") "en" else "ar").apply()
    }

    fun isEnglish(ctx: Context): Boolean =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("lang", "ar") == "en"

    fun scheduleAll(ctx: Context) {
        val p = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val on = p.getBoolean("on", false)
        schedule(ctx, "morning", p.getString("m", "06:00")!!, on, 1)
        schedule(ctx, "evening", p.getString("e", "17:00")!!, on, 2)
    }

    fun scheduleOne(ctx: Context, set: String) {
        val p = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (!p.getBoolean("on", false)) return
        if (set == "morning") schedule(ctx, set, p.getString("m", "06:00")!!, true, 1)
        else schedule(ctx, set, p.getString("e", "17:00")!!, true, 2)
    }

    private fun schedule(ctx: Context, which: String, time: String, on: Boolean, code: Int) {
        val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pi = PendingIntent.getBroadcast(
            ctx, code,
            Intent(ctx, ReminderReceiver::class.java).putExtra(EXTRA_SET, which),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        am.cancel(pi)
        if (!on) return
        val (h, m) = time.split(":").map { it.toIntOrNull() ?: 0 }
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, h); set(Calendar.MINUTE, m)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis() + 1000) add(Calendar.DAY_OF_YEAR, 1)
        }
        // Inexact alarm: needs no special permission; may arrive a few minutes late.
        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.timeInMillis, pi)
    }

    fun ensureChannel(ctx: Context) {
        val nm = ctx.getSystemService(NotificationManager::class.java)
        if (nm.getNotificationChannel(CHANNEL) == null) {
            nm.createNotificationChannel(
                NotificationChannel(CHANNEL, if (isEnglish(ctx)) "Azkar reminders" else ctx.getString(R.string.channel_name), NotificationManager.IMPORTANCE_DEFAULT)
            )
        }
    }
}
