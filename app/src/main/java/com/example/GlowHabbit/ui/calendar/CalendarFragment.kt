package com.example.GlowHabbit.ui.calendar

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.util.Pair
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.example.GlowHabbit.databinding.FragmentCalendarBinding
import com.example.GlowHabbit.ui.mood.MoodGridAdapter
import com.example.GlowHabbit.prefs.MoodPrefs
import com.github.mikephil.charting.components.Description
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.google.android.material.datepicker.MaterialDatePicker
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

class CalendarFragment : Fragment() {

    private var _b: FragmentCalendarBinding? = null
    private val b get() = _b!!

    private lateinit var adapter: MoodGridAdapter
    private var rangeStart = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(6)
    private var rangeEnd   = System.currentTimeMillis()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, s: Bundle?): View {
        _b = FragmentCalendarBinding.inflate(inflater, container, false)
        return b.root
    }

    override fun onViewCreated(v: View, s: Bundle?) {
        // Grid
        adapter = MoodGridAdapter()
        b.rvMoodsGrid.layoutManager = GridLayoutManager(requireContext(), 4)
        b.rvMoodsGrid.adapter = adapter

        // Chips
        b.chipsRange.check(b.chip7.id)
        b.chipsRange.setOnCheckedStateChangeListener { _, _ ->
            when (b.chipsRange.checkedChipId) {
                b.chip7.id   -> setRangeDays(7)
                b.chip30.id  -> setRangeDays(30)
                b.chipAll.id -> setRangeDays(3650)
                b.chipPick.id -> openPicker()
            }
            observeRange() // refresh
        }

        // Chart demo (7 days rolling)
        renderChart()

        // First observation
        observeRange()
    }

    private fun observeRange() {
        lifecycleScope.launch {
            val moods = MoodPrefs(requireContext()).getMoodsInRange(rangeStart, rangeEnd)
            adapter.submitList(moods) // fill recycler
            b.tvMoodHeader.visibility = if (moods.isEmpty()) View.GONE else View.VISIBLE
        }
    }

    private fun renderChart() {
        lifecycleScope.launch {
            val prefs = MoodPrefs(requireContext())
            val sevenDaysAgo = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(6)
            val moods = prefs.getMoodsInRange(sevenDaysAgo, System.currentTimeMillis())

            val avgPerDay = (0..6).map { offset ->
                val dayStart = sevenDaysAgo + TimeUnit.DAYS.toMillis(offset.toLong())
                val dayEnd = dayStart + TimeUnit.DAYS.toMillis(1)
                val dayMoods = moods.filter { it.dateTime in dayStart..dayEnd }
                if (dayMoods.isEmpty()) 0f else dayMoods.map { it.score }.average().toFloat()
            }

            val entries = avgPerDay.mapIndexed { i, avg -> Entry(i.toFloat(), avg) }
            val set = LineDataSet(entries, "Mood").apply {
                lineWidth = 2f
                circleRadius = 3f
                setDrawValues(false)
            }

            b.moodChart.data = LineData(set)
            b.moodChart.axisLeft.axisMinimum = 0f
            b.moodChart.axisLeft.axisMaximum = 5f
            b.moodChart.axisRight.isEnabled = false
            b.moodChart.xAxis.granularity = 1f
            b.moodChart.description = Description().apply { text = "" }
            b.moodChart.invalidate()
        }
    }

    private fun setRangeDays(days: Int) {
        rangeEnd = System.currentTimeMillis()
        rangeStart = rangeEnd - TimeUnit.DAYS.toMillis((days - 1).toLong())
    }

    private fun openPicker() {
        val picker = MaterialDatePicker.Builder.dateRangePicker()
            .setTitleText("Pick date range")
            .setSelection(Pair(rangeStart, rangeEnd))
            .build()
        picker.addOnPositiveButtonClickListener { sel ->
            rangeStart = sel.first ?: rangeStart
            rangeEnd = sel.second ?: rangeEnd
            observeRange()
        }
        picker.show(childFragmentManager, "mood_range_picker")
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _b = null
    }
}
