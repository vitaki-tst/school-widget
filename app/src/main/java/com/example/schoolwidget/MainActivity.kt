package com.example.schoolwidget

import android.content.Context
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.webkit.CookieManager
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private val handler = Handler(Looper.getMainLooper())

    private val saveTask = object : Runnable {
        override fun run() {
            if (this@MainActivity::webView.isInitialized) {
                savePage()
                handler.postDelayed(this, 5000)
            }
        }
    }

    private fun savePage() {
        webView.evaluateJavascript("document.documentElement.outerHTML") { value ->
            try {
                val html = org.json.JSONTokener(value).nextValue().toString()
                val stream = openFileOutput("page.html", Context.MODE_PRIVATE)
                stream.write(html.toByteArray(Charsets.UTF_8))
                stream.close()
            } catch (e: Exception) {
                // игнорируем
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        webView = WebView(this)
        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.settings.loadsImagesAutomatically = true
        webView.settings.useWideViewPort = true
        webView.settings.loadWithOverviewMode = true
        webView.settings.cacheMode = WebSettings.LOAD_DEFAULT

        CookieManager.getInstance().setAcceptCookie(true)
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true)

        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView, url: String) {
                super.onPageFinished(view, url)
                savePage()
            }
        }

        setContentView(webView)
        webView.loadUrl(HomeworkFetcher.HOMEWORK_URL)
    }

    override fun onResume() {
        super.onResume()
        handler.post(saveTask)
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(saveTask)
        CookieManager.getInstance().flush()
    }

    override fun onBackPressed() {
        if (this::webView.isInitialized && webView.canGoBack()) {
            webView.goBack()
        } else {
            super.onBackPressed()
        }
    }
}
