package com.example.GlowHabbit.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.GlowHabbit.prefs.HabitPrefs
import com.example.GlowHabbit.ui.habits.HabitUi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class HomeViewModel(private val prefs: HabitPrefs) : ViewModel() {

    // Live list of habits from DataStore
    val habits = prefs.habitsFlow().asLiveData()

    // Compute progress percentage
    val progressPercent = androidx.lifecycle.MediatorLiveData<Int>().apply {
        addSource(habits) { list ->
            val total = list.size.coerceAtLeast(1)
            val done  = list.count { it.doneToday }
            value = (done * 100 / total)
        }
    }

    // Toggle a habit's doneToday state
    fun toggleHabit(habit: HabitUi) {
        viewModelScope.launch(Dispatchers.IO) {
            val current = habits.value?.toMutableList() ?: mutableListOf()
            val idx = current.indexOfFirst { it.id == habit.id }
            if (idx != -1) {
                current[idx] = habit.copy(doneToday = !habit.doneToday)
                prefs.saveHabits(current)
            }
        }
    }
}

// Factory for ViewModel
class HomeVMFactory(private val prefs: HabitPrefs) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return HomeViewModel(prefs) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
