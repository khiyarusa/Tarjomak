package com.tarjomak.app.ocr

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OcrQualityPolicyTest {
    @Test
    fun calibrationClampsAndEngineWeights() {
        assertEquals(0f, OcrQualityPolicy.calibrateConfidence(Float.NaN, "mlkit-latin-bundled"), 0.0001f)
        assertEquals(0f, OcrQualityPolicy.calibrateConfidence(-1f, "mlkit-latin-bundled"), 0.0001f)
        assertTrue(OcrQualityPolicy.calibrateConfidence(0.95f, "mlkit-latin-bundled") > 0.9f)
        assertTrue(
            OcrQualityPolicy.calibrateConfidence(0.8f, "mlkit-latin-bundled") >
                OcrQualityPolicy.calibrateConfidence(0.8f, "tesseract"),
        )
    }

    @Test
    fun confidenceBandsAndSecondPassAreHonest() {
        assertEquals(OcrConfidenceBand.LOW, OcrQualityPolicy.band(0.5f))
        assertEquals(OcrConfidenceBand.LOW, OcrQualityPolicy.band(Float.NaN))
        assertEquals(OcrConfidenceBand.MEDIUM, OcrQualityPolicy.band(0.8f))
        assertEquals(OcrConfidenceBand.HIGH, OcrQualityPolicy.band(0.95f))
        assertTrue(OcrQualityPolicy.shouldSecondPass(0.7f))
        assertFalse(OcrQualityPolicy.shouldSecondPass(0.9f))
    }
}
