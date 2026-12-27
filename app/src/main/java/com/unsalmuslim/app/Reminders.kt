package com.unsalmuslim.app

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.net.Uri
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

    val SOUNDS = listOf("default", "chime", "beep", "silent")

    fun saveSound(ctx: Context, sound: String) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString("sound", if (sound in SOUNDS) sound else "default").apply()
    }

    fun soundOf(ctx: Context): String =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("sound", "default") ?: "default"

    fun soundUri(ctx: Context, sound: String): Uri? = when (sound) {
        "chime" -> Uri.parse("android.resource://${ctx.packageName}/${R.raw.chime}")
        "beep" -> Uri.parse("android.resource://${ctx.packageName}/${R.raw.beep}")
        "silent" -> null
        else -> RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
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

    /** Android fixes a channel's sound once it exists, so each sound choice has its own channel. */
    fun channelFor(ctx: Context): String {
        val sound = soundOf(ctx)
        val id = "azkar_$sound"
        val nm = ctx.getSystemService(NotificationManager::class.java)
        if (nm.getNotificationChannel(id) == null) {
            val en = isEnglish(ctx)
            val label = when (sound) {
                "chime" -> if (en) "Reminders: gentle chime" else "التذكير: رنين هادئ"
                "beep" -> if (en) "Reminders: beep" else "التذكير: صفارة"
                "silent" -> if (en) "Reminders: silent" else "التذكير: صامت"
                else -> if (en) "Reminders: phone sound" else "التذكير: نغمة الهاتف"
            }
            val ch = NotificationChannel(id, label,
                if (sound == "silent") NotificationManager.IMPORTANCE_LOW else NotificationManager.IMPORTANCE_DEFAULT)
            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            ch.setSound(soundUri(ctx, sound), if (sound == "silent") null else attrs)
            ch.enableVibration(true)
            ch.vibrationPattern = longArrayOf(0, 250, 150, 250)
            nm.createNotificationChannel(ch)
        }
        return id
    }
}
