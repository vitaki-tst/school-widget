package com.example.schoolwidget

import android.webkit.CookieManager
import okhttp3.OkHttpClient
import okhttp3.Request
import org.jsoup.Jsoup

object HomeworkFetcher {
    const val HOMEWORK_URL = "https://pwa.kiasuo.ru/"

    fun fetch(): String = try {
        val cookies = CookieManager.getInstance().getCookie(HOMEWORK_URL)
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
        val doc = Jsoup.parse(html)
        val result = StringBuilder()
        var foundAny = false

        // Заголовки дат вида "Четверг - 24.12"
        val dateRegex = Regex("^(Понедельник|Вторник|Среда|Четверг|Пятница|Суббота|Воскресенье)\\s*-\\s*\\d{1,2}\\.\\d{1,2}$")

        for (dateEl in doc.select("h3, h2, .title, .date-header, strong, b")) {
            val dateText = dateEl.text().trim()
            if (!dateRegex.matches(dateText)) continue
            foundAny = true
            result.appendLine(dateText)

            var node: org.jsoup.nodes.Element? = dateEl.nextElementSibling()
            var count = 0
            while (node != null && count < 12) {
                val text = node.text().trim()
                if (dateRegex.matches(text)) break
                if (text.isNotEmpty() && text.length < 400) {
                    result.appendLine("  $text")
                    count++
                }
                node = node.nextElementSibling()
            }
            result.appendLine()
        }

        return if (foundAny) result.toString()
        else "Домашка не найдена в тексте страницы — пришли скриншот, поправлю парсер"
    }
}
