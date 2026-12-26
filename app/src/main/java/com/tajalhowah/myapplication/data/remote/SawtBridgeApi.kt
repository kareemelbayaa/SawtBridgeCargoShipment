package com.tajalhowah.myapplication.data.remote

import com.tajalhowah.myapplication.data.remote.dto.AcceptBidRequest
import com.tajalhowah.myapplication.data.remote.dto.BidDto
import com.tajalhowah.myapplication.data.remote.dto.CancelShipmentRequest
import com.tajalhowah.myapplication.data.remote.dto.ShipmentDto
import com.tajalhowah.myapplication.data.remote.dto.UpdateDriverLocationRequest
import com.tajalhowah.myapplication.data.remote.dto.UpdateShipmentStatusRequest
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface SawtBridgeApi {

    @GET("shipments/{id}")
    suspend fun getShipment(@Path("id") id: String): ShipmentDto

    @GET("shipments")
    suspend fun getShipments(
        @Query("customer_id") customerId: String? = null,
        @Query("status") status: String? = null,
        @Query("driver_id") driverId: String? = null,
    ): List<ShipmentDto>

    @POST("shipments")
    suspend fun createShipment(@Body shipment: ShipmentDto): ShipmentDto

    @POST("shipments/{id}/status")
    suspend fun updateShipmentStatus(
        @Path("id") id: String,
        @Body request: UpdateShipmentStatusRequest,
    ): ShipmentDto

    @POST("shipments/{id}/cancel")
    suspend fun cancelShipment(
        @Path("id") id: String,
        @Body request: CancelShipmentRequest,
    ): ShipmentDto

    @POST("shipments/{id}/accept-bid")
    suspend fun acceptBid(
        @Path("id") id: String,
        @Body request: AcceptBidRequest,
    ): ShipmentDto

    @POST("shipments/{id}/driver-location")
    suspend fun updateDriverLocation(
        @Path("id") id: String,
        @Body request: UpdateDriverLocationRequest,
    ): ShipmentDto

    @POST("shipments/{id}/complete")
    suspend fun completeShipment(@Path("id") id: String): ShipmentDto

    @GET("shipments/{shipmentId}/bids")
    suspend fun getBidsForShipment(@Path("shipmentId") shipmentId: String): List<BidDto>

    @GET("bids/{id}")
    suspend fun getBid(@Path("id") id: String): BidDto

    @POST("bids")
    suspend fun placeBid(@Body bid: BidDto): BidDto

    @POST("bids/{id}/withdraw")
    suspend fun withdrawBid(@Path("id") id: String): BidDto

    @POST("bids/{id}/reject")
    suspend fun rejectBid(@Path("id") id: String): BidDto
}
