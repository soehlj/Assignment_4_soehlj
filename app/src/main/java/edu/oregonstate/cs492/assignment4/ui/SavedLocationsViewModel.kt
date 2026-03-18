package edu.oregonstate.cs492.assignment4.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import edu.oregonstate.cs492.assignment4.data.AppDatabase
import edu.oregonstate.cs492.assignment4.data.ForecastLocation
import edu.oregonstate.cs492.assignment4.data.ForecastLocationRepository
import kotlinx.coroutines.launch

/**
 * ViewModel that exposes saved forecast locations for the navigation drawer city list.
 * Uses AndroidViewModel so it can access the application context to obtain the database.
 */
class SavedLocationsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ForecastLocationRepository(
        AppDatabase.getInstance(application).forecastLocationDao()
    )

    /**
     * LiveData list of all saved locations, ordered most-recently viewed first.
     */
    val locations = repository.getAllLocationsByLastViewed().asLiveData()

    /**
     * Save (or update) a forecast location in the database.
     */
    fun saveLocation(location: ForecastLocation) {
        viewModelScope.launch {
            repository.insertLocation(location)
        }
    }

    /**
     * Update the "last viewed" timestamp to now for the location at the given coordinates.
     */
    fun updateLastViewed(lat: Double, lon: Double) {
        viewModelScope.launch {
            repository.updateLastViewed(lat, lon)
        }
    }
}
