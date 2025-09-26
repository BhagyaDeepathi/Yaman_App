package com.example.yamanapp.data

import com.google.gson.annotations.SerializedName

// Main weather response from OpenWeatherMap API
data class WeatherResponse(
    @SerializedName("coord") val coord: Coord,
    @SerializedName("weather") val weather: List<Weather>,
    @SerializedName("base") val base: String,
    @SerializedName("main") val main: Main,
    @SerializedName("visibility") val visibility: Int,
    @SerializedName("wind") val wind: Wind,
    @SerializedName("clouds") val clouds: Clouds,
    @SerializedName("dt") val dt: Long,
    @SerializedName("sys") val sys: Sys,
    @SerializedName("timezone") val timezone: Int,
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("cod") val cod: Int
)

data class Coord(
    @SerializedName("lon") val lon: Double,
    @SerializedName("lat") val lat: Double
)

data class Weather(
    @SerializedName("id") val id: Int,
    @SerializedName("main") val main: String,
    @SerializedName("description") val description: String,
    @SerializedName("icon") val icon: String
)

data class Main(
    @SerializedName("temp") val temp: Double,
    @SerializedName("feels_like") val feelsLike: Double,
    @SerializedName("temp_min") val tempMin: Double,
    @SerializedName("temp_max") val tempMax: Double,
    @SerializedName("pressure") val pressure: Int,
    @SerializedName("humidity") val humidity: Int
)

data class Wind(
    @SerializedName("speed") val speed: Double,
    @SerializedName("deg") val deg: Int
)

data class Clouds(
    @SerializedName("all") val all: Int
)

data class Sys(
    @SerializedName("type") val type: Int,
    @SerializedName("id") val id: Int,
    @SerializedName("country") val country: String,
    @SerializedName("sunrise") val sunrise: Long,
    @SerializedName("sunset") val sunset: Long
)

// UI model for displaying weather data
data class WeatherUiModel(
    val cityName: String,
    val date: String,
    val temperature: Int,
    val condition: String,
    val humidity: Int,
    val windSpeed: Int,
    val iconUrl: String
)

// Popular destinations weather data
data class PopularDestinationWeather(
    val cityName: String,
    val temperature: Int,
    val iconUrl: String
)

// Forecast response from OpenWeatherMap API
data class ForecastResponse(
    @SerializedName("list") val list: List<ForecastItem>,
    @SerializedName("city") val city: ForecastCity
)

data class ForecastItem(
    @SerializedName("dt") val dt: Long,
    @SerializedName("main") val main: Main,
    @SerializedName("weather") val weather: List<Weather>,
    @SerializedName("wind") val wind: Wind,
    @SerializedName("pop") val pop: Double, // Probability of precipitation
    @SerializedName("dt_txt") val dtTxt: String
)

data class ForecastCity(
    @SerializedName("name") val name: String,
    @SerializedName("country") val country: String,
    @SerializedName("sunrise") val sunrise: Long,
    @SerializedName("sunset") val sunset: Long
)

// Detailed weather information for bottom sheet
data class DetailedWeatherInfo(
    val currentTemp: Int,
    val feelsLike: Int,
    val hourlyForecast: List<HourlyForecast>,
    val dailyForecast: List<DailyForecast>,
    val sunrise: String,
    val sunset: String,
    val rainProbability: Int,
    val windSpeed: Int,
    val windDirection: String,
    val uvIndex: Int,
    val hikingAdvisory: String
)

data class HourlyForecast(
    val time: String,
    val temperature: Int,
    val iconUrl: String,
    val condition: String
)

data class DailyForecast(
    val day: String,
    val highTemp: Int,
    val lowTemp: Int,
    val condition: String,
    val iconUrl: String
)

// Weather state for UI
sealed class WeatherUiState {
    object Loading : WeatherUiState()
    data class Success(
        val data: WeatherUiModel,
        val popularDestinations: List<PopularDestinationWeather> = emptyList(),
        val detailedInfo: DetailedWeatherInfo? = null
    ) : WeatherUiState()
    data class Error(val message: String) : WeatherUiState()
}


// Extension function to convert API response to UI model
fun WeatherResponse.toUiModel(): WeatherUiModel {
    return WeatherUiModel(
        cityName = "$name, ${sys.country}",
        date = getCurrentDate(),
        temperature = main.temp.toInt(),
        condition = weather.firstOrNull()?.description?.replaceFirstChar { it.uppercase() } ?: "Unknown",
        humidity = main.humidity,
        windSpeed = (wind.speed * 3.6).toInt(), // Convert m/s to km/h
        iconUrl = "https://openweathermap.org/img/wn/${weather.firstOrNull()?.icon ?: "01d"}@2x.png"
    )
}

fun WeatherResponse.toPopularDestination(): PopularDestinationWeather {
    return PopularDestinationWeather(
        cityName = "$name, ${sys.country}",
        temperature = main.temp.toInt(),
        iconUrl = "https://openweathermap.org/img/wn/${weather.firstOrNull()?.icon ?: "01d"}@2x.png"
    )
}

// Helper function to get current date
private fun getCurrentDate(): String {
    val currentTimeMillis = System.currentTimeMillis()
    val dateFormat = java.text.SimpleDateFormat("M/d/yyyy", java.util.Locale.getDefault())
    return dateFormat.format(java.util.Date(currentTimeMillis))
}

// Extension functions for forecast data
fun ForecastResponse.toDetailedWeatherInfo(currentWeather: WeatherResponse): DetailedWeatherInfo {
    val hourlyForecasts = list.take(12).map { item ->
        HourlyForecast(
            time = formatTime(item.dt),
            temperature = item.main.temp.toInt(),
            iconUrl = "https://openweathermap.org/img/wn/${item.weather.firstOrNull()?.icon ?: "01d"}@2x.png",
            condition = item.weather.firstOrNull()?.main ?: "Clear"
        )
    }
    
    val dailyForecasts = list.chunked(8).take(3).map { dayItems ->
        val dayItem = dayItems.first()
        val maxTemp = dayItems.maxOf { it.main.tempMax.toInt() }
        val minTemp = dayItems.minOf { it.main.tempMin.toInt() }
        
        DailyForecast(
            day = formatDay(dayItem.dt),
            highTemp = maxTemp,
            lowTemp = minTemp,
            condition = dayItem.weather.firstOrNull()?.main ?: "Clear",
            iconUrl = "https://openweathermap.org/img/wn/${dayItem.weather.firstOrNull()?.icon ?: "01d"}@2x.png"
        )
    }
    
    val windDirection = getWindDirection(currentWeather.wind.deg)
    val rainProb = (list.firstOrNull()?.pop?.times(100) ?: 0.0).toInt()
    val windSpeedKmh = (currentWeather.wind.speed * 3.6).toInt()
    
    return DetailedWeatherInfo(
        currentTemp = currentWeather.main.temp.toInt(),
        feelsLike = currentWeather.main.feelsLike.toInt(),
        hourlyForecast = hourlyForecasts,
        dailyForecast = dailyForecasts,
        sunrise = formatTime(city.sunrise),
        sunset = formatTime(city.sunset),
        rainProbability = rainProb,
        windSpeed = windSpeedKmh,
        windDirection = windDirection,
        uvIndex = 5, // Default UV index (OpenWeatherMap UV requires separate API call)
        hikingAdvisory = generateHikingAdvisory(currentWeather, rainProb, windSpeedKmh)
    )
}

// Helper functions
private fun formatTime(timestamp: Long): String {
    val date = java.util.Date(timestamp * 1000)
    val format = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())
    return format.format(date)
}

private fun formatDay(timestamp: Long): String {
    val date = java.util.Date(timestamp * 1000)
    val format = java.text.SimpleDateFormat("EEE", java.util.Locale.getDefault())
    return format.format(date)
}

private fun getWindDirection(degrees: Int): String {
    return when (degrees) {
        in 0..22, in 338..360 -> "N"
        in 23..67 -> "NE"
        in 68..112 -> "E"
        in 113..157 -> "SE"
        in 158..202 -> "S"
        in 203..247 -> "SW"
        in 248..292 -> "W"
        in 293..337 -> "NW"
        else -> "N"
    }
}

private fun generateHikingAdvisory(weather: WeatherResponse, rainProb: Int, windSpeed: Int): String {
    val temp = weather.main.temp.toInt()
    val condition = weather.weather.firstOrNull()?.main ?: "Clear"
    
    return when {
        windSpeed > 25 -> "⚠️ Not recommended: Strong winds (${windSpeed} km/h)"
        rainProb > 70 -> "🌧️ Moderate risk: High chance of rain (${rainProb}%)"
        condition.contains("storm", true) -> "⛈️ Not recommended: Stormy conditions"
        temp > 35 -> "🌡️ Caution: Very hot conditions (${temp}°C)"
        temp < 5 -> "🥶 Caution: Very cold conditions (${temp}°C)"
        rainProb > 30 -> "☔ Moderate risk: Carry rain gear (${rainProb}% chance)"
        windSpeed > 15 -> "💨 Moderate conditions: Breezy (${windSpeed} km/h)"
        else -> "✅ Good conditions for hiking today!"
    }
}

// Dummy data for fallback
object DummyWeatherData {
    val colombo = WeatherUiModel(
        cityName = "Colombo, LK",
        date = getCurrentDate(),
        temperature = 31,
        condition = "Partly Cloudy",
        humidity = 78,
        windSpeed = 12,
        iconUrl = "https://openweathermap.org/img/wn/02d@2x.png"
    )
    
    val popularDestinations = listOf(
        PopularDestinationWeather("Colombo, LK", 31, "https://openweathermap.org/img/wn/02d@2x.png"),
        PopularDestinationWeather("Kandy, LK", 26, "https://openweathermap.org/img/wn/01d@2x.png"),
        PopularDestinationWeather("Nuwara Eliya, LK", 18, "https://openweathermap.org/img/wn/10d@2x.png")
    )
    
    val detailedInfo = DetailedWeatherInfo(
        currentTemp = 31,
        feelsLike = 35,
        hourlyForecast = listOf(
            HourlyForecast("14:00", 31, "https://openweathermap.org/img/wn/02d@2x.png", "Partly Cloudy"),
            HourlyForecast("15:00", 32, "https://openweathermap.org/img/wn/02d@2x.png", "Partly Cloudy"),
            HourlyForecast("16:00", 30, "https://openweathermap.org/img/wn/03d@2x.png", "Cloudy")
        ),
        dailyForecast = listOf(
            DailyForecast("Today", 33, 26, "Partly Cloudy", "https://openweathermap.org/img/wn/02d@2x.png"),
            DailyForecast("Tomorrow", 31, 25, "Sunny", "https://openweathermap.org/img/wn/01d@2x.png"),
            DailyForecast("Wed", 29, 24, "Rainy", "https://openweathermap.org/img/wn/10d@2x.png")
        ),
        sunrise = "06:15",
        sunset = "18:30",
        rainProbability = 20,
        windSpeed = 12,
        windDirection = "NE",
        uvIndex = 8,
        hikingAdvisory = "✅ Good conditions for hiking today!"
    )
}
