// en /repository/WeatherRepository.kt
package com.example.climavibe.repository

import com.example.climavibe.data.WeatherApiService
import com.example.climavibe.data.WeatherResponse
import retrofit2.Response

class WeatherRepository(private val apiService: WeatherApiService) {

    suspend fun getCurrentWeather(city: String, apiKey: String): Response<WeatherResponse> {
        return apiService.getCurrentWeather(city, apiKey)
    }
}
