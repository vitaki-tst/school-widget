package com.example.schoolwidget

import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import android.widget.RemoteViewsService
import java.util.*

class ScheduleListService : RemoteViewsService() {
    override fun onGetViewFactory(intent: Intent): RemoteViewsService.RemoteViewsFactory =
        LessonFactory(this)
}

class LessonFactory(private val context: Context) : RemoteViewsService.RemoteViewsFactory {

    private data class Lesson(val time: String, val subject: String)
    private val items = mutableListOf<Lesson>()

    override fun onCreate() {}
    override fun onDestroy() {}
    override fun getLoadingView(): RemoteViews? = null
    override fun getViewTypeCount(): Int = 1
    override fun getItemId(position: Int): Long = position.toLong()
    override fun hasStableIds(): Boolean = false

    override fun onDataSetChanged() {
        items.clear()
        val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 1) }
        val dayName = ScheduleData.dayName(cal.get(Calendar.DAY_OF_WEEK))
        val schedule = ScheduleData.weekSchedule[dayName.lowercase()] ?: emptyList()
        for (i in schedule.indices) {
            val subject = schedule[i]
            if (subject.isBlank()) continue
            if (i < ScheduleData.lessonTimes.size) {
                items.add(Lesson(ScheduleData.lessonTimes[i], subject))
            }
        }
    }

    override fun getCount(): Int = items.size

    override fun getViewAt(position: Int): RemoteViews {
        val rv = RemoteViews(context.packageName, R.layout.item_lesson)
        rv.setTextViewText(R.id.item_time, items[position].time)
        rv.setTextViewText(R.id.item_subject, items[position].subject)
        return rv
    }
}
