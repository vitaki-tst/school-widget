package com.example.schoolwidget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import java.text.SimpleDateFormat
import java.util.*

class TodayScheduleWidget : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        manager: AppWidgetManager,
        ids: IntArray
    ) {
        for (id in ids) {
            updateOne(context, manager, id)
        }
    }

    private fun updateOne(context: Context, manager: AppWidgetManager, id: Int) {
        val views = RemoteViews(context.packageName, R.layout.today_widget_layout)

        // Берём ЗАВТРА
        val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 1) }
        val dayName = ScheduleData.dayName(cal.get(Calendar.DAY_OF_WEEK))
        val dateStr = SimpleDateFormat("d.MM", Locale.ROOT).format(cal.time)
        views.setTextViewText(R.id.today_title, "📅 Завтра: $dayName, $dateStr")

        // Прокручиваемый список уроков
        views.setRemoteAdapter(R.id.today_list, Intent(context, ScheduleListService::class.java))
        views.setEmptyView(R.id.today_list, R.id.today_empty)

        manager.updateAppWidget(id, views)
    }
}
