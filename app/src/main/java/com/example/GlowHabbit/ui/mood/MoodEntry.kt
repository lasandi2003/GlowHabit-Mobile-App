package com.example.GlowHabbit.ui.mood

data class MoodEntry(
    val id: String,        // unique id (string)
    val emoji: String,     // 😞 / 😐 / 🙂 / 😊 / 😄
    val score: Int,        // 1–5
    val dateTime: Long     // timestamp in millis
)
