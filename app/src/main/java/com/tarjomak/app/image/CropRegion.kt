package com.tarjomak.app.image

data class CropRect(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float,
) {
    val width: Float get() = right - left
    val height: Float get() = bottom - top

    fun isValid(minSize: Float = 0.03f): Boolean = width >= minSize && height >= minSize

    fun toPixelBounds(imageWidth: Int, imageHeight: Int): PixelBounds {
        val safeW = imageWidth.coerceAtLeast(1)
        val safeH = imageHeight.coerceAtLeast(1)
        val l = (left * safeW).toInt().coerceIn(0, safeW - 1)
        val t = (top * safeH).toInt().coerceIn(0, safeH - 1)
        val r = (right * safeW).toInt().coerceIn(l + 1, safeW)
        val b = (bottom * safeH).toInt().coerceIn(t + 1, safeH)
        return PixelBounds(l, t, r, b)
    }

    companion object {
        fun fromPoints(x1: Float, y1: Float, x2: Float, y2: Float): CropRect {
            val ax = x1.coerceIn(0f, 1f)
            val ay = y1.coerceIn(0f, 1f)
            val bx = x2.coerceIn(0f, 1f)
            val by = y2.coerceIn(0f, 1f)
            return CropRect(
                left = minOf(ax, bx),
                top = minOf(ay, by),
                right = maxOf(ax, bx),
                bottom = maxOf(ay, by),
            )
        }
    }
}

data class PixelBounds(val left: Int, val top: Int, val right: Int, val bottom: Int) {
    val width: Int get() = right - left
    val height: Int get() = bottom - top
}

class CropRegionList(private val maxRegions: Int = 8) {
    private val regions = mutableListOf<CropRect>()

    fun add(rect: CropRect): Boolean {
        if (!rect.isValid() || regions.size >= maxRegions) return false
        regions.add(rect)
        return true
    }

    fun remove(index: Int): Boolean {
        if (index !in regions.indices) return false
        regions.removeAt(index)
        return true
    }

    fun clear() = regions.clear()

    fun all(): List<CropRect> = regions.toList()

    fun size(): Int = regions.size
}
