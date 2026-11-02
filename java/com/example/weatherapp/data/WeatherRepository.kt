package com.example.weatherapp.data

import com.example.weatherapp.data.api.CurrentWeatherResponse
import com.example.weatherapp.data.api.ForecastResponse
import com.example.weatherapp.data.api.WeatherApi
import com.example.weatherapp.data.local.WeatherDao
import com.example.weatherapp.data.local.WeatherEntity
import com.example.weatherapp.util.capitalizeWords
import com.example.weatherapp.util.toDayName
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class WeatherRepository(
    private val api: WeatherApi,
    private val dao: WeatherDao,
    private val gson: Gson
) {

    suspend fun getWeather(city: String): Result<WeatherData> {
        return try {
            val current = api.getCurrentWeather(city)
            val forecast = api.getForecast(city)
            val data = mapToWeatherData(current, forecast)
            cache(data)
            Result.success(data)
        } catch (e: Exception) {
            val cached = dao.getCachedWeather(city.lowercase())
            if (cached != null) {
                Result.success(cached.toWeatherData())
            } else {
                Result.failure(e)
            }
        }
    }

    suspend fun getWeatherByLocation(lat: Double, lon: Double): Result<WeatherData> {
        return try {
            val current = api.getCurrentWeatherByCoords(lat, lon)
            val forecast = api.getForecastByCoords(lat, lon)
            val data = mapToWeatherData(current, forecast)
            cache(data)
            Result.success(data)
        } catch (e: Exception) {
            val cached = dao.getLastCached()
            if (cached != null) {
                Result.success(cached.toWeatherData())
            } else {
                Result.failure(e)
            }
        }
    }

    suspend fun getLastCachedWeather(): WeatherData? {
        return dao.getLastCached()?.toWeatherData()
    }

    private fun mapToWeatherData(
        current: CurrentWeatherResponse,
        forecast: ForecastResponse
    ): WeatherData {
        // group forecast items by date, skip today, take next 5 days
        val dailyForecasts = forecast.list
            .groupBy { it.dtTxt.substring(0, 10) }
            .entries
            .drop(1)
            .take(5)
            .map { (_, items) ->
                val midpoint = items[items.size / 2]
                ForecastDay(
                    dayName = midpoint.dt.toDayName(),
                    tempMin = items.minOf { it.main.tempMin },
                    tempMax = items.maxOf { it.main.tempMax },
                    condition = midpoint.weather.firstOrNull()?.main ?: "",
                    conditionId = midpoint.weather.firstOrNull()?.id ?: 800,
                    iconCode = midpoint.weather.firstOrNull()?.icon ?: "01d"
                )
            }

        val w = current.weather.firstOrNull()
        return WeatherData(
            cityName = current.name,
            country = current.sys.country,
            temp = current.main.temp,
            feelsLike = current.main.feelsLike,
            humidity = current.main.humidity,
            windSpeed = current.wind.speed,
            condition = w?.main ?: "Unknown",
            conditionId = w?.id ?: 800,
            description = w?.description?.capitalizeWords() ?: "",
            iconCode = w?.icon ?: "01d",
            forecast = dailyForecasts
        )
    }

    private suspend fun cache(data: WeatherData) {
        val entity = WeatherEntity(
            city = data.cityName.lowercase(),
            temp = data.temp,
            feelsLike = data.feelsLike,
            humidity = data.humidity,
            windSpeed = data.windSpeed,
            condition = data.condition,
            conditionId = data.conditionId,
            description = data.description,
            iconCode = data.iconCode,
            country = data.country,
            timestamp = System.currentTimeMillis(),
            forecastJson = gson.toJson(data.forecast)
        )
        dao.cacheWeather(entity)
    }

    private fun WeatherEntity.toWeatherData(): WeatherData {
        val type = object : TypeToken<List<ForecastDay>>() {}.type
        val forecast: List<ForecastDay> = try {
            gson.fromJson(forecastJson, type) ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }

        return WeatherData(
            cityName = city.replaceFirstChar { it.uppercase() },
            country = country,
            temp = temp,
            feelsLike = feelsLike,
            humidity = humidity,
            windSpeed = windSpeed,
            condition = condition,
            conditionId = conditionId,
            description = description,
            iconCode = iconCode,
            forecast = forecast,
            isFromCache = true
        )
    }
}
