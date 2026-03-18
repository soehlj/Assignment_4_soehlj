package edu.oregonstate.cs492.assignment4.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * The Room database for this app.  Stores saved forecast locations.
 */
@Database(entities = [ForecastLocation::class], version = 1)
abstract class AppDatabase : RoomDatabase() {

    abstract fun forecastLocationDao(): ForecastLocationDao

    companion object {
        @Volatile private var instance: AppDatabase? = null

        private fun buildDatabase(context: Context) =
            Room.databaseBuilder(
                context,
                AppDatabase::class.java,
                "forecast_locations"
            ).build()

        fun getInstance(context: Context): AppDatabase {
            return instance ?: synchronized(this) {
                instance ?: buildDatabase(context).also {
                    instance = it
                }
            }
        }
    }
}
