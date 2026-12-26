package com.tajalhowah.myapplication.domain.model

data class DriverRating(
    val shipmentId: String,
    val reviewerId: String,
    val driverId: String,
    val stars: Int,
    val tags: Set<DriverRatingTag>,
    val note: String?,
    val createdAtEpochMs: Long,
) {
    init {
        require(shipmentId.isNotBlank()) { "Shipment id must not be blank" }
        require(reviewerId.isNotBlank()) { "Reviewer id must not be blank" }
        require(driverId.isNotBlank()) { "Driver id must not be blank" }
        require(stars in 1..5) { "Rating must be in [1,5]: $stars" }
        require(note == null || note.length <= 500) { "Rating note must not exceed 500 characters" }
    }
}

enum class DriverRatingTag {
    ON_TIME,
    CAREFUL_CARGO,
    FAIR_PRICE,
    POLITE,
}
