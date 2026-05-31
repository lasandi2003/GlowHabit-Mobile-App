package com.example.GlowHabbit.ui.habits

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.GlowHabbit.databinding.ItemHabitBinding

class HabitsAdapter(
    private val onToggle: (HabitUi) -> Unit,
    private val onEdit: (HabitUi) -> Unit
) : ListAdapter<HabitUi, HabitsAdapter.VH>(DIFF) {

    object DIFF : DiffUtil.ItemCallback<HabitUi>() {
        override fun areItemsTheSame(a: HabitUi, b: HabitUi) = a.id == b.id
        override fun areContentsTheSame(a: HabitUi, b: HabitUi) = a == b
    }

    inner class VH(val b: ItemHabitBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val b = ItemHabitBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(b)
    }

    override fun onBindViewHolder(h: VH, pos: Int) {
        val item = getItem(pos)
        h.b.tvTitle.text = item.title
        h.b.cbDone.isChecked = item.doneToday
        h.b.chipStreak.text = if (item.streakDays > 0) "🔥 ${item.streakDays}-day streak" else "Start today!"

        h.b.cbDone.setOnCheckedChangeListener { _, _ -> onToggle(item) }
        h.b.btnEdit.setOnClickListener { onEdit(item) }
    }
}
