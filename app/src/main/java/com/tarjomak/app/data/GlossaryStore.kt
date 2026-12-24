package com.tarjomak.app.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

data class GlossaryEntry(
    val id: String,
    val source: String,
    val target: String,
    val direction: String = ANY_DIRECTION,
    val caseSensitive: Boolean = false,
    val createdAt: Long = 0L,
) {
    companion object {
        const val ANY_DIRECTION = "any"
    }
}

sealed interface GlossaryMutationResult {
    data class Added(val entry: GlossaryEntry) : GlossaryMutationResult
    data class Duplicate(val existing: GlossaryEntry) : GlossaryMutationResult
    data class Conflict(val existing: GlossaryEntry) : GlossaryMutationResult
    data class Invalid(val reason: String) : GlossaryMutationResult
}

sealed interface GlossaryImportResult {
    data class Ok(val count: Int) : GlossaryImportResult
    data class Error(val reason: String) : GlossaryImportResult
}

/** App-private JSON glossary with conflict detection and validated import/export. */
class GlossaryStore(private val file: File) {
    constructor(context: Context) : this(File(context.filesDir, "glossary.json"))

    private var entries: List<GlossaryEntry> = load()

    fun all(): List<GlossaryEntry> = entries.sortedBy { it.createdAt }

    fun search(query: String, direction: String? = null): List<GlossaryEntry> {
        val needle = query.trim()
        return entries
            .filter { direction.isNullOrBlank() || it.direction == direction }
            .filter {
                needle.isEmpty() ||
                    it.source.contains(needle, ignoreCase = true) ||
                    it.target.contains(needle, ignoreCase = true)
            }
            .sortedBy { it.createdAt }
    }

    /** Resolves a conflict explicitly: user chose to replace the existing conflicting entry. */
    fun replaceConflict(
        existingId: String,
        source: String,
        target: String,
        direction: String = GlossaryEntry.ANY_DIRECTION,
        caseSensitive: Boolean = false,
        editingId: String? = null,
    ): GlossaryMutationResult {
        val existing = entries.firstOrNull { it.id == existingId }
            ?: return GlossaryMutationResult.Invalid("conflict_missing")
        if (editingId != null && editingId != existing.id) {
            if (!delete(existingId)) return GlossaryMutationResult.Invalid("conflict_delete")
            return update(editingId, source, target, direction, caseSensitive)
        }
        if (editingId == null) {
            if (!delete(existingId)) return GlossaryMutationResult.Invalid("conflict_delete")
            return add(source, target, direction, caseSensitive)
        }
        return update(editingId, source, target, direction, caseSensitive)
    }

    fun add(
        source: String,
        target: String,
        direction: String = GlossaryEntry.ANY_DIRECTION,
        caseSensitive: Boolean = false,
        id: String = UUID.randomUUID().toString(),
        createdAt: Long = System.currentTimeMillis(),
    ): GlossaryMutationResult {
        val validation = validate(source, target)
        if (validation != null) return validation
        val candidate = GlossaryEntry(id, source.trim(), target.trim(), direction.ifBlank { "any" }, caseSensitive, createdAt)
        val existingCheck = checkConflict(candidate, ignoreId = null)
        if (existingCheck != null) return existingCheck
        entries = entries + candidate
        save()
        return GlossaryMutationResult.Added(candidate)
    }

    fun update(
        id: String,
        source: String,
        target: String,
        direction: String,
        caseSensitive: Boolean,
    ): GlossaryMutationResult {
        val index = entries.indexOfFirst { it.id == id }
        if (index < 0) return GlossaryMutationResult.Invalid("not_found")
        val validation = validate(source, target)
        if (validation != null) return validation
        val updated = entries[index].copy(
            source = source.trim(),
            target = target.trim(),
            direction = direction.ifBlank { "any" },
            caseSensitive = caseSensitive,
        )
        val conflict = checkConflict(updated, ignoreId = id)
        if (conflict != null) return conflict
        val mutable = entries.toMutableList()
        mutable[index] = updated
        entries = mutable
        save()
        return GlossaryMutationResult.Added(updated)
    }

    fun delete(id: String): Boolean {
        val filtered = entries.filterNot { it.id == id }
        if (filtered.size == entries.size) return false
        entries = filtered
        save()
        return true
    }

    fun exportJson(): String {
        val root = JSONObject()
            .put("schema", 1)
            .put("entries", entriesToJson(entries))
        return root.toString(2)
    }

    fun importJson(json: String): GlossaryImportResult {
        return try {
            val root = JSONObject(json)
            if (root.optInt("schema", -1) != 1) return GlossaryImportResult.Error("schema")
            val array = root.optJSONArray("entries") ?: return GlossaryImportResult.Error("entries")
            if (array.length() > MAX_ENTRIES) return GlossaryImportResult.Error("too_many")
            val imported = mutableListOf<GlossaryEntry>()
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: return GlossaryImportResult.Error("entry")
                val source = obj.optString("source")
                val target = obj.optString("target")
                if (source.isBlank() || target.isBlank() || source.length > MAX_LENGTH || target.length > MAX_LENGTH) {
                    return GlossaryImportResult.Error("invalid_entry")
                }
                val entry = GlossaryEntry(
                    id = obj.optString("id").ifBlank { UUID.randomUUID().toString() },
                    source = source.trim(),
                    target = target.trim(),
                    direction = obj.optString("direction").ifBlank { "any" },
                    caseSensitive = obj.optBoolean("caseSensitive", false),
                    createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
                )
                if (imported.any { conflicts(it, entry) }) return GlossaryImportResult.Error("conflict")
                imported.add(entry)
            }
            val merged = entries.toMutableList()
            var added = 0
            for (entry in imported) {
                val existing = merged.firstOrNull { it.id == entry.id || conflicts(it, entry) }
                if (existing != null) {
                    if (existing.source.equals(entry.source, ignoreCase = !entry.caseSensitive) &&
                        existing.target == entry.target &&
                        existing.direction == entry.direction
                    ) {
                        continue
                    }
                    return GlossaryImportResult.Error("conflict")
                }
                merged.add(entry)
                added += 1
            }
            if (merged.size > MAX_ENTRIES) return GlossaryImportResult.Error("too_many")
            entries = merged
            save()
            GlossaryImportResult.Ok(added)
        } catch (_: Exception) {
            GlossaryImportResult.Error("invalid_json")
        }
    }

    private fun validate(source: String, target: String): GlossaryMutationResult.Invalid? {
        val s = source.trim()
        val t = target.trim()
        if (s.isEmpty() || t.isEmpty() || s.length > MAX_LENGTH || t.length > MAX_LENGTH) {
            return GlossaryMutationResult.Invalid("invalid_entry")
        }
        return null
    }

    private fun checkConflict(candidate: GlossaryEntry, ignoreId: String?): GlossaryMutationResult? {
        val existing = entries.firstOrNull { it.id != ignoreId && conflicts(it, candidate) }
            ?: return null
        return if (existing.target == candidate.target) {
            GlossaryMutationResult.Duplicate(existing)
        } else {
            GlossaryMutationResult.Conflict(existing)
        }
    }

    private fun conflicts(a: GlossaryEntry, b: GlossaryEntry): Boolean {
        if (a.direction != b.direction) return false
        val ignoreCase = !(a.caseSensitive && b.caseSensitive)
        return a.source.equals(b.source, ignoreCase = ignoreCase)
    }

    private fun load(): List<GlossaryEntry> {
        if (!file.isFile) return emptyList()
        return try {
            val root = JSONObject(file.readText())
            if (root.optInt("schema", -1) != 1) return emptyList()
            val array = root.optJSONArray("entries") ?: return emptyList()
            val result = mutableListOf<GlossaryEntry>()
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val source = obj.optString("source")
                val target = obj.optString("target")
                if (source.isBlank() || target.isBlank()) continue
                result.add(
                    GlossaryEntry(
                        id = obj.optString("id").ifBlank { UUID.randomUUID().toString() },
                        source = source,
                        target = target,
                        direction = obj.optString("direction").ifBlank { "any" },
                        caseSensitive = obj.optBoolean("caseSensitive", false),
                        createdAt = obj.optLong("createdAt", 0L),
                    ),
                )
            }
            result
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun save() {
        try {
            file.parentFile?.mkdirs()
            val temp = File(file.parentFile, "${file.name}.tmp")
            temp.writeText(exportJson())
            if (!temp.renameTo(file)) {
                file.writeText(temp.readText())
                temp.delete()
            }
        } catch (_: Exception) {
            // Keep in-memory state; next save retries.
        }
    }

    private fun entriesToJson(items: List<GlossaryEntry>): JSONArray {
        val array = JSONArray()
        items.forEach { entry ->
            array.put(
                JSONObject()
                    .put("id", entry.id)
                    .put("source", entry.source)
                    .put("target", entry.target)
                    .put("direction", entry.direction)
                    .put("caseSensitive", entry.caseSensitive)
                    .put("createdAt", entry.createdAt),
            )
        }
        return array
    }

    private companion object {
        const val MAX_ENTRIES = 1000
        const val MAX_LENGTH = 200
    }
}
