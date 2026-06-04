package org.weather.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        AppSettingsEntity::class,
        FavoriteLocationEntity::class,
        HomeLocationEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
abstract class WeatherDatabase : RoomDatabase() {
    abstract fun locationDao(): LocationDao
    abstract fun settingsDao(): SettingsDao
}
