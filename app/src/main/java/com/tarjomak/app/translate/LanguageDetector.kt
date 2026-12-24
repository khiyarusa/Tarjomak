package com.tarjomak.app.translate

enum class DetectedLanguage {
    FA,
    EN,
    RU,
}

data class ScriptCounts(val persian: Int, val cyrillic: Int, val latin: Int)

/** Lightweight script-ratio language detection for text mode. */
object LanguageDetector {
    fun counts(text: String): ScriptCounts {
        var persian = 0
        var cyrillic = 0
        var latin = 0
        for (ch in text) {
            when {
                ch in '\u0600'..'\u06FF' -> persian += 1
                ch in '\u0400'..'\u04FF' -> cyrillic += 1
                ch.isLetter() && ch.code < 128 -> latin += 1
            }
        }
        return ScriptCounts(persian, cyrillic, latin)
    }

    fun detect(text: String): DetectedLanguage {
        val counts = counts(text)
        return when {
            counts.persian == 0 && counts.cyrillic == 0 && counts.latin == 0 -> DetectedLanguage.EN
            counts.persian >= counts.cyrillic && counts.persian >= counts.latin -> DetectedLanguage.FA
            counts.cyrillic >= counts.latin -> DetectedLanguage.RU
            else -> DetectedLanguage.EN
        }
    }

    fun alignDirection(current: TranslationDirection, detected: DetectedLanguage): TranslationDirection {
        return when (detected) {
            DetectedLanguage.FA -> if (current == TranslationDirection.EN_FA) TranslationDirection.FA_EN else current
            DetectedLanguage.EN -> if (current == TranslationDirection.FA_EN) TranslationDirection.EN_FA else current
            DetectedLanguage.RU -> current
        }
    }

    fun isSupportedInDemo(direction: TranslationDirection): Boolean =
        direction == TranslationDirection.EN_FA || direction == TranslationDirection.FA_EN
}
