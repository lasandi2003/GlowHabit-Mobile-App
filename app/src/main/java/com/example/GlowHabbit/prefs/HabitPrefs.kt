package com.example.GlowHabbit.prefs

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.GlowHabbit.ui.habits.HabitUi
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class HabitPrefs(private val context: Context) {
    private val gson = Gson()
    private val HABITS_KEY = stringPreferencesKey("habits_json")

    fun habitsFlow(): Flow<List<HabitUi>> =
        context.dataStore.data.map { prefs ->
            val json = prefs[HABITS_KEY] ?: "[]"
            val type = object : TypeToken<List<HabitUi>>() {}.type
            gson.fromJson<List<HabitUi>>(json, type)
        }

    suspend fun saveHabits(list: List<HabitUi>) {
        val json = gson.toJson(list)
        context.dataStore.edit { prefs ->
            prefs[HABITS_KEY] = json
        }
    }
}
