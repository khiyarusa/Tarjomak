package com.tarjomak.app.ui.result

import android.content.Context
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.pdf.PrintedPdfDocument
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import com.tarjomak.app.R
import java.io.FileOutputStream

/** Text-only print adapter for the current result (original + translation per block). */
class ResultPrintAdapter(
    private val context: Context,
    private val result: ResultData,
    private val blocks: List<ResultBlockUi>,
) : PrintDocumentAdapter() {
    private var attributes: PrintAttributes? = null

    override fun onLayout(
        oldAttributes: PrintAttributes?,
        newAttributes: PrintAttributes,
        cancellationSignal: CancellationSignal?,
        callback: LayoutResultCallback,
        extras: Bundle?,
    ) {
        attributes = newAttributes
        if (cancellationSignal?.isCanceled == true) {
            callback.onLayoutCancelled()
            return
        }
        val info = PrintDocumentInfo.Builder(context.getString(R.string.result_print_job))
            .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
            .build()
        callback.onLayoutFinished(info, true)
    }

    override fun onWrite(
        pages: Array<out PageRange>?,
        destination: ParcelFileDescriptor,
        cancellationSignal: CancellationSignal?,
        callback: WriteResultCallback,
    ) {
        val attrs = attributes ?: PrintAttributes.Builder().build()
        val document = PrintedPdfDocument(context, attrs)
        try {
            val pageWidth = document.pageWidth
            val pageHeight = document.pageHeight
            val margin = (pageWidth * 0.07f).toInt()
            val contentWidth = (pageWidth - margin * 2).coerceAtLeast(120)
            val rtl = result.direction.targetLang == "fa"
            val paint = TextPaint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                textSize = pageHeight * 0.018f
                color = android.graphics.Color.BLACK
            }
            val body = buildString {
                blocks.forEachIndexed { index, block ->
                    append(context.getString(R.string.result_original_label))
                    append('\n')
                    append(block.original)
                    append("\n\n")
                    append(context.getString(R.string.result_translation_label))
                    append('\n')
                    append(block.translated)
                    if (index != blocks.lastIndex) append("\n\n────────\n\n")
                }
            }
            val layout = StaticLayout.Builder.obtain(body, 0, body.length, paint, contentWidth)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setIncludePad(false)
                .setTextDirection(
                    if (rtl) TextDirectionHeuristics.FIRSTSTRONG_RTL else TextDirectionHeuristics.FIRSTSTRONG_LTR,
                )
                .build()
            val usableHeight = pageHeight - margin * 2
            val totalPages = ((layout.height + usableHeight - 1) / usableHeight).coerceAtLeast(1)
            for (pageIndex in 0 until totalPages) {
                if (cancellationSignal?.isCanceled == true) {
                    callback.onWriteCancelled()
                    return
                }
                val page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageIndex + 1).create())
                val canvas = page.canvas
                canvas.save()
                canvas.clipRect(0, 0, pageWidth, pageHeight)
                canvas.translate(margin.toFloat(), margin.toFloat() - pageIndex * usableHeight.toFloat())
                layout.draw(canvas)
                canvas.restore()
                document.finishPage(page)
            }
            FileOutputStream(destination.fileDescriptor).use { document.writeTo(it) }
            callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
        } catch (_: Exception) {
            callback.onWriteFailed(null)
        } finally {
            document.close()
        }
    }
}
