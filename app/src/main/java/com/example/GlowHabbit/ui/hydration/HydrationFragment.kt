package com.example.GlowHabbit.ui.hydration

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.GlowHabbit.databinding.FragmentHydrationBinding
import com.example.GlowHabbit.prefs.HydrationPrefs
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class HydrationFragment : Fragment() {

    private var _b: FragmentHydrationBinding? = null
    private val b get() = _b!!
    private lateinit var prefs: HydrationPrefs

    private val todayKey: String
        get() = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _b = FragmentHydrationBinding.inflate(inflater, container, false)
        return b.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        prefs = HydrationPrefs(requireContext())

        // Observe current goal and total water
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                val goalFlow = prefs.hydrationGoalFlow()
                val totalFlow = prefs.hydrationTotalFlow(todayKey)

                totalFlow.combine(goalFlow) { total, goal -> total to goal }
                    .collect { (total, goal) ->
                        b.tvGoal.text = "Goal: ${goal} ml"
                        renderProgress(total, goal)
                    }
            }
        }

        // Add quick water
        b.btnAdd250.setOnClickListener { addWater(250) }
        b.btnAdd500.setOnClickListener { addWater(500) }

        // Add custom amount
        b.btnAddCustom.setOnClickListener {
            val custom = b.etCustomAmount.text.toString().toIntOrNull()
            if (custom != null && custom > 0) {
                addWater(custom)
                b.etCustomAmount.text?.clear()
            } else {
                Toast.makeText(requireContext(), "Enter a valid amount", Toast.LENGTH_SHORT).show()
            }
        }

        // Set daily goal
        b.btnSetGoal.setOnClickListener {
            val goal = b.etGoal.text.toString().toIntOrNull()
            if (goal != null && goal > 0) {
                lifecycleScope.launch { prefs.setHydrationGoal(goal) }
                Toast.makeText(requireContext(), "Goal updated!", Toast.LENGTH_SHORT).show()
                b.etGoal.text?.clear()
            } else {
                Toast.makeText(requireContext(), "Enter a valid goal", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun renderProgress(total: Int, goal: Int) {
        b.tvTodayTotal.text = "$total ml"
        val pct = if (goal > 0) (total * 100 / goal).coerceAtMost(100) else 0
        b.progressCircular.setProgress(pct, true)
    }

    private fun addWater(amount: Int) {
        lifecycleScope.launch {
            prefs.addWater(todayKey, amount)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _b = null
    }
}
