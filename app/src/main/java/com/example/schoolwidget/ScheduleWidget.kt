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

        // Времена начала уроков (1 смена)
        private val lessonTimes = listOf(
            "08:15", "09:00", "09:55", "10:50",
            "11:40", "12:25", "13:15", "14:10"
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
        if (intent.action == ACTION_TOGGLE) {
            val prefs = context.getSharedPreferences("widget", Context.MODE_PRIVATE)
            prefs.edit().putBoolean("expanded", !prefs.getBoolean("expanded", false)).apply()
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(
                ComponentName(context, ScheduleWidget::class.java)
            )
            for (id in ids) {
                updateOne(context, manager, id)
            }
        }
    }

    private fun updateOne(context: Context, manager: AppWidgetManager, id: Int) {
        val views = RemoteViews(context.packageName, R.layout.widget_layout)
        views.setTextViewText(R.id.day_title, "Загружаю…")
        hideAllCubes(views)
        views.setViewVisibility(R.id.full_text, View.GONE)

        val toggle = PendingIntent.getBroadcast(
            context, 0,
            Intent(context, ScheduleWidget::class.java).setAction(ACTION_TOGGLE),
            PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_root, toggle)
        manager.updateAppWidget(id, views)

        Thread {
            val data = try {
                HomeworkFetcher.fetch(context)
            } catch (e: Exception) {
                HomeworkFetcher.HomeworkData("Ошибка", e.message ?: "", emptyList())
            }

            val prefs = context.getSharedPreferences("widget", Context.MODE_PRIVATE)
            val expanded = prefs.getBoolean("expanded", false)

            val updated = RemoteViews(context.packageName, R.layout.widget_layout)
            updated.setTextViewText(R.id.day_title, "📚 " + data.dayTitle)

            val cubes = listOf(
                R.id.cube1, R.id.cube2, R.id.cube3, R.id.cube4,
                R.id.cube5, R.id.cube6, R.id.cube7, R.id.cube8
            )
            for (i in cubes.indices) {
                if (i < data.subjects.size) {
                    updated.setViewVisibility(cubes[i], View.VISIBLE)
                    val time = lessonTimes.getOrElse(i) { "" }
                    updated.setTextViewText(cubes[i], time + "\n" + data.subjects[i])
                } else {
                    updated.setViewVisibility(cubes[i], View.GONE)
                }
            }

            updated.setViewVisibility(R.id.full_text, if (expanded) View.VISIBLE else View.GONE)
            updated.setTextViewText(R.id.full_text, data.text)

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
