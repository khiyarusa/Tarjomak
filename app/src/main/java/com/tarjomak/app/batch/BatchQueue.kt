package com.tarjomak.app.batch

enum class BatchItemState {
    QUEUED,
    PROCESSING,
    DONE,
    FAILED,
    CANCELLED,
}

data class BatchItem(
    val id: String,
    val uri: String,
    val state: BatchItemState = BatchItemState.QUEUED,
    val originalText: String = "",
    val translatedText: String = "",
    val error: String? = null,
)

data class BatchProgress(val completed: Int, val total: Int, val active: Boolean)

/** Pure sequential batch queue with cancellation and progress. */
class BatchQueue {
    private val items = mutableListOf<BatchItem>()

    fun enqueue(entries: List<Pair<String, String>>): List<BatchItem> {
        val added = entries.map { (id, uri) -> BatchItem(id = id, uri = uri) }
        items.addAll(added)
        return added
    }

    fun all(): List<BatchItem> = items.toList()

    fun nextQueued(): BatchItem? {
        val index = items.indexOfFirst { it.state == BatchItemState.QUEUED }
        if (index < 0) return null
        val updated = items[index].copy(state = BatchItemState.PROCESSING)
        items[index] = updated
        return updated
    }

    fun markDone(id: String, original: String, translated: String) {
        update(id) { it.copy(state = BatchItemState.DONE, originalText = original, translatedText = translated, error = null) }
    }

    fun markFailed(id: String, error: String) {
        update(id) { it.copy(state = BatchItemState.FAILED, error = error) }
    }

    fun cancelPending() {
        for (index in items.indices) {
            if (items[index].state == BatchItemState.QUEUED || items[index].state == BatchItemState.PROCESSING) {
                items[index] = items[index].copy(state = BatchItemState.CANCELLED)
            }
        }
    }

    fun clear() = items.clear()

    fun progress(): BatchProgress {
        val total = items.size
        val completed = items.count {
            it.state == BatchItemState.DONE ||
                it.state == BatchItemState.FAILED ||
                it.state == BatchItemState.CANCELLED
        }
        val active = items.any { it.state == BatchItemState.QUEUED || it.state == BatchItemState.PROCESSING }
        return BatchProgress(completed, total, active)
    }

    private fun update(id: String, transform: (BatchItem) -> BatchItem) {
        val index = items.indexOfFirst { it.id == id }
        if (index >= 0) {
            items[index] = transform(items[index])
        }
    }
}
