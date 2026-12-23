package com.example.schoolwidget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.RemoteViews

class ScheduleWidget : AppWidgetProvider() {

    companion object {
        const val ACTION_TOGGLE = "com.example.schoolwidget.TOGGLE"
        const val ACTION_SUBJECT = "com.example.schoolwidget.SUBJECT"
        const val EXTRA_INDEX = "index"

        // Времена начала уроков (1 смена)
        private val lessonTimes = listOf(
            "08:15", "09:00", "09:55", "10:50",
            "11:40", "12:25", "13:15", "14:10"
        )

        // Настоящее расписание класса по дням недели.
        // Порядок уроков = порядок времён. Если дня нет — работает старый способ.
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

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val action = intent.action ?: return
        val prefs = context.getSharedPreferences("widget", Context.MODE_PRIVATE)

        when (action) {
            ACTION_TOGGLE -> prefs.edit().putInt("selected", -1).apply()
            ACTION_SUBJECT -> prefs.edit()
                .putInt("selected", intent.getIntExtra(EXTRA_INDEX, 0)).apply()
            else -> return
        }

        val manager = AppWidgetManager.getInstance(context)
        val ids = manager.getAppWidgetIds(
            ComponentName(context, ScheduleWidget::class.java)
        )
        for (id in ids) {
            updateOne(context, manager, id)
        }
    }

    // Подбираем время урока для предмета по расписанию дня
    private fun timeFor(subject: String, schedule: List<String>, used: MutableSet<Int>): String {
        var idx = schedule.indexOfFirst { it.equals(subject, ignoreCase = true) }
        if (idx == -1) {
            idx = schedule.indexOfFirst {
                it.lowercase().contains(subject.lowercase()) ||
                    subject.lowercase().contains(it.lowercase())
            }
        }
        val slot = if (idx != -1 && idx !in used) idx else {
            (0 until lessonTimes.size).firstOrNull { it !in used } ?: return "—"
        }
        used.add(slot)
        return lessonTimes.getOrElse(slot) { "—" }
    }

    private fun updateOne(context: Context, manager: AppWidgetManager, id: Int) {
        val views = RemoteViews(context.packageName, R.layout.widget_layout)
        views.setTextViewText(R.id.day_title, "Загружаю…")
        hideAllCubes(views)
        views.setViewVisibility(R.id.full_text, View.GONE)

        val toggle = PendingIntent.getBroadcast(
            context, 1000,
            Intent(context, ScheduleWidget::class.java).setAction(ACTION_TOGGLE),
            PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.day_title, toggle)
        views.setOnClickPendingIntent(R.id.widget_root, toggle)
        manager.updateAppWidget(id, views)

        Thread {
            val data = try {
                HomeworkFetcher.fetch(context)
            } catch (e: Exception) {
                HomeworkData("Ошибка", e.message ?: "", emptyList())
            }

            val prefs = context.getSharedPreferences("widget", Context.MODE_PRIVATE)
            val selected = prefs.getInt("selected", -1)

            val updated = RemoteViews(context.packageName, R.layout.widget_layout)
            updated.setTextViewText(R.id.day_title, "📚 " + data.dayTitle)

            // Определяем день недели из заголовка ("Четверг - 24.12")
            val dayName = data.dayTitle.substringBefore(" ").lowercase().trim()
            val schedule = weekSchedule[dayName] ?: emptyList()

            val used = mutableSetOf<Int>()
            val timeTexts = mutableListOf<String>()
            for (s in data.subjects) {
                timeTexts.add(timeFor(s.name, schedule, used))
            }

            val cubes = listOf(
                R.id.cube1, R.id.cube2, R.id.cube3, R.id.cube4,
                R.id.cube5, R.id.cube6, R.id.cube7, R.id.cube8
            )
            for (i in cubes.indices) {
                if (i < data.subjects.size) {
                    updated.setViewVisibility(cubes[i], View.VISIBLE)
                    updated.setTextViewText(cubes[i], timeTexts[i] + "\n" + data.subjects[i].name)

                    val subjectIntent = Intent(context, ScheduleWidget::class.java)
                        .setAction(ACTION_SUBJECT)
                        .putExtra(EXTRA_INDEX, i)
                    val subjectTap = PendingIntent.getBroadcast(
                        context, 2000 + i, subjectIntent,
                        PendingIntent.FLAG_IMMUTABLE
                    )
                    updated.setOnClickPendingIntent(cubes[i], subjectTap)
                } else {
                    updated.setViewVisibility(cubes[i], View.GONE)
                }
            }

            if (selected >= 0 && selected < data.subjects.size) {
                val s = data.subjects[selected]
                updated.setTextViewText(R.id.full_text, "📌 ${s.name}: ${s.task}")
            } else {
                updated.setTextViewText(R.id.full_text, data.allText)
            }
            updated.setViewVisibility(R.id.full_text, View.VISIBLE)

            manager.updateAppWidget(id, updated)
        }.start()
    }

    private fun hideAllCubes(views: RemoteViews) {
        for (id in listOf(
            R.id.cube1, R.id.cube2, R.id.cube3, R.id.cube4,
            R.id.cube5, R.id.cube6, R.id.cube7, R.id.cube8
        )) {
            views.setViewVisibility(id, View.GONE)
        }
    }
}
