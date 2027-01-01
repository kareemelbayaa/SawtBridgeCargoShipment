package com.tajalhowah.myapplication.data.auth

import com.tajalhowah.myapplication.domain.model.UserRole
import com.tajalhowah.myapplication.domain.model.VehicleType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class DemoAccountsTest {

    @Test
    fun `winch demo driver is seeded with expected credentials and vehicle type`() {
        val winchAccount = DemoAccounts.seeds(now = 1L)
            .firstOrNull { it.phone == "01000000003" }

        assertNotNull(winchAccount)
        assertEquals("123456", winchAccount!!.password)
        assertEquals("driver-winch-demo", winchAccount.user.id)
        assertEquals(UserRole.DRIVER, winchAccount.user.role)
        assertEquals(VehicleType.WINCH, winchAccount.driverProfile?.vehicleType)
        assertEquals("driver-winch-demo", winchAccount.driverProfile?.userId)
    }

    @Test
    fun `existing demo accounts remain unchanged`() {
        val seeds = DemoAccounts.seeds(now = 1L)

        val customer = seeds.firstOrNull { it.phone == "01000000001" }
        val driver = seeds.firstOrNull { it.phone == "01000000002" }

        assertNotNull(customer)
        assertEquals("cust-demo", customer!!.user.id)
        assertEquals(UserRole.CUSTOMER, customer.user.role)
        assertNull(customer.driverProfile)

        assertNotNull(driver)
        assertEquals("driver-demo", driver!!.user.id)
        assertEquals("123456", driver.password)
        assertNotNull(driver.driverProfile)
        assertEquals(VehicleType.BOX_TRUCK, driver.driverProfile?.vehicleType)
    }
}
