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
    }
}
