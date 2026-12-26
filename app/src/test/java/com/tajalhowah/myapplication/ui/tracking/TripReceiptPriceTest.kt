package com.tajalhowah.myapplication.ui.tracking

import com.tajalhowah.myapplication.domain.model.Money
import org.junit.Assert.assertEquals
import org.junit.Test

class TripReceiptPriceTest {

    @Test
    fun `receipt formats EGP with Western digits and agreed amount`() {
        assertEquals("1,250.50 EGP", formatReceiptPrice(Money(125_050)))
    }

    @Test
    fun `receipt uses a whole number when amount has no minor units`() {
        assertEquals("1,250 EGP", formatReceiptPrice(Money(125_000)))
    }
}
