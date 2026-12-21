package com.tajalhowah.myapplication.di

import com.tajalhowah.myapplication.domain.repository.AuthRepository
import com.tajalhowah.myapplication.domain.repository.BidRepository
import com.tajalhowah.myapplication.domain.repository.ShipmentRepository
import com.tajalhowah.myapplication.domain.usecase.AcceptBidUseCase
import com.tajalhowah.myapplication.domain.usecase.CancelShipmentUseCase
import com.tajalhowah.myapplication.domain.usecase.CreateShipmentUseCase
import com.tajalhowah.myapplication.domain.usecase.LoginWithPhoneUseCase
import com.tajalhowah.myapplication.domain.usecase.LogoutUseCase
import com.tajalhowah.myapplication.domain.usecase.ObserveBidsUseCase
import com.tajalhowah.myapplication.domain.usecase.ObserveMyShipmentsUseCase
import com.tajalhowah.myapplication.domain.usecase.ObserveSessionUseCase
import com.tajalhowah.myapplication.domain.usecase.ObserveShipmentUseCase
import com.tajalhowah.myapplication.domain.usecase.PlaceBidUseCase
import com.tajalhowah.myapplication.domain.usecase.RegisterUseCase
import com.tajalhowah.myapplication.domain.usecase.TrackShipmentUseCase
import com.tajalhowah.myapplication.domain.usecase.UpdateShipmentStatusUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object UseCaseModule {

    @Provides fun provideObserveShipment(r: ShipmentRepository) = ObserveShipmentUseCase(r)
    @Provides fun provideObserveMyShipments(r: ShipmentRepository) = ObserveMyShipmentsUseCase(r)
    @Provides fun provideCreateShipment(r: ShipmentRepository) = CreateShipmentUseCase(r)
    @Provides fun provideObserveBids(r: BidRepository) = ObserveBidsUseCase(r)
    @Provides fun providePlaceBid(br: BidRepository, sr: ShipmentRepository) = PlaceBidUseCase(br, sr)
    @Provides fun provideAcceptBid(sr: ShipmentRepository, br: BidRepository) = AcceptBidUseCase(sr, br)
    @Provides fun provideCancelShipment(r: ShipmentRepository) = CancelShipmentUseCase(r)
    @Provides fun provideUpdateShipmentStatus(r: ShipmentRepository) = UpdateShipmentStatusUseCase(r)
    @Provides fun provideTrackShipment(r: ShipmentRepository) = TrackShipmentUseCase(r)
    @Provides fun provideObserveSession(r: AuthRepository) = ObserveSessionUseCase(r)
    @Provides fun provideLoginWithPhone(r: AuthRepository) = LoginWithPhoneUseCase(r)
    @Provides fun provideRegister(r: AuthRepository) = RegisterUseCase(r)
    @Provides fun provideLogout(r: AuthRepository) = LogoutUseCase(r)
}
