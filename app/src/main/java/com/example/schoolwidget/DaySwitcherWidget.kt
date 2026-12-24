package com.example.schoolwidget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import java.util.*

class DaySwitcherWidget : AppWidgetProvider() {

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
        val views = RemoteViews(context.packageName, R.layout.day_switcher_layout)

        val now = Calendar.getInstance()
        val tomorrow = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 1) }

        views.setTextViewText(
            R.id.cube_today,
            "Сегодня: " + ScheduleData.dayName(now.get(Calendar.DAY_OF_WEEK))
        )
        views.setTextViewText(
            R.id.cube_tomorrow,
            "Завтра: " + ScheduleData.dayName(tomorrow.get(Calendar.DAY_OF_WEEK))
        )

        views.setOnClickPendingIntent(R.id.cube_today, pending(context, 0, 1001))
        views.setOnClickPendingIntent(R.id.cube_tomorrow, pending(context, 1, 1002))

        manager.updateAppWidget(id, views)
    }

    private fun pending(context: Context, dayOffset: Int, requestCode: Int): PendingIntent {
        val intent = Intent(context, DayScheduleActivity::class.java)
            .putExtra("day_offset", dayOffset)
        return PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
