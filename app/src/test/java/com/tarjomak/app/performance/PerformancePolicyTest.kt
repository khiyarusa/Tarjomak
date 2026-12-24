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

    @Test
    fun androidGoLowRamModeReducesAnimationAndCaches() {
        val go = PerformancePolicy.profile(DeviceTier.STRONG, lowRamDevice = true)
        assertTrue(go.lowRamDevice)
        assertTrue(go.lightMode)
        assertFalse(go.ambientAnimationsEnabled)
        assertEquals(2048, go.maxOcrLongEdge)
        assertEquals(2, go.maxParallelJobs)
        val startup = StartupPolicy.plan(lowRamDevice = true)
        assertFalse(startup.loadModelAtLaunch)
        assertFalse(startup.scanPacksAtLaunch)
        assertFalse(startup.decodeHistoryAtLaunch)
        assertTrue(startup.profileInstallerEnabled)
        assertEquals(2500, startup.firstFrameBudgetMs)
        assertEquals(1200, StartupPolicy.plan(lowRamDevice = false).firstFrameBudgetMs)
    }

    @Test
    fun memoryTrimLevelsAreBoundedAndClearOnlyCaches() {
        assertEquals(MemoryTrimAction.NONE, MemoryTrimPolicy.actionFor(0))
        assertEquals(MemoryTrimAction.CLEAR_UI, MemoryTrimPolicy.actionFor(MemoryTrimPolicy.TRIM_UI_HIDDEN))
        assertEquals(MemoryTrimAction.CLEAR_CACHES, MemoryTrimPolicy.actionFor(MemoryTrimPolicy.TRIM_BACKGROUND))
        assertEquals(MemoryTrimAction.CLEAR_CACHES, MemoryTrimPolicy.actionFor(MemoryTrimPolicy.TRIM_RUNNING_LOW))
        assertEquals(MemoryTrimAction.CLEAR_ALL, MemoryTrimPolicy.actionFor(MemoryTrimPolicy.TRIM_COMPLETE))
        assertEquals(MemoryTrimAction.CLEAR_ALL, MemoryTrimPolicy.actionFor(MemoryTrimPolicy.TRIM_RUNNING_CRITICAL))
        val before = RuntimeMemory.trimCount
        assertEquals(MemoryTrimAction.CLEAR_CACHES, RuntimeMemory.onTrim(MemoryTrimPolicy.TRIM_MODERATE))
        assertEquals(before + 1, RuntimeMemory.trimCount)
    }

    @Test
    fun watcherUsesContentObserverDebounceNoPollingAndCap() {
        val profile = PerformancePolicy.profile(DeviceTier.WEAK)
        val budget = WatcherPowerPolicy.budget(profile)
        assertTrue(budget.usesContentObserver)
        assertFalse(budget.usesPollingLoop)
        assertEquals(0, budget.wakelocks)
        assertEquals(350L, budget.debounceMs)
        assertEquals(20_000L, budget.minIntervalMs)
        assertFalse(budget.ambientAnimations)
        val hour = WatcherPowerPolicy.simulateHour(3_600, profile)
        assertEquals(180, hour.suggestionsShown)
        assertEquals(0, hour.pollingLoops)
        assertEquals(0, hour.wakelocks)
        val quiet = WatcherPowerPolicy.simulateHour(-5, profile)
        assertEquals(0, quiet.suggestionsShown)
        val normal = WatcherPowerPolicy.simulateHour(1, PerformancePolicy.profile(DeviceTier.STRONG))
        assertEquals(1, normal.suggestionsShown)
    }

    @Test
    fun backgroundWorkAndOfflineNetworkAreConstrained() {
        val pack = BackgroundWorkPolicy.constraints(MaintenanceWork.PACK_DOWNLOAD)
        assertTrue(pack.requiresNetwork)
        assertTrue(pack.unmeteredRequired)
        assertTrue(pack.batteryNotLowRequired)
        assertFalse(pack.chargingRequired)
        val consented = BackgroundWorkPolicy.constraints(MaintenanceWork.PACK_DOWNLOAD, meteredAllowedByUser = true)
        assertFalse(consented.unmeteredRequired)
        val clean = BackgroundWorkPolicy.constraints(MaintenanceWork.TEMP_CLEANUP)
        assertFalse(clean.requiresNetwork)
        assertTrue(clean.chargingRequired)
        assertFalse(OfflineNetworkPolicy.allowsCall(true, true, true))
        assertFalse(OfflineNetworkPolicy.allowsCall(false, false, true))
        assertFalse(OfflineNetworkPolicy.allowsCall(false, true, false))
        assertTrue(OfflineNetworkPolicy.allowsCall(false, true, true))
    }
}
