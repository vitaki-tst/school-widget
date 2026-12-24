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

        // Расписание по дням. Держи в том же виде, что и в ScheduleWidget.kt!
        private val weekSchedule = mapOf(
            "четверг" to listOf("Физика", "Геометрия", "География", "Алгебра", "Биология"),
            "пятница" to listOf("Информатика", "Алгебра", "Физкультура", "Английский язык", "Литература", "Классный час")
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

        val cal = Calendar.getInstance()
        val dayName = getDayName(cal.get(Calendar.DAY_OF_WEEK))
        val dateStr = SimpleDateFormat("d.MM", Locale.ROOT).format(cal.time)
        views.setTextViewText(R.id.today_title, "📅 $dayName, $dateStr")

        val rows = listOf(
            R.id.today_row1, R.id.today_row2, R.id.today_row3, R.id.today_row4,
            R.id.today_row5, R.id.today_row6, R.id.today_row7, R.id.today_row8
        )

        val schedule = weekSchedule[dayName]

        if (schedule == null) {
            views.setTextViewText(R.id.today_row1, "Расписание на этот день не задано")
            views.setViewVisibility(R.id.today_row1, View.VISIBLE)
            for (i in 1 until rows.size) views.setViewVisibility(rows[i], View.GONE)
        } else {
            val now = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
            val colorDefault = 0xFF332E4A.toInt()
            val colorCurrent = 0xFF6C5CA8.toInt()

            for (i in rows.indices) {
                if (i < schedule.size) {
                    val startMin = toMinutes(lessonTimes[i])
                    val endMin = if (i + 1 < schedule.size) {
                        toMinutes(lessonTimes[i + 1])
                    } else {
                        startMin + 45
                    }
                    val isCurrent = now >= startMin && now < endMin

                    views.setViewVisibility(rows[i], View.VISIBLE)
                    views.setTextViewText(rows[i], lessonTimes[i] + "  " + schedule[i])
                    views.setInt(
                        rows[i], "setBackgroundColor",
                        if (isCurrent) colorCurrent else colorDefault
                    )
                } else {
                    views.setViewVisibility(rows[i], View.GONE)
                }
            }
        }

        manager.updateAppWidget(id, views)
    }

    private fun toMinutes(time: String): Int {
        val parts = time.split(":")
        val h = parts[0].toIntOrNull() ?: 0
        val m = parts[1].toIntOrNull() ?: 0
        return h * 60 + m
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
