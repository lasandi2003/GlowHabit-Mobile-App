package com.example.GlowHabbit.ui.home

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CalendarView
import android.widget.CheckBox
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.GlowHabbit.R
import com.example.GlowHabbit.databinding.FragmentHomeBinding
import com.example.GlowHabbit.prefs.MoodPrefs
import com.example.GlowHabbit.ui.mood.MoodEntry
import com.example.GlowHabbit.ui.mood.MoodEmojiSheet
import com.example.GlowHabbit.work.HydrationReminderWorker
import com.github.mikephil.charting.components.Description
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import kotlinx.coroutines.launch
import kotlin.random.Random   // 🌟 NEW
import java.util.concurrent.TimeUnit

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val notifPerm = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) {
            Toast.makeText(requireContext(), "Notification permission denied", Toast.LENGTH_SHORT).show()
        } else {
            toggleHydrationReminder(binding.switchHydration.isChecked)
        }
    }

    // 🌟 NEW — Motivational quotes list
    private val quotes = listOf(
        "Every day is a chance to get better ✨",
        "Small steps every day lead to big changes 👣",
        "You are stronger than you think 💪",
        "Discipline beats motivation — every time.",
        "Start where you are. Use what you have. Do what you can."
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(v: View, savedInstanceState: Bundle?) {
        super.onViewCreated(v, savedInstanceState)


        // CalendarView
        val calendarView: CalendarView = binding.calendarView
        calendarView.date = System.currentTimeMillis()
        calendarView.setOnDateChangeListener { _, year, month, dayOfMonth ->
            val selectedDate = "$dayOfMonth/${month + 1}/$year"
            Toast.makeText(requireContext(), "Selected: $selectedDate", Toast.LENGTH_SHORT).show()
        }

        // Habits placeholder (UI only for now)
        renderHabits(listOf())

        // Setup chart
        setupChart()

        // Navigate to habits
        binding.cardAddHabit.setOnClickListener {
            findNavController().navigate(R.id.habitsFragment)
        }

        // Mood bottom sheet logging
        binding.cardLogMood.setOnClickListener {
            MoodEmojiSheet { emoji ->
                val score = when (emoji) {
                    "😞" -> 1
                    "😐" -> 2
                    "🙂" -> 3
                    "😊" -> 4
                    "😄" -> 5
                    else -> 3
                }

                lifecycleScope.launch {
                    val mood = MoodEntry(
                        id = System.currentTimeMillis().toString(),
                        emoji = emoji,
                        score = score,
                        dateTime = System.currentTimeMillis()
                    )
                    MoodPrefs(requireContext()).saveMood(mood)
                }

                Toast.makeText(requireContext(), "Mood logged: $emoji", Toast.LENGTH_SHORT).show()
            }.show(childFragmentManager, "MoodEmojiSheet")
        }

        // Navigate to hydration screen
        binding.cardHydration.setOnClickListener {
            findNavController().navigate(R.id.hydrationFragment)
        }

        // Hydration reminders
        binding.switchHydration.setOnCheckedChangeListener { _, isChecked ->
            if (
                Build.VERSION.SDK_INT >= 33 &&
                ContextCompat.checkSelfPermission(
                    requireContext(),
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                notifPerm.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                toggleHydrationReminder(isChecked)
                if (isChecked) {
                    WorkManager.getInstance(requireContext())
                        .enqueue(OneTimeWorkRequestBuilder<HydrationReminderWorker>().build())
                }
            }
        }
    }
    private fun renderHabits(list: List<String>) {
        binding.containerHabits.removeAllViews()
        list.forEach { title ->
            val cb = CheckBox(requireContext()).apply { text = title }
            binding.containerHabits.addView(cb)
        }
    }

    private fun setupChart() {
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
            val set = LineDataSet(entries, "Mood (7 days)").apply {
                lineWidth = 4f
                circleRadius = 4f
                setDrawValues(false)
            }

            binding.moodChart.data = LineData(set)
            binding.moodChart.axisLeft.axisMinimum = 0f
            binding.moodChart.axisLeft.axisMaximum = 5f
            binding.moodChart.axisRight.isEnabled = false
            binding.moodChart.xAxis.granularity = 1f
            binding.moodChart.description = Description().apply { text = "" }
            binding.moodChart.invalidate()
        }
    }

    private fun toggleHydrationReminder(enable: Boolean) {
        val wm = WorkManager.getInstance(requireContext())
        val request = PeriodicWorkRequestBuilder<HydrationReminderWorker>(2, TimeUnit.HOURS)
            .addTag(HydrationReminderWorker.WORK_TAG)
            .build()

        if (enable) {
            wm.enqueueUniquePeriodicWork(
                HydrationReminderWorker.WORK_TAG,
                ExistingPeriodicWorkPolicy.UPDATE,
                request
            )
            Toast.makeText(requireContext(), "Hydration reminders ON", Toast.LENGTH_SHORT).show()
        } else {
            wm.cancelAllWorkByTag(HydrationReminderWorker.WORK_TAG)
            Toast.makeText(requireContext(), "Hydration reminders OFF", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
