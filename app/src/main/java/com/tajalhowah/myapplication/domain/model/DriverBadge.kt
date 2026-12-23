package com.tajalhowah.myapplication.domain.model

enum class DriverBadgeTier {
    NONE,
    VERIFIED,
    CERTIFIED,
}

object DriverBadgeEvaluator {

    fun evaluate(
        isKycApproved: Boolean,
        rating: Float?,
        completedShipments: Int,
        recentCancellationRate: Float = 0f,
    ): DriverBadgeTier {
        if (!isKycApproved) return DriverBadgeTier.NONE
        if (
            (rating ?: 0f) >= 4.5f &&
            completedShipments >= 10 &&
            recentCancellationRate < 0.10f
        ) return DriverBadgeTier.CERTIFIED
        return DriverBadgeTier.VERIFIED
    }
}
