package com.tarjomak.app.ocr

import org.junit.Assert.assertTrue
import org.junit.Test

class OcrResultValidatorTest {
    @Test
    fun acceptsValidResult() {
        val result = OcrResult(
            engineId = "fake",
            engineVersion = "1",
            imageWidth = 100,
            imageHeight = 200,
            blocks = listOf(
                OcrBlock(
                    text = "Hello",
                    box = NormalizedBox(0.1f, 0.2f, 0.5f, 0.1f),
                    confidence = 0.9f,
                    lines = listOf(
                        OcrLine(
                            text = "Hello",
                            box = NormalizedBox(0.1f, 0.2f, 0.5f, 0.1f),
                            confidence = 0.9f,
                            elements = listOf(
                                OcrElement("Hello", NormalizedBox(0.1f, 0.2f, 0.5f, 0.1f), 0.9f),
                            ),
                        ),
                    ),
                ),
            ),
        )
        assertTrue(OcrResultValidator.validate(result) is OcrValidation.Valid)
    }

    @Test
    fun rejectsOutOfRangeBoxAndConfidence() {
        val invalidBox = OcrResult(
            "fake", "1", 100, 100,
            listOf(
                OcrBlock(
                    "x",
                    NormalizedBox(0.8f, 0.1f, 0.4f, 0.1f),
                    0.5f,
                ),
            ),
        )
        assertTrue(OcrResultValidator.validate(invalidBox) is OcrValidation.Invalid)

        val invalidConfidence = invalidBox.copy(
            blocks = listOf(OcrBlock("x", NormalizedBox(0.1f, 0.1f, 0.2f, 0.2f), 1.2f)),
        )
        assertTrue(OcrResultValidator.validate(invalidConfidence) is OcrValidation.Invalid)

        val invalidImage = invalidBox.copy(
            imageWidth = 0,
            blocks = listOf(OcrBlock("x", NormalizedBox(0.1f, 0.1f, 0.2f, 0.2f), 0.5f)),
        )
        assertTrue(OcrResultValidator.validate(invalidImage) is OcrValidation.Invalid)
    }
}
