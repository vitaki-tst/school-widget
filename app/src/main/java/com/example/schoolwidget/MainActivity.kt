package com.example.schoolwidget

import android.os.Bundle
import android.webkit.CookieManager
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val cookieManager = CookieManager.getInstance().apply { setAcceptCookie(true) }
        val webView = WebView(this).apply {
            settings.javaScriptEnabled = true
            webViewClient = WebViewClient()
        }
        cookieManager.setAcceptThirdPartyCookies(webView, true)
        setContentView(webView)
        webView.loadUrl(HomeworkFetcher.HOMEWORK_URL)
    }

    override fun onPause() {
        super.onPause()
        CookieManager.getInstance().flush() // сохраняем сессию
    }
}
