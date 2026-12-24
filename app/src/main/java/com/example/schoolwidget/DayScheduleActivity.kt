package com.example.schoolwidget

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.*

class DayScheduleActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_day_schedule)

        val offset = intent.getIntExtra("day_offset", 0)

        val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, offset) }
        val dayName = ScheduleData.dayName(cal.get(Calendar.DAY_OF_WEEK))
        val dateStr = SimpleDateFormat("d.MM", Locale.ROOT).format(cal.time)

        val title = findViewById<TextView>(R.id.day_title)
        title.text = if (offset == 0) "Сегодня: $dayName, $dateStr" else "Завтра: $dayName, $dateStr"

        val schedule = ScheduleData.weekSchedule[dayName.lowercase()] ?: emptyList()
        val items = ArrayList<String>()
        for (i in schedule.indices) {
            if (schedule[i].isNotBlank() && i < ScheduleData.lessonTimes.size) {
                items.add(ScheduleData.lessonTimes[i] + "  " + schedule[i])
            }
        }

        val list = findViewById<ListView>(R.id.day_list)
        val empty = findViewById<TextView>(R.id.day_empty)

        if (items.isEmpty()) {
            list.visibility = View.GONE
            empty.visibility = View.VISIBLE
        } else {
            empty.visibility = View.GONE
            list.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, items)
        }
    }
}
