package com.example.miprimeraappcompose.taller3

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "weather_history")
data class WeatherHistoryEntity(
    @PrimaryKey val cityName: String,
    val temperature: Float,
    val description: String,
    val icon: String,
    val timestamp: Long = System.currentTimeMillis()
)
