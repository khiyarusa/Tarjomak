package com.tarjomak.app.ocr

/** Pure validation for OCR results crossing the OCR/Rust boundary. */
sealed interface OcrValidation {
    data object Valid : OcrValidation
    data class Invalid(val reason: String) : OcrValidation
}

object OcrResultValidator {
    fun validate(result: OcrResult): OcrValidation {
        if (result.imageWidth <= 0 || result.imageHeight <= 0) {
            return OcrValidation.Invalid("image dimensions must be positive")
        }
        if (result.engineId.isBlank()) return OcrValidation.Invalid("engine id is blank")
        result.blocks.forEachIndexed { blockIndex, block ->
            validateBox(block.box)?.let { return OcrValidation.Invalid("block[$blockIndex] $it") }
            validateConfidence(block.confidence)?.let { return OcrValidation.Invalid("block[$blockIndex] $it") }
            block.lines.forEachIndexed { lineIndex, line ->
                validateBox(line.box)?.let { return OcrValidation.Invalid("line[$blockIndex/$lineIndex] $it") }
                validateConfidence(line.confidence)?.let {
                    return OcrValidation.Invalid("line[$blockIndex/$lineIndex] $it")
                }
                if (!line.angle.isFinite() || kotlin.math.abs(line.angle) > 180f) {
                    return OcrValidation.Invalid("line[$blockIndex/$lineIndex] angle out of range")
                }
                line.elements.forEachIndexed { elementIndex, element ->
                    validateBox(element.box)?.let {
                        return OcrValidation.Invalid("element[$blockIndex/$lineIndex/$elementIndex] $it")
                    }
                    validateConfidence(element.confidence)?.let {
                        return OcrValidation.Invalid("element[$blockIndex/$lineIndex/$elementIndex] $it")
                    }
                }
            }
        }
        return OcrValidation.Valid
    }

    private fun validateBox(box: NormalizedBox): String? {
        val values = listOf(box.x, box.y, box.width, box.height)
        if (values.any { !it.isFinite() }) return "box has non-finite value"
        val eps = 0.0001f
        if (box.x < -eps || box.y < -eps || box.width < -eps || box.height < -eps) {
            return "box has negative coordinate"
        }
        if (box.x + box.width > 1f + eps || box.y + box.height > 1f + eps) {
            return "box exceeds unit square"
        }
        return null
    }

    private fun validateConfidence(value: Float): String? {
        if (!value.isFinite() || value < 0f || value > 1f) return "confidence out of range"
        return null
    }
}
