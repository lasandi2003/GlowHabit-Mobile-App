package com.example.GlowHabbit.ui.habits

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.asLiveData
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.GlowHabbit.databinding.DialogAddHabitBinding
import com.example.GlowHabbit.databinding.FragmentHabitsBinding
import com.example.GlowHabbit.prefs.HabitPrefs
import kotlinx.coroutines.launch

class HabitsFragment : Fragment() {

    private var _b: FragmentHabitsBinding? = null
    private val b get() = _b!!

    private lateinit var adapter: HabitsAdapter
    private lateinit var prefs: HabitPrefs
    private var items: MutableList<HabitUi> = mutableListOf()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _b = FragmentHabitsBinding.inflate(inflater, container, false)
        return b.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // ✅ FIX: use HabitPrefs not HabitUi
        prefs = HabitPrefs(requireContext())

        adapter = HabitsAdapter(
            onToggle = { h -> toggle(h) },
            onEdit   = { h -> openAddEdit(h) }
        )
        b.rvHabits.layoutManager = LinearLayoutManager(requireContext())
        b.rvHabits.adapter = adapter

        // Swipe delete
        ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {
            override fun onMove(rv: RecyclerView, vh: RecyclerView.ViewHolder, target: RecyclerView.ViewHolder) = false
            override fun onSwiped(vh: RecyclerView.ViewHolder, dir: Int) {
                val pos = vh.adapterPosition
                if (pos == RecyclerView.NO_POSITION) return
                items.removeAt(pos)
                saveAndRender()
            }
        }).attachToRecyclerView(b.rvHabits)

        b.btnAdd.setOnClickListener { openAddEdit(null) }
        b.chipsFilter.setOnCheckedStateChangeListener { _, _ -> render() }

        // ✅ Load persisted habits
        prefs.habitsFlow().asLiveData().observe(viewLifecycleOwner) { list ->
            items = list.toMutableList()
            render()
        }
    }

    private fun toggle(h: HabitUi) {
        val idx = items.indexOfFirst { it.id == h.id }
        if (idx != -1) {
            items[idx] = h.copy(doneToday = !h.doneToday)
            saveAndRender()
        }
    }

    private fun openAddEdit(edit: HabitUi?) {
        val db = DialogAddHabitBinding.inflate(layoutInflater)
        edit?.let {
            db.etTitle.setText(it.title)
            db.etTimes.setText(it.targetPerDay.toString())
        }

        val dialog = AlertDialog.Builder(requireContext())
            .setView(db.root)
            .create()

        db.btnCancel.setOnClickListener { dialog.dismiss() }
        db.btnSave.setOnClickListener {
            val title = db.etTitle.text?.toString()?.trim().orEmpty()
            val times = db.etTimes.text?.toString()?.toIntOrNull() ?: 1
            if (title.isNotEmpty()) {
                if (edit == null) {
                    val nextId = (items.maxOfOrNull { it.id } ?: 0) + 1
                    items.add(
                        HabitUi(
                            id = nextId,
                            title = title,
                            progress = 0,
                            streakDays = 0,      // starting streak
                            doneToday = false,   // default not done
                            targetPerDay = times // value from EditText
                        )
                    )

                } else {
                    val idx = items.indexOfFirst { it.id == edit.id }
                    if (idx != -1) items[idx] = edit.copy(title = title, targetPerDay = times)
                }
                saveAndRender()
                dialog.dismiss()
            }
        }
        dialog.show()
    }

    private fun saveAndRender() {
        lifecycleScope.launch {
            prefs.saveHabits(items)
        }
        render()
    }

    private fun render() {
        val filtered = when (b.chipsFilter.checkedChipId) {
            b.chipCompleted.id -> items.filter { it.doneToday }
            b.chipToday.id     -> items
            else               -> items
        }
        adapter.submitList(filtered.toList())

        b.tvEmpty.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE

        val done  = items.count { it.doneToday }
        val total = items.size.coerceAtLeast(1)
        val pct   = (done * 100f / total).toInt()
        b.progressToday.setProgress(pct, true)
        b.tvProgressPercent.text = "$pct%"
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _b = null
    }
}
