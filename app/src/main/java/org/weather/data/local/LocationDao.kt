package org.weather.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LocationDao {
    @Query("SELECT * FROM home_location WHERE id = :id LIMIT 1")
    fun observeHomeLocation(id: Int = HOME_LOCATION_ID): Flow<HomeLocationEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveHomeLocation(location: HomeLocationEntity)

    @Query("SELECT * FROM favorite_locations ORDER BY name COLLATE NOCASE")
    fun observeFavorites(): Flow<List<FavoriteLocationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFavorite(location: FavoriteLocationEntity)

    @Query("DELETE FROM favorite_locations WHERE id = :id")
    suspend fun deleteFavorite(id: Long)

    @Query("UPDATE favorite_locations SET name = :name WHERE id = :id")
    suspend fun renameFavorite(id: Long, name: String)

    @Query(
        """
        UPDATE favorite_locations
        SET name = :name,
            country = :country,
            admin1 = :admin1,
            latitude = :latitude,
            longitude = :longitude
        WHERE id = :id
        """
    )
    suspend fun replaceFavorite(
        id: Long,
        name: String,
        country: String?,
        admin1: String?,
        latitude: Double,
        longitude: Double,
    )

    @Query(
        """
        SELECT EXISTS(
            SELECT 1 FROM favorite_locations
            WHERE ABS(latitude - :latitude) < 0.0001
              AND ABS(longitude - :longitude) < 0.0001
        )
        """
    )
    suspend fun existsByCoordinates(latitude: Double, longitude: Double): Boolean
}
