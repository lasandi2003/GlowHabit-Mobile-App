package com.example.GlowHabbit.ui.mood

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.GlowHabbit.R
import java.text.SimpleDateFormat
import java.util.*


// Adapter for showing moods in a grid
class MoodGridAdapter(
    private val onClick: (MoodEntry) -> Unit = {}
) : ListAdapter<MoodEntry, MoodGridAdapter.VH>(DIFF) {

    private val timeFmt = SimpleDateFormat("MMM d • h:mm a", Locale.getDefault())

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_mood_card, parent, false)
        return VH(v, timeFmt, onClick)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(getItem(position))
    }

    class VH(
        itemView: View,
        private val timeFmt: SimpleDateFormat,
        private val onClick: (MoodEntry) -> Unit
    ) : RecyclerView.ViewHolder(itemView) {

        private val tvEmoji: TextView = itemView.findViewById(R.id.tvEmoji)
        private val tvTag: TextView   = itemView.findViewById(R.id.tvTag)
        private val tvTime: TextView  = itemView.findViewById(R.id.tvTime)

        fun bind(m: MoodEntry) {
            tvEmoji.text = m.emoji
            tvTag.text   = scoreToLabel(m.score)
            tvTime.text  = timeFmt.format(Date(m.dateTime))
            itemView.setOnClickListener { onClick(m) }
        }

        private fun scoreToLabel(score: Int): String = when (score) {
            5 -> "Great"
            4 -> "Good"
            3 -> "OK"
            2 -> "Low"
            else -> "Down"
        }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<MoodEntry>() {
            override fun areItemsTheSame(oldItem: MoodEntry, newItem: MoodEntry) =
                oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: MoodEntry, newItem: MoodEntry) =
                oldItem == newItem
        }
    }
}
