package com.example.GlowHabbit.prefs

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.GlowHabbit.ui.mood.MoodEntry
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

// DataStore instance (only one per app!)
val Context.moodDataStore by preferencesDataStore(name = "moods_store")

class MoodPrefs(private val context: Context) {
    private val gson = Gson()
    private val MOODS_KEY = stringPreferencesKey("moods_json")

    // Get all moods as Flow
    fun moodsFlow(): Flow<List<MoodEntry>> =
        context.moodDataStore.data.map { prefs ->
            val json = prefs[MOODS_KEY] ?: "[]"
            val type = object : TypeToken<List<MoodEntry>>() {}.type
            gson.fromJson<List<MoodEntry>>(json, type)
        }

    // Save one mood (append to list)
    suspend fun saveMood(entry: MoodEntry) {
        val current = moodsFlowOnce()
        val updated = current + entry
        val json = gson.toJson(updated)
        context.moodDataStore.edit { prefs ->
            prefs[MOODS_KEY] = json
        }
    }

    // Utility: get moods once (non-Flow)
    private suspend fun moodsFlowOnce(): List<MoodEntry> {
        val json = context.moodDataStore.data.map { it[MOODS_KEY] ?: "[]" }.first()
        val type = object : TypeToken<List<MoodEntry>>() {}.type
        return gson.fromJson(json, type)
    }

    // Get moods in a date range
    suspend fun getMoodsInRange(start: Long, end: Long): List<MoodEntry> {
        return moodsFlowOnce().filter { it.dateTime in start..end }
    }
}
