package com.tarjomak.app.ui.result

import com.tarjomak.app.ocr.NormalizedBox
import com.tarjomak.app.translate.TranslationDirection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExportPlannerTest {
    private fun block(text: String, box: NormalizedBox) = ResultBlockUi(
        id = "b",
        original = "orig",
        translated = text,
        box = box,
        confidence = 0.9f,
        needsReview = false,
    )

    @Test
    fun mapsNormalizedBoxesToPixelsWithMinimumSize() {
        val cards = ExportPlanner.plan(
            listOf(block("سلام", NormalizedBox(0.1f, 0.2f, 0.4f, 0.1f))),
            imageWidth = 1000,
            imageHeight = 2000,
        )
        assertEquals(1, cards.size)
        val card = cards.single()
        assertEquals(100, card.left)
        assertEquals(400, card.top)
        assertEquals(400, card.width)
        assertEquals(200, card.height)
    }

    @Test
    fun clampsOutOfBoundsAndSkipsBlank() {
        val cards = ExportPlanner.plan(
            listOf(
                block("x", NormalizedBox(0.95f, 0.98f, 0.2f, 0.2f)),
                block(" ", NormalizedBox(0.1f, 0.1f, 0.2f, 0.2f)),
            ),
            imageWidth = 100,
            imageHeight = 100,
        )
        assertEquals(1, cards.size)
        val card = cards.single()
        assertEquals(95, card.left)
        assertEquals(98, card.top)
        assertTrue(card.left + card.width <= 100)
        assertTrue(card.top + card.height <= 100)
        assertTrue(card.width >= 1)
        assertTrue(card.height >= 1)
    }

    @Test
    fun invalidImageSizeProducesNoCards() {
        val card = block("x", NormalizedBox(0.1f, 0.1f, 0.2f, 0.2f))
        assertTrue(ExportPlanner.plan(listOf(card), 0, 100).isEmpty())
        assertTrue(ExportPlanner.plan(listOf(card), 100, -1).isEmpty())
    }
}
