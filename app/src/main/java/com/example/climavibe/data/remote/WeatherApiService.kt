package com.example.climavibe.data.remote

import com.example.climavibe.data.WeatherResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

// Interfaz que define cómo se hacen las peticiones a la API
interface WeatherApiService {

    @GET("weather")
    suspend fun getWeatherData(
        @Query("q") cityName: String,
        @Query("appid") apiKey: String,
        @Query("units") units: String = "metric", // Para obtener la temperatura en Celsius
        @Query("lang") lang: String = "es"      // Para obtener descripciones en español
    ): Response<WeatherResponse>
}
