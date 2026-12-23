package com.example.schoolwidget

import android.content.Context
import org.jsoup.Jsoup
import java.io.File

object HomeworkFetcher {

    const val HOMEWORK_URL = "https://pwa.kiasuo.ru/"

    // День может быть записан с обычным или длинным тире
    private val dayRegex = Regex(
        "(Понедельник|Вторник|Среда|Четверг|Пятница|Суббота|Воскресенье)\\s*[–—-]\\s*\\d{1,2}\\.\\d{1,2}"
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
        val text = doc.body()?.text() ?: ""
        if (text.isBlank()) {
            return "Страница пустая — открой приложение и подожди пару секунд"
        }

        val matches = dayRegex.findAll(text).toList()
        if (matches.isEmpty()) {
            // Отладка: показываем начало сохранённого текста, чтобы понять, что там
            return "Заголовки дней не найдены. Начало страницы:\n" + text.take(200)
        }

        val result = StringBuilder()
        for (i in matches.indices) {
            val day = matches[i].value.trim()
            val dayName = day.substringBefore(" ").lowercase()
            if (dayName in skipDays) continue

            val start = matches[i].range.last + 1
            val end = if (i + 1 < matches.size) matches[i + 1].range.first else text.length
            var chunk = text.substring(start, end).trim()
            chunk = chunk.replace("Без задания", "").trim()

            if (chunk.isNotEmpty()) {
                result.appendLine("📅 $day")
                result.appendLine("   $chunk")
                result.appendLine()
            }
        }

        return if (result.isEmpty()) {
            "На ближайшие дни заданий нет"
        } else {
            result.toString()
        }
    }
}
