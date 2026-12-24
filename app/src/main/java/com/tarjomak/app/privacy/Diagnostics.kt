package com.tarjomak.app.privacy

data class PackDiagnostic(
    val id: String,
    val installed: Boolean,
    val version: String? = null,
    val sizeBytes: Long = 0L,
)

data class DiagnosticsInput(
    val appVersion: String,
    val contractVersion: Int,
    val androidApi: Int,
    val abi: String,
    val locale: String,
    val direction: String,
    val mediaAccess: String,
    val overlayGranted: Boolean,
    val notificationsGranted: Boolean,
    val historyEnabled: Boolean,
    val watcherEnabled: Boolean,
    val watcherRunning: Boolean,
    val packs: List<PackDiagnostic>,
    val lastErrorCode: String? = null,
)

/** Diagnostics contain no OCR text, image bytes, URLs, emails or user content. */
object DiagnosticsSanitizer {
    private val url = Regex("""(?i)\bhttps?://\S+|\bwww\.\S+""")
    private val email = Regex("""(?i)\b[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}\b""")
    private val digits = Regex("""\b\d{3,}\b""")
    private val errorCode = Regex("""^[A-Z][A-Z0-9_]{1,39}$""")

    fun redactText(text: String): String {
        var result = url.replace(text, "[url]")
        result = email.replace(result, "[email]")
        result = digits.replace(result, "[number]")
        return result.take(2000)
    }

    fun buildRedacted(input: DiagnosticsInput): String {
        val safeError = input.lastErrorCode
            ?.takeIf { errorCode.matches(it) }
            ?: "none"
        val packLines = input.packs.joinToString(";") { pack ->
            val version = pack.version?.takeIf { it.matches(Regex("""[A-Za-z0-9._-]{1,32}""")) } ?: "-"
            "${pack.id}:${if (pack.installed) "installed:$version:${pack.sizeBytes}" else "missing"}"
        }.ifEmpty { "none" }
        return buildString {
            appendLine("app_version=${input.appVersion.take(32)}")
            appendLine("contract_version=${input.contractVersion}")
            appendLine("android_api=${input.androidApi}")
            appendLine("abi=${input.abi.take(32)}")
            appendLine("locale=${input.locale.take(16)}")
            appendLine("direction=${input.direction.take(16)}")
            appendLine("media_access=${input.mediaAccess.take(16)}")
            appendLine("overlay_granted=${input.overlayGranted}")
            appendLine("notifications_granted=${input.notificationsGranted}")
            appendLine("history_enabled=${input.historyEnabled}")
            appendLine("watcher_enabled=${input.watcherEnabled}")
            appendLine("watcher_running=${input.watcherRunning}")
            appendLine("packs=$packLines")
            append("last_error_code=$safeError")
        }.trim()
    }
}
