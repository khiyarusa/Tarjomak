package com.tarjomak.app.performance

import com.tarjomak.app.translate.defaultPipelineCache

/** Pure memory-trim mapping for ActivityManager/ComponentCallbacks2 levels. */
enum class MemoryTrimAction {
    NONE,
    CLEAR_UI,
    CLEAR_CACHES,
    CLEAR_ALL,
}

object MemoryTrimPolicy {
    const val TRIM_RUNNING_LOW = 10
    const val TRIM_RUNNING_CRITICAL = 15
    const val TRIM_UI_HIDDEN = 20
    const val TRIM_BACKGROUND = 40
    const val TRIM_MODERATE = 60
    const val TRIM_COMPLETE = 80

    fun actionFor(level: Int): MemoryTrimAction = when {
        level >= TRIM_COMPLETE || level == TRIM_RUNNING_CRITICAL -> MemoryTrimAction.CLEAR_ALL
        level >= TRIM_BACKGROUND || level == TRIM_RUNNING_LOW -> MemoryTrimAction.CLEAR_CACHES
        level == TRIM_UI_HIDDEN -> MemoryTrimAction.CLEAR_UI
        else -> MemoryTrimAction.NONE
    }
}

/** Runtime memory-pressure hook; clears bounded caches only, never user data. */
object RuntimeMemory {
    @Volatile
    var trimCount: Int = 0
        private set

    @Volatile
    var lastAction: MemoryTrimAction = MemoryTrimAction.NONE
        private set

    fun onTrim(level: Int): MemoryTrimAction {
        val action = MemoryTrimPolicy.actionFor(level)
        lastAction = action
        trimCount += 1
        if (action == MemoryTrimAction.CLEAR_CACHES || action == MemoryTrimAction.CLEAR_ALL) {
            defaultPipelineCache.clear()
        }
        return action
    }
}

/** Cheapest reliable watcher budget: ContentObserver + debounce, never a polling loop. */
data class WatcherBudget(
    val debounceMs: Long,
    val minIntervalMs: Long,
    val usesContentObserver: Boolean,
    val usesPollingLoop: Boolean,
    val wakelocks: Int,
    val ambientAnimations: Boolean,
)

object WatcherPowerPolicy {
    const val DEBOUNCE_MS = 350L
    const val MIN_INTERVAL_MS = 20_000L

    fun budget(profile: PerformanceProfile): WatcherBudget = WatcherBudget(
        debounceMs = DEBOUNCE_MS,
        minIntervalMs = MIN_INTERVAL_MS,
        usesContentObserver = true,
        usesPollingLoop = false,
        wakelocks = 0,
        ambientAnimations = profile.ambientAnimationsEnabled,
    )

    /** Deterministic policy simulation for one hour of frequent screenshots (not a hardware measurement). */
    fun simulateHour(screenshotEvents: Int, profile: PerformanceProfile): SimulatedHourResult {
        val events = screenshotEvents.coerceNonNegative()
        val debounced = if (events == 0) {
            0
        } else {
            val batches = ((events * 350L) / 1_000L).coerceAtLeast(1L)
            minOf(events, batches.toInt())
        }
        val capped = minOf(debounced, (3_600_000L / MIN_INTERVAL_MS).toInt())
        return SimulatedHourResult(
            screenshotEvents = events,
            suggestionsShown = capped,
            pollingLoops = 0,
            wakelocks = 0,
            ambientAnimations = profile.ambientAnimationsEnabled,
        )
    }

    private fun Int.coerceNonNegative(): Int = if (this < 0) 0 else this
}

data class SimulatedHourResult(
    val screenshotEvents: Int,
    val suggestionsShown: Int,
    val pollingLoops: Int,
    val wakelocks: Int,
    val ambientAnimations: Boolean,
)

/** Background work discipline: constrained maintenance only, never offline network. */
enum class MaintenanceWork { PACK_DOWNLOAD, PACK_REPAIR, TEMP_CLEANUP }

data class WorkConstraints(
    val requiresNetwork: Boolean,
    val unmeteredRequired: Boolean,
    val chargingRequired: Boolean,
    val batteryNotLowRequired: Boolean,
)

object BackgroundWorkPolicy {
    fun constraints(work: MaintenanceWork, meteredAllowedByUser: Boolean = false): WorkConstraints = when (work) {
        MaintenanceWork.PACK_DOWNLOAD -> WorkConstraints(
            requiresNetwork = true,
            unmeteredRequired = !meteredAllowedByUser,
            chargingRequired = false,
            batteryNotLowRequired = true,
        )
        MaintenanceWork.PACK_REPAIR -> WorkConstraints(
            requiresNetwork = true,
            unmeteredRequired = !meteredAllowedByUser,
            chargingRequired = false,
            batteryNotLowRequired = true,
        )
        MaintenanceWork.TEMP_CLEANUP -> WorkConstraints(
            requiresNetwork = false,
            unmeteredRequired = false,
            chargingRequired = true,
            batteryNotLowRequired = true,
        )
    }
}

/** Runtime guard for the offline build: explicit, confirmed, configured calls only. */
object OfflineNetworkPolicy {
    fun allowsCall(
        offlineBuild: Boolean,
        userConfirmedOnlineAction: Boolean,
        providerConfigured: Boolean,
    ): Boolean = !offlineBuild && userConfirmedOnlineAction && providerConfigured
}

/** Explicit cold-start plan: no model load, pack scan or history decode before first frame. */
data class StartupPlan(
    val loadModelAtLaunch: Boolean,
    val scanPacksAtLaunch: Boolean,
    val decodeHistoryAtLaunch: Boolean,
    val profileInstallerEnabled: Boolean,
    val firstFrameBudgetMs: Int,
)

object StartupPolicy {
    fun plan(lowRamDevice: Boolean): StartupPlan = StartupPlan(
        loadModelAtLaunch = false,
        scanPacksAtLaunch = false,
        decodeHistoryAtLaunch = false,
        profileInstallerEnabled = true,
        firstFrameBudgetMs = if (lowRamDevice) 2_500 else 1_200,
    )
}
