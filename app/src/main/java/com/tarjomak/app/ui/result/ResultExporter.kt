package com.tarjomak.app.ui.result

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import android.text.TextUtils
import androidx.compose.ui.graphics.asAndroidBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max
import kotlin.math.min

/** Renders translated cards onto a metadata-free PNG copy in app cache. */
object ResultExporter {
    suspend fun exportPng(context: Context, result: ResultData): File? = withContext(Dispatchers.IO) {
        try {
            val exported = render(result)
            val dir = File(context.cacheDir, "exports").apply { mkdirs() }
            dir.listFiles()?.sortedByDescending { it.lastModified() }?.drop(2)?.forEach { it.delete() }
            val file = File(dir, "translated-${System.currentTimeMillis()}.png")
            FileOutputStream(file).use { out ->
                if (!exported.compress(Bitmap.CompressFormat.PNG, 100, out)) return@withContext null
            }
            if (exported !== result.bitmap.asAndroidBitmap()) exported.recycle()
            file
        } catch (_: Exception) {
            null
        } catch (_: OutOfMemoryError) {
            null
        }
    }

    private fun render(result: ResultData): Bitmap {
        val source = result.bitmap.asAndroidBitmap()
        val output = source.copy(Bitmap.Config.ARGB_8888, true)
            ?: Bitmap.createBitmap(source.width, source.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        val background = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xF2FFFFFF.toInt()
            style = Paint.Style.FILL
        }
        val border = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF00695C.toInt()
            style = Paint.Style.STROKE
            strokeWidth = max(2f, output.width / 360f)
        }
        val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF17201E.toInt()
            typeface = Typeface.DEFAULT
        }
        val rtl = result.direction.targetLang == "fa"
        for (card in ExportPlanner.plan(result.blocks, output.width, output.height)) {
            val rect = RectF(
                card.left.toFloat(),
                card.top.toFloat(),
                (card.left + card.width).toFloat(),
                (card.top + card.height).toFloat(),
            )
            val radius = min(card.height, card.width) * 0.16f
            canvas.drawRoundRect(rect, radius, radius, background)
            canvas.drawRoundRect(rect, radius, radius, border)
            paint.textSize = max(12f, min(card.height * 0.42f, 44f))
            var layout = buildLayout(card, paint, rtl)
            if (layout.height > card.height - 10) {
                paint.textSize = max(9f, paint.textSize * 0.75f)
                layout = buildLayout(card, paint, rtl)
            }
            canvas.save()
            canvas.clipRect(rect)
            canvas.translate(card.left + 8f, card.top + 5f)
            layout.draw(canvas)
            canvas.restore()
        }
        return output
    }

    private fun buildLayout(card: ExportCard, paint: TextPaint, rtl: Boolean): StaticLayout {
        val builder = StaticLayout.Builder.obtain(
            card.text,
            0,
            card.text.length,
            paint,
            (card.width - 16).coerceAtLeast(16),
        )
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setIncludePad(false)
            .setMaxLines(4)
            .setEllipsize(TextUtils.TruncateAt.END)
        builder.setTextDirection(
            if (rtl) TextDirectionHeuristics.FIRSTSTRONG_RTL else TextDirectionHeuristics.FIRSTSTRONG_LTR,
        )
        return builder.build()
    }
}
