package com.example.weatherapp

import android.app.Application
import androidx.room.Room
import com.example.weatherapp.data.WeatherRepository
import com.example.weatherapp.data.api.WeatherApi
import com.example.weatherapp.data.local.WeatherDatabase
import com.example.weatherapp.util.LocationHelper
import com.google.gson.Gson
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class WeatherApp : Application() {

    lateinit var repository: WeatherRepository
    lateinit var locationHelper: LocationHelper

    override fun onCreate() {
        super.onCreate()

        val client = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val url = chain.request().url.newBuilder()
                    .addQueryParameter("appid", BuildConfig.WEATHER_API_KEY)
                    .addQueryParameter("units", "metric")
                    .build()
                chain.proceed(chain.request().newBuilder().url(url).build())
            }
            .build()

        val api = Retrofit.Builder()
            .baseUrl(WeatherApi.BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(WeatherApi::class.java)

        val db = Room.databaseBuilder(this, WeatherDatabase::class.java, "weather_db").build()

        repository = WeatherRepository(api, db.weatherDao(), Gson())
        locationHelper = LocationHelper(this)
    }
}
