package com.tarjomak.app.performance

enum class DeviceTier {
    WEAK,
    MEDIUM,
    STRONG,
}

data class PerformanceProfile(
    val tier: DeviceTier,
    val thermalHot: Boolean,
    val batterySaver: Boolean,
    val lightMode: Boolean,
    val maxOcrLongEdge: Int,
    val maxParallelJobs: Int,
    val ambientAnimationsEnabled: Boolean,
    val lowRamDevice: Boolean = false,
)

data class MemoryBudget(
    val maxImageMemCacheMb: Int,
    val maxTranslationCacheEntries: Int,
    val unloadPackAfterIdleMs: Long,
)

/** Device-tier and thermal/battery performance budgets. */
object PerformancePolicy {
    const val WEAK_RAM_MB = 3072L
    const val MEDIUM_RAM_MB = 6144L
    const val OCR_EDGE_STRONG = 2560
    const val OCR_EDGE_CONSTRAINED = 2048

    fun tierFor(totalRamMb: Long, cores: Int): DeviceTier = when {
        totalRamMb <= WEAK_RAM_MB || cores <= 4 -> DeviceTier.WEAK
        totalRamMb <= MEDIUM_RAM_MB -> DeviceTier.MEDIUM
        else -> DeviceTier.STRONG
    }

    fun memoryBudget(tier: DeviceTier): MemoryBudget = when (tier) {
        DeviceTier.WEAK -> MemoryBudget(16, 16, 60_000L)
        DeviceTier.MEDIUM -> MemoryBudget(32, 32, 120_000L)
        DeviceTier.STRONG -> MemoryBudget(64, 64, 300_000L)
    }

    fun profile(
        tier: DeviceTier,
        thermalHot: Boolean = false,
        batterySaver: Boolean = false,
        lowRamDevice: Boolean = false,
    ): PerformanceProfile {
        val light = thermalHot || batterySaver
        val constrained = tier == DeviceTier.WEAK || light || lowRamDevice
        return PerformanceProfile(
            tier = tier,
            thermalHot = thermalHot,
            batterySaver = batterySaver,
            lightMode = light || lowRamDevice,
            maxOcrLongEdge = if (constrained) OCR_EDGE_CONSTRAINED else OCR_EDGE_STRONG,
            maxParallelJobs = if (constrained) 2 else 4,
            ambientAnimationsEnabled = !constrained,
            lowRamDevice = lowRamDevice,
        )
    }
}
