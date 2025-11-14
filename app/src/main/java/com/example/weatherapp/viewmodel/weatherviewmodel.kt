package com.example.weatherapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatherapp.data.RetrofitInstance
import com.example.weatherapp.data.WeatherResponse
import kotlinx.coroutines.launch

class WeatherViewModel : ViewModel() {

    // API servisini RetrofitInstance'tan al
    private val apiService = RetrofitInstance.api

    // 1. Durum: Başarılı Veri
    private val _weatherData = MutableLiveData<WeatherResponse>()
    val weatherData: LiveData<WeatherResponse> = _weatherData

    // 2. Durum: Hata
    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    // 3. Durum: Yükleniyor
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading


    fun fetchWeather(city: String, apiKey: String) {
        // Yükleniyor durumunu başlat
        _isLoading.value = true

        // Coroutine başlat (ViewModel'in yaşam döngüsüne bağlı)
        viewModelScope.launch {
            try {
                // API isteğini at
                val response = apiService.getCurrentWeather(city, apiKey)

                if (response.isSuccessful && response.body() != null) {
                    // Başarılı: LiveData'yı güncelle (UI tetiklenecek)
                    _weatherData.postValue(response.body())
                } else {
                    // API Hata Verdi: Hata LiveData'sını güncelle
                    _error.postValue("Hata: ${response.message()}")
                }
            } catch (e: Exception) {
                // Ağ Hatası: Hata LiveData'sını güncelle
                _error.postValue("Ağ hatası: ${e.message}")
            } finally {
                // Yükleniyor durumunu bitir
                _isLoading.postValue(false)
            }
        }
    }
}