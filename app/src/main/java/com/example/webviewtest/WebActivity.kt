package com.example.webviewtest

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.view.KeyEvent
import android.view.View
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.webkit.WebSettingsCompat
import androidx.webkit.WebViewFeature

class WebActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_URL = "extra_url"
        const val EXTRA_JS = "extra_js"
        const val EXTRA_DOM_STORAGE = "extra_dom_storage"
        const val EXTRA_ZOOM = "extra_zoom"
        const val EXTRA_WIDE_VIEWPORT = "extra_wide_viewport"
        const val EXTRA_MIXED_CONTENT = "extra_mixed_content"
        const val EXTRA_NO_CACHE = "extra_no_cache"
        const val EXTRA_UA = "extra_ua"
        const val EXTRA_TEXT_ZOOM = "extra_text_zoom"
    }

    private lateinit var webView: WebView
    private lateinit var progress: ProgressBar

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_web)

        webView = findViewById(R.id.web_view)
        progress = findViewById(R.id.progress)

        // WebView 周围留白区域使用彩虹斜条纹背景，便于和网页内容区分
        // findViewById<View>(R.id.web_root).background = StripedBackground.zebra()
        findViewById<View>(R.id.web_root).background = StripedBackground.rainbow()

        val url = intent.getStringExtra(EXTRA_URL) ?: run {
            finish()
            return
        }

        configureWebView(intent)
        webView.loadUrl(url)
    }

    @Suppress("DEPRECATION")
    private fun configureWebView(intent: Intent) {
        val settings = webView.settings

        // JavaScript
        settings.javaScriptEnabled = intent.getBooleanExtra(EXTRA_JS, true)

        // DOM Storage
        settings.domStorageEnabled = intent.getBooleanExtra(EXTRA_DOM_STORAGE, true)

        // 缩放
        val zoom = intent.getBooleanExtra(EXTRA_ZOOM, true)
        settings.setSupportZoom(zoom)
        settings.builtInZoomControls = zoom
        settings.displayZoomControls = false

        // viewport 适配
        val wideViewport = intent.getBooleanExtra(EXTRA_WIDE_VIEWPORT, true)
        settings.useWideViewPort = wideViewport
        settings.loadWithOverviewMode = wideViewport

        // Mixed Content
        settings.mixedContentMode =
            if (intent.getBooleanExtra(EXTRA_MIXED_CONTENT, false)) {
                WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
            } else {
                WebSettings.MIXED_CONTENT_NEVER_ALLOW
            }

        // 缓存模式
        settings.cacheMode =
            if (intent.getBooleanExtra(EXTRA_NO_CACHE, false)) {
                WebSettings.LOAD_NO_CACHE
            } else {
                WebSettings.LOAD_DEFAULT
            }

        // 自定义 User-Agent
        val ua = intent.getStringExtra(EXTRA_UA).orEmpty()
        if (ua.isNotEmpty()) {
            settings.userAgentString = ua
        }

        // 文字缩放
        val textZoom = intent.getIntExtra(EXTRA_TEXT_ZOOM, 100)
        if (textZoom in 50..200) {
            settings.textZoom = textZoom
        }

        // WebAuthn / passkey 支持：
        // WebView 默认 WEB_AUTHENTICATION_SUPPORT_NONE，网页端 isUVPAA() 恒为 false，
        // 网站会判定"不支持 passkey"。需显式开启，且系统 WebView 内核需 >= 124。
        if (WebViewFeature.isFeatureSupported(WebViewFeature.WEB_AUTHENTICATION)) {
            WebSettingsCompat.setWebAuthenticationSupport(
                settings,
                WebSettingsCompat.WEB_AUTHENTICATION_SUPPORT_FOR_BROWSER
            )
            val support = WebSettingsCompat.getWebAuthenticationSupport(settings)
            Toast.makeText(
                this,
                "WebAuthn support: $support",
                Toast.LENGTH_SHORT
            ).show()
        } else {
            Toast.makeText(
                this,
                "系统 WebView 内核过旧，不支持 passkey（需 >= 124）",
                Toast.LENGTH_LONG
            ).show()
        }

        webView.webViewClient = object : WebViewClient() {
            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                progress.visibility = View.VISIBLE
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                progress.visibility = View.GONE
            }

            override fun shouldOverrideUrlLoading(
                view: WebView,
                request: WebResourceRequest
            ): Boolean {
                val target = request.url
                // http/https 在 webview 内打开，其他 scheme（tel:, mailto: 等）交给系统
                return if (target.scheme == "http" || target.scheme == "https") {
                    false
                } else {
                    try {
                        startActivity(Intent(Intent.ACTION_VIEW, target))
                    } catch (e: Exception) {
                        Toast.makeText(this@WebActivity, "无法打开: $target", Toast.LENGTH_SHORT).show()
                    }
                    true
                }
            }

            override fun onReceivedError(
                view: WebView,
                request: WebResourceRequest,
                error: WebResourceError
            ) {
                if (request.isForMainFrame) {
                    progress.visibility = View.GONE
                    Toast.makeText(
                        this@WebActivity,
                        "加载失败: ${error.description}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (this::webView.isInitialized && webView.canGoBack()) {
            webView.goBack()
        } else {
            super.onBackPressed()
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        // 兼容实体返回键
        if (keyCode == KeyEvent.KEYCODE_BACK && this::webView.isInitialized && webView.canGoBack()) {
            webView.goBack()
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onDestroy() {
        if (this::webView.isInitialized) {
            webView.destroy()
        }
        super.onDestroy()
    }
}
