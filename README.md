# ☀️ Weather App

A real-time weather app built with Jetpack Compose. Pulls live data from OpenWeatherMap, shows current conditions + 5-day forecast, and caches the last result for offline use.

Built this to get more comfortable with Compose, Retrofit, and Room working together in a single project. Wanted something practical that actually looks good, not just a textbook exercise.

## Features

- Current weather — temp, humidity, wind speed, condition
- 5-day forecast in a horizontal scrollable list
- Search any city or use your current location (GPS)
- Offline mode — Room caches the last searched city so the app isn't blank without internet
- Animated weather backgrounds (rain drops, snow particles, sun glow)
- System dark/light mode via Material 3

## Tech Stack

| Layer | Tech |
|-------|------|
| Language | Kotlin |
| UI | Jetpack Compose + Material 3 |
| Networking | Retrofit + OkHttp |
| Local Storage | Room |
| Location | FusedLocationProviderClient |
| State | ViewModel + StateFlow |
| Async | Coroutines |

## Setup

1. Clone the repo
2. Grab a free API key from [OpenWeatherMap](https://openweathermap.org/api) (the free tier works fine)
3. Open `local.properties` in the project root and add:
   ```
   WEATHER_API_KEY=your_key_here
   ```
4. Sync and run from Android Studio

> **Note:** The free tier key can take a few minutes to activate after you sign up. If you get 401 errors, just wait a bit.

## Project Structure

```
app/src/main/java/com/example/weatherapp/
├── WeatherApp.kt                  # Application class, manual DI setup
├── MainActivity.kt
├── data/
│   ├── api/
│   │   ├── WeatherApi.kt          # Retrofit interface
│   │   └── Models.kt              # API response data classes
│   ├── local/
│   │   ├── WeatherDao.kt
│   │   ├── WeatherEntity.kt
│   │   └── WeatherDatabase.kt
│   ├── WeatherData.kt             # Domain model
│   └── WeatherRepository.kt       # Single source of truth
├── ui/
│   ├── theme/
│   │   ├── Color.kt
│   │   ├── Type.kt
│   │   └── Theme.kt
│   ├── components/
│   │   └── WeatherAnimations.kt   # Rain/snow/sun canvas effects
│   ├── HomeScreen.kt
│   └── WeatherViewModel.kt
└── util/
    ├── Extensions.kt
    └── LocationHelper.kt
```

## Screenshots

_TODO — will add after I finalize the colors/polish._

## License

MIT
