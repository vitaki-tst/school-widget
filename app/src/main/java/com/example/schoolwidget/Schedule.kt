package com.example.schoolwidget

import java.time.LocalDate

data class Lesson(val start: String, val end: String, val subject: String, val room: String)

object Schedule {
    // 1 = понедельник ... 5 = пятница
    val days: Map<Int, List<Lesson>> = mapOf(
        4 to listOf( // ЧЕТВЕРГ
            Lesson("09:00", "09:40", "Физика", "13"),
            Lesson("09:55", "10:35", "Геометрия", "10"),
            Lesson("10:50", "11:30", "История", "6"),
            Lesson("11:40", "12:20", "Биология", "11")
        ),
        5 to listOf( // ПЯТНИЦА
            Lesson("09:55", "10:35", "ОБЗР", "9"),
            Lesson("10:50", "11:30", "Алгебра", "10"),
            Lesson("11:40", "12:20", "Русский", "7"),
            Lesson("12:25", "13:05", "Труд", "1"),
            Lesson("13:15", "13:55", "Классный час", "13")
        )
        // 1, 2, 3 (пн, вт, ср) — добавим из фото
    )

    fun dayName(d: LocalDate): String = when (d.dayOfWeek.value) {
        1 -> "Понедельник"; 2 -> "Вторник"; 3 -> "Среда"
        4 -> "Четверг"; 5 -> "Пятница"; 6 -> "Суббота"; else -> "Воскресенье"
    }

    fun hasLessons(d: LocalDate): Boolean = !days[d.dayOfWeek.value].isNullOrEmpty()

    fun nextSchoolDay(after: LocalDate): LocalDate {
        var d = after
        while (!hasLessons(d)) d = d.plusDays(1)
        return d
    }
}
