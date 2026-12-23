package com.example.schoolwidget

import android.webkit.CookieManager
import okhttp3.OkHttpClient
import okhttp3.Request
import org.jsoup.Jsoup
import org.jsoup.nodes.Element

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
        "Ошибка: \${e.message}"
    }

    private fun parse(html: String): String {
        val doc = Jsoup.parse(html)
        val result = StringBuilder()
        var foundAny = false

        // Ищем заголовки дат (формат "Четверг - 24.12")
        doc.select("h3, .title, .date-header").forEach { dateEl ->
            val dateText = dateEl.text().trim()
            if (dateText.matches(Regex("^(Понедельник|Вторник|Среда|Четверг|Пятница|Суббота|Воскресенье)\\s-\\s\\d{1,2}\\.\\d{1,2}\$"))) {
                val dateBlock = dateEl.nextElementSibling()
                if (dateBlock != null) {
                    val items = dateBlock.select("div, li, .subject-row")
                    if (items.isNotEmpty()) {
                        result.appendLine("📅 \$dateText").appendLine()
                        foundAny = true
                        items.forEach { item ->
                            val subject = item.select("b, strong, .subject-name").firstOrNull()?.text()
                            val task = item.select(".task-text, p, .description").firstOrNull()?.text()
                                ?: item.text().replace(subject ?: "", "").trim()
                            if (!subject.isNullOrBlank() && task.isNotBlank()) {
                                result.appendLine("📚 $subject: $task")
                            }
                        }
                        result.appendLine()
                    }
                }
            }
        }

        return if (foundAny) result.toString() else "Заданий на ближайшие дни не найдено"
