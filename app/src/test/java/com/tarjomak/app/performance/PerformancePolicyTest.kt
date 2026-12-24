package com.tarjomak.app.performance

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PerformancePolicyTest {
    @Test
    fun tiersFollowRamAndCoreBudgets() {
        assertEquals(DeviceTier.WEAK, PerformancePolicy.tierFor(3072, 8))
        assertEquals(DeviceTier.WEAK, PerformancePolicy.tierFor(8192, 4))
        assertEquals(DeviceTier.MEDIUM, PerformancePolicy.tierFor(6144, 8))
        assertEquals(DeviceTier.STRONG, PerformancePolicy.tierFor(12288, 8))
    }

    @Test
    fun weakDeviceMemoryBudgetIsStrict() {
        val weak = PerformancePolicy.memoryBudget(DeviceTier.WEAK)
        val medium = PerformancePolicy.memoryBudget(DeviceTier.MEDIUM)
        val strong = PerformancePolicy.memoryBudget(DeviceTier.STRONG)
        assertTrue(weak.maxImageMemCacheMb < medium.maxImageMemCacheMb)
        assertTrue(weak.maxTranslationCacheEntries <= 16)
        assertTrue(weak.unloadPackAfterIdleMs < medium.unloadPackAfterIdleMs)
        assertTrue(strong.maxTranslationCacheEntries >= 64)
    }

    @Test
    fun thermalOrBatterySaverEntersLightMode() {
        val normal = PerformancePolicy.profile(DeviceTier.STRONG)
        assertEquals(2560, normal.maxOcrLongEdge)
        assertEquals(4, normal.maxParallelJobs)
        assertTrue(normal.ambientAnimationsEnabled)
        assertFalse(normal.lightMode)

        val hot = PerformancePolicy.profile(DeviceTier.STRONG, thermalHot = true)
        assertTrue(hot.lightMode)
        assertEquals(2048, hot.maxOcrLongEdge)
        assertEquals(2, hot.maxParallelJobs)
        assertFalse(hot.ambientAnimationsEnabled)

        val saver = PerformancePolicy.profile(DeviceTier.MEDIUM, batterySaver = true)
        assertTrue(saver.lightMode)
        assertFalse(saver.ambientAnimationsEnabled)

        val weak = PerformancePolicy.profile(DeviceTier.WEAK)
        assertEquals(2048, weak.maxOcrLongEdge)
        assertFalse(weak.ambientAnimationsEnabled)
    }
}
