package com.tarjomak.app.translate

import com.tarjomak.app.pack.PackManager

/** Deterministic fa→en phrase table used until the real Bergamot fa-en pack is bundled/imported. */
object FaEnDemoPhrases {
    val table: Map<String, String> = mapOf(
        "سلام" to "hello",
        "تنظیمات" to "settings",
        "خانه" to "home",
        "جستجو" to "search",
        "وای‌فای" to "Wi-Fi",
        "بلوتوث" to "bluetooth",
        "ترجمه آفلاین" to "offline translation",
        "لغو" to "cancel",
        "ذخیره" to "save",
        "حذف" to "delete",
        "تلاش دوباره" to "retry",
        "کپی" to "copy",
        "اشتراک‌گذاری" to "share",
        "بستن" to "close",
        "باز کردن" to "open",
        "بعدی" to "next",
        "بازگشت" to "back",
        "انجام شد" to "done",
        "نسخه 2.0" to "Version 2.0",
        "بازدید از https://example.com" to "Visit https://example.com",
    )

    fun lookup(text: String): String? {
        val key = text.trim().trimEnd('،', '؛', '؟', '!', '.')
        return table[key]
    }
}

/** Offline fa→en API with the same typed failure contract as en→fa. */
class FaEnTranslator(
    private val packManager: PackManager? = null,
    private val requirePack: Boolean = false,
) : Translator {
    override val engineId: String = ENGINE_ID

    override fun translate(text: String, direction: TranslationDirection): TranslationOutcome {
        if (direction != TranslationDirection.FA_EN) {
            return TranslationOutcome.Failure(TranslationFailure.UNSUPPORTED_DIRECTION)
        }
        if (text.isBlank()) {
            return TranslationOutcome.Failure(TranslationFailure.EMPTY_INPUT)
        }
        if (requirePack && packManager?.activePack(direction.packId ?: "fa-en") == null) {
            return TranslationOutcome.Failure(TranslationFailure.PACK_MISSING)
        }
        val matched = FaEnDemoPhrases.lookup(text)
        return if (matched != null) {
            TranslationOutcome.Success(matched, engineId, direction, needsReview = false)
        } else {
            TranslationOutcome.Success(text.trim(), engineId, direction, needsReview = true)
        }
    }

    companion object {
        const val ENGINE_ID = "fa-en-phrase-demo-v1"
    }
}
