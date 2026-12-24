package com.tarjomak.app.capture

data class SuggestionPolicyConfig(
    val enabled: Boolean,
    val ownAppForeground: Boolean,
    val pausedToday: Boolean,
    val quietHoursStart: Int = -1,
    val quietHoursEnd: Int = -1,
    val currentHour: Int = 0,
    val lastSuggestionAtMs: Long? = null,
    val nowMs: Long,
    val minIntervalMs: Long = 20_000L,
    val overlayPermission: Boolean = true,
    val bubbleEnabled: Boolean = true,
    val dndActive: Boolean = false,
)

sealed interface SuggestionDecision {
    data object Show : SuggestionDecision
    data class Suppress(val reason: SuppressReason) : SuggestionDecision
}

enum class SuppressReason {
    DISABLED,
    OWN_APP_FOREGROUND,
    PAUSED_TODAY,
    QUIET_HOURS,
    FREQUENCY_CAP,
    DND,
}

enum class SuggestionChannel {
    BUBBLE,
    NOTIFICATION,
    NONE,
}

object SuggestionPolicy {
    fun decide(config: SuggestionPolicyConfig): SuggestionDecision {
        if (!config.enabled) return SuggestionDecision.Suppress(SuppressReason.DISABLED)
        if (config.ownAppForeground) return SuggestionDecision.Suppress(SuppressReason.OWN_APP_FOREGROUND)
        if (config.pausedToday) return SuggestionDecision.Suppress(SuppressReason.PAUSED_TODAY)
        if (config.dndActive) return SuggestionDecision.Suppress(SuppressReason.DND)
        if (isQuietHour(config)) return SuggestionDecision.Suppress(SuppressReason.QUIET_HOURS)
        val last = config.lastSuggestionAtMs
        if (last != null && config.nowMs - last < config.minIntervalMs) {
            return SuggestionDecision.Suppress(SuppressReason.FREQUENCY_CAP)
        }
        return SuggestionDecision.Show
    }

    fun channel(config: SuggestionPolicyConfig): SuggestionChannel {
        return when (decide(config)) {
            is SuggestionDecision.Suppress -> SuggestionChannel.NONE
            SuggestionDecision.Show -> if (config.overlayPermission && config.bubbleEnabled) {
                SuggestionChannel.BUBBLE
            } else {
                SuggestionChannel.NOTIFICATION
            }
        }
    }

    private fun isQuietHour(config: SuggestionPolicyConfig): Boolean {
        val start = config.quietHoursStart
        val end = config.quietHoursEnd
        if (start !in 0..23 || end !in 0..23 || start == end) return false
        val hour = config.currentHour.coerceIn(0, 23)
        return if (start < end) {
            hour in start until end
        } else {
            hour >= start || hour < end
        }
    }
}
