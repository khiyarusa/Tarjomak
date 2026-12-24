package com.tarjomak.app.capture

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ScreenshotHealthTest {
    @Test
    fun detectsOemFamilies() {
        assertEquals(OemFamily.XIAOMI, ScreenshotHealth.detectOem("Xiaomi"))
        assertEquals(OemFamily.XIAOMI, ScreenshotHealth.detectOem("Redmi"))
        assertEquals(OemFamily.SAMSUNG, ScreenshotHealth.detectOem("samsung"))
        assertEquals(OemFamily.HUAWEI, ScreenshotHealth.detectOem("HUAWEI"))
        assertEquals(OemFamily.OTHER, ScreenshotHealth.detectOem("Google"))
        assertEquals(OemFamily.OTHER, ScreenshotHealth.detectOem(null))
        assertTrue(ScreenshotHealth.needsOemGuidance(OemFamily.XIAOMI))
        assertFalse(ScreenshotHealth.needsOemGuidance(OemFamily.OTHER))
    }

    @Test
    fun healthStateMachineIsHonestAboutFailures() {
        val base = HealthSnapshot(
            enabled = true,
            permissionGranted = true,
            serviceRunning = true,
            paused = false,
            oem = OemFamily.OTHER,
        )
        assertEquals(WatchHealth.ACTIVE, ScreenshotHealth.evaluate(base))
        assertEquals(WatchHealth.OFF, ScreenshotHealth.evaluate(base.copy(enabled = false)))
        assertEquals(WatchHealth.PERMISSION_DENIED, ScreenshotHealth.evaluate(base.copy(permissionGranted = false)))
        assertEquals(WatchHealth.SERVICE_NOT_RUNNING, ScreenshotHealth.evaluate(base.copy(serviceRunning = false)))
        assertEquals(WatchHealth.PAUSED, ScreenshotHealth.evaluate(base.copy(paused = true)))
    }

    @Test
    fun restartsWatcherOnlyWhenEnabledPermissionGrantedAndStopped() {
        assertTrue(ScreenshotHealth.shouldRestartOnAppOpen(true, true, false))
        assertFalse(ScreenshotHealth.shouldRestartOnAppOpen(false, true, false))
        assertFalse(ScreenshotHealth.shouldRestartOnAppOpen(true, false, false))
        assertFalse(ScreenshotHealth.shouldRestartOnAppOpen(true, true, true))
    }
}
