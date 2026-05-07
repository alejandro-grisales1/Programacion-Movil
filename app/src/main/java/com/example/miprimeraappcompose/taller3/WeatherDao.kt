package com.example.miprimeraappcompose.taller3

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface WeatherDao {
    @Query("SELECT * FROM weather_history ORDER BY timestamp DESC")
    fun getAllHistory(): Flow<List<WeatherHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeather(weather: WeatherHistoryEntity): Long

    @Query("DELETE FROM weather_history")
    suspend fun clearHistory(): Int
}
