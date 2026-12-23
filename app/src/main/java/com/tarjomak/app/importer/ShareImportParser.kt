package com.tarjomak.app.importer

import android.content.Intent
import android.net.Uri
import androidx.core.content.IntentCompat

data class ShareImport(val uri: Uri?, val text: String?)

/** Extracts image/text shares and image views without requesting broad storage access. */
object ShareImportParser {
    fun parse(intent: Intent?): ShareImport? {
        if (intent == null) return null
        return when (intent.action) {
            Intent.ACTION_SEND -> {
                val stream: Uri? = IntentCompat.getParcelableExtra(intent, Intent.EXTRA_STREAM, Uri::class.java)
                val text = intent.getCharSequenceExtra(Intent.EXTRA_TEXT)?.toString()
                when {
                    stream != null -> ShareImport(uri = stream, text = null)
                    !text.isNullOrBlank() -> ShareImport(uri = null, text = text)
                    else -> null
                }
            }
            Intent.ACTION_VIEW -> intent.data?.let { ShareImport(uri = it, text = null) }
            else -> null
        }
    }
}
