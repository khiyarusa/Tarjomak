package com.tarjomak.app.ui.result

import kotlin.math.roundToInt

data class ExportCard(
    val text: String,
    val left: Int,
    val top: Int,
    val width: Int,
    val height: Int,
)

/** Pure pixel layout for exporting translated cards onto the source image. */
object ExportPlanner {
    fun plan(blocks: List<ResultBlockUi>, imageWidth: Int, imageHeight: Int): List<ExportCard> {
        if (imageWidth <= 0 || imageHeight <= 0) return emptyList()
        return blocks.filter { it.translated.isNotBlank() }.map { block ->
            val rawLeft = (block.box.x * imageWidth).roundToInt()
            val rawTop = (block.box.y * imageHeight).roundToInt()
            val rawWidth = (block.box.width * imageWidth).roundToInt()
            val rawHeight = (block.box.height * imageHeight).roundToInt()
            val left = rawLeft.coerceIn(0, (imageWidth - 1).coerceAtLeast(0))
            val top = rawTop.coerceIn(0, (imageHeight - 1).coerceAtLeast(0))
            val minWidth = minOf(96, imageWidth - left)
            val minHeight = minOf(40, imageHeight - top)
            val width = rawWidth.coerceAtLeast(minWidth).coerceAtMost(imageWidth - left)
            val height = rawHeight.coerceAtLeast(minHeight).coerceAtMost(imageHeight - top)
            ExportCard(
                text = block.translated,
                left = left,
                top = top,
                width = width.coerceAtLeast(1),
                height = height.coerceAtLeast(1),
            )
        }
    }
}
