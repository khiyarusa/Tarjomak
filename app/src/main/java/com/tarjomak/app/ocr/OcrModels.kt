package com.tarjomak.app.ocr

import android.graphics.Bitmap

data class NormalizedBox(
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float,
) {
    val right: Float get() = x + width
    val bottom: Float get() = y + height
}

data class OcrElement(
    val text: String,
    val box: NormalizedBox,
    val confidence: Float,
    val language: String? = null,
)

data class OcrLine(
    val text: String,
    val box: NormalizedBox,
    val confidence: Float,
    val angle: Float = 0f,
    val elements: List<OcrElement> = emptyList(),
    val language: String? = null,
)

data class OcrBlock(
    val text: String,
    val box: NormalizedBox,
    val confidence: Float,
    val lines: List<OcrLine> = emptyList(),
    val language: String? = null,
)

data class OcrResult(
    val engineId: String,
    val engineVersion: String,
    val imageWidth: Int,
    val imageHeight: Int,
    val blocks: List<OcrBlock>,
) {
    val isEmpty: Boolean get() = blocks.all { it.text.isBlank() }
}

data class OcrImageInput(
    val bitmap: Bitmap?,
    val width: Int,
    val height: Int,
)

enum class OcrError {
    IMAGE_UNREADABLE,
    ENGINE_FAILURE,
    CANCELLED,
}

sealed interface OcrOutcome {
    data class Success(val result: OcrResult) : OcrOutcome
    data class Failure(val error: OcrError) : OcrOutcome
}

interface OcrEngine {
    val engineId: String
    val engineVersion: String
    suspend fun recognize(image: OcrImageInput): OcrOutcome
    fun close() = Unit
}
