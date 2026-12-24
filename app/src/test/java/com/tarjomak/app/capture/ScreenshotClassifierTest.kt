package com.tarjomak.app.capture

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ScreenshotClassifierTest {
    private val context = ClassifierContext(
        nowMs = 1_700_000_000_000L,
        displayWidth = 1080,
        displayHeight = 2400,
    )

    private fun candidate(
        id: Long = 1,
        name: String = "Screenshot_2026-01-01.png",
        path: String = "Pictures/Screenshots/",
        width: Int = 1080,
        height: Int = 2400,
        dateAddedMs: Long = context.nowMs - 2000L,
        mime: String = "image/png",
        size: Long = 12345,
        hash: String = "abc123",
    ) = ImageCandidate(id, name, path, width, height, dateAddedMs, mime, size, hash)

    @Test
    fun screenshotInFolderScoresAndClassifies() {
        val result = ScreenshotClassifier.evaluate(candidate(), context)
        assertEquals(90, result.score)
        assertEquals(ScreenshotVerdict.SCREENSHOT, result.verdict)
        assertTrue(result.reasons.containsAll(listOf("screenshot_path", "display_dimensions", "recent", "format")))
        assertTrue(ScreenshotClassifier.isScreenshot(candidate(), context))
    }

    @Test
    fun thresholdBandsAndCameraPenalty() {
        val mid = candidate(
            name = "IMG_1234.png",
            path = "Pictures/",
            width = 1000,
            height = 1000,
            dateAddedMs = context.nowMs - 60_000L,
        )
        val result = ScreenshotClassifier.evaluate(mid, context)
        assertEquals(5, result.score)
        assertEquals(ScreenshotVerdict.NOT_SCREENSHOT, result.verdict)

        // Dimensions (25) + recent (20) + png (5) = 50 -> diagnostics only.
        val diagnostics = ScreenshotClassifier.evaluate(
            candidate(name = "IMG_2.png", path = "Download/", mime = "image/png"),
            context,
        )
        assertEquals(50, diagnostics.score)
        assertEquals(ScreenshotVerdict.DIAGNOSTICS_ONLY, diagnostics.verdict)

        // Screenshot hint (40) - camera (50) = -10.
        val camera = ScreenshotClassifier.evaluate(
            candidate(
                name = "screenshot_cam.jpg",
                path = "DCIM/Camera/",
                width = 800,
                height = 800,
                dateAddedMs = context.nowMs - 60_000L,
                mime = "image/jpeg",
            ),
            context,
        )
        assertEquals(-10, camera.score)
        assertEquals(ScreenshotVerdict.NOT_SCREENSHOT, camera.verdict)
    }

    @Test
    fun ownExportsAreExcluded() {
        val own = candidate(id = 42, path = "Pictures/Tarjomak/")
        val result = ScreenshotClassifier.evaluate(
            own,
            context.copy(ownExportIds = setOf(42L)),
        )
        assertTrue(result.score < 0)
        assertEquals(ScreenshotVerdict.NOT_SCREENSHOT, result.verdict)
        assertTrue(result.reasons.contains("own_export"))
        assertFalse(ScreenshotClassifier.isScreenshot(own, context.copy(ownExportPaths = setOf("Pictures/Tarjomak/"))))
    }

    @Test
    fun dedupeKeyAndBurstLatestWins() {
        val first = candidate(id = 1, dateAddedMs = 1000)
        val second = candidate(id = 2, dateAddedMs = 1400)
        val third = candidate(id = 3, dateAddedMs = 2300)
        val result = ScreenshotDedupe.burstLatest(listOf(first, second, third), debounceMs = 800)
        assertEquals(2, result.size)
        assertEquals(2L, result[0].id)
        assertEquals(3L, result[1].id)
        assertEquals(
            ScreenshotDedupe.key(first),
            ScreenshotDedupe.key(first.copy(dateAddedMs = 9999)),
        )
    }
}
