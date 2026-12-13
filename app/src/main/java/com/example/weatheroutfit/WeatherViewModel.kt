package com.example.weatheroutfit

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

// Ekranın o an hangi durumda olduğunu anlatır
sealed interface WeatherUiState {
    object Loading : WeatherUiState
    data class Success(
        val weather: CurrentWeather,
        val daily: DailyWeather,
        val city: String
    ) : WeatherUiState
    data class Error(val message: String) : WeatherUiState
}

class WeatherViewModel : ViewModel() {

    var uiState by mutableStateOf<WeatherUiState>(WeatherUiState.Loading)
        private set

    // Şu an gösterilen şehir (başlangıçta İstanbul)
    private var cityName = "İstanbul"
    private var latitude = 41.01
    private var longitude = 28.98

    init {
        loadWeather()
    }

    fun loadWeather() {
        uiState = WeatherUiState.Loading
        viewModelScope.launch {
            uiState = try {
                val response = RetrofitInstance.api.getWeather(latitude, longitude)
                WeatherUiState.Success(response.current, response.daily, cityName)
            } catch (e: Exception) {
                WeatherUiState.Error("Veri alınamadı. İnternetini kontrol et.")
            }
        }
    }

    fun searchCity(name: String) {
        if (name.isBlank()) return
        uiState = WeatherUiState.Loading
        viewModelScope.launch {
            try {
                val result = GeocodingRetrofit.api.searchCity(name.trim()).results?.firstOrNull()
                if (result == null) {
                    uiState = WeatherUiState.Error("\"$name\" bulunamadı. Başka bir şehir dene.")
                    return@launch
                }
                cityName = result.name
                latitude = result.latitude
                longitude = result.longitude
                val response = RetrofitInstance.api.getWeather(latitude, longitude)
                uiState = WeatherUiState.Success(response.current, response.daily, cityName)
            } catch (e: Exception) {
                uiState = WeatherUiState.Error("Veri alınamadı. İnternetini kontrol et.")
            }
        }
    }
}