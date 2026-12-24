package com.tarjomak.app.ui.accessibility

import kotlin.math.roundToInt

object AccessibilityPolicy {
    const val MIN_TOUCH_DP = 48
    const val MAX_FONT_SCALE = 2.0f
    const val REDUCED_MOTION_MAX_MS = 120

    fun clampFontScale(scale: Float): Float {
        if (!scale.isFinite()) return 1f
        return scale.coerceIn(1f, MAX_FONT_SCALE)
    }

    fun confidencePercent(confidence: Float): Int {
        if (!confidence.isFinite()) return 0
        return (confidence.coerceIn(0f, 1f) * 100f).roundToInt()
    }

    fun motionDuration(regularMs: Int, reducedMotion: Boolean): Int =
        if (reducedMotion) minOf(regularMs, REDUCED_MOTION_MAX_MS) else regularMs

    fun blockingDescription(original: String, translated: String, confidencePercent: Int): String =
        "Original: $original. Translation: $translated. Confidence: $confidencePercent percent."

    fun readingOrder(items: List<String>): List<String> = items.toList()
}
