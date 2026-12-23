package com.example.schoolwidget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.widget.RemoteViews
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime

class ScheduleWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        for (id in ids) updateOne(context, manager, id)
    }

    private fun updateOne(context: Context, manager: AppWidgetManager, id: Int) {
        CoroutineScope(Dispatchers.IO).launch {
            val text = buildText()
            val views = RemoteViews(context.packageName, R.layout.widget_layout)
            manager.updateAppWidget(id, views.apply {
                setTextViewText(R.id.title, text.first)
                setTextViewText(R.id.content, text.second)
            })
        }
    }

    private fun buildText(): Pair<String, String> {
        val now = LocalTime.now()
        val today = LocalDate.now()

        // До 15:00 — сегодня, после 15:00 — следующий учебный день
        val target = if (now < LocalTime.of(15, 0))
            Schedule.nextSchoolDay(today)
        else
            Schedule.nextSchoolDay(today.plusDays(1))

        val label = when {
            target == today -> "Сегодня — ${Schedule.dayName(target)}"
            target == today.plusDays(1) -> "Завтра — ${Schedule.dayName(target)}"
            else -> Schedule.dayName(target)
        }

        val lessons = Schedule.days[target.dayOfWeek.value].orEmpty()
        if (lessons.isEmpty()) return label to "Расписание пока не заполнено"

        val sb = StringBuilder()
        for (l in lessons) {
            val current = target == today &&
                    now >= LocalTime.parse(l.start) && now <= LocalTime.parse(l.end)
            sb.append(if (current) "▶ " else "").append(l.start)
                .append("  ").append(l.subject)
                .append("  (каб. ").append(l.room).append(")\n")
        }
        sb.append("\n— ДОМАШКА —\n").append(HomeworkFetcher.fetch())
        return label to sb.toString()
    }
}
