package com.example.GlowHabbit.ui.calendar

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.GlowHabbit.R
import com.example.GlowHabbit.ui.mood.MoodUi
import java.text.SimpleDateFormat
import java.util.*

/**
 * Adapter for showing moods in the Calendar screen.
 * Groups moods by day and shows them with emoji + time.
 */
sealed class Row {
    data class Header(val day: String) : Row()
    data class Item(val entry: MoodUi) : Row()
}

class MoodCalendarAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val rows = mutableListOf<Row>()
    private val timeFmt = SimpleDateFormat("hh:mm a", Locale.getDefault())

    fun submit(entries: List<MoodUi>) {
        rows.clear()
        if (entries.isEmpty()) {
            notifyDataSetChanged()
            return
        }

        val dayFmt = SimpleDateFormat("EEE, MMM d", Locale.getDefault())
        var currentDay = ""

        entries.sortedByDescending { it.dateTime }.forEach { e ->
            val d = dayFmt.format(Date(e.dateTime))
            if (d != currentDay) {
                rows.add(Row.Header(d))
                currentDay = d
            }
            rows.add(Row.Item(e))
        }

        notifyDataSetChanged()
    }

    override fun getItemViewType(position: Int): Int = when (rows[position]) {
        is Row.Header -> 0
        is Row.Item -> 1
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder =
        if (viewType == 0) {
            val v = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_mood_header, parent, false)
            HeaderVH(v)
        } else {
            val v = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_mood_entry, parent, false)
            ItemVH(v)
        }

    override fun getItemCount(): Int = rows.size

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val row = rows[position]) {
            is Row.Header -> (holder as HeaderVH).bind(row.day)
            is Row.Item -> (holder as ItemVH).bind(row.entry, timeFmt)
        }
    }

    class HeaderVH(v: View) : RecyclerView.ViewHolder(v) {
        private val tvDay: TextView = v.findViewById(R.id.tvDay)
        fun bind(day: String) {
            tvDay.text = day
        }
    }

    class ItemVH(v: View) : RecyclerView.ViewHolder(v) {
        private val tvEmoji: TextView = v.findViewById(R.id.tvEmoji)
        private val tvTime: TextView = v.findViewById(R.id.tvTime)
        fun bind(entry: MoodUi, fmt: SimpleDateFormat) {
            tvEmoji.text = entry.emoji
            tvTime.text = fmt.format(Date(entry.dateTime))
        }
    }
}
