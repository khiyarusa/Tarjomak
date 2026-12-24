package com.tarjomak.app.capture

import org.junit.Assert.assertEquals
import org.junit.Test

class SuggestionPolicyTest {
    private fun base(nowMs: Long = 100_000L) = SuggestionPolicyConfig(
        enabled = true,
        ownAppForeground = false,
        pausedToday = false,
        nowMs = nowMs,
    )

    @Test
    fun suppressionReasonsAreOrderedAndHonest() {
        assertEquals(
            SuggestionDecision.Suppress(SuppressReason.DISABLED),
            SuggestionPolicy.decide(base().copy(enabled = false)),
        )
        assertEquals(
            SuggestionDecision.Suppress(SuppressReason.OWN_APP_FOREGROUND),
            SuggestionPolicy.decide(base().copy(ownAppForeground = true)),
        )
        assertEquals(
            SuggestionDecision.Suppress(SuppressReason.PAUSED_TODAY),
            SuggestionPolicy.decide(base().copy(pausedToday = true)),
        )
        assertEquals(
            SuggestionDecision.Suppress(SuppressReason.FREQUENCY_CAP),
            SuggestionPolicy.decide(base(nowMs = 125_000L).copy(lastSuggestionAtMs = 110_000L)),
        )
        assertEquals(
            SuggestionDecision.Show,
            SuggestionPolicy.decide(base(nowMs = 131_000L).copy(lastSuggestionAtMs = 110_000L)),
        )
    }

    @Test
    fun quietHoursHandleWrapAroundMidnight() {
        val night = base().copy(quietHoursStart = 22, quietHoursEnd = 7, currentHour = 23)
        assertEquals(SuggestionDecision.Suppress(SuppressReason.QUIET_HOURS), SuggestionPolicy.decide(night))
        assertEquals(
            SuggestionDecision.Suppress(SuppressReason.QUIET_HOURS),
            SuggestionPolicy.decide(night.copy(currentHour = 3)),
        )
        assertEquals(SuggestionDecision.Show, SuggestionPolicy.decide(night.copy(currentHour = 12)))
        val day = base().copy(quietHoursStart = 13, quietHoursEnd = 15, currentHour = 14)
        assertEquals(SuggestionDecision.Suppress(SuppressReason.QUIET_HOURS), SuggestionPolicy.decide(day))
        assertEquals(SuggestionDecision.Show, SuggestionPolicy.decide(day.copy(currentHour = 15)))
        assertEquals(SuggestionDecision.Show, SuggestionPolicy.decide(day.copy(quietHoursStart = -1)))
    }

    @Test
    fun dndAndFocusModeSuppressSuggestions() {
        assertEquals(
            SuggestionDecision.Suppress(SuppressReason.DND),
            SuggestionPolicy.decide(base().copy(dndActive = true)),
        )
        assertEquals(
            SuggestionChannel.NONE,
            SuggestionPolicy.channel(base().copy(dndActive = true)),
        )
    }

    @Test
    fun overlayDeniedFallsBackToNotification() {
        assertEquals(SuggestionChannel.BUBBLE, SuggestionPolicy.channel(base()))
        assertEquals(
            SuggestionChannel.NOTIFICATION,
            SuggestionPolicy.channel(base().copy(overlayPermission = false)),
        )
        assertEquals(
            SuggestionChannel.NOTIFICATION,
            SuggestionPolicy.channel(base().copy(bubbleEnabled = false)),
        )
        assertEquals(
            SuggestionChannel.NONE,
            SuggestionPolicy.channel(base().copy(enabled = false)),
        )
    }
}
