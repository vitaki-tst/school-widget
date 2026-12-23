package com.example.schoolwidget

import android.webkit.CookieManager
import okhttp3.OkHttpClient
import okhttp3.Request
import org.jsoup.Jsoup

object HomeworkFetcher {
    // Проверь точный адрес страницы с домашкой в Дневнике
    const val HOMEWORK_URL = "https://dnevnik.ru/homework/"

    fun fetch(): String = try {
        val cookies = CookieManager.getInstance().getCookie("https://dnevnik.ru")
        val builder = Request.Builder().url(HOMEWORK_URL)
        if (!cookies.isNullOrBlank()) builder.addHeader("Cookie", cookies)
        OkHttpClient().newCall(builder.build()).execute().use { resp ->
            val html = resp.body?.string().orEmpty()
            if (cookies.isNullOrBlank() || !resp.isSuccessful)
                "Нет сессии — открой приложение и войди через Госуслуги"
            else parse(html)
        }
    } catch (e: Exception) {
        "Ошибка: ${e.message}"
    }

    private fun parse(html: String): String {
        // ВРЕМЕННЫЙ парсер: показываем текст страницы.
        // После скриншота страницы с дз заменю на точный разбор по урокам.
        return Jsoup.parse(html).body()?.text()?.take(1200) ?: "Пусто"
    }
}
