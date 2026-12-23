package com.example.schoolwidget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.widget.RemoteViews

class ScheduleWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (id in appWidgetIds) updateOne(context, appWidgetManager, id)
    }

    override fun onEnabled(context: Context) {
        // Ничего сетевого здесь не делаем — только в потоке из updateOne
    }

    private fun updateOne(context: Context, manager: AppWidgetManager, id: Int) {
        val views = RemoteViews(context.packageName, R.layout.widget_layout)
        views.setTextViewText(R.id.widget_text, "Загружаю домашку…")
        manager.updateAppWidget(id, views)

        // Сеть — строго в отдельном потоке
        Thread {
            val data = try {
                HomeworkFetcher.fetch()
            } catch (e: Exception) {
                "Ошибка: ${e.message}"
            }
            val text = "📚 Домашка:\n\n$data"
            val updated = RemoteViews(context.packageName, R.layout.widget_layout)
            updated.setTextViewText(R.id.widget_text, text)
            manager.updateAppWidget(id, updated)
        }.start()
    }
}
