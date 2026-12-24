package com.tarjomak.app.translate

enum class LanguagePickerStatus {
    READY,
    DOWNLOADABLE,
    PLANNED,
    ONLINE_ONLY,
}

data class PickerLanguage(
    val iso639: String,
    val nativeName: String,
    val englishName: String,
    val script: String,
    val rtl: Boolean,
    val status: LanguagePickerStatus,
    val ocrEngines: List<String>,
    val packs: List<String>,
    val qualityNote: String,
)

sealed interface RouteLabel {
    data object Direct : RouteLabel
    data class Pivot(val via: String) : RouteLabel
    data object None : RouteLabel
}

object LanguagePicker {
    val languages: List<PickerLanguage> = listOf(
        PickerLanguage("fa", "فارسی", "Persian", "Arabic", true, LanguagePickerStatus.DOWNLOADABLE, listOf("pp-ocr (gated)"), listOf("bergamot en-fa", "bergamot fa-en"), "demo phrase table; gate pending"),
        PickerLanguage("en", "English", "English", "Latin", false, LanguagePickerStatus.READY, listOf("mlkit-bundled"), listOf("bergamot en-fa", "en-ru"), "Latin OCR ready"),
        PickerLanguage("ru", "Русский", "Russian", "Cyrillic", false, LanguagePickerStatus.DOWNLOADABLE, listOf("pp-ocr (gated)", "tesseract"), listOf("bergamot en-ru", "ru-en"), "Cyrillic gate pending"),
        PickerLanguage("ar", "العربية", "Arabic", "Arabic", true, LanguagePickerStatus.PLANNED, listOf("pp-ocr (gated)"), emptyList(), "planned"),
        PickerLanguage("tr", "Türkçe", "Turkish", "Latin", false, LanguagePickerStatus.PLANNED, listOf("mlkit-bundled"), emptyList(), "planned"),
        PickerLanguage("az", "Azərbaycanca", "Azerbaijani", "Latin", false, LanguagePickerStatus.PLANNED, listOf("mlkit-bundled"), emptyList(), "planned"),
        PickerLanguage("ur", "اردو", "Urdu", "Arabic", true, LanguagePickerStatus.PLANNED, listOf("pp-ocr (gated)"), emptyList(), "planned"),
        PickerLanguage("ps", "پښتو", "Pashto", "Arabic", true, LanguagePickerStatus.PLANNED, listOf("pp-ocr (gated)"), emptyList(), "planned"),
        PickerLanguage("ku", "کوردی", "Kurdish", "Arabic", true, LanguagePickerStatus.PLANNED, listOf("pp-ocr (gated)"), emptyList(), "planned"),
        PickerLanguage("de", "Deutsch", "German", "Latin", false, LanguagePickerStatus.PLANNED, listOf("mlkit-bundled"), emptyList(), "planned"),
        PickerLanguage("fr", "Français", "French", "Latin", false, LanguagePickerStatus.PLANNED, listOf("mlkit-bundled"), emptyList(), "planned"),
        PickerLanguage("es", "Español", "Spanish", "Latin", false, LanguagePickerStatus.PLANNED, listOf("mlkit-bundled"), emptyList(), "planned"),
        PickerLanguage("zh", "中文", "Chinese", "CJK", false, LanguagePickerStatus.PLANNED, listOf("mlkit-bundled"), emptyList(), "planned"),
        PickerLanguage("ja", "日本語", "Japanese", "CJK", false, LanguagePickerStatus.PLANNED, listOf("mlkit-bundled"), emptyList(), "planned"),
        PickerLanguage("ko", "한국어", "Korean", "CJK", false, LanguagePickerStatus.PLANNED, listOf("mlkit-bundled"), emptyList(), "planned"),
        PickerLanguage("hi", "हिन्दी", "Hindi", "Devanagari", false, LanguagePickerStatus.PLANNED, listOf("mlkit-bundled"), emptyList(), "planned"),
    )

    fun find(iso: String): PickerLanguage? = languages.firstOrNull { it.iso639 == iso }

    /** Route from current selected source to target, with pivots explicitly labeled. */
    fun route(sourceIso: String, targetIso: String): RouteLabel {
        if (sourceIso == targetIso) return RouteLabel.None
        if (sourceIso !in setOf("fa", "en", "ru") || targetIso !in setOf("fa", "en", "ru")) return RouteLabel.None
        val directPairs = setOf("en" to "fa", "fa" to "en", "en" to "ru", "ru" to "en")
        if ((sourceIso to targetIso) in directPairs) return RouteLabel.Direct
        return RouteLabel.Pivot("en")
    }
}
