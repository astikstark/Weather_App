package com.example.weatherapp.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.weatherapp.data.WeatherData
import com.example.weatherapp.data.WeatherRepository
import com.example.weatherapp.util.LocationHelper
import com.example.weatherapp.util.friendlyMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class WeatherUiState(
    val isLoading: Boolean = false,
    val weather: WeatherData? = null,
    val error: String? = null,
    val searchQuery: String = ""
)

class WeatherViewModel(
    private val repository: WeatherRepository,
    private val locationHelper: LocationHelper
) : ViewModel() {

    private val _uiState = MutableStateFlow(WeatherUiState())
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    init {
        loadCached()
    }

    fun searchCity(city: String) {
        if (city.isBlank()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            repository.getWeather(city.trim()).fold(
                onSuccess = { data ->
                    _uiState.update { it.copy(isLoading = false, weather = data, searchQuery = "") }
                },
                onFailure = { e ->
                    _uiState.update { it.copy(isLoading = false, error = e.friendlyMessage()) }
                }
            )
        }
    }

    fun loadByLocation() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val location = locationHelper.getCurrentLocation()
            if (location != null) {
                repository.getWeatherByLocation(location.latitude, location.longitude).fold(
                    onSuccess = { data ->
                        _uiState.update { it.copy(isLoading = false, weather = data) }
                    },
                    onFailure = { e ->
                        _uiState.update { it.copy(isLoading = false, error = e.friendlyMessage()) }
                    }
                )
            } else {
                _uiState.update {
                    it.copy(isLoading = false, error = "Couldn't get location. Try searching manually.")
                }
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    private fun loadCached() {
        viewModelScope.launch {
            val cached = repository.getLastCachedWeather()
            if (cached != null) {
                _uiState.update { it.copy(weather = cached) }
            }
        }
    }

    companion object {
        fun provideFactory(
            repository: WeatherRepository,
            locationHelper: LocationHelper
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return WeatherViewModel(repository, locationHelper) as T
            }
        }
    }
}
