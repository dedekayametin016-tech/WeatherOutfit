package com.example.weatheroutfit

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch


sealed interface WeatherUiState {
    object Loading : WeatherUiState
    data class Success(val weather: CurrentWeather) : WeatherUiState
    object Error : WeatherUiState
}

class WeatherViewModel : ViewModel() {

    var uiState by mutableStateOf<WeatherUiState>(WeatherUiState.Loading)
        private set

    init {
        loadWeather()
    }

    fun loadWeather() {
        uiState = WeatherUiState.Loading
        viewModelScope.launch {
            uiState = try {

                val response = RetrofitInstance.api.getWeather(41.01, 28.98)
                WeatherUiState.Success(response.current)
            } catch (e: Exception) {
                WeatherUiState.Error
            }
        }
    }
}