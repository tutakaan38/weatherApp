package com.example.weatherapp.data

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

object RetrofitInstance {

    // OpenWeatherMap API'nin ana URL'si
    private const val BASE_URL = "https://api.openweathermap.org/data/2.5/"

    // Moshi (JSON dönüştürücü) kurulumu
    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    // Retrofit objesini "lazy" (ihtiyaç duyulduğunda) oluştur
    private val retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(MoshiConverterFactory.create(moshi)) // JSON'u Moshi ile dönüştür
            .build()
    }

    // ApiService arayüzünü gerçekleştiren objeyi oluştur
    val api: ApiService by lazy {
        retrofit.create(ApiService::class.java)
    }
}