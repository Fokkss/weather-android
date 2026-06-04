package org.weather.di

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.weather.data.local.LocationDao
import org.weather.data.local.RoomSavedLocationRepository
import org.weather.data.local.RoomSettingsRepository
import org.weather.data.local.SettingsDao
import org.weather.data.local.WeatherDatabase
import org.weather.data.location.AndroidDeviceLocationRepository
import org.weather.data.remote.OpenMeteoGeocodingApi
import org.weather.data.remote.OpenMeteoWeatherApi
import org.weather.data.remote.OpenMeteoWeatherRepository
import org.weather.domain.repository.DeviceLocationRepository
import org.weather.domain.repository.SavedLocationRepository
import org.weather.domain.repository.SettingsRepository
import org.weather.domain.repository.WeatherRepository
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit

@Module
@InstallIn(SingletonComponent::class)
object AppProvidesModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): WeatherDatabase =
        Room.databaseBuilder(context, WeatherDatabase::class.java, "weather.db")
            .addMigrations(Migration1To2)
            .build()

    @Provides
    fun provideLocationDao(database: WeatherDatabase): LocationDao = database.locationDao()

    @Provides
    fun provideSettingsDao(database: WeatherDatabase): SettingsDao = database.settingsDao()

    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        return OkHttpClient.Builder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(12, TimeUnit.SECONDS)
            .callTimeout(15, TimeUnit.SECONDS)
            .addInterceptor(logging)
            .build()
    }

    @Provides
    @Singleton
    fun provideWeatherApi(client: OkHttpClient): OpenMeteoWeatherApi =
        Retrofit.Builder()
            .baseUrl(OpenMeteoWeatherApi.BASE_URL)
            .client(client)
            .build()
            .create(OpenMeteoWeatherApi::class.java)

    @Provides
    @Singleton
    fun provideGeocodingApi(client: OkHttpClient): OpenMeteoGeocodingApi =
        Retrofit.Builder()
            .baseUrl(OpenMeteoGeocodingApi.BASE_URL)
            .client(client)
            .build()
            .create(OpenMeteoGeocodingApi::class.java)
}

private object Migration1To2 : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `app_settings` (
                `id` INTEGER NOT NULL,
                `temperatureUnit` TEXT NOT NULL,
                `themeMode` TEXT NOT NULL,
                PRIMARY KEY(`id`)
            )
            """.trimIndent()
        )
    }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class AppBindsModule {
    @Binds
    @Singleton
    abstract fun bindWeatherRepository(repository: OpenMeteoWeatherRepository): WeatherRepository

    @Binds
    @Singleton
    abstract fun bindSavedLocationRepository(repository: RoomSavedLocationRepository): SavedLocationRepository

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(repository: RoomSettingsRepository): SettingsRepository

    @Binds
    @Singleton
    abstract fun bindDeviceLocationRepository(repository: AndroidDeviceLocationRepository): DeviceLocationRepository
}
