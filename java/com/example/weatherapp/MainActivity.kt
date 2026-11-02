package com.example.weatherapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.weatherapp.ui.HomeScreen
import com.example.weatherapp.ui.WeatherViewModel
import com.example.weatherapp.ui.theme.WeatherAppTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as WeatherApp
        val viewModel: WeatherViewModel by viewModels {
            WeatherViewModel.provideFactory(app.repository, app.locationHelper)
        }

        setContent {
            WeatherAppTheme {
                HomeScreen(viewModel)
            }
        }
    }
}
