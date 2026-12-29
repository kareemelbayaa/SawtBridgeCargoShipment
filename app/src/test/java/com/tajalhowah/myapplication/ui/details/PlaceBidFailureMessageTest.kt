package com.tajalhowah.myapplication.ui.details

import com.tajalhowah.myapplication.R
import org.junit.Assert.assertEquals
import org.junit.Test

class PlaceBidFailureMessageTest {
    @Test
    fun activeShipmentFailureUsesSpecificLocalizedMessage() {
        assertEquals(
            R.string.error_driver_has_active_shipment,
            placeBidFailureMessage(IllegalStateException("Driver already has an active shipment")),
        )
    }

    @Test
    fun otherFailuresKeepGenericBidError() {
        assertEquals(
            R.string.error_place_bid,
            placeBidFailureMessage(IllegalStateException("network unavailable")),
        )
    }
}
