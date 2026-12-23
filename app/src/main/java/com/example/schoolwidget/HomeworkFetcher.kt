package com.example.schoolwidget

import android.content.Context
import org.jsoup.Jsoup
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

data class SubjectTask(val name: String, val task: String)

data class HomeworkData(
    val dayTitle: String,
    val allText: String,
    val subjects: List<SubjectTask>
)

object HomeworkFetcher {

    const val HOMEWORK_URL = "https://pwa.kiasuo.ru/"

    private val dayRegex = Regex(
        "(Понедельник|Вторник|Среда|Четверг|Пятница|Суббота|Воскресенье)\\s*[–—-]\\s*\\d{1,2}\\.\\d{1,2}"
    )

    private val subjectNames = listOf(
        "Алгебра", "Геометрия", "Вероятность и статистика", "География",
        "Физика", "Биология", "Химия", "История", "Обществознание",
        "Русский язык", "Литература", "Английский язык", "Информатика",
        "Технология", "ОБЖ", "Физкультура", "ИЗО", "Музыка"
    )

    fun fetch(context: Context): HomeworkData {
        return try {
            val file = File(context.filesDir, "page.html")
            if (!file.exists() || file.length() < 100) {
                HomeworkData("Открой приложение", "Подожди, пока загрузится дневник", emptyList())
            } else {
                parse(file.readText(Charsets.UTF_8))
            }
        } catch (e: Exception) {
            HomeworkData("Ошибка", e.message ?: "неизвестно", emptyList())
        }
    }

    private fun parse(html: String): HomeworkData {
        val doc = Jsoup.parse(html)
        val text = doc.body()?.text() ?: ""
        if (text.isBlank()) {
            return HomeworkData("Страница пустая", "Открой приложение и подожди пару секунд", emptyList())
        }

        val matches = dayRegex.findAll(text).toList()
        if (matches.isEmpty()) {
            return HomeworkData("Заголовки не найдены", text.take(200), emptyList())
        }

        val tomorrow = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 1) }
        val tomorrowStr = SimpleDateFormat("d.M", Locale.ROOT).format(tomorrow.time)
        val tomorrowName = getDayName(tomorrow.get(Calendar.DAY_OF_WEEK))

        for (m in matches) {
            val day = m.value.trim()
            val dayName = day.substringBefore(" ").lowercase()

            if (dayName != tomorrowName.lowercase()) continue
            val datePart = day.substringAfter("-", "").trim()
            val dayDate = datePart.split(".")
            val tomDate = tomorrowStr.split(".")
            val dateOk = dayDate.size == 2 && tomDate.size == 2 &&
                dayDate[0].toIntOrNull() == tomDate[0].toIntOrNull() &&
                dayDate[1].toIntOrNull() == tomDate[1].toIntOrNull()
            if (!dateOk) continue

            val start = m.range.last + 1
            val end = if (matches.indexOf(m) + 1 < matches.size) {
                matches[matches.indexOf(m) + 1].range.first
            } else {
                text.length
            }
            var chunk = text.substring(start, end).trim()
            chunk = chunk.replace("Без задания", "").trim()

            if (chunk.isEmpty()) {
                return HomeworkData(day, "Заданий нет", emptyList())
            }

            // Режем текст на задания по предметам
            val lower = chunk.lowercase()
            val found = mutableListOf<Pair<Int, String>>()
            for (name in subjectNames) {
                val idx = lower.indexOf(name.lowercase())
                if (idx >= 0) found.add(idx to name)
            }
            found.sortBy { it.first }

            val subjects = mutableListOf<SubjectTask>()
            for (i in found.indices) {
                val startPos = found[i].first + found[i].second.length
                val endPos = if (i + 1 < found.size) found[i + 1].first else chunk.length
                var task = chunk.substring(startPos, endPos).trim()
                task = task.replace("Без задания", "").trim()
                subjects.add(SubjectTask(found[i].second, task))
            }

            return HomeworkData(day, chunk, subjects)
        }

        return HomeworkData(
            "Завтра ($tomorrowName)",
            "Нет в сохранённой странице — открой приложение",
            emptyList()
        )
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
