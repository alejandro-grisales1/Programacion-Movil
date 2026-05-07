package com.example.miprimeraappcompose.taller3

import kotlinx.coroutines.flow.Flow

class WeatherRepository(
    private val api: WeatherApi,
    private val dao: WeatherDao
) {
    suspend fun getWeather(city: String, apiKey: String): WeatherResponse {
        return api.getWeather(city, apiKey)
    }

    suspend fun saveToHistory(weather: WeatherResponse) {
        val entity = WeatherHistoryEntity(
            cityName = weather.name,
            temperature = weather.main.temp,
            description = weather.weather[0].description,
            icon = weather.weather[0].icon
        )
        dao.insertWeather(entity)
    }

    fun getHistory(): Flow<List<WeatherHistoryEntity>> {
        return dao.getAllHistory()
    }

    suspend fun clearHistory() {
        dao.clearHistory()
    }
}
