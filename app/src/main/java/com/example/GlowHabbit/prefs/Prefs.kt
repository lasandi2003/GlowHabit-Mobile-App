package com.example.GlowHabbit.prefs

import android.content.Context
import androidx.datastore.preferences.preferencesDataStore

// ✅ Define DataStore extension ONCE here
val Context.dataStore by preferencesDataStore(name = "liferythm_prefs")
