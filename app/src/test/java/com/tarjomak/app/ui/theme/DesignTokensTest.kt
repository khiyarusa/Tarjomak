package com.tarjomak.app.ui.theme

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DesignTokensTest {
    private val palettes = listOf(
        "light" to TarjomakPalettes.Light,
        "dark" to TarjomakPalettes.Dark,
        "hc-light" to TarjomakPalettes.HighContrastLight,
        "hc-dark" to TarjomakPalettes.HighContrastDark,
    )

    @Test
    fun bodyTextContrastIsAtLeastWcagAa() {
        for ((name, p) in palettes) {
            assertTrue("$name onBackground", contrastRatio(p.onBackground, p.background) >= 4.5)
            assertTrue("$name onSurface", contrastRatio(p.onSurface, p.surface) >= 4.5)
            assertTrue("$name onPrimary", contrastRatio(p.onPrimary, p.primary) >= 4.5)
            assertTrue("$name onSecondary", contrastRatio(p.onSecondary, p.secondary) >= 4.5)
            assertTrue("$name onError", contrastRatio(p.onError, p.error) >= 4.5)
        }
    }

    @Test
    fun highContrastPalettesAreAtLeastAsStrong() {
        assertTrue(
            contrastRatio(TarjomakPalettes.HighContrastLight.onBackground, TarjomakPalettes.HighContrastLight.background) >=
                contrastRatio(TarjomakPalettes.Light.onBackground, TarjomakPalettes.Light.background),
        )
        assertTrue(
            contrastRatio(TarjomakPalettes.HighContrastDark.onBackground, TarjomakPalettes.HighContrastDark.background) >=
                contrastRatio(TarjomakPalettes.Dark.onBackground, TarjomakPalettes.Dark.background),
        )
    }

    @Test
    fun reducedMotionCapsDurationsAt120ms() {
        assertEquals(120, motionDuration(reducedMotion = true, regularMs = TarjomakMotionTokens.BUBBLE_IN_MS))
        assertEquals(80, motionDuration(reducedMotion = true, regularMs = 80))
        assertEquals(600, motionDuration(reducedMotion = false, regularMs = 600))
    }

    @Test
    fun tokensMatchOwnerAdditions() {
        assertEquals(48, TarjomakDimens.MIN_TOUCH_DP)
        assertTrue(TarjomakDimens.radiusScaleDp.all { it in 20..28 || it == 12 || it == 16 })
        assertTrue(TarjomakMotionTokens.CARD_STAGGER_MS * 20 <= TarjomakMotionTokens.CARD_MAX_TOTAL_MS)
    }
}
