package com.tarjomak.app.ui.result

import com.tarjomak.app.ocr.NormalizedBox
import com.tarjomak.app.translate.TranslationDirection
import com.tarjomak.app.translate.TranslationFailure
import com.tarjomak.app.translate.TranslationOutcome
import com.tarjomak.app.translate.Translator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BlockEditingTest {
    private val box = NormalizedBox(0.1f, 0.1f, 0.4f, 0.1f)
    private val blocks = listOf(
        ResultBlockUi("b0", "Hello", "سلام", box, 0.95f, false),
        ResultBlockUi("b1", "World", "دنیا", box, 0.9f, false),
    )

    private class FakeTranslator : Translator {
        override val engineId: String = "fake-edit"
        override fun translate(text: String, direction: TranslationDirection): TranslationOutcome {
            if (text == "fail") return TranslationOutcome.Failure(TranslationFailure.ENGINE_FAILURE)
            return TranslationOutcome.Success(
                translatedText = "ترجمه:$text",
                engineId = engineId,
                direction = direction,
                needsReview = false,
            )
        }
    }

    @Test
    fun editsOnlyTargetBlockAndRetranslates() {
        val result = BlockEditing.retranslateBlock(
            blocks,
            "b0",
            "  New OCR text  ",
            FakeTranslator(),
            TranslationDirection.EN_FA,
        )
        assertTrue(result is BlockEditResult.Updated)
        val updated = (result as BlockEditResult.Updated).blocks
        assertEquals("New OCR text", updated[0].original)
        assertEquals("ترجمه:New OCR text", updated[0].translated)
        assertEquals("World", updated[1].original)
        assertEquals("دنیا", updated[1].translated)
    }

    @Test
    fun rejectsEmptyUnknownAndFailedTranslations() {
        assertEquals(
            BlockEditResult.Failure(TranslationFailure.EMPTY_INPUT),
            BlockEditing.retranslateBlock(blocks, "b0", "  ", FakeTranslator(), TranslationDirection.EN_FA),
        )
        assertEquals(
            BlockEditResult.Failure(TranslationFailure.EMPTY_INPUT),
            BlockEditing.retranslateBlock(blocks, "missing", "text", FakeTranslator(), TranslationDirection.EN_FA),
        )
        assertEquals(
            BlockEditResult.Failure(TranslationFailure.ENGINE_FAILURE),
            BlockEditing.retranslateBlock(blocks, "b0", "fail", FakeTranslator(), TranslationDirection.EN_FA),
        )
    }

    @Test
    fun undoRestoresLifoStateAndRespectsDepthCap() {
        val history = EditHistory(maxDepth = 2)
        assertFalse(history.canUndo())
        history.push(blocks)
        history.push(blocks.take(1))
        history.push(blocks.drop(1))
        assertEquals(2, history.depth())
        val restored = history.undo(blocks.drop(1))
        assertEquals(blocks.take(1), restored)
        val first = history.undo(blocks.take(1))
        assertEquals(blocks.take(1), first)
        assertEquals(null, history.undo(blocks))
        assertFalse(history.canUndo())
    }
}
