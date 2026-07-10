package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WaterIntakeDao {
    @Query("SELECT * FROM water_intakes ORDER BY timestamp DESC")
    fun getAllIntakes(): Flow<List<WaterIntake>>

    @Query("SELECT * FROM water_intakes WHERE timestamp >= :startOfDay ORDER BY timestamp DESC")
    fun getTodayIntakes(startOfDay: Long): Flow<List<WaterIntake>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIntake(intake: WaterIntake)

    @Delete
    suspend fun deleteIntake(intake: WaterIntake)

    @Query("DELETE FROM water_intakes")
    suspend fun deleteAllIntakes()

    @Query("DELETE FROM water_intakes WHERE timestamp >= :startOfDay")
    suspend fun deleteTodayIntakes(startOfDay: Long)
}
