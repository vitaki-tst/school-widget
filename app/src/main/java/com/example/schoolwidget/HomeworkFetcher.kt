package com.example.schoolwidget

import android.webkit.CookieManager
import okhttp3.OkHttpClient
import okhttp3.Request
import org.jsoup.Jsoup

object HomeworkFetcher {
    const val HOMEWORK_URL = "https://pwa.kiasuo.ru/"

    // Заголовок дня вида "Четверг - 24.12"
    private val dayRegex = Regex(
        "^(Понедельник|Вторник|Среда|Четверг|Пятница|Суббота|Воскресенье)\\s*-\\s*\\d{1,2}\\.\\d{1,2}$"
    )
    // Эти дни не показываем
    private val skipDays = setOf("суббота", "воскресенье")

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

        for (el in doc.select("h2, h3, strong, b, .title, .date-header")) {
            val text = el.text().trim()
            if (!dayRegex.matches(text)) continue

            val dayName = text.substringBefore(" ").lowercase()
            if (dayName in skipDays) continue

            foundAny = true
            result.appendLine("📅 $text")

            // Собираем блоки до следующего заголовка дня
            var node: org.jsoup.nodes.Element? = el.nextElementSibling()
            var guard = 0
            while (node != null && guard < 40) {
                val t = node.text().trim()
                if (dayRegex.matches(t)) break
                if (t.isNotEmpty() && t.length < 500) result.appendLine("   $t")
                node = node.nextElementSibling()
                guard++
            }
            result.appendLine()
        }

        return if (foundAny) result.toString()
        else "Домашка не найдена — открой приложение и проверь страницу"
    }
}
