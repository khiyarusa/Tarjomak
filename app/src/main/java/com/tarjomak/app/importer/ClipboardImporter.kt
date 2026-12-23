package com.tarjomak.app.importer

import android.content.ClipboardManager
import android.content.Context
import android.net.Uri

data class ClipboardPayload(val uri: Uri?, val text: String?)

/** Reads the clipboard only when the user explicitly taps a paste/import action. */
object ClipboardImporter {
    fun read(context: Context): ClipboardPayload? {
        return try {
            val clipboard = context.getSystemService(ClipboardManager::class.java) ?: return null
            val clip = clipboard.primaryClip ?: return null
            if (clip.itemCount == 0) return null
            for (index in 0 until clip.itemCount) {
                val item = clip.getItemAt(index)
                val uri = item.uri
                if (uri != null) {
                    val type = context.contentResolver.getType(uri).orEmpty()
                    if (type.startsWith("image/")) {
                        return ClipboardPayload(uri = uri, text = null)
                    }
                }
                val text = item.text?.toString() ?: item.htmlText?.toString()
                if (!text.isNullOrBlank()) {
                    return ClipboardPayload(uri = null, text = text)
                }
            }
            null
        } catch (_: SecurityException) {
            null
        } catch (_: RuntimeException) {
            null
        }
    }
}
