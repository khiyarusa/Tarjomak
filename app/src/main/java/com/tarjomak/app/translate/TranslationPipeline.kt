package com.tarjomak.app.translate

import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.security.MessageDigest

data class GlossaryHookTerm(
    val source: String,
    val target: String,
    val caseSensitive: Boolean = false,
)

data class PipelineSegment(
    val id: String,
    val text: String,
)

data class TranslatedSegment(
    val id: String,
    val sourceText: String,
    val translatedText: String,
    val needsReview: Boolean,
    val engineId: String,
)

data class PipelineInput(
    val segments: List<PipelineSegment>,
    val direction: TranslationDirection,
    val imageHash: String,
    val ocrVersion: String,
    val modelVersion: String,
    val glossaryVersion: String = "0",
    val glossary: List<GlossaryHookTerm> = emptyList(),
)

sealed interface PipelineEvent {
    data class Started(val total: Int) : PipelineEvent
    data class SegmentTranslated(
        val completed: Int,
        val total: Int,
        val segment: TranslatedSegment,
    ) : PipelineEvent
    data class Finished(
        val segments: List<TranslatedSegment>,
        val fromCache: Boolean,
        val partialFailure: Boolean,
    ) : PipelineEvent
}

/** Protected spans restored after MT. */
data class ProtectedText(val text: String, val placeholders: Map<String, String>)

object PlaceholderProtector {
    private val patterns = listOf(
        Regex("""(?i)\bhttps?://[^\s<>"']+|\bwww\.[^\s<>"']+"""),
        Regex("""(?i)\b[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}\b"""),
        Regex("""\b[A-Za-z]+_[A-Za-z0-9_]+\b|\b[A-Za-z]+-[A-Za-z0-9-]+\b|\bv\d+(?:\.\d+)+\b"""),
        Regex("""\b\d+(?:[.,:/-]\d+)*%?|[۰-۹٠-٩]+(?:[.,:/-][۰-۹٠-٩]+)*%?"""),
        Regex("""\{[A-Za-z_][A-Za-z0-9_]*\}|%\d+\$[sd]|%[sd]"""),
        Regex("""\B@[A-Za-z0-9_]{2,32}|\B#[\p{L}\p{N}_]{2,}"""),
    )

    fun protect(input: String): ProtectedText {
        var prefix = "__TM"
        while (input.contains(prefix)) prefix += "X"
        prefix += "_"
        val occupied = mutableListOf<IntRange>()
        val spans = mutableListOf<IntRange>()
        for (pattern in patterns) {
            for (match in pattern.findAll(input)) {
                val range = match.range
                if (range.isEmpty() || match.value.isBlank()) continue
                if (occupied.none { it.first <= range.last && range.first <= it.last }) {
                    occupied.add(range)
                    spans.add(range)
                }
            }
        }
        spans.sortBy { it.first }
        val output = StringBuilder()
        val placeholders = LinkedHashMap<String, String>()
        var cursor = 0
        spans.forEachIndexed { index, range ->
            output.append(input, cursor, range.first)
            val token = "$prefix$index"
            output.append(token)
            placeholders[token] = input.substring(range.first, range.last + 1)
            cursor = range.last + 1
        }
        output.append(input, cursor, input.length)
        return ProtectedText(output.toString(), placeholders)
    }

    fun restore(text: String, placeholders: Map<String, String>): String {
        var result = text
        placeholders.forEach { (token, original) -> result = result.replace(token, original) }
        return result
    }
}

object GlossaryHooks {
    fun applyPre(input: String, glossary: List<GlossaryHookTerm>): Pair<String, Map<String, String>> {
        var text = input
        var prefix = "__GL"
        while (input.contains(prefix)) prefix += "X"
        prefix += "_"
        val tokens = LinkedHashMap<String, String>()
        val sorted = glossary.filter { it.source.isNotBlank() }.sortedByDescending { it.source.length }
        sorted.forEachIndexed { index, term ->
            val options = if (term.caseSensitive) emptySet() else setOf(RegexOption.IGNORE_CASE)
            val regex = Regex(
                "(?<![\\p{L}\\p{N}_])${Regex.escape(term.source)}(?![\\p{L}\\p{N}_])",
                options,
            )
            val token = "$prefix${tokens.size}"
            var replaced = false
            text = regex.replace(text) {
                replaced = true
                token
            }
            if (replaced) tokens[token] = term.target
        }
        return text to tokens
    }
}

val defaultPipelineCache = InMemoryTranslationCache()

class InMemoryTranslationCache(private val maxEntries: Int = 64) {
    private val map = object : LinkedHashMap<String, List<TranslatedSegment>>(16, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, List<TranslatedSegment>>?): Boolean =
            size > maxEntries
    }

    @Synchronized
    fun get(key: String): List<TranslatedSegment>? = map[key]

    @Synchronized
    fun put(key: String, value: List<TranslatedSegment>) {
        map[key] = value
    }

    @Synchronized
    fun size(): Int = map.size

    @Synchronized
    fun clear() = map.clear()
}

object PipelineCacheKey {
    fun compute(input: PipelineInput): String {
        val joined = listOf(
            input.imageHash,
            input.ocrVersion,
            input.modelVersion,
            input.glossaryVersion,
            input.direction.name,
        ).joinToString("|")
        val bytes = MessageDigest.getInstance("SHA-256").digest(joined.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}

class TranslationPipeline(private val cache: InMemoryTranslationCache = defaultPipelineCache) {
    fun run(input: PipelineInput, translator: Translator): Flow<PipelineEvent> = flow {
        val activeSegments = input.segments.filter { it.text.isNotBlank() }
        val total = activeSegments.size
        val key = PipelineCacheKey.compute(input)
        val cached = cache.get(key)
        if (cached != null) {
            emit(PipelineEvent.Started(total))
            cached.forEachIndexed { index, segment ->
                emit(PipelineEvent.SegmentTranslated(index + 1, total, segment))
            }
            emit(PipelineEvent.Finished(cached, fromCache = true, partialFailure = false))
            return@flow
        }
        emit(PipelineEvent.Started(total))
        val results = mutableListOf<TranslatedSegment>()
        var failures = 0
        activeSegments.forEachIndexed { index, segment ->
            currentCoroutineContext().ensureActive()
            val outcome = translateSegment(segment, input, translator)
            if (outcome == null) {
                failures += 1
            } else {
                results.add(outcome)
                emit(PipelineEvent.SegmentTranslated(index + 1, total, outcome))
            }
            currentCoroutineContext().ensureActive()
        }
        if (failures == 0 && total > 0) {
            cache.put(key, results)
        }
        emit(PipelineEvent.Finished(results, fromCache = false, partialFailure = failures > 0))
    }

    private fun translateSegment(
        segment: PipelineSegment,
        input: PipelineInput,
        translator: Translator,
    ): TranslatedSegment? {
        val (glossaryText, glossaryTokens) = GlossaryHooks.applyPre(segment.text, input.glossary)
        val protected = PlaceholderProtector.protect(glossaryText)
        return when (val outcome = translator.translate(protected.text, input.direction)) {
            is TranslationOutcome.Failure -> null
            is TranslationOutcome.Success -> {
                var restored = PlaceholderProtector.restore(outcome.translatedText, protected.placeholders)
                glossaryTokens.forEach { (token, target) -> restored = restored.replace(token, target) }
                TranslatedSegment(
                    id = segment.id,
                    sourceText = segment.text,
                    translatedText = restored,
                    needsReview = outcome.needsReview,
                    engineId = outcome.engineId,
                )
            }
        }
    }
}
