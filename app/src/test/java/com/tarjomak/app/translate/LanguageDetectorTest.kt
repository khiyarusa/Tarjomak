package com.tarjomak.app.translate

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LanguageDetectorTest {
    @Test
    fun detectsDominantScript() {
        assertEquals(DetectedLanguage.FA, LanguageDetector.detect("سلام دنیا"))
        assertEquals(DetectedLanguage.RU, LanguageDetector.detect("Привет мир"))
        assertEquals(DetectedLanguage.EN, LanguageDetector.detect("Hello world"))
        assertEquals(DetectedLanguage.FA, LanguageDetector.detect("سلام دنیا hello"))
        assertEquals(DetectedLanguage.RU, LanguageDetector.detect("abc سلام Привет"))
        assertEquals(DetectedLanguage.EN, LanguageDetector.detect(""))
        assertEquals(3, LanguageDetector.counts("abc سلام Привет").latin)
        assertEquals(4, LanguageDetector.counts("abc سلام Привет").persian)
        assertEquals(6, LanguageDetector.counts("abc سلام Привет").cyrillic)
    }

    @Test
    fun alignsDirectionWithDetectedLanguage() {
        assertEquals(
            TranslationDirection.FA_EN,
            LanguageDetector.alignDirection(TranslationDirection.EN_FA, DetectedLanguage.FA),
        )
        assertEquals(
            TranslationDirection.EN_FA,
            LanguageDetector.alignDirection(TranslationDirection.FA_EN, DetectedLanguage.EN),
        )
        assertEquals(
            TranslationDirection.EN_FA,
            LanguageDetector.alignDirection(TranslationDirection.EN_FA, DetectedLanguage.EN),
        )
        assertTrue(LanguageDetector.isSupportedInDemo(TranslationDirection.EN_FA))
        assertTrue(LanguageDetector.isSupportedInDemo(TranslationDirection.FA_EN))
        assertFalse(LanguageDetector.isSupportedInDemo(TranslationDirection.EN_RU))
    }
}
