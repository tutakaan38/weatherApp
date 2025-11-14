package com.example.weatherapp.data

import com.squareup.moshi.Json


// API'den gelen ana JSON objesi
data class WeatherResponse(
    @field:Json(name = "main")
    val main: Main,

    @field:Json(name = "weather")
    val weather: List<Weather>,

    @field:Json(name = "name")
    val name: String
)

// "main" objesinin içindeki veriler
data class Main(
    @field:Json(name = "temp")
    val temp: Double,

    @field:Json(name = "feels_like")
    val feels_like: Double,

    @field:Json(name = "humidity")
    val humidity: Int
)

// "weather" listesi içindeki objenin verileri
data class Weather(
    @field:Json(name = "description")
    val description: String,

    @field:Json(name = "icon")
    val icon: String
)