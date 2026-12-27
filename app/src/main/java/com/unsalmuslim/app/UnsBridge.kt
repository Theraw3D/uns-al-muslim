package com.unsalmuslim.app

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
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
