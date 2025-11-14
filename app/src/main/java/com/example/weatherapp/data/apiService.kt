package com.example.weatherapp.data

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface ApiService {

    // Asenkron bir fonksiyon (coroutine içinde çağrılacak)
    @GET("weather")
    suspend fun getCurrentWeather(
        @Query("q") cityName: String,             // Şehir adı parametresi
        @Query("appid") apiKey: String,           // API anahtarınız
        @Query("units") units: String = "metric", // Celcius için
        @Query("lang") lang: String = "tr"        // Türkçe sonuçlar için
    ): Response<WeatherResponse>
}