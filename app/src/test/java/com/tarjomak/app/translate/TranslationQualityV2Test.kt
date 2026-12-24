package com.tarjomak.app.translate

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TranslationQualityV2Test {
    @Test
    fun pairMatrixCoversAllRequiredPairsAndLabelsPivot() {
        for ((s, t) in listOf("en" to "fa", "fa" to "en", "en" to "ru", "ru" to "en", "fa" to "ru", "ru" to "fa")) {
            assertNotNull(TranslationPairMatrix.entry(s, t))
        }
        assertTrue(TranslationPairMatrix.isPivotLabeled("fa", "ru"))
        assertTrue(TranslationPairMatrix.isPivotLabeled("ru", "fa"))
        assertFalse(TranslationPairMatrix.isPivotLabeled("en", "fa"))
        assertTrue(TranslationPairMatrix.entry("fa", "ru")!!.quality.contains("two-step"))
    }

    @Test
    fun providersCarryTrilingualPrivacyAndCostNotes() {
        val providers = OnlineProviderManager.providers
        assertEquals(6, providers.size)
        assertTrue(providers.all { it.privacyNoteRes != 0 && it.costNoteRes != 0 })
        assertEquals(6, providers.map { it.id }.toSet().size)
        assertTrue(OnlineProviderManager.spec(OnlineProviderId.DEEPL).requiresKey)
        assertFalse(OnlineProviderManager.spec(OnlineProviderId.LIBRETRANSLATE).requiresKey)
    }

    @Test
    fun retryPolicyBacksOffAndRespectsHeaderCap() {
        val first = RetryPolicy.decide(attempt = 0)
        assertTrue(first.retry)
        assertEquals(500L, first.delayMs)
        val second = RetryPolicy.decide(attempt = 1)
        assertEquals(1000L, second.delayMs)
        val capped = RetryPolicy.decide(attempt = 1, retryAfterSeconds = 60)
        assertEquals(4000L, capped.delayMs)
        assertFalse(RetryPolicy.decide(attempt = 2, maxAttempts = 2).retry)
    }

    @Test
    fun wordAlternativesOnlyReturnCuratedShortWords() {
        val alternatives = WordAlternatives.alternativesFor("Light", TranslationDirection.EN_FA)
        assertEquals(2, alternatives.size)
        assertTrue(alternatives.any { it.hint == "weight" })
        assertTrue(WordAlternatives.alternativesFor("light weight", TranslationDirection.EN_FA).isEmpty())
        assertTrue(WordAlternatives.alternativesFor("unknown", TranslationDirection.EN_FA).isEmpty())
        assertTrue(WordAlternatives.alternativesFor("سلام", TranslationDirection.FA_EN).isNotEmpty())
        assertTrue(WordAlternatives.alternativesFor("سلام", TranslationDirection.EN_FA).isEmpty())
    }
}
