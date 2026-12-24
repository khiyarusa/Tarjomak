package com.tarjomak.app.ui.theme

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DesignSystem2Test {
    @Test
    fun spacingAndTouchTokensFollowV2() {
        assertEquals(listOf(4, 8, 12, 16, 24, 32, 48), TarjomakSpacing.scale)
        assertEquals(48, TarjomakSpacing.MIN_TOUCH_DP)
        assertTrue(TarjomakSpacing.SCREEN_PADDING_DP in 20..24)
        assertTrue(TarjomakSpacing.CARD_RADIUS_DP in 20..28)
    }

    @Test
    fun motionTokensAndSpringsAreBounded() {
        assertEquals(80, TarjomakMotionV2.INSTANT_MS)
        assertEquals(150, TarjomakMotionV2.QUICK_MS)
        assertEquals(250, TarjomakMotionV2.STANDARD_MS)
        assertEquals(400, TarjomakMotionV2.EMPHASIZED_MS)
        assertTrue(TarjomakSprings.Standard.stiffness > 0f)
        assertTrue(TarjomakSprings.Gentle.dampingRatio in 0.5f..1f)
        assertEquals(1f, pressScaleFor(true), 0.0001f)
        assertEquals(0.97f, pressScaleFor(false), 0.0001f)
        assertEquals(1f, cardPressScaleFor(true), 0.0001f)
        assertEquals(0.99f, cardPressScaleFor(false), 0.0001f)
    }
}
