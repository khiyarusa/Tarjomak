package com.tarjomak.app.importer

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ImageBoundsPolicyTest {
    @Test
    fun typicalScreenshotKeepsNativeResolution() {
        val decision = ImageBoundsPolicy.evaluate(1080, 2400)
        assertTrue(decision is BoundsDecision.Allowed)
        val allowed = decision as BoundsDecision.Allowed
        assertEquals(1, allowed.sampleSize)
        assertFalse(allowed.suggestedUpscaleForOcr)
    }

    @Test
    fun hugeImageGetsPowerOfTwoDownscale() {
        val decision = ImageBoundsPolicy.evaluate(8000, 6000)
        assertTrue(decision is BoundsDecision.Allowed)
        val allowed = decision as BoundsDecision.Allowed
        assertEquals(4, allowed.sampleSize)
        assertTrue(maxOf(allowed.sourceWidth, allowed.sourceHeight) / allowed.sampleSize <= ImageBoundsPolicy.MAX_OCR_LONG_EDGE)
    }

    @Test
    fun oversizedAndInvalidImagesAreRejected() {
        assertEquals(
            BoundsDecision.Rejected(RejectReason.TOO_LARGE),
            ImageBoundsPolicy.evaluate(20_000, 1000),
        )
        assertEquals(
            BoundsDecision.Rejected(RejectReason.TOO_LARGE),
            ImageBoundsPolicy.evaluate(10_000, 10_000),
        )
        assertEquals(
            BoundsDecision.Rejected(RejectReason.INVALID_DIMENSIONS),
            ImageBoundsPolicy.evaluate(0, 100),
        )
    }

    @Test
    fun tinyImageSuggestsUpscaleForOcr() {
        val decision = ImageBoundsPolicy.evaluate(320, 200)
        assertTrue(decision is BoundsDecision.Allowed)
        assertTrue((decision as BoundsDecision.Allowed).suggestedUpscaleForOcr)
        assertEquals(1, decision.sampleSize)
    }
}
