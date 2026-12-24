package com.example.schoolwidget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import java.text.SimpleDateFormat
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

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_SELECT_DAY) {
            val id = intent.getIntExtra(
                AppWidgetManager.EXTRA_APPWIDGET_ID,
                AppWidgetManager.INVALID_APPWIDGET_ID
            )
            val offset = intent.getIntExtra(EXTRA_OFFSET, 0)
            if (id != AppWidgetManager.INVALID_APPWIDGET_ID) {
                context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                    .edit()
                    .putInt("day_offset_\$id", offset)
                    .apply()
                
                val manager = AppWidgetManager.getInstance(context)
                updateOne(context, manager, id)
                // Важно: обновляем список, чтобы он подтянул новые данные
                manager.notifyAppWidgetViewDataChanged(id, R.id.merged_list)
            }
        }
    }

    private fun updateOne(context: Context, manager: AppWidgetManager, id: Int) {
        val views = RemoteViews(context.packageName, R.layout.day_switcher_layout)

        // Получаем сохраненное состояние (какой день выбран)
        val offset = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getInt("day_offset_\$id", 0)

        // --- Логика заголовка ---
        val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, offset) }
        val dayName = ScheduleData.dayName(cal.get(Calendar.DAY_OF_WEEK))
        val dateStr = SimpleDateFormat("d.MM", Locale.ROOT).format(cal.time)
        
        val titleText = if (offset == 0) "Сегодня: $dayName, $dateStr" else "Завтра: $dayName, $dateStr"
        views.setTextViewText(R.id.merged_title, titleText)

        // --- Логика кубов (Сегодня/Завтра) ---
        val now = Calendar.getInstance()
        val tomorrow = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 1) }

        views.setTextViewText(
            R.id.cube_today,
            "Сегодня:\n" + ScheduleData.dayName(now.get(Calendar.DAY_OF_WEEK))
        )
        views.setTextViewText(
            R.id.cube_tomorrow,
            "Завтра:\n" + ScheduleData.dayName(tomorrow.get(Calendar.DAY_OF_WEEK))
        )

        // --- Подсветка активного куба ---
        // Цвета: Белый (неактивный), Синий (активный)
        val colorInactive = 0xFFFFFFFF.toInt()
        val colorActive = 0xFF5C5CA8.toInt() // Синий

        if (offset == 0) {
            // Выбрано Сегодня
            views.setInt(R.id.cube_today, "setTextColor", colorActive)
            views.setInt(R.id.cube_tomorrow, "setTextColor", colorInactive)
            views.setViewVisibility(R.id.line_today, android.view.View.VISIBLE)
            views.setViewVisibility(R.id.line_tomorrow, android.view.View.GONE)
        } else {
            // Выбрано Завтра
            views.setInt(R.id.cube_today, "setTextColor", colorInactive)
            views.setInt(R.id.cube_tomorrow, "setTextColor", colorActive)
            views.setViewVisibility(R.id.line_today, android.view.View.GONE)
            views.setViewVisibility(R.id.line_tomorrow, android.view.View.VISIBLE)
        }

        // --- Навешиваем клики ---
        views.setOnClickPendingIntent(R.id.frame_today, broadcast(context, id, 0))
        views.setOnClickPendingIntent(R.id.frame_tomorrow, broadcast(context, id, 1))

        // --- Инициализация списка ---
        views.setRemoteAdapter(
            R.id.merged_list,
            Intent(context, ScheduleListService::class.java)
        )
        views.setEmptyView(R.id.merged_list, R.id.merged_empty)

        manager.updateAppWidget(id, views)
    }

    private fun broadcast(context: Context, widgetId: Int, offset: Int): PendingIntent {
        val intent = Intent(context, DaySwitcherWidget::class.java)
            .setAction(ACTION_SELECT_DAY)
            .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
            .putExtra(EXTRA_OFFSET, offset)
        return PendingIntent.getBroadcast(
            context,
            widgetId * 10 + offset,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    companion object {
        const val ACTION_SELECT_DAY = "com.example.schoolwidget.SELECT_DAY"
        const val EXTRA_OFFSET = "extra_offset"
        const val PREFS = "widget_state"
    }
}
