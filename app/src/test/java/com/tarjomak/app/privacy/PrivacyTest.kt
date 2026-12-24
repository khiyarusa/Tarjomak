package com.tarjomak.app.privacy

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class PrivacyTest {
    @get:Rule
    val temp = TemporaryFolder()

    @Test
    fun redactsSensitiveSpans() {
        val redacted = DiagnosticsSanitizer.redactText(
            "Visit https://example.com, mail amin@example.com, call 09121234567",
        )
        assertTrue(redacted.contains("[url]"))
        assertTrue(redacted.contains("[email]"))
        assertTrue(redacted.contains("[number]"))
        assertFalse(redacted.contains("example.com"))
        assertFalse(redacted.contains("amin@"))
        assertFalse(redacted.contains("09121234567"))
    }

    @Test
    fun diagnosticsContainOnlyStructuredSafeFields() {
        val text = DiagnosticsSanitizer.buildRedacted(
            DiagnosticsInput(
                appVersion = "0.1.0",
                contractVersion = 1,
                androidApi = 35,
                abi = "arm64-v8a",
                locale = "fa",
                direction = "EN_FA",
                mediaAccess = "FULL",
                overlayGranted = false,
                notificationsGranted = true,
                historyEnabled = false,
                watcherEnabled = true,
                watcherRunning = true,
                packs = listOf(
                    PackDiagnostic("en-fa", true, "1.0.0", 1234),
                    PackDiagnostic("fa-en", false),
                ),
                lastErrorCode = "bad code https://secret.example",
            ),
        )
        assertTrue(text.contains("app_version=0.1.0"))
        assertTrue(text.contains("packs=en-fa:installed:1.0.0:1234;fa-en:missing"))
        assertTrue(text.contains("last_error_code=none"))
        assertFalse(text.contains("secret"))
        assertFalse(text.contains("https://"))
        assertFalse(text.contains("amin@example.com"))
    }

    @Test
    fun deleteFilesRemovesSelectedEntriesOnly() {
        val root = temp.newFolder("data")
        File(root, "history.json").writeText("[]")
        File(root, "glossary.json").writeText("{}")
        File(root, "model_packs/en-fa/1.0.0").mkdirs()
        assertEquals(2, DataDeleter.deleteFiles(root, listOf("history.json", "glossary.json", "missing")))
        assertFalse(File(root, "history.json").exists())
        assertFalse(File(root, "glossary.json").exists())
        assertTrue(File(root, "model_packs/en-fa/1.0.0").isDirectory)
    }
}
