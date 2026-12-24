package com.example.schoolwidget

import java.util.*

object ScheduleData {
    // Времена начала уроков (1 смена)
    val lessonTimes = listOf(
        "08:15", "09:00", "09:55", "10:50",
        "11:40", "12:25", "13:15", "14:10"
    )

    // Расписание 8А по дням. Пустая строка "" = свободный урок.
    val weekSchedule = mapOf(
        "четверг" to listOf(
            "Физика", "Физика", "Геометрия", "Алгебра",
            "Геометрия", "Физкультура", "География"
        ),
        "пятница" to listOf(
            "", "", "Обществознание", "Алгебра",
            "Русский язык", "Классный час"
        )
    )

    fun dayName(dayOfWeek: Int): String = when (dayOfWeek) {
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
