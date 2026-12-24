package com.tarjomak.app.data

import android.content.Context
import org.json.JSONObject
import java.io.File

data class JobRecord(
    val id: String,
    val imageUri: String,
    val direction: String,
    val stage: String,
    val updatedAtMs: Long,
)

/** Persists the active import/translation job so process death can resume safely. */
class JobJournal(private val file: File) {
    constructor(context: Context) : this(File(context.filesDir, "job_journal.json"))

    fun save(record: JobRecord): Boolean {
        return try {
            file.parentFile?.mkdirs()
            val temp = File(file.parentFile, "${file.name}.tmp")
            temp.writeText(
                JSONObject()
                    .put("schema", 1)
                    .put("id", record.id)
                    .put("imageUri", record.imageUri)
                    .put("direction", record.direction)
                    .put("stage", record.stage)
                    .put("updatedAtMs", record.updatedAtMs)
                    .toString(),
            )
            if (!temp.renameTo(file)) {
                file.writeText(temp.readText())
                temp.delete()
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    fun load(nowMs: Long = System.currentTimeMillis()): JobRecord? {
        if (!file.isFile) return null
        return try {
            val root = JSONObject(file.readText())
            if (root.optInt("schema", -1) != 1) return null
            val uri = root.optString("imageUri")
            if (uri.isBlank()) return null
            val updated = root.optLong("updatedAtMs", 0L)
            if (updated <= 0L || nowMs - updated > MAX_AGE_MS) return null
            JobRecord(
                id = root.optString("id"),
                imageUri = uri,
                direction = root.optString("direction"),
                stage = root.optString("stage"),
                updatedAtMs = updated,
            )
        } catch (_: Exception) {
            null
        }
    }

    fun clear() {
        try {
            if (file.exists()) file.delete()
        } catch (_: Exception) {
            // Ignore cleanup failure; stale records expire by age.
        }
    }

    private companion object {
        const val MAX_AGE_MS = 24L * 60L * 60L * 1000L
    }
}
