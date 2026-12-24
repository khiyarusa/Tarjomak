package com.tarjomak.app.ui.accessibility

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AccessibilityPolicyTest {
    @Test
    fun fontScaleAndTouchTargetsAreBounded() {
        assertEquals(48, AccessibilityPolicy.MIN_TOUCH_DP)
        assertEquals(1f, AccessibilityPolicy.clampFontScale(0.5f), 0.0001f)
        assertEquals(1.5f, AccessibilityPolicy.clampFontScale(1.5f), 0.0001f)
        assertEquals(2f, AccessibilityPolicy.clampFontScale(3f), 0.0001f)
        assertEquals(1f, AccessibilityPolicy.clampFontScale(Float.NaN), 0.0001f)
    }

    @Test
    fun confidenceAndMotionAreClamped() {
        assertEquals(0, AccessibilityPolicy.confidencePercent(Float.NaN))
        assertEquals(93, AccessibilityPolicy.confidencePercent(0.934f))
        assertEquals(100, AccessibilityPolicy.confidencePercent(2f))
        assertEquals(120, AccessibilityPolicy.motionDuration(350, reducedMotion = true))
        assertEquals(60, AccessibilityPolicy.motionDuration(60, reducedMotion = true))
        assertEquals(350, AccessibilityPolicy.motionDuration(350, reducedMotion = false))
    }

    @Test
    fun talkBackDescriptionIncludesOriginalTranslationAndConfidence() {
        val description = AccessibilityPolicy.blockingDescription("Hello", "سلام", 95)
        assertTrue(description.contains("Hello"))
        assertTrue(description.contains("سلام"))
        assertTrue(description.contains("95"))
        val ordered = AccessibilityPolicy.readingOrder(listOf("Title", "Body", "Button"))
        assertEquals(listOf("Title", "Body", "Button"), ordered)
    }
}
