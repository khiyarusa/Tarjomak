package com.tarjomak.app.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CoreContractTest {
    @Test
    fun fakeBridgeMirrorsRustContract() {
        val bridge: CoreBridge = FakeCoreBridge()
        assertEquals(CoreContract.VERSION, bridge.contractVersion)
        assertEquals("Hello, Amin, from Tarjomak core", bridge.hello("Amin"))
        assertEquals("Hello from Tarjomak core", bridge.hello("  "))
        assertTrue(bridge.isContractCompatible(1))
        assertFalse(bridge.isContractCompatible(2))
    }
}
