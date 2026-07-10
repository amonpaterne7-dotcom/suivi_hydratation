package com.example.data

import kotlinx.coroutines.flow.Flow
import java.util.Calendar

class WaterRepository(private val waterIntakeDao: WaterIntakeDao) {

    fun getTodayIntakes(): Flow<List<WaterIntake>> {
        return waterIntakeDao.getTodayIntakes(getStartOfToday())
    }

    fun getAllIntakes(): Flow<List<WaterIntake>> {
        return waterIntakeDao.getAllIntakes()
    }

    suspend fun addIntake(amountMl: Int) {
        val intake = WaterIntake(amountMl = amountMl)
        waterIntakeDao.insertIntake(intake)
    }

    suspend fun deleteIntake(intake: WaterIntake) {
        waterIntakeDao.deleteIntake(intake)
    }

    suspend fun resetTodayIntake() {
        waterIntakeDao.deleteTodayIntakes(getStartOfToday())
    }

    suspend fun clearAll() {
        waterIntakeDao.deleteAllIntakes()
    }

    private fun getStartOfToday(): Long {
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return calendar.timeInMillis
    }
}
