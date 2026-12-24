package com.tarjomak.app.ui.theme

/**
 * Pure-Kotlin design tokens (0xAARRGGBB) so contrast and motion rules can be
 * verified in fast JVM unit tests without loading Android or Compose.
 */
data class TarjomakPalette(
    val primary: Long,
    val onPrimary: Long,
    val secondary: Long,
    val onSecondary: Long,
    val background: Long,
    val onBackground: Long,
    val surface: Long,
    val onSurface: Long,
    val surfaceVariant: Long,
    val onSurfaceVariant: Long,
    val error: Long,
    val onError: Long,
    val outline: Long,
    val success: Long,
)

object TarjomakPalettes {
    val Light = TarjomakPalette(
        primary = 0xFF00695C,
        onPrimary = 0xFFFFFFFF,
        secondary = 0xFFA85B16,
        onSecondary = 0xFFFFFFFF,
        background = 0xFFFFFBF4,
        onBackground = 0xFF1B2422,
        surface = 0xFFFFFFFF,
        onSurface = 0xFF17201E,
        surfaceVariant = 0xFFE3EFEC,
        onSurfaceVariant = 0xFF3F4D49,
        error = 0xFFB3261E,
        onError = 0xFFFFFFFF,
        outline = 0xFF6F7C78,
        success = 0xFF2E7D32,
    )

    val Dark = TarjomakPalette(
        primary = 0xFF6FD8C6,
        onPrimary = 0xFF00382F,
        secondary = 0xFFFFB86B,
        onSecondary = 0xFF3D2200,
        background = 0xFF0E1715,
        onBackground = 0xFFE2F1ED,
        surface = 0xFF15211E,
        onSurface = 0xFFE2F1ED,
        surfaceVariant = 0xFF263632,
        onSurfaceVariant = 0xFFC1D2CE,
        error = 0xFFFFB4AB,
        onError = 0xFF690005,
        outline = 0xFF8B9C98,
        success = 0xFF8EDB92,
    )

    val HighContrastLight = Light.copy(
        primary = 0xFF00463D,
        onPrimary = 0xFFFFFFFF,
        background = 0xFFFFFFFF,
        onBackground = 0xFF000000,
        onSurface = 0xFF000000,
        onSurfaceVariant = 0xFF1F2A27,
        outline = 0xFF37423F,
    )

    val HighContrastDark = Dark.copy(
        primary = 0xFF9BF7E5,
        onPrimary = 0xFF000000,
        background = 0xFF000000,
        onBackground = 0xFFFFFFFF,
        onSurface = 0xFFFFFFFF,
        onSurfaceVariant = 0xFFE8F5F1,
        outline = 0xFFCBD9D5,
    )
}

object TarjomakMotionTokens {
    const val PRESS_MS = 180
    const val BUBBLE_IN_MS = 350
    const val CARD_STAGGER_MS = 30
    const val CARD_MAX_TOTAL_MS = 600
    const val DIRECTION_FLIP_MS = 300
    const val SUCCESS_MS = 400
    const val ERROR_SHAKE_MS = 300
    const val TAB_SWITCH_MS = 280
    const val REDUCED_MOTION_MS = 120
    const val AMBIENT_PERIOD_MS = 9000
}

/** Spacing scale (dp) mandated by v2 design system. */
object TarjomakSpacing {
    val scale = listOf(4, 8, 12, 16, 24, 32, 48)
    const val SCREEN_PADDING_DP = 24
    const val SECTION_GAP_DP = 24
    const val MIN_TOUCH_DP = 48
    const val CARD_RADIUS_DP = 24
}

/** v2 motion tokens: 80/150/250/400ms with spring presets. */
object TarjomakMotionV2 {
    const val INSTANT_MS = 80
    const val QUICK_MS = 150
    const val STANDARD_MS = 250
    const val EMPHASIZED_MS = 400
    const val PRESS_SCALE = 0.97f
    const val CARD_PRESS_SCALE = 0.99f
}

data class SpringPreset(val stiffness: Float, val dampingRatio: Float)

object TarjomakSprings {
    val Standard = SpringPreset(stiffness = 380f, dampingRatio = 0.78f)
    val Emphasized = SpringPreset(stiffness = 300f, dampingRatio = 0.68f)
    val Gentle = SpringPreset(stiffness = 180f, dampingRatio = 0.9f)
}

fun pressScaleFor(reducedMotion: Boolean): Float =
    if (reducedMotion) 1f else TarjomakMotionV2.PRESS_SCALE

fun cardPressScaleFor(reducedMotion: Boolean): Float =
    if (reducedMotion) 1f else TarjomakMotionV2.CARD_PRESS_SCALE

object TarjomakDimens {
    const val MIN_TOUCH_DP = 48
    const val CARD_CORNER_DP = 24
    const val SHEET_CORNER_DP = 28
    const val BUBBLE_CORNER_DP = 22

    val radiusScaleDp: List<Int> = listOf(12, 16, 20, 24, 28)
}

/** WCAG relative luminance for an sRGB 0xAARRGGBB color. */
fun relativeLuminance(argb: Long): Double {
    val r = channel((argb shr 16) and 0xFF)
    val g = channel((argb shr 8) and 0xFF)
    val b = channel(argb and 0xFF)
    return 0.2126 * r + 0.7152 * g + 0.0722 * b
}

private fun channel(value: Long): Double {
    val s = value / 255.0
    return if (s <= 0.03928) s / 12.92 else Math.pow((s + 0.055) / 1.055, 2.4)
}

/** WCAG contrast ratio between two opaque colors, always >= 1.0. */
fun contrastRatio(foreground: Long, background: Long): Double {
    val a = relativeLuminance(foreground)
    val b = relativeLuminance(background)
    val lighter = maxOf(a, b)
    val darker = minOf(a, b)
    return (lighter + 0.05) / (darker + 0.05)
}

fun motionDuration(reducedMotion: Boolean, regularMs: Int): Int =
    if (reducedMotion) minOf(regularMs, TarjomakMotionTokens.REDUCED_MOTION_MS) else regularMs
