package com.unsalmuslim.app

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.Ringtone
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.webkit.JavascriptInterface

/** Functions the web page calls as window.UnsAndroid.* */
class UnsBridge(private val activity: MainActivity) {

    @JavascriptInterface
    fun scheduleReminders(on: Boolean, morning: String, evening: String) {
        Reminders.save(activity, on, morning, evening)
        Reminders.scheduleAll(activity)
    }

    @JavascriptInterface
    fun setLanguage(lang: String) {
        Reminders.saveLanguage(activity, lang)
    }

    @JavascriptInterface
    fun setSound(sound: String) {
        Reminders.saveSound(activity, sound)
    }

    // Kept as fields: a player that nothing refers to can be discarded before it plays.
    private var player: MediaPlayer? = null
    private var ringtone: Ringtone? = null

    /** Plays the chosen reminder sound. Returns "muted" when the phone would not play it. */
    @JavascriptInterface
    fun previewSound(sound: String): String {
        val am = activity.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val muted = sound != "silent" && (am.ringerMode != AudioManager.RINGER_MODE_NORMAL ||
            am.getStreamVolume(AudioManager.STREAM_NOTIFICATION) == 0)
        activity.runOnUiThread {
            try {
                player?.release(); player = null
                ringtone?.stop(); ringtone = null
                when (sound) {
                    "silent" -> vibrate(250)
                    "chime", "beep" -> {
                        val mp = MediaPlayer()
                        mp.setAudioAttributes(AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
                        val afd = activity.resources.openRawResourceFd(if (sound == "chime") R.raw.chime else R.raw.beep)
                        mp.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                        afd.close()
                        mp.setOnCompletionListener { it.release(); if (player === it) player = null }
                        mp.prepare()
                        mp.start()
                        player = mp
                    }
                    else -> {
                        val uri = RingtoneManager.getActualDefaultRingtoneUri(activity, RingtoneManager.TYPE_NOTIFICATION)
                            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                        ringtone = RingtoneManager.getRingtone(activity, uri)?.also { it.play() }
                    }
                }
            } catch (_: Exception) { }
        }
        return if (muted) "muted" else "ok"
    }

    @JavascriptInterface
    fun requestNotificationPermission() {
        activity.runOnUiThread { activity.askNotificationPermission() }
    }

    @JavascriptInterface
    fun vibrate(ms: Int) {
        val v: Vibrator = if (Build.VERSION.SDK_INT >= 31)
            (activity.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator
        else
            @Suppress("DEPRECATION") (activity.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator)
        v.vibrate(VibrationEffect.createOneShot(ms.toLong().coerceIn(5, 300), VibrationEffect.DEFAULT_AMPLITUDE))
    }

    @JavascriptInterface
    fun copy(text: String) {
        val cm = activity.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText("أنس المسلم", text))
    }
}
