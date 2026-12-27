package com.unsalmuslim.app

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.WindowInsets
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout

class MainActivity : Activity() {

    private lateinit var web: WebView
    private var insetTop = 0
    private var insetBottom = 0

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = FrameLayout(this).apply { setBackgroundColor(Color.parseColor("#171612")) }
        web = WebView(this).apply {
            setBackgroundColor(Color.parseColor("#171612"))
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.allowFileAccess = true
            settings.textZoom = 100
            isVerticalScrollBarEnabled = false
            addJavascriptInterface(UnsBridge(this@MainActivity), "UnsAndroid")
            webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView, url: String) {
                    pushInsets()
                }

                override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                    val url = request.url
                    if (url.scheme == "file") return false
                    startActivity(Intent(Intent.ACTION_VIEW, url))
                    return true
                }
            }
        }
        root.addView(web, FrameLayout.LayoutParams(-1, -1))
        setContentView(root)

        // Draw edge to edge on every Android version, and tell the page how tall the
        // status bar and the navigation bar (buttons or gesture bar) are, so it can
        // pad around them. This keeps the last dhikr and the bottom menu visible.
        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.TRANSPARENT
        if (Build.VERSION.SDK_INT >= 29) window.isNavigationBarContrastEnforced = false
        if (Build.VERSION.SDK_INT >= 30) {
            window.setDecorFitsSystemWindows(false)
        } else {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
                View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
        }
        root.setOnApplyWindowInsetsListener { _, insets ->
            if (Build.VERSION.SDK_INT >= 30) {
                val b = insets.getInsets(WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout())
                insetTop = b.top; insetBottom = b.bottom
            } else {
                @Suppress("DEPRECATION")
                run { insetTop = insets.systemWindowInsetTop; insetBottom = insets.systemWindowInsetBottom }
            }
            pushInsets()
            insets
        }
        root.requestApplyInsets()

        web.loadUrl(startUrl(intent))
    }

    private fun pushInsets() {
        if (!::web.isInitialized) return
        val d = resources.displayMetrics.density
        val js = "document.documentElement.style.setProperty('--sat','${insetTop / d}px');" +
            "document.documentElement.style.setProperty('--sab','${insetBottom / d}px');"
        web.post { web.evaluateJavascript(js, null) }
    }

    private fun startUrl(i: Intent?): String {
        val open = i?.getStringExtra(EXTRA_OPEN)
        val base = "file:///android_asset/www/index.html"
        return if (open != null) "$base?open=" + Uri.encode(open) else base
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.getStringExtra(EXTRA_OPEN) == null) return
        web.loadUrl(startUrl(intent))
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        web.evaluateJavascript("(window.unsBack && window.unsBack()) ? 'y' : 'n'") { r ->
            if (r?.contains("y") != true) {
                @Suppress("DEPRECATION")
                super.onBackPressed()
            }
        }
    }

    fun askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 7)
        }
    }

    companion object { const val EXTRA_OPEN = "open" }
}
