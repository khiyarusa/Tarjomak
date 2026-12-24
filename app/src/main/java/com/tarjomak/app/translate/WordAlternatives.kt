package com.tarjomak.app.translate

data class WordAlternative(val text: String, val hint: String)

/** Small curated dictionary/alternatives fixture for short text; not claimed full dictionary. */
object WordAlternatives {
    private val enFa = mapOf(
        "hello" to listOf(WordAlternative("سلام", "greeting"), WordAlternative("درود", "formal greeting")),
        "settings" to listOf(WordAlternative("تنظیمات", "noun"), WordAlternative("پیکربندی", "technical")),
        "save" to listOf(WordAlternative("ذخیره", "verb"), WordAlternative("نگه‌داشتن", "keepsake")),
        "open" to listOf(WordAlternative("باز کردن", "verb"), WordAlternative("باز", "adjective")),
        "light" to listOf(WordAlternative("نور", "noun"), WordAlternative("سبک", "weight")),
    )
    private val faEn = mapOf(
        "سلام" to listOf(WordAlternative("hello", "greeting"), WordAlternative("hi", "informal")),
        "ذخیره" to listOf(WordAlternative("save", "verb"), WordAlternative("storage", "noun")),
        "باز" to listOf(WordAlternative("open", "adjective"), WordAlternative("again", "prefix")),
    )

    fun alternativesFor(text: String, direction: TranslationDirection): List<WordAlternative> {
        if (text.trim().split(Regex("\\s+")).size > 1) return emptyList()
        val key = text.trim().trimEnd('.', '!', '?', '؟', '،').lowercase()
        return when (direction) {
            TranslationDirection.EN_FA -> enFa[key].orEmpty()
            TranslationDirection.FA_EN -> faEn[key].orEmpty()
            else -> emptyList()
        }
    }
}
