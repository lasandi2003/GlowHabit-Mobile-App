package com.example.GlowHabbit.prefs

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// ✅ define a DataStore extension for hydration
val Context.hydrationStore by preferencesDataStore(name = "hydration_prefs")

class HydrationPrefs(private val context: Context) {

    private val GOAL_KEY = intPreferencesKey("hydration_goal")
    private val INTERVAL_HOURS = intPreferencesKey("interval_hours")

    // Each day will be stored as hydration_total_YYYY-MM-DD
    private fun totalKey(dayKey: String) = intPreferencesKey("hydration_total_$dayKey")

    // --- Hydration Goal ---
    fun hydrationGoalFlow(): Flow<Int> =
        context.hydrationStore.data.map { prefs -> prefs[GOAL_KEY] ?: 2000 }

    suspend fun setHydrationGoal(goalMl: Int) {
        context.hydrationStore.edit { prefs -> prefs[GOAL_KEY] = goalMl }
    }

    // --- Daily Total ---
    fun hydrationTotalFlow(dayKey: String): Flow<Int> =
        context.hydrationStore.data.map { prefs -> prefs[totalKey(dayKey)] ?: 0 }

    suspend fun addWater(dayKey: String, amount: Int) {
        context.hydrationStore.edit { prefs ->
            val current = prefs[totalKey(dayKey)] ?: 0
            prefs[totalKey(dayKey)] = current + amount
        }
    }

    // --- Reminder Interval ---
    suspend fun setIntervalHours(hours: Int) {
        context.hydrationStore.edit { prefs -> prefs[INTERVAL_HOURS] = hours }
    }

    fun intervalFlow(): Flow<Int> =
        context.hydrationStore.data.map { prefs -> prefs[INTERVAL_HOURS] ?: 2 }
}
