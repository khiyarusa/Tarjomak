package com.tarjomak.app.ui.result

import com.tarjomak.app.translate.TranslationDirection
import com.tarjomak.app.translate.TranslationFailure
import com.tarjomak.app.translate.TranslationOutcome
import com.tarjomak.app.translate.Translator

sealed interface BlockEditResult {
    data class Updated(val blocks: List<ResultBlockUi>) : BlockEditResult
    data class Failure(val error: TranslationFailure) : BlockEditResult
}

/** Pure single-block OCR edit + retranslate operation. */
object BlockEditing {
    fun retranslateBlock(
        blocks: List<ResultBlockUi>,
        blockId: String,
        newOriginal: String,
        translator: Translator,
        direction: TranslationDirection,
    ): BlockEditResult {
        val index = blocks.indexOfFirst { it.id == blockId }
        if (index < 0) return BlockEditResult.Failure(TranslationFailure.EMPTY_INPUT)
        val trimmed = newOriginal.trim()
        if (trimmed.isEmpty()) return BlockEditResult.Failure(TranslationFailure.EMPTY_INPUT)
        return when (val outcome = translator.translate(trimmed, direction)) {
            is TranslationOutcome.Failure -> BlockEditResult.Failure(outcome.error)
            is TranslationOutcome.Success -> {
                val updated = blocks.toMutableList()
                updated[index] = blocks[index].copy(
                    original = trimmed,
                    translated = outcome.translatedText,
                    needsReview = outcome.needsReview,
                )
                BlockEditResult.Updated(updated)
            }
        }
    }
}

/** Bounded LIFO undo history for block edits. */
class EditHistory(private val maxDepth: Int = 20) {
    private val stack = ArrayDeque<List<ResultBlockUi>>()

    fun push(blocks: List<ResultBlockUi>) {
        stack.addLast(blocks)
        while (stack.size > maxDepth) stack.removeFirst()
    }

    fun canUndo(): Boolean = stack.isNotEmpty()

    fun undo(current: List<ResultBlockUi>): List<ResultBlockUi>? {
        @Suppress("UNUSED_VARIABLE")
        val ignoredCurrent = current
        return stack.removeLastOrNull()
    }

    fun depth(): Int = stack.size
}
