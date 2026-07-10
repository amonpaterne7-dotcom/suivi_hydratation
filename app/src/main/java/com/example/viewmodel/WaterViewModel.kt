package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.WaterDatabase
import com.example.data.WaterIntake
import com.example.data.WaterRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class WaterViewModel(
    application: Application,
    private val repository: WaterRepository
) : AndroidViewModel(application) {

    // Secondary constructor used by ViewModelProvider in production
    constructor(application: Application) : this(
        application,
        WaterRepository(WaterDatabase.getDatabase(application).waterIntakeDao())
    )

    // Target water intake goal in ml (2L = 2000ml)
    val goalMl: Int = 2000

    // Today's intakes
    val todayIntakes: StateFlow<List<WaterIntake>> = repository.getTodayIntakes()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Today's total in ml
    val todayTotalMl: StateFlow<Int> = todayIntakes
        .map { list -> list.sumOf { it.amountMl } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    // Current hydration progress as a fraction between 0.0f and 1.0f (or more if target is exceeded, coerced inside UI or here)
    val progress: StateFlow<Float> = todayTotalMl
        .map { total -> (total.toFloat() / goalMl).coerceAtLeast(0f) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0f
        )

    // Adds water intake
    fun addWater(amountMl: Int) {
        viewModelScope.launch {
            repository.addIntake(amountMl)
        }
    }

    // Deletes an intake entry
    fun deleteWater(intake: WaterIntake) {
        viewModelScope.launch {
            repository.deleteIntake(intake)
        }
    }

    // Resets today's intake
    fun resetToday() {
        viewModelScope.launch {
            repository.resetTodayIntake()
        }
    }
}
