package com.example.schoolwidget

import android.content.Context
import org.jsoup.Jsoup
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

object HomeworkFetcher {

    const val HOMEWORK_URL = "https://pwa.kiasuo.ru/"

    private val dayRegex = Regex(
        "(Понедельник|Вторник|Среда|Четверг|Пятница|Суббота|Воскресенье)\\s*[–—-]\\s*\\d{1,2}\\.\\d{1,2}"
    )

    fun fetch(context: Context): String {
        return try {
            val file = File(context.filesDir, "page.html")
            if (!file.exists() || file.length() < 100) {
                "Открой приложение и подожди, пока загрузится дневник"
            } else {
                parse(file.readText(Charsets.UTF_8))
            }
        } catch (e: Exception) {
            "Ошибка: \${e.message}"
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
            return "Заголовки дней не найдены. Начало страницы:\n" + text.take(200)
        }

        // вычисляем дату "завтра"
        val tomorrow = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, 1)
        }
        val tomorrowStr = SimpleDateFormat("dd.MM", Locale.ROOT).format(tomorrow.time)
        val tomorrowName = getDayName(tomorrow.get(Calendar.DAY_OF_WEEK))

        // ищем совпадение по имени дня и дате
        for (m in matches) {
            val day = m.value.trim()
            // проверяем, что день недели и дата совпадают с "завтра"
            if (day.startsWith(tomorrowName) && day.endsWith(tomorrowStr)) {
                val start = m.range.last + 1
                val end = if (matches.indexOf(m) + 1 < matches.size) {
                    matches[matches.indexOf(m) + 1].range.first
                } else {
                    text.length
                }
                var chunk = text.substring(start, end).trim()
                chunk = chunk.replace("Без задания", "").trim()

                if (chunk.isNotEmpty()) {
                    return "📅 $day\n   $chunk"
                } else {
                    return "На $tomorrowName ($tomorrowStr) заданий нет"
                }
            }
        }

        return "Завтра ($tomorrowName, $tomorrowStr) не найдено в сохранённой странице"
    }

    private fun getDayName(dayOfWeek: Int): String = when (dayOfWeek) {
        Calendar.MONDAY -> "Понедельник"
        Calendar.TUESDAY -> "Вторник"
        Calendar.WEDNESDAY -> "Среда"
        Calendar.THURSDAY -> "Четверг"
        Calendar.FRIDAY -> "Пятница"
        Calendar.SATURDAY -> "Суббота"
        Calendar.SUNDAY -> "Воскресенье"
        else -> ""
    }
}
