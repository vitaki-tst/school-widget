package com.example.schoolwidget

import android.content.Context
import org.jsoup.Jsoup
import java.io.File

object HomeworkFetcher {

    const val HOMEWORK_URL = "https://pwa.kiasuo.ru/"

    private val dayRegex = Regex(
        "^(Понедельник|Вторник|Среда|Четверг|Пятница|Суббота|Воскресенье)\\s*-\\s*\\d{1,2}\\.\\d{1,2}$"
    )
    private val skipDays = setOf("суббота", "воскресенье")

    fun fetch(context: Context): String {
        return try {
            val file = File(context.filesDir, "page.html")
            if (!file.exists() || file.length() < 100) {
                "Открой приложение и подожди, пока загрузится дневник"
            } else {
                parse(file.readText(Charsets.UTF_8))
            }
        } catch (e: Exception) {
            "Ошибка: ${e.message}"
        }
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

            var node: org.jsoup.nodes.Element? = el.nextElementSibling()
            var guard = 0
            while (node != null && guard < 40) {
                val t = node.text().trim()
                if (dayRegex.matches(t)) break
                if (t.isNotEmpty() && t.length < 500) {
                    result.appendLine("   $t")
                }
                node = node.nextElementSibling()
                guard++
            }
            result.appendLine()
        }

        return if (foundAny) {
            result.toString()
        } else {
            "Домашка не найдена — открой приложение, прокрути дневник и попробуй снова"
        }
    }
}
