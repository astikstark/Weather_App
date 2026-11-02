package com.example.weatherapp.data

data class WeatherData(
    val cityName: String,
    val country: String?,
    val temp: Double,
    val feelsLike: Double,
    val humidity: Int,
    val windSpeed: Double,
    val condition: String,
    val conditionId: Int,
    val description: String,
    val iconCode: String,
    val forecast: List<ForecastDay>,
    val isFromCache: Boolean = false
)

data class ForecastDay(
    val dayName: String,
    val tempMin: Double,
    val tempMax: Double,
    val condition: String,
    val conditionId: Int,
    val iconCode: String
)
