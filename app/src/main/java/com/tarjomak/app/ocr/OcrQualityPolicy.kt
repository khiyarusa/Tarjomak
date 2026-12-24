package com.tarjomak.app.ocr

/** Confidence calibration and low-confidence banding for OCR blocks. */
enum class OcrConfidenceBand { HIGH, MEDIUM, LOW }

object OcrQualityPolicy {
    const val LOW_THRESHOLD = 0.72f
    const val HIGH_THRESHOLD = 0.9f

    fun calibrateConfidence(raw: Float, engineId: String): Float {
        if (!raw.isFinite() || raw <= 0f) return 0f
        val reliability = when {
            engineId.contains("mlkit") -> 0.97f
            engineId.contains("pp-ocr") -> 0.94f
            engineId.contains("tesseract") -> 0.92f
            else -> 0.9f
        }
        return (raw.coerceIn(0f, 1f) * reliability + 0.01f).coerceIn(0f, 1f)
    }

    fun band(confidence: Float): OcrConfidenceBand = when {
        !confidence.isFinite() || confidence < LOW_THRESHOLD -> OcrConfidenceBand.LOW
        confidence >= HIGH_THRESHOLD -> OcrConfidenceBand.HIGH
        else -> OcrConfidenceBand.MEDIUM
    }

    fun shouldSecondPass(confidence: Float): Boolean =
        !confidence.isFinite() || confidence < LOW_THRESHOLD
}
