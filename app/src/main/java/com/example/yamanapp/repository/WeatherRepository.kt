package com.example.yamanapp.repository

import com.example.yamanapp.data.DetailedWeatherInfo
import com.example.yamanapp.data.PopularDestinationWeather
import com.example.yamanapp.data.WeatherUiModel
import com.example.yamanapp.data.WeatherUiState
import com.example.yamanapp.data.toDetailedWeatherInfo
import com.example.yamanapp.data.toPopularDestination
import com.example.yamanapp.data.toUiModel
import com.example.yamanapp.network.NetworkResult
import com.example.yamanapp.network.WeatherApiService
import com.example.yamanapp.network.safeApiCall
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

class WeatherRepository(
    private val apiService: WeatherApiService = WeatherApiService.create()
) {
    
    suspend fun getCurrentWeather(cityName: String): NetworkResult<WeatherUiModel> {
        return when (val result = safeApiCall { 
            apiService.getCurrentWeather(cityName, WeatherApiService.API_KEY) 
        }) {
            is NetworkResult.Success -> {
                NetworkResult.Success(result.data.toUiModel())
            }
            is NetworkResult.Error -> {
                NetworkResult.Error(result.message)
            }
            is NetworkResult.Loading -> {
                NetworkResult.Loading()
            }
        }
    }
    
    suspend fun getPopularDestinationsWeather(): NetworkResult<List<PopularDestinationWeather>> {
        return try {
            coroutineScope {
                val cities = listOf("Colombo,LK", "Kandy,LK", "Nuwara Eliya,LK")
                
                val weatherResults = cities.map { city ->
                    async {
                        safeApiCall { 
                            apiService.getCurrentWeather(city, WeatherApiService.API_KEY) 
                        }
                    }
                }.map { it.await() }
                
                val successResults = weatherResults.mapNotNull { result ->
                    when (result) {
                        is NetworkResult.Success -> result.data.toPopularDestination()
                        else -> null
                    }
                }
                
                if (successResults.isNotEmpty()) {
                    NetworkResult.Success(successResults)
                } else {
                    NetworkResult.Error("Failed to fetch popular destinations weather")
                }
            }
        } catch (e: Exception) {
            NetworkResult.Error("Error fetching popular destinations: ${e.message}")
        }
    }
    
    suspend fun searchWeather(query: String): NetworkResult<WeatherUiModel> {
        return getCurrentWeather(query)
    }
    
    suspend fun getDetailedWeatherInfo(cityName: String): NetworkResult<DetailedWeatherInfo> {
        return try {
            coroutineScope {
                val currentWeatherDeferred = async {
                    safeApiCall { 
                        apiService.getCurrentWeather(cityName, WeatherApiService.API_KEY) 
                    }
                }
                
                val forecastDeferred = async {
                    safeApiCall { 
                        apiService.getForecast(cityName, WeatherApiService.API_KEY) 
                    }
                }
                
                val currentWeatherResult = currentWeatherDeferred.await()
                val forecastResult = forecastDeferred.await()
                
                when {
                    currentWeatherResult is NetworkResult.Success && 
                    forecastResult is NetworkResult.Success -> {
                        val detailedInfo = forecastResult.data.toDetailedWeatherInfo(currentWeatherResult.data)
                        NetworkResult.Success(detailedInfo)
                    }
                    else -> {
                        NetworkResult.Error("Failed to fetch detailed weather information")
                    }
                }
            }
        } catch (e: Exception) {
            NetworkResult.Error("Error fetching detailed weather: ${e.message}")
        }
    }
}

// Singleton instance
object WeatherRepositoryProvider {
    val repository: WeatherRepository by lazy { WeatherRepository() }
}
