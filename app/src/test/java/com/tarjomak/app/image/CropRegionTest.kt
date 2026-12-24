package com.tarjomak.app.image

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CropRegionTest {
    @Test
    fun pointsAreClampedAndOrdered() {
        val rect = CropRect.fromPoints(0.8f, 0.9f, -0.2f, 0.4f)
        assertEquals(0f, rect.left, 0.0001f)
        assertEquals(0.4f, rect.top, 0.0001f)
        assertEquals(0.8f, rect.right, 0.0001f)
        assertEquals(0.9f, rect.bottom, 0.0001f)
        assertTrue(rect.isValid())
        assertFalse(CropRect.fromPoints(0.1f, 0.1f, 0.11f, 0.12f).isValid())
    }

    @Test
    fun pixelBoundsClampToImage() {
        val bounds = CropRect(0.1f, 0.2f, 0.95f, 0.9f).toPixelBounds(1000, 2000)
        assertEquals(PixelBounds(100, 400, 950, 1800), bounds)
        val tiny = CropRect(0f, 0f, 0f, 0f).toPixelBounds(100, 100)
        assertEquals(1, tiny.width)
        assertEquals(1, tiny.height)
        assertEquals(PixelBounds(0, 0, 1, 1), tiny)
    }

    @Test
    fun regionListEnforcesValidationAndCap() {
        val list = CropRegionList(maxRegions = 2)
        assertFalse(list.add(CropRect.fromPoints(0.1f, 0.1f, 0.12f, 0.12f)))
        val rect = CropRect.fromPoints(0.1f, 0.1f, 0.4f, 0.4f)
        assertTrue(list.add(rect))
        assertTrue(list.add(CropRect.fromPoints(0.5f, 0.5f, 0.8f, 0.8f)))
        assertFalse(list.add(CropRect.fromPoints(0.2f, 0.2f, 0.6f, 0.6f)))
        assertEquals(2, list.size())
        assertTrue(list.remove(0))
        assertFalse(list.remove(5))
        list.clear()
        assertEquals(0, list.size())
    }
}
