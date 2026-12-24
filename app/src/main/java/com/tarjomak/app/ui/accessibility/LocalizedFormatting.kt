package com.tarjomak.app.ui.accessibility

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Pure locale-aware formatting for numbers, dates and per-block bidi direction. */
enum class BidiDirection { RTL, LTR }

object LocalizedFormatting {
    fun localeFor(languageTag: String): Locale = when (languageTag.substringBefore('-').lowercase()) {
        "fa" -> Locale("fa", "IR")
        "ru" -> Locale("ru", "RU")
        else -> Locale.US
    }

    fun localizeDigits(text: String, languageTag: String): String {
        if (!languageTag.lowercase().startsWith("fa")) return text
        return buildString(text.length) {
            for (ch in text) {
                when (ch) {
                    in '0'..'9' -> append((0x06F0 + (ch - '0')).toChar())
                    in '\u0660'..'\u0669' -> append((0x06F0 + (ch - '\u0660')).toChar())
                    else -> append(ch)
                }
            }
        }
    }

    fun formatNumber(value: Long, languageTag: String): String {
        val formatter = NumberFormat.getIntegerInstance(localeFor(languageTag))
        formatter.isGroupingUsed = true
        return localizeDigits(formatter.format(value), languageTag)
    }

    fun formatDate(timestampMs: Long, languageTag: String): String {
        val base = languageTag.substringBefore('-').lowercase()
        val pattern = when (base) {
            "fa" -> "yyyy/MM/dd"
            "ru" -> "dd.MM.yyyy"
            else -> "MMM d, yyyy"
        }
        val formatted = SimpleDateFormat(pattern, localeFor(languageTag)).format(Date(timestampMs))
        return localizeDigits(formatted, languageTag)
    }

    fun directionForLanguage(languageTag: String): BidiDirection =
        if (languageTag.substringBefore('-').lowercase() in setOf("fa", "ar", "he", "ur")) {
            BidiDirection.RTL
        } else {
            BidiDirection.LTR
        }
}
