package com.tarjomak.app.ocr

import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.Text
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.TextRecognizer
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

/**
 * Bundled, offline Latin OCR using ML Kit Text Recognition v2. No model
 * download and no Play Services requirement for Latin recognition.
 */
class MlKitLatinEngine : OcrEngine {
    override val engineId: String = ENGINE_ID
    override val engineVersion: String = ENGINE_VERSION

    private val recognizerDelegate = lazy {
        TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    }

    override suspend fun recognize(image: OcrImageInput): OcrOutcome {
        val bitmap = image.bitmap ?: return OcrOutcome.Failure(OcrError.IMAGE_UNREADABLE)
        if (image.width <= 0 || image.height <= 0) {
            return OcrOutcome.Failure(OcrError.IMAGE_UNREADABLE)
        }
        return suspendCancellableCoroutine { continuation ->
            val input = InputImage.fromBitmap(bitmap, 0)
            recognizerDelegate.value.process(input)
                .addOnSuccessListener { text ->
                    if (continuation.isActive) {
                        continuation.resume(
                            OcrOutcome.Success(mapText(text, image.width, image.height)),
                        )
                    }
                }
                .addOnFailureListener {
                    if (continuation.isActive) {
                        continuation.resume(OcrOutcome.Failure(OcrError.ENGINE_FAILURE))
                    }
                }
                .addOnCanceledListener {
                    if (continuation.isActive) {
                        continuation.resume(OcrOutcome.Failure(OcrError.CANCELLED))
                    }
                }
        }
    }

    override fun close() {
        if (recognizerDelegate.isInitialized()) {
            recognizerDelegate.value.close()
        }
    }

    private fun mapText(text: Text, width: Int, height: Int): OcrResult {
        val blocks = text.textBlocks.mapNotNull { block ->
            mapBlock(block, width, height)
        }.filter { it.text.isNotBlank() }
        return OcrResult(
            engineId = engineId,
            engineVersion = engineVersion,
            imageWidth = width,
            imageHeight = height,
            blocks = blocks,
        )
    }

    private fun mapBlock(block: Text.TextBlock, width: Int, height: Int): OcrBlock? {
        val box = block.boundingBox ?: return null
        val lines = block.lines.mapNotNull { line -> mapLine(line, width, height) }
        val confidence = if (lines.isEmpty()) {
            0f
        } else {
            OcrGeometry.clampConfidence(lines.map { it.confidence }.average().toFloat())
        }
        return OcrBlock(
            text = block.text,
            box = OcrGeometry.normalizeBox(box.left, box.top, box.right, box.bottom, width, height),
            confidence = confidence,
            lines = lines,
            language = block.recognizedLanguage,
        )
    }

    private fun mapLine(line: Text.Line, width: Int, height: Int): OcrLine? {
        val box = line.boundingBox ?: return null
        val elements = line.elements.mapNotNull { element ->
            val ebox = element.boundingBox ?: return@mapNotNull null
            OcrElement(
                text = element.text,
                box = OcrGeometry.normalizeBox(ebox.left, ebox.top, ebox.right, ebox.bottom, width, height),
                confidence = OcrGeometry.clampConfidence(element.confidence),
                language = element.recognizedLanguage,
            )
        }
        val rawConfidence = if (line.confidence > 0f) {
            line.confidence
        } else if (elements.isNotEmpty()) {
            elements.map { it.confidence }.average().toFloat()
        } else {
            0f
        }
        return OcrLine(
            text = line.text,
            box = OcrGeometry.normalizeBox(box.left, box.top, box.right, box.bottom, width, height),
            confidence = OcrGeometry.clampConfidence(rawConfidence),
            angle = line.angle,
            elements = elements,
            language = line.recognizedLanguage,
        )
    }

    companion object {
        const val ENGINE_ID = "mlkit-latin-bundled"
        const val ENGINE_VERSION = "16.0.1"
    }
}
