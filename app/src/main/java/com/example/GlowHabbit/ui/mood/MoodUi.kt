package com.example.GlowHabbit.ui.mood

/**
 * Simple data class to represent a mood entry without database.
 * This will be saved using DataStore / SharedPreferences as JSON.
 */
data class MoodUi(
    val emoji: String,      // Emoji representing the mood (😄, 😐, 😞 etc.)
    val score: Int,         // Mood score (1–5 scale)
    val dateTime: Long      // Timestamp in milliseconds (System.currentTimeMillis())
)
