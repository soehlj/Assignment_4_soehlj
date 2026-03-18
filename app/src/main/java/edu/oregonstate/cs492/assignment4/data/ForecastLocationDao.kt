package edu.oregonstate.cs492.assignment4.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for the forecast_location table.
 */
@Dao
interface ForecastLocationDao {

    /**
     * Insert a new location. If a location with the same (lat, lon) already exists,
     * replace it (updates lastViewed timestamp automatically).
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(location: ForecastLocation)

    /**
     * Update the lastViewed timestamp for an existing location identified by lat/lon.
     */
    @Query("UPDATE ForecastLocation SET lastViewed = :timestamp WHERE lat = :lat AND lon = :lon")
    suspend fun updateLastViewed(lat: Double, lon: Double, timestamp: Long)

    /**
     * Returns all saved locations ordered from most-recently viewed to least-recently viewed.
     * Emits a new list any time the table changes.
     */
    @Query("SELECT * FROM ForecastLocation ORDER BY lastViewed DESC")
    fun getAllLocationsByLastViewed(): Flow<List<ForecastLocation>>
}
