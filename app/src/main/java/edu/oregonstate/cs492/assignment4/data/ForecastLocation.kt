package edu.oregonstate.cs492.assignment4.data

import androidx.room.Entity

/**
 * This class is a Room Entity representing a saved forecast location in the local database.
 * Cities are uniquely identified by the combination of latitude and longitude (composite primary
 * key), so the same city cannot be stored more than once.
 */
@Entity(primaryKeys = ["lat", "lon"])
data class ForecastLocation(
    val name: String,
    val lat: Double,
    val lon: Double,
    val lastViewed: Long = System.currentTimeMillis()
)
