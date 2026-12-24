package com.example.schoolwidget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.view.View
import android.widget.RemoteViews
import java.text.SimpleDateFormat
import java.util.*

class TodayScheduleWidget : AppWidgetProvider() {

    companion object {
        // Времена начала уроков (1 смена)
        private val lessonTimes = listOf(
            "08:15", "09:00", "09:55", "10:50",
            "11:40", "12:25", "13:15", "14:10"
        )

        // Расписание 8А по дням. Пустая строка "" = свободный урок.
        private val weekSchedule = mapOf(
            "четверг" to listOf(
                "Физика", "Физика", "Геометрия", "Алгебра",
                "Геометрия", "Физкультура", "География"
            ),
            "пятница" to listOf(
                "", "", "Обществознание", "Алгебра",
                "Русский язык", "Классный час"
            )
        )
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (id in appWidgetIds) {
            updateOne(context, appWidgetManager, id)
        }
    }

    private fun updateOne(context: Context, manager: AppWidgetManager, id: Int) {
        val views = RemoteViews(context.packageName, R.layout.today_widget_layout)

        // Берём ЗАВТРА
        val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 1) }
        val dayName = getDayName(cal.get(Calendar.DAY_OF_WEEK))
        val dateStr = SimpleDateFormat("d.MM", Locale.ROOT).format(cal.time)
        views.setTextViewText(R.id.today_title, "📅 Завтра: $dayName, $dateStr")

        val rows = listOf(
            R.id.today_row1, R.id.today_row2, R.id.today_row3, R.id.today_row4,
            R.id.today_row5, R.id.today_row6, R.id.today_row7, R.id.today_row8
        )

        // Ключ приводим к нижнему регистру — он должен совпадать с ключами карты
        val schedule = weekSchedule[dayName.lowercase()]

        if (schedule == null || schedule.isEmpty()) {
            views.setTextViewText(R.id.today_row1, "Расписание на этот день не задано")
            views.setViewVisibility(R.id.today_row1, View.VISIBLE)
            for (i in 1 until rows.size) views.setViewVisibility(rows[i], View.GONE)
        } else {
            var rowIndex = 0
            for (i in schedule.indices) {
                if (rowIndex >= rows.size) break
                if (schedule[i].isBlank()) continue // свободный урок — строку прячем

                views.setViewVisibility(rows[rowIndex], View.VISIBLE)
                views.setTextViewText(rows[rowIndex], lessonTimes[i] + "  " + schedule[i])
                rowIndex++
            }
            // Прячем оставшиеся незанятые строки
            while (rowIndex < rows.size) {
                views.setViewVisibility(rows[rowIndex], View.GONE)
                rowIndex++
            }
        }

        manager.updateAppWidget(id, views)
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
