package com.tajalhowah.myapplication.ui.components

import com.tajalhowah.myapplication.domain.model.Money
import org.junit.Assert.assertEquals
import org.junit.Test

class FormattersTest {

    @Test
    fun `money formatter formats major currency using Western digits`() {
        val money = Money(150050) // 1,500.50 EGP
        val formatted = Formatters.money(money)
        assertEquals("1,500.50 EGP", formatted)
    }

    @Test
    fun `weight and distance formatters return expected strings`() {
        assertEquals("3.5 kg", Formatters.weightKg(3.5))
        assertEquals("12 km", Formatters.distanceKm(12.0))
        assertEquals("—", Formatters.weightKg(null))
        assertEquals("—", Formatters.distanceKm(null))
    }

    @Test
    fun `rating formatter outputs 1 decimal place with Western digits`() {
        assertEquals("4.8", Formatters.rating(4.82f))
        assertEquals("—", Formatters.rating(null))
    }
}
