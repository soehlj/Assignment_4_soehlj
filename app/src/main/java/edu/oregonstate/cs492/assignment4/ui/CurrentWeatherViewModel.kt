package edu.oregonstate.cs492.assignment4.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import edu.oregonstate.cs492.assignment4.data.CurrentWeatherRepository
import edu.oregonstate.cs492.assignment4.data.ForecastPeriod
import edu.oregonstate.cs492.assignment4.data.OpenWeatherService
import kotlinx.coroutines.launch

class CurrentWeatherViewModel: ViewModel() {
    private val repository = CurrentWeatherRepository(OpenWeatherService.create())

    private val _weather = MutableLiveData<ForecastPeriod?>(null)
    val weather: LiveData<ForecastPeriod?> = _weather

    private val _error = MutableLiveData<Throwable?>(null)
    val error: LiveData<Throwable?> = _error

    private val _loading = MutableLiveData<Boolean>(false)
    val loading: LiveData<Boolean> = _loading

    fun loadCurrentWeather(lat: String?, lon: String?, units: String?, apiKey: String) {
        viewModelScope.launch {
            _loading.value = true
            val result = repository.loadCurrentWeather(lat, lon, units, apiKey)
            _loading.value = false
            _error.value = result.exceptionOrNull()
            _weather.value = result.getOrNull()
        }
    }
}