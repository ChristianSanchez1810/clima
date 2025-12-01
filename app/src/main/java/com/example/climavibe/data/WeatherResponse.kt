package com.example.climavibe.data

// Estructura principal de la respuesta de la API
data class WeatherResponse(
    val main: Main,
    val weather: List<Weather>,
    val name: String // Nombre de la ciudad
)

// Contiene los datos de temperatura
data class Main(
    val temp: Double,
    val humidity: Int
)

// Contiene la descripción y el icono del clima
data class Weather(
    val description: String,
    val icon: String,
    val main: String // Ej: "Rain", "Clouds", "Clear"
)
