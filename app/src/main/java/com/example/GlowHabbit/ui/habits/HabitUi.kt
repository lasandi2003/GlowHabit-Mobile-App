package com.example.GlowHabbit.ui.habits

// Simple model for one habit item
data class HabitUi(
    val id: Int,
    val title: String,
    val progress: Int,       // how much done today
    val doneToday: Boolean,  // whether completed today
    val streakDays: Int,
    val targetPerDay: Int    // target repetitions per day
)
