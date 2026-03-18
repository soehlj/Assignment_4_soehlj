package edu.oregonstate.cs492.assignment4.data

import kotlinx.coroutines.flow.Flow

/**
 * Repository that mediates access to saved forecast locations in the Room database.
 */
class ForecastLocationRepository(private val dao: ForecastLocationDao) {

    /**
     * Insert (or replace) a location in the database.  Using REPLACE conflict strategy on the
     * DAO means that if the same (lat, lon) is inserted again, it simply overwrites the old row.
     */
    suspend fun insertLocation(location: ForecastLocation) = dao.insert(location)

    /**
     * Update the "last viewed" timestamp for a location identified by its coordinates.
     */
    suspend fun updateLastViewed(lat: Double, lon: Double) =
        dao.updateLastViewed(lat, lon, System.currentTimeMillis())

    /**
     * Returns a Flow that emits the list of all saved locations, most-recently viewed first.
     */
    fun getAllLocationsByLastViewed(): Flow<List<ForecastLocation>> =
        dao.getAllLocationsByLastViewed()
}
