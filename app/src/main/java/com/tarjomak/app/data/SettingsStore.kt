package com.tarjomak.app.data

import android.content.Context
import com.tarjomak.app.translate.TranslationDirection
import com.tarjomak.app.ui.AppLanguage
import java.util.Locale

/**
 * Small persistence facade for app preferences. History content is never stored
 * here; only interface choices and opt-in flags.
 */
class SettingsStore(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var language: AppLanguage
        get() = AppLanguage.fromTag(prefs.getString(KEY_LANGUAGE, null)) ?: AppLanguage.EN
        set(value) = prefs.edit().putString(KEY_LANGUAGE, value.tag).apply()

    var reducedMotion: Boolean
        get() = prefs.getBoolean(KEY_REDUCED_MOTION, false)
        set(value) = prefs.edit().putBoolean(KEY_REDUCED_MOTION, value).apply()

    var onboardingDone: Boolean
        get() = prefs.getBoolean(KEY_ONBOARDING_DONE, false)
        set(value) = prefs.edit().putBoolean(KEY_ONBOARDING_DONE, value).apply()

    var direction: TranslationDirection
        get() = prefs.getString(KEY_DIRECTION, null)
            ?.let { saved -> TranslationDirection.entries.firstOrNull { it.name == saved } }
            ?: TranslationDirection.EN_FA
        set(value) = prefs.edit().putString(KEY_DIRECTION, value.name).apply()

    var historyEnabled: Boolean
        get() = prefs.getBoolean(KEY_HISTORY_ENABLED, false)
        set(value) = prefs.edit().putBoolean(KEY_HISTORY_ENABLED, value).apply()

    var saveImagesInHistory: Boolean
        get() = prefs.getBoolean(KEY_SAVE_IMAGES, false)
        set(value) = prefs.edit().putBoolean(KEY_SAVE_IMAGES, value).apply()

    var biometricLock: Boolean
        get() = prefs.getBoolean(KEY_BIOMETRIC_LOCK, false)
        set(value) = prefs.edit().putBoolean(KEY_BIOMETRIC_LOCK, value).apply()

    var suggestionEnabled: Boolean
        get() = prefs.getBoolean(KEY_SUGGESTION_ENABLED, false)
        set(value) = prefs.edit().putBoolean(KEY_SUGGESTION_ENABLED, value).apply()

    var highContrast: Boolean
        get() = prefs.getBoolean(KEY_HIGH_CONTRAST, false)
        set(value) = prefs.edit().putBoolean(KEY_HIGH_CONTRAST, value).apply()

    var respectDnd: Boolean
        get() = prefs.getBoolean(KEY_RESPECT_DND, true)
        set(value) = prefs.edit().putBoolean(KEY_RESPECT_DND, value).apply()

    var hapticsEnabled: Boolean
        get() = prefs.getBoolean(KEY_HAPTICS, false)
        set(value) = prefs.edit().putBoolean(KEY_HAPTICS, value).apply()

    var resultFontScale: Float
        get() = prefs.getFloat(KEY_RESULT_FONT_SCALE, 1f).coerceIn(0.85f, 1.35f)
        set(value) = prefs.edit().putFloat(KEY_RESULT_FONT_SCALE, value.coerceIn(0.85f, 1.35f)).apply()

    var resultSideBySide: Boolean
        get() = prefs.getBoolean(KEY_RESULT_SIDE_BY_SIDE, false)
        set(value) = prefs.edit().putBoolean(KEY_RESULT_SIDE_BY_SIDE, value).apply()

    var bubbleOverlayEnabled: Boolean
        get() = prefs.getBoolean(KEY_BUBBLE_OVERLAY, true)
        set(value) = prefs.edit().putBoolean(KEY_BUBBLE_OVERLAY, value).apply()

    var quietHoursStart: Int
        get() = prefs.getInt(KEY_QUIET_START, -1)
        set(value) = prefs.edit().putInt(KEY_QUIET_START, value).apply()

    var quietHoursEnd: Int
        get() = prefs.getInt(KEY_QUIET_END, -1)
        set(value) = prefs.edit().putInt(KEY_QUIET_END, value).apply()

    fun isPausedToday(nowMs: Long = System.currentTimeMillis()): Boolean =
        prefs.getLong(KEY_PAUSED_DAY, -1L) == nowMs / 86_400_000L

    fun pauseToday(nowMs: Long = System.currentTimeMillis()) {
        prefs.edit().putLong(KEY_PAUSED_DAY, nowMs / 86_400_000L).apply()
    }

    fun clearPauseToday() {
        prefs.edit().remove(KEY_PAUSED_DAY).apply()
    }

    fun reset() {
        prefs.edit().clear().apply()
    }

    fun initialLanguage(): AppLanguage {
        val saved = prefs.getString(KEY_LANGUAGE, null)
        if (saved != null) {
            return AppLanguage.fromTag(saved) ?: AppLanguage.EN
        }
        return AppLanguage.initialForSystem(Locale.getDefault().language)
    }

    private companion object {
        const val PREFS_NAME = "tarjomak_settings"
        const val KEY_LANGUAGE = "ui_language"
        const val KEY_REDUCED_MOTION = "reduced_motion"
        const val KEY_ONBOARDING_DONE = "onboarding_done"
        const val KEY_DIRECTION = "translation_direction"
        const val KEY_HISTORY_ENABLED = "history_enabled"
        const val KEY_SAVE_IMAGES = "save_images_in_history"
        const val KEY_BIOMETRIC_LOCK = "biometric_lock"
        const val KEY_SUGGESTION_ENABLED = "suggestion_enabled"
        const val KEY_HIGH_CONTRAST = "high_contrast"
        const val KEY_RESPECT_DND = "respect_dnd"
        const val KEY_HAPTICS = "haptics_enabled"
        const val KEY_RESULT_FONT_SCALE = "result_font_scale"
        const val KEY_RESULT_SIDE_BY_SIDE = "result_side_by_side"
        const val KEY_BUBBLE_OVERLAY = "bubble_overlay_enabled"
        const val KEY_QUIET_START = "quiet_hours_start"
        const val KEY_QUIET_END = "quiet_hours_end"
        const val KEY_PAUSED_DAY = "paused_day_epoch"
    }
}
