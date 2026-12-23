package com.tarjomak.app.ocr

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OcrScriptGateTest {
    @Test
    fun latinIsReadyButPersianAndCyrillicStayGated() {
        val latin = OcrScriptGates.decisionFor(OcrScript.LATIN)
        assertEquals(OcrGateStatus.READY, latin.status)
        assertEquals(MlKitLatinEngine.ENGINE_ID, latin.bundledEngineId)
        assertTrue(latin.allowsImageOcr)

        val arabic = OcrScriptGates.decisionFor(OcrScript.ARABIC)
        assertEquals(OcrGateStatus.DISABLED, arabic.status)
        assertFalse(arabic.allowsImageOcr)
        assertNotNull(arabic.reason)

        val cyrillic = OcrScriptGates.decisionFor(OcrScript.CYRILLIC)
        assertEquals(OcrGateStatus.DISABLED, cyrillic.status)
        assertFalse(cyrillic.allowsImageOcr)
    }

    @Test
    fun textImportRemainsAvailableForAllScripts() {
        OcrScript.entries.forEach { script ->
            assertTrue(OcrScriptGates.allowsTextImport(script))
        }
        assertTrue(OcrScriptGates.allowsImageOcr(OcrScript.LATIN))
        assertFalse(OcrScriptGates.allowsImageOcr(OcrScript.ARABIC))
    }
}
