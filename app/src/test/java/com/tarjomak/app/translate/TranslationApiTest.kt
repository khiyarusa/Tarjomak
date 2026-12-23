package com.tarjomak.app.translate

import com.tarjomak.app.pack.PackManager
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class TranslationApiTest {
    @Test
    fun enFaTranslatorTranslatesKnownPhraseAndFlagsUnknown() {
        val translator = EnFaTranslator()
        val ok = translator.translate("Hello", TranslationDirection.EN_FA)
        assertTrue(ok is TranslationOutcome.Success)
        val success = ok as TranslationOutcome.Success
        assertEquals("سلام", success.translatedText)
        assertEquals(false, success.needsReview)

        val unknown = translator.translate("Unmapped sentence", TranslationDirection.EN_FA)
        assertTrue(unknown is TranslationOutcome.Success)
        assertEquals(true, (unknown as TranslationOutcome.Success).needsReview)

        assertEquals(
            TranslationOutcome.Failure(TranslationFailure.EMPTY_INPUT),
            translator.translate("  ", TranslationDirection.EN_FA),
        )
        assertEquals(
            TranslationOutcome.Failure(TranslationFailure.UNSUPPORTED_DIRECTION),
            translator.translate("Hello", TranslationDirection.FA_EN),
        )
    }

    @Test
    fun packRequirementIsEnforced() {
        val manager = PackManager(File(System.getProperty("java.io.tmpdir"), "tarjomak-missing-${System.nanoTime()}"))
        val translator = EnFaTranslator(manager, requirePack = true)
        assertEquals(
            TranslationOutcome.Failure(TranslationFailure.PACK_MISSING),
            translator.translate("Hello", TranslationDirection.EN_FA),
        )
    }

    @Test
    fun qualityHarnessMeetsRegressionSignalsOnFixture() {
        val stream = checkNotNull(javaClass.getResourceAsStream("/quality/en_fa_cases.json"))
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
        val report = TranslationQualityHarness.evaluate(EnFaTranslator(), cases)
        assertEquals(20, report.caseCount)
        assertEquals(1.0, report.nonEmptyRatio, 0.0001)
        assertEquals(1.0, report.exactMatchRatio, 0.0001)
        assertEquals(1.0, report.requiredTokensPreservedRatio, 0.0001)
        assertTrue(report.persianScriptRatio >= 0.7)
        assertTrue(report.meanCharF1 >= 0.99)
    }
}
