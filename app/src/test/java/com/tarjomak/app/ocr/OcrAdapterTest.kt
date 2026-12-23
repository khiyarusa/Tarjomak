package com.tarjomak.app.ocr

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OcrAdapterTest {
    @Test
    fun normalizedBoxClampsAndHandlesOutOfBounds() {
        val box = OcrGeometry.normalizeBox(-10, 20, 120, 40, 100, 100)
        assertEquals(0f, box.x, 0.0001f)
        assertEquals(0.2f, box.y, 0.0001f)
        assertEquals(1f, box.width, 0.0001f)
        assertEquals(0.2f, box.height, 0.0001f)
        assertEquals(0f, OcrGeometry.normalizeBox(0, 0, 10, 10, 0, 100).width, 0.0001f)
    }

    @Test
    fun confidenceIsClampedAndNonFiniteIsZero() {
        assertEquals(0f, OcrGeometry.clampConfidence(-0.4f), 0.0001f)
        assertEquals(1f, OcrGeometry.clampConfidence(2.5f), 0.0001f)
        assertEquals(0f, OcrGeometry.clampConfidence(Float.NaN), 0.0001f)
        assertEquals(0.75f, OcrGeometry.clampConfidence(0.75f), 0.0001f)
    }

    @Test
    fun fakeEngineReturnsScriptedResultAndCountsCalls() = runBlocking {
        val block = OcrBlock(
            text = "Hello",
            box = NormalizedBox(0.1f, 0.1f, 0.3f, 0.05f),
            confidence = 0.9f,
        )
        val engine: OcrEngine = FakeOcrEngine.withBlocks(listOf(block))
        val outcome = engine.recognize(OcrImageInput(bitmap = null, width = 1080, height = 2400))
        assertTrue(outcome is OcrOutcome.Success)
        val result = (outcome as OcrOutcome.Success).result
        assertFalse(result.isEmpty)
        assertEquals("Hello", result.blocks.single().text)
        assertEquals(1, (engine as FakeOcrEngine).calls)
    }

    @Test
    fun emptyResultIsReportedAsEmpty() {
        val result = OcrResult("fake", "1", 10, 10, emptyList())
        assertTrue(result.isEmpty)
    }
}
