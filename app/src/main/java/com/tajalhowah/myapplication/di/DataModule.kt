package com.tajalhowah.myapplication.di

import com.tajalhowah.myapplication.BuildConfig
import com.tajalhowah.myapplication.data.auth.InMemoryAuthRepository
import com.tajalhowah.myapplication.data.local.DataStoreOnboardingStore
import com.tajalhowah.myapplication.data.local.SessionStoreImpl
import com.tajalhowah.myapplication.data.location.AndroidDeviceLocationRepository
import com.tajalhowah.myapplication.data.location.AndroidGeocodingService
import com.tajalhowah.myapplication.data.location.GeocodingService
import com.tajalhowah.myapplication.data.location.OsrmRouteRepository
import com.tajalhowah.myapplication.data.notification.LocalShipmentAlertNotifier
import com.tajalhowah.myapplication.data.notification.LocalTripEventNotifier
import com.tajalhowah.myapplication.data.remote.datasource.BidRemoteDataSource
import com.tajalhowah.myapplication.data.remote.datasource.InMemoryBidDataSource
import com.tajalhowah.myapplication.data.remote.datasource.InMemoryShipmentDataSource
import com.tajalhowah.myapplication.data.remote.datasource.RetrofitBidDataSource
import com.tajalhowah.myapplication.data.remote.datasource.RetrofitShipmentDataSource
import com.tajalhowah.myapplication.data.remote.datasource.ShipmentRemoteDataSource
import com.tajalhowah.myapplication.data.repository.BidRepositoryImpl
import com.tajalhowah.myapplication.data.repository.InMemoryDriverRatingRepository
import com.tajalhowah.myapplication.data.repository.ShipmentRepositoryImpl
import com.tajalhowah.myapplication.data.repository.InMemoryWinchRepository
import com.tajalhowah.myapplication.domain.repository.AuthRepository
import com.tajalhowah.myapplication.domain.repository.BidRepository
import com.tajalhowah.myapplication.domain.repository.DeviceLocationRepository
import com.tajalhowah.myapplication.domain.repository.DriverRatingRepository
import com.tajalhowah.myapplication.domain.repository.OnboardingStore
import com.tajalhowah.myapplication.domain.repository.RouteRepository
import com.tajalhowah.myapplication.domain.repository.ShipmentAlertNotifier
import com.tajalhowah.myapplication.domain.repository.SessionStore
import com.tajalhowah.myapplication.domain.repository.ShipmentRepository
import com.tajalhowah.myapplication.domain.repository.TripEventNotifier
import com.tajalhowah.myapplication.domain.repository.WinchRepository
import dagger.Lazy
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import okhttp3.OkHttpClient

@Module
@InstallIn(SingletonComponent::class)
object DataModule {

    @Provides
    @Singleton
    fun provideShipmentRemoteDataSource(
        inMemory: Lazy<InMemoryShipmentDataSource>,
        retrofit: Lazy<RetrofitShipmentDataSource>,
    ): ShipmentRemoteDataSource {
        return if (BuildConfig.USE_DEMO_DATA) inMemory.get() else retrofit.get()
    }

    @Provides
    @Singleton
    fun provideBidRemoteDataSource(
        inMemory: Lazy<InMemoryBidDataSource>,
        retrofit: Lazy<RetrofitBidDataSource>,
    ): BidRemoteDataSource {
        return if (BuildConfig.USE_DEMO_DATA) inMemory.get() else retrofit.get()
    }

    @Provides
    @Singleton
    fun provideShipmentRepository(impl: ShipmentRepositoryImpl): ShipmentRepository = impl

    @Provides
    @Singleton
    fun provideBidRepository(impl: BidRepositoryImpl): BidRepository = impl

    @Provides
    @Singleton
    fun provideSessionStore(impl: SessionStoreImpl): SessionStore = impl

    @Provides
    @Singleton
    fun provideOnboardingStore(impl: DataStoreOnboardingStore): OnboardingStore = impl

    @Provides
    @Singleton
    fun provideAuthRepository(impl: InMemoryAuthRepository): AuthRepository = impl

    @Provides
    @Singleton
    fun provideGeocodingService(impl: AndroidGeocodingService): GeocodingService = impl

    @Provides
    @Singleton
    fun provideDeviceLocationRepository(impl: AndroidDeviceLocationRepository): DeviceLocationRepository = impl

    @Provides
    @Singleton
    fun provideRouteRepository(client: OkHttpClient): RouteRepository = OsrmRouteRepository(client)

    @Provides
    @Singleton
    fun provideShipmentAlertNotifier(impl: LocalShipmentAlertNotifier): ShipmentAlertNotifier = impl

    @Provides
    @Singleton
    fun provideTripEventNotifier(impl: LocalTripEventNotifier): TripEventNotifier = impl

    @Provides
    @Singleton
    fun provideDriverRatingRepository(impl: InMemoryDriverRatingRepository): DriverRatingRepository = impl

    @Provides
    @Singleton
    fun provideWinchRepository(impl: InMemoryWinchRepository): WinchRepository =
        if (BuildConfig.USE_DEMO_DATA) impl else impl
}
