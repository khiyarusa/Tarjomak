package com.tarjomak.app.capture

data class ImageCandidate(
    val id: Long,
    val displayName: String,
    val relativePath: String?,
    val width: Int,
    val height: Int,
    val dateAddedMs: Long,
    val mimeType: String?,
    val sizeBytes: Long,
    val hashPrefix: String = "",
)

data class ClassifierContext(
    val nowMs: Long,
    val displayWidth: Int,
    val displayHeight: Int,
    val ownExportIds: Set<Long> = emptySet(),
    val ownExportPaths: Set<String> = emptySet(),
)

enum class ScreenshotVerdict {
    SCREENSHOT,
    DIAGNOSTICS_ONLY,
    NOT_SCREENSHOT,
}

data class ClassificationResult(
    val score: Int,
    val verdict: ScreenshotVerdict,
    val reasons: List<String>,
)

/** Deterministic screenshot classifier per docs/32-classifier-algorithm.md. */
object ScreenshotClassifier {
    const val SCREENSHOT_THRESHOLD = 60
    const val DIAGNOSTICS_THRESHOLD = 40

    fun evaluate(candidate: ImageCandidate, context: ClassifierContext): ClassificationResult {
        var score = 0
        val reasons = mutableListOf<String>()
        val path = (candidate.relativePath ?: "") + "/" + candidate.displayName
        val lowerPath = path.lowercase()

        if (containsScreenshotHint(lowerPath)) {
            score += 40
            reasons.add("screenshot_path")
        }
        if (matchesDisplay(candidate, context)) {
            score += 25
            reasons.add("display_dimensions")
        }
        if (kotlin.math.abs(context.nowMs - candidate.dateAddedMs) <= 10_000L) {
            score += 20
            reasons.add("recent")
        }
        val mime = candidate.mimeType.orEmpty().lowercase()
        val name = candidate.displayName.lowercase()
        if (mime == "image/png" || mime == "image/webp" || name.endsWith(".png") || name.endsWith(".webp")) {
            score += 5
            reasons.add("format")
        }
        if (lowerPath.contains("dcim/camera") || lowerPath.contains("dcim\\camera")) {
            score -= 50
            reasons.add("camera_dcim")
        }
        val ownPath = (candidate.relativePath ?: "").let { rel ->
            context.ownExportPaths.any { it == rel || it == path || path.endsWith(it) }
        }
        if (candidate.id in context.ownExportIds || ownPath || lowerPath.contains("tarjomak")) {
            score -= 100
            reasons.add("own_export")
        }

        val verdict = when {
            score >= SCREENSHOT_THRESHOLD -> ScreenshotVerdict.SCREENSHOT
            score >= DIAGNOSTICS_THRESHOLD -> ScreenshotVerdict.DIAGNOSTICS_ONLY
            else -> ScreenshotVerdict.NOT_SCREENSHOT
        }
        return ClassificationResult(score, verdict, reasons)
    }

    fun isScreenshot(candidate: ImageCandidate, context: ClassifierContext): Boolean =
        evaluate(candidate, context).verdict == ScreenshotVerdict.SCREENSHOT

    private fun containsScreenshotHint(lowerPath: String): Boolean =
        lowerPath.contains("screenshot") ||
            lowerPath.contains("screen_shot") ||
            lowerPath.contains("screencapture") ||
            lowerPath.contains("screen capture") ||
            lowerPath.contains("اسکرین‌شات") ||
            lowerPath.contains("اسکرین شات")

    private fun matchesDisplay(candidate: ImageCandidate, context: ClassifierContext): Boolean {
        if (context.displayWidth <= 0 || context.displayHeight <= 0) return false
        if (candidate.width <= 0 || candidate.height <= 0) return false
        val direct = close(candidate.width, context.displayWidth) && close(candidate.height, context.displayHeight)
        val swapped = close(candidate.width, context.displayHeight) && close(candidate.height, context.displayWidth)
        return direct || swapped
    }

    private fun close(actual: Int, expected: Int): Boolean {
        val tolerance = maxOf(2, (expected * 0.02).toInt())
        return kotlin.math.abs(actual - expected) <= tolerance
    }
}

/** Dedupe and burst handling (latest wins within the debounce window). */
object ScreenshotDedupe {
    const val BURST_DEBOUNCE_MS = 800L

    fun key(candidate: ImageCandidate): String =
        "${candidate.id}:${candidate.sizeBytes}:${candidate.hashPrefix.take(16)}"

    fun burstLatest(
        candidates: List<ImageCandidate>,
        debounceMs: Long = BURST_DEBOUNCE_MS,
    ): List<ImageCandidate> {
        val sorted = candidates.sortedBy { it.dateAddedMs }
        val result = mutableListOf<ImageCandidate>()
        val seen = mutableSetOf<String>()
        for (candidate in sorted) {
            val candidateKey = key(candidate)
            if (!seen.add(candidateKey)) continue
            val last = result.lastOrNull()
            if (last != null && candidate.dateAddedMs - last.dateAddedMs < debounceMs) {
                result[result.lastIndex] = candidate
            } else {
                result.add(candidate)
            }
        }
        return result
    }
}
