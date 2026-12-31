package com.mertcaliskanyurek.motodash.di

import android.content.Context
import android.hardware.SensorManager
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.mertcaliskanyurek.motodash.core.permissions.PermissionStatusProvider
import com.mertcaliskanyurek.motodash.core.time.ClockProvider
import com.mertcaliskanyurek.motodash.core.time.SystemClockProvider
import com.mertcaliskanyurek.motodash.data.apps.PackageManagerAppsRepository
import com.mertcaliskanyurek.motodash.data.datastore.DataStoreSettingsRepository
import com.mertcaliskanyurek.motodash.data.media.DefaultMediaRepository
import com.mertcaliskanyurek.motodash.data.telemetry.DefaultTelemetryRepository
import com.mertcaliskanyurek.motodash.domain.repository.InstalledAppsRepository
import com.mertcaliskanyurek.motodash.domain.repository.MediaRepository
import com.mertcaliskanyurek.motodash.domain.repository.PermissionChecker
import com.mertcaliskanyurek.motodash.domain.repository.SettingsRepository
import com.mertcaliskanyurek.motodash.domain.repository.TelemetryRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

private val Context.motoDashDataStore: DataStore<Preferences> by preferencesDataStore(name = "motodash_settings")

@Module
@InstallIn(SingletonComponent::class)
abstract class MotoDashBindingsModule {

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(impl: DataStoreSettingsRepository): SettingsRepository

    @Binds
    @Singleton
    abstract fun bindTelemetryRepository(impl: DefaultTelemetryRepository): TelemetryRepository

    @Binds
    @Singleton
    abstract fun bindMediaRepository(impl: DefaultMediaRepository): MediaRepository

    @Binds
    @Singleton
    abstract fun bindInstalledAppsRepository(impl: PackageManagerAppsRepository): InstalledAppsRepository

    @Binds
    @Singleton
    abstract fun bindClockProvider(impl: SystemClockProvider): ClockProvider

    @Binds
    @Singleton
    abstract fun bindPermissionChecker(impl: PermissionStatusProvider): PermissionChecker
}

@Module
@InstallIn(SingletonComponent::class)
object MotoDashProvidersModule {

    @Provides
    @Singleton
    fun provideDataStore(
        @ApplicationContext context: Context
    ): DataStore<Preferences> =
        context.motoDashDataStore

    @Provides
    @Singleton
    fun provideFusedLocationClient(
        @ApplicationContext context: Context
    ): FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)

    @Provides
    @Singleton
    fun provideSensorManager(
        @ApplicationContext context: Context
    ): SensorManager? =
        context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
}
