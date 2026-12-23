package com.tarjomak.app.translate

import com.tarjomak.app.pack.PackManager
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class FaEnTranslationTest {
    @Test
    fun faEnTranslatorTranslatesKnownPhraseAndFlagsUnknown() {
        val translator = FaEnTranslator()
        val ok = translator.translate("سلام", TranslationDirection.FA_EN)
        assertTrue(ok is TranslationOutcome.Success)
        assertEquals("hello", (ok as TranslationOutcome.Success).translatedText)
        assertEquals(false, ok.needsReview)

        val unknown = translator.translate("جمله نامشخص", TranslationDirection.FA_EN)
        assertTrue(unknown is TranslationOutcome.Success)
        assertEquals(true, (unknown as TranslationOutcome.Success).needsReview)
        assertEquals(
            TranslationOutcome.Failure(TranslationFailure.EMPTY_INPUT),
            translator.translate(" ", TranslationDirection.FA_EN),
        )
        assertEquals(
            TranslationOutcome.Failure(TranslationFailure.UNSUPPORTED_DIRECTION),
            translator.translate("سلام", TranslationDirection.EN_FA),
        )
    }

    @Test
    fun faEnPackRequirementIsEnforced() {
        val manager = PackManager(File(System.getProperty("java.io.tmpdir"), "tarjomak-fa-missing-${System.nanoTime()}"))
        val translator = FaEnTranslator(manager, requirePack = true)
        assertEquals(
            TranslationOutcome.Failure(TranslationFailure.PACK_MISSING),
            translator.translate("سلام", TranslationDirection.FA_EN),
        )
    }

    @Test
    fun faEnQualityHarnessMeetsRegressionSignalsOnFixture() {
        val stream = checkNotNull(javaClass.getResourceAsStream("/quality/fa_en_cases.json"))
        val root = JSONObject(stream.bufferedReader().use { it.readText() })
        val array = root.getJSONArray("cases")
        val cases = (0 until array.length()).map { i ->
            val obj = array.getJSONObject(i)
            val tokens = obj.optJSONArray("requiredTokens")
            QualityCase(
                id = obj.getString("id"),
                input = obj.getString("input"),
                reference = obj.getString("reference"),
                requiredTokens = if (tokens == null) emptyList() else (0 until tokens.length()).map { tokens.getString(it) },
            )
        }
        val report = TranslationQualityHarness.evaluateStringCases(FaEnTranslator(), TranslationDirection.FA_EN, cases)
        assertEquals(20, report.caseCount)
        assertEquals(1.0, report.nonEmptyRatio, 0.0001)
        assertEquals(1.0, report.exactMatchRatio, 0.0001)
        assertEquals(1.0, report.requiredTokensPreservedRatio, 0.0001)
        assertTrue(report.meanCharF1 >= 0.99)
    }

    @Test
    fun directionMetadataIsCorrect() {
        assertEquals("en-fa", TranslationDirection.EN_FA.packId)
        assertEquals("fa-en", TranslationDirection.FA_EN.packId)
        assertEquals(false, TranslationDirection.FA_EN.usesPivot)
        assertEquals(true, TranslationDirection.FA_RU.usesPivot)
        assertEquals("en", TranslationDirection.FA_EN.targetLang)
    }
}
