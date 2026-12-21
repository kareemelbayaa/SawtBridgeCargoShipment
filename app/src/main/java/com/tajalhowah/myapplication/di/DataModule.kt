package com.tajalhowah.myapplication.di

import com.tajalhowah.myapplication.data.auth.InMemoryAuthRepository
import com.tajalhowah.myapplication.data.local.SessionStoreImpl
import com.tajalhowah.myapplication.data.remote.datasource.BidRemoteDataSource
import com.tajalhowah.myapplication.data.remote.datasource.InMemoryBidDataSource
import com.tajalhowah.myapplication.data.remote.datasource.InMemoryShipmentDataSource
import com.tajalhowah.myapplication.data.remote.datasource.ShipmentRemoteDataSource
import com.tajalhowah.myapplication.data.repository.BidRepositoryImpl
import com.tajalhowah.myapplication.data.repository.ShipmentRepositoryImpl
import com.tajalhowah.myapplication.domain.repository.AuthRepository
import com.tajalhowah.myapplication.domain.repository.BidRepository
import com.tajalhowah.myapplication.domain.repository.SessionStore
import com.tajalhowah.myapplication.domain.repository.ShipmentRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {

    @Binds
    @Singleton
    abstract fun bindShipmentRemoteDataSource(impl: InMemoryShipmentDataSource): ShipmentRemoteDataSource

    @Binds
    @Singleton
    abstract fun bindBidRemoteDataSource(impl: InMemoryBidDataSource): BidRemoteDataSource

    @Binds
    @Singleton
    abstract fun bindShipmentRepository(impl: ShipmentRepositoryImpl): ShipmentRepository

    @Binds
    @Singleton
    abstract fun bindBidRepository(impl: BidRepositoryImpl): BidRepository

    @Binds
    @Singleton
    abstract fun bindSessionStore(impl: SessionStoreImpl): SessionStore

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: InMemoryAuthRepository): AuthRepository
}
