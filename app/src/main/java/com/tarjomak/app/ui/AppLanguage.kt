package com.tarjomak.app.ui

import androidx.annotation.StringRes
import com.tarjomak.app.R
import java.util.Locale

enum class AppLanguage(val tag: String, val isRtl: Boolean, @StringRes val labelRes: Int) {
    FA("fa", true, R.string.settings_language_fa),
    RU("ru", false, R.string.settings_language_ru),
    EN("en", false, R.string.settings_language_en),
    ;

    companion object {
        fun fromTag(tag: String?): AppLanguage? {
            val language = tag?.trim()?.lowercase(Locale.ROOT)?.substringBefore('-')?.substringBefore('_')
            return entries.firstOrNull { it.tag == language }
        }

        fun initialForSystem(systemTag: String?): AppLanguage = fromTag(systemTag) ?: EN

        fun localeFor(language: AppLanguage): Locale = Locale.forLanguageTag(language.tag)
    }
}
