package com.tarjomak.app.ocr

/** Pure geometry/confidence helpers shared by OCR engines. */
object OcrGeometry {
    fun normalizeBox(
        left: Int,
        top: Int,
        right: Int,
        bottom: Int,
        imageWidth: Int,
        imageHeight: Int,
    ): NormalizedBox {
        if (imageWidth <= 0 || imageHeight <= 0) return NormalizedBox(0f, 0f, 0f, 0f)
        val x1 = (left.toFloat() / imageWidth).coerceIn(0f, 1f)
        val y1 = (top.toFloat() / imageHeight).coerceIn(0f, 1f)
        val x2 = (right.toFloat() / imageWidth).coerceIn(0f, 1f)
        val y2 = (bottom.toFloat() / imageHeight).coerceIn(0f, 1f)
        return NormalizedBox(
            x = x1,
            y = y1,
            width = (x2 - x1).coerceAtLeast(0f),
            height = (y2 - y1).coerceAtLeast(0f),
        )
    }

    fun clampConfidence(value: Float): Float {
        if (!value.isFinite()) return 0f
        return value.coerceIn(0f, 1f)
    }
}
