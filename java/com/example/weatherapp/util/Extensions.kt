package com.example.weatherapp.util

import retrofit2.HttpException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun Double.roundedTemp(): String = "%.1f".format(this)

fun Long.toDayName(): String {
    val sdf = SimpleDateFormat("EEE", Locale.getDefault())
    return sdf.format(Date(this * 1000))
}

fun String.capitalizeWords(): String =
    split(" ").joinToString(" ") { it.replaceFirstChar { c -> c.uppercase() } }

fun Int.toWeatherEmoji(): String = when (this) {
    in 200..232 -> "⛈️"
    in 300..321 -> "🌧️"
    in 500..531 -> "🌧️"
    in 600..622 -> "🌨️"
    in 701..781 -> "🌫️"
    800 -> "☀️"
    801 -> "🌤️"
    802 -> "⛅"
    in 803..804 -> "☁️"
    else -> "🌡️"
}

fun Throwable.friendlyMessage(): String = when (this) {
    is UnknownHostException -> "No internet connection"
    is HttpException -> when (code()) {
        404 -> "City not found"
        401 -> "Invalid API key — check your setup"
        429 -> "Too many requests — try again later"
        else -> "Server error (${code()})"
    }
    is SocketTimeoutException -> "Connection timed out"
    else -> message ?: "Something went wrong"
}
