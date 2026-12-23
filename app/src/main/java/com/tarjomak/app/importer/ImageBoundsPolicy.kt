package com.tarjomak.app.importer

/** Pure decode-bounds policy: safe limits and power-of-two downscale decision. */
sealed interface BoundsDecision {
    data class Allowed(
        val sourceWidth: Int,
        val sourceHeight: Int,
        val sampleSize: Int,
        val suggestedUpscaleForOcr: Boolean,
    ) : BoundsDecision

    data class Rejected(val reason: RejectReason) : BoundsDecision
}

enum class RejectReason {
    INVALID_DIMENSIONS,
    TOO_LARGE,
}

object ImageBoundsPolicy {
    const val MAX_OCR_LONG_EDGE = 2560
    const val MAX_SOURCE_DIMENSION = 12_000
    const val MAX_SOURCE_PIXELS = 64_000_000L
    const val SMALL_TEXT_LONG_EDGE = 480

    fun evaluate(
        width: Int,
        height: Int,
        maxLongEdge: Int = MAX_OCR_LONG_EDGE,
    ): BoundsDecision {
        if (width <= 0 || height <= 0) {
            return BoundsDecision.Rejected(RejectReason.INVALID_DIMENSIONS)
        }
        val safeMaxEdge = maxLongEdge.coerceAtLeast(256)
        val pixels = width.toLong() * height.toLong()
        if (width > MAX_SOURCE_DIMENSION || height > MAX_SOURCE_DIMENSION || pixels > MAX_SOURCE_PIXELS) {
            return BoundsDecision.Rejected(RejectReason.TOO_LARGE)
        }
        val longEdge = maxOf(width, height)
        var sample = 1
        while (longEdge / sample > safeMaxEdge) {
            sample = sample shl 1
        }
        return BoundsDecision.Allowed(
            sourceWidth = width,
            sourceHeight = height,
            sampleSize = sample,
            suggestedUpscaleForOcr = longEdge < SMALL_TEXT_LONG_EDGE,
        )
    }
}
