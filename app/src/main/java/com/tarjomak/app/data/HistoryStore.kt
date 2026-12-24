package com.tarjomak.app.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

data class HistoryItem(
    val id: String,
    val createdAt: Long,
    val direction: String,
    val originalText: String,
    val translatedText: String,
    val favorite: Boolean = false,
    val ocrVersion: String = "",
    val modelVersion: String = "",
    val imageRef: String? = null,
)

/** App-private opt-in history store with search and favorites; capped to a safe size. */
class HistoryStore(private val file: File) {
    constructor(context: Context) : this(File(context.filesDir, "history.json"))

    private var items: List<HistoryItem> = load()

    fun all(): List<HistoryItem> = items.sortedByDescending { it.createdAt }

    fun add(
        originalText: String,
        translatedText: String,
        direction: String,
        ocrVersion: String = "",
        modelVersion: String = "",
        imageRef: String? = null,
        id: String = UUID.randomUUID().toString(),
        createdAt: Long = System.currentTimeMillis(),
    ): HistoryItem? {
        if (originalText.isBlank() && translatedText.isBlank()) return null
        val item = HistoryItem(
            id = id,
            createdAt = createdAt,
            direction = direction,
            originalText = originalText,
            translatedText = translatedText,
            favorite = false,
            ocrVersion = ocrVersion,
            modelVersion = modelVersion,
            imageRef = imageRef,
        )
        val merged = (items.filterNot { it.id == id } + item).sortedByDescending { it.createdAt }
        items = merged.take(MAX_ITEMS)
        save()
        return item
    }

    fun search(
        query: String = "",
        favoritesOnly: Boolean = false,
        direction: String? = null,
    ): List<HistoryItem> {
        val needle = query.trim()
        return items.asSequence()
            .filter { !favoritesOnly || it.favorite }
            .filter { direction.isNullOrBlank() || it.direction == direction }
            .filter { item ->
                needle.isEmpty() ||
                    item.originalText.contains(needle, ignoreCase = true) ||
                    item.translatedText.contains(needle, ignoreCase = true)
            }
            .sortedByDescending { it.createdAt }
            .toList()
    }

    fun toggleFavorite(id: String): Boolean {
        val index = items.indexOfFirst { it.id == id }
        if (index < 0) return false
        val mutable = items.toMutableList()
        mutable[index] = mutable[index].copy(favorite = !mutable[index].favorite)
        items = mutable
        save()
        return true
    }

    fun delete(id: String): Boolean {
        val filtered = items.filterNot { it.id == id }
        if (filtered.size == items.size) return false
        items = filtered
        save()
        return true
    }

    fun deleteAll() {
        items = emptyList()
        save()
    }

    fun pruneOlderThan(cutoffMs: Long): Int {
        val kept = items.filter { it.createdAt >= cutoffMs }
        val removed = items.size - kept.size
        if (removed > 0) {
            items = kept
            save()
        }
        return removed
    }

    fun sizeBytes(): Long = if (file.isFile) file.length() else 0L

    fun restore(item: HistoryItem): HistoryItem? {
        val restored = add(
            originalText = item.originalText,
            translatedText = item.translatedText,
            direction = item.direction,
            ocrVersion = item.ocrVersion,
            modelVersion = item.modelVersion,
            imageRef = item.imageRef,
            id = item.id,
            createdAt = item.createdAt,
        ) ?: return null
        if (item.favorite) toggleFavorite(restored.id)
        return restored.copy(favorite = item.favorite)
    }

    fun exportJson(): String {
        val array = JSONArray()
        items.forEach { item ->
            array.put(
                JSONObject()
                    .put("id", item.id)
                    .put("createdAt", item.createdAt)
                    .put("direction", item.direction)
                    .put("originalText", item.originalText)
                    .put("translatedText", item.translatedText)
                    .put("favorite", item.favorite)
                    .put("ocrVersion", item.ocrVersion)
                    .put("modelVersion", item.modelVersion)
                    .put("imageRef", item.imageRef ?: ""),
            )
        }
        return JSONObject().put("schema", 1).put("items", array).toString(2)
    }

    fun importJson(json: String): Int? {
        return try {
            val root = JSONObject(json)
            if (root.optInt("schema", -1) != 1) return null
            val array = root.optJSONArray("items") ?: return null
            if (array.length() > MAX_ITEMS) return null
            var added = 0
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: return null
                val item = HistoryItem(
                    id = obj.optString("id").ifBlank { UUID.randomUUID().toString() },
                    createdAt = obj.optLong("createdAt", 0L),
                    direction = obj.optString("direction"),
                    originalText = obj.optString("originalText"),
                    translatedText = obj.optString("translatedText"),
                    favorite = obj.optBoolean("favorite", false),
                    ocrVersion = obj.optString("ocrVersion"),
                    modelVersion = obj.optString("modelVersion"),
                    imageRef = obj.optString("imageRef").ifBlank { null },
                )
                if (item.originalText.isBlank() && item.translatedText.isBlank()) return null
                if (items.none { it.id == item.id }) {
                    items = (items + item).sortedByDescending { it.createdAt }.take(MAX_ITEMS)
                    added += 1
                }
            }
            save()
            added
        } catch (_: Exception) {
            null
        }
    }

    private fun load(): List<HistoryItem> {
        if (!file.isFile) return emptyList()
        return try {
            val root = JSONObject(file.readText())
            if (root.optInt("schema", -1) != 1) return emptyList()
            val array = root.optJSONArray("items") ?: return emptyList()
            val result = mutableListOf<HistoryItem>()
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val original = obj.optString("originalText")
                val translated = obj.optString("translatedText")
                if (original.isBlank() && translated.isBlank()) continue
                result.add(
                    HistoryItem(
                        id = obj.optString("id").ifBlank { UUID.randomUUID().toString() },
                        createdAt = obj.optLong("createdAt", 0L),
                        direction = obj.optString("direction"),
                        originalText = original,
                        translatedText = translated,
                        favorite = obj.optBoolean("favorite", false),
                        ocrVersion = obj.optString("ocrVersion"),
                        modelVersion = obj.optString("modelVersion"),
                        imageRef = obj.optString("imageRef").ifBlank { null },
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
            val array = JSONArray()
            items.forEach { item ->
                array.put(
                    JSONObject()
                        .put("id", item.id)
                        .put("createdAt", item.createdAt)
                        .put("direction", item.direction)
                        .put("originalText", item.originalText)
                        .put("translatedText", item.translatedText)
                        .put("favorite", item.favorite)
                        .put("ocrVersion", item.ocrVersion)
                        .put("modelVersion", item.modelVersion)
                        .put("imageRef", item.imageRef ?: ""),
                )
            }
            val json = JSONObject().put("schema", 1).put("items", array).toString()
            val temp = File(file.parentFile, "${file.name}.tmp")
            temp.writeText(json)
            if (!temp.renameTo(file)) {
                file.writeText(temp.readText())
                temp.delete()
            }
        } catch (_: Exception) {
            // Keep in-memory state; next save retries.
        }
    }

    private companion object {
        const val MAX_ITEMS = 500
    }
}
