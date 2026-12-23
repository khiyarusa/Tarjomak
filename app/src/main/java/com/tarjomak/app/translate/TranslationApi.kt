package com.tarjomak.app.translate

import com.tarjomak.app.pack.PackManager

enum class TranslationDirection(
    val sourceLang: String,
    val targetLang: String,
    val packId: String?,
    val usesPivot: Boolean,
) {
    EN_FA("en", "fa", "en-fa", false),
    FA_EN("fa", "en", "fa-en", false),
    EN_RU("en", "ru", "en-ru", false),
    RU_EN("ru", "en", "ru-en", false),
    FA_RU("fa", "ru", null, true),
    RU_FA("ru", "fa", null, true),
}

enum class TranslationFailure {
    EMPTY_INPUT,
    PACK_MISSING,
    UNSUPPORTED_DIRECTION,
    ENGINE_FAILURE,
    CANCELLED,
}

sealed interface TranslationOutcome {
    data class Success(
        val translatedText: String,
        val engineId: String,
        val direction: TranslationDirection,
        val needsReview: Boolean = false,
    ) : TranslationOutcome

    data class Failure(val error: TranslationFailure) : TranslationOutcome
}

interface Translator {
    val engineId: String
    fun translate(text: String, direction: TranslationDirection): TranslationOutcome
}

/** Deterministic en→fa phrase table used until the real Bergamot pack is bundled/imported. */
object EnFaDemoPhrases {
    val table: Map<String, String> = mapOf(
        "hello" to "سلام",
        "settings" to "تنظیمات",
        "home" to "خانه",
        "search" to "جستجو",
        "wi-fi" to "وای‌فای",
        "bluetooth" to "بلوتوث",
        "offline translation" to "ترجمه آفلاین",
        "cancel" to "لغو",
        "save" to "ذخیره",
        "delete" to "حذف",
        "retry" to "تلاش دوباره",
        "copy" to "کپی",
        "share" to "اشتراک‌گذاری",
        "close" to "بستن",
        "open" to "باز کردن",
        "next" to "بعدی",
        "back" to "بازگشت",
        "done" to "انجام شد",
        "download" to "دانلود",
        "help" to "راهنما",
        "privacy" to "حریم خصوصی",
        "loading" to "در حال بارگذاری",
        "error" to "خطا",
        "try again" to "تلاش دوباره",
        "no results" to "نتیجه‌ای پیدا نشد",
        "version 2.0" to "نسخه 2.0",
        "visit https://example.com" to "بازدید از https://example.com",
        "total: $49.90" to "مجموع: $49.90",
    )

    fun lookup(text: String): String? {
        val key = text.trim().lowercase().trimEnd('.', '!')
        return table[key]
    }
}

/**
 * Offline en→fa API. Requires an installed en-fa pack when [requirePack] is true.
 * Unknown sentences are returned unchanged and flagged needsReview (never silently faked).
 */
class EnFaTranslator(
    private val packManager: PackManager? = null,
    private val requirePack: Boolean = false,
) : Translator {
    override val engineId: String = ENGINE_ID

    override fun translate(text: String, direction: TranslationDirection): TranslationOutcome {
        if (direction != TranslationDirection.EN_FA) {
            return TranslationOutcome.Failure(TranslationFailure.UNSUPPORTED_DIRECTION)
        }
        if (text.isBlank()) {
            return TranslationOutcome.Failure(TranslationFailure.EMPTY_INPUT)
        }
        if (requirePack && packManager?.activePack(direction.packId ?: "en-fa") == null) {
            return TranslationOutcome.Failure(TranslationFailure.PACK_MISSING)
        }
        val matched = EnFaDemoPhrases.lookup(text)
        return if (matched != null) {
            TranslationOutcome.Success(matched, engineId, direction, needsReview = false)
        } else {
            TranslationOutcome.Success(text.trim(), engineId, direction, needsReview = true)
        }
    }

    companion object {
        const val ENGINE_ID = "en-fa-phrase-demo-v1"
    }
}
