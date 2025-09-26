package com.example.yamanapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.yamanapp.data.DummyWeatherData
import com.example.yamanapp.data.WeatherUiState
import com.example.yamanapp.network.NetworkResult
import com.example.yamanapp.repository.WeatherRepository
import com.example.yamanapp.repository.WeatherRepositoryProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class WeatherViewModel(
    private val repository: WeatherRepository = WeatherRepositoryProvider.repository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow<WeatherUiState>(WeatherUiState.Loading)
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()
    
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    init {
        loadInitialWeatherData()
    }
    
    fun loadInitialWeatherData() {
        viewModelScope.launch {
            _isLoading.value = true
            _uiState.value = WeatherUiState.Loading
            
            try {
                // Load current weather for Colombo
                val currentWeatherResult = repository.getCurrentWeather("Colombo,LK")
                
                // Load popular destinations weather
                val popularDestinationsResult = repository.getPopularDestinationsWeather()
                
                when {
                    currentWeatherResult is NetworkResult.Success && 
                    popularDestinationsResult is NetworkResult.Success -> {
                        _uiState.value = WeatherUiState.Success(
                            data = currentWeatherResult.data,
                            popularDestinations = popularDestinationsResult.data
                        )
                    }
                    else -> {
                        // Fallback to dummy data if API fails
                        _uiState.value = WeatherUiState.Success(
                            data = DummyWeatherData.colombo,
                            popularDestinations = DummyWeatherData.popularDestinations
                        )
                    }
                }
            } catch (e: Exception) {
                // Fallback to dummy data on any error
                _uiState.value = WeatherUiState.Success(
                    data = DummyWeatherData.colombo,
                    popularDestinations = DummyWeatherData.popularDestinations
                )
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun searchWeather(query: String) {
        if (query.isBlank()) return
        
        viewModelScope.launch {
            _isLoading.value = true
            
            try {
                val searchResult = repository.searchWeather(query)
                
                when (searchResult) {
                    is NetworkResult.Success -> {
                        val currentState = _uiState.value
                        if (currentState is WeatherUiState.Success) {
                            _uiState.value = currentState.copy(
                                data = searchResult.data
                            )
                        }
                    }
                    is NetworkResult.Error -> {
                        // Keep current state but could show error message
                        // For now, we'll just keep the current weather
                    }
                    is NetworkResult.Loading -> {
                        // Handle loading state if needed
                    }
                }
            } catch (e: Exception) {
                // Handle error - keep current state
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }
    
    fun onSearchSubmitted() {
        val query = _searchQuery.value.trim()
        if (query.isNotEmpty()) {
            searchWeather(query)
        }
    }
    
    fun refreshWeather() {
        loadInitialWeatherData()
    }
    
    fun loadDetailedWeatherInfo(cityName: String? = null) {
        viewModelScope.launch {
            val currentState = _uiState.value
            if (currentState is WeatherUiState.Success) {
                try {
                    // Use the current city name if no specific city is provided
                    val targetCity = cityName ?: currentState.data.cityName.split(",")[0].trim()
                    
                    val detailedResult = repository.getDetailedWeatherInfo(targetCity)
                    
                    when (detailedResult) {
                        is NetworkResult.Success -> {
                            _uiState.value = currentState.copy(
                                detailedInfo = detailedResult.data
                            )
                        }
                        is NetworkResult.Error -> {
                            // Fallback to dummy detailed info
                            _uiState.value = currentState.copy(
                                detailedInfo = DummyWeatherData.detailedInfo
                            )
                        }
                        is NetworkResult.Loading -> {
                            // Handle loading if needed
                        }
                    }
                } catch (e: Exception) {
                    // Fallback to dummy detailed info on error
                    _uiState.value = currentState.copy(
                        detailedInfo = DummyWeatherData.detailedInfo
                    )
                }
            }
        }
    }
}

// ViewModel Factory
class WeatherViewModelFactory(
    private val repository: WeatherRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(WeatherViewModel::class.java)) {
            return WeatherViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
