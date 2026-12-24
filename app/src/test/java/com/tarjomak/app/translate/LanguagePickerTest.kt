package com.tarjomak.app.translate

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LanguagePickerTest {
    @Test
    fun catalogCoversWavesAndHonestStatuses() {
        val languages = LanguagePicker.languages
        assertTrue(languages.size >= 16)
        assertEquals(16, languages.map { it.iso639 }.toSet().size)
        assertEquals(LanguagePickerStatus.READY, LanguagePicker.find("en")?.status)
        assertEquals(LanguagePickerStatus.PLANNED, LanguagePicker.find("ar")?.status)
        assertTrue(LanguagePicker.find("fa")!!.rtl)
        assertTrue(LanguagePicker.find("fa")!!.qualityNote.contains("demo"))
    }

    @Test
    fun routesLabelDirectPivotAndMissing() {
        assertEquals(RouteLabel.Direct, LanguagePicker.route("en", "fa"))
        assertEquals(RouteLabel.Direct, LanguagePicker.route("fa", "en"))
        assertEquals(RouteLabel.Pivot("en"), LanguagePicker.route("fa", "ru"))
        assertEquals(RouteLabel.Pivot("en"), LanguagePicker.route("ru", "fa"))
        assertEquals(RouteLabel.None, LanguagePicker.route("en", "ar"))
        assertEquals(RouteLabel.None, LanguagePicker.route("en", "en"))
    }
}
