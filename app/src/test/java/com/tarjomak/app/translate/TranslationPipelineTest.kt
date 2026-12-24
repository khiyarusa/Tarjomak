package com.tarjomak.app.translate

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TranslationPipelineTest {
    private class FakeTranslator : Translator {
        override val engineId: String = "fake"
        var calls = 0
        override fun translate(text: String, direction: TranslationDirection): TranslationOutcome {
            calls += 1
            if (text == "fail") return TranslationOutcome.Failure(TranslationFailure.ENGINE_FAILURE)
            return TranslationOutcome.Success(
                text.replace("hello", "سلام"),
                engineId,
                direction,
                needsReview = false,
            )
        }
    }

    private fun input(segments: List<String>) = PipelineInput(
        segments = segments.mapIndexed { i, text -> PipelineSegment("b$i", text) },
        direction = TranslationDirection.EN_FA,
        imageHash = "img-hash",
        ocrVersion = "ocr1",
        modelVersion = "model1",
    )

    @Test
    fun emitsProgressiveResultsAndCaches() = runBlocking {
        val translator = FakeTranslator()
        val cache = InMemoryTranslationCache()
        val pipeline = TranslationPipeline(cache)
        val events = pipeline.run(
            input(listOf("hello world", "hello again")),
            translator,
        ).toList()
        assertEquals(PipelineEvent.Started(2), events.first())
        val progress = events.filterIsInstance<PipelineEvent.SegmentTranslated>()
        assertEquals(2, progress.size)
        assertEquals(1, progress[0].completed)
        assertEquals("سلام world", progress[0].segment.translatedText)
        val finished = events.last() as PipelineEvent.Finished
        assertFalse(finished.fromCache)
        assertFalse(finished.partialFailure)
        assertEquals(2, translator.calls)

        val second = pipeline.run(input(listOf("hello world", "hello again")), translator).toList()
        val cachedFinished = second.last() as PipelineEvent.Finished
        assertTrue(cachedFinished.fromCache)
        assertEquals(2, translator.calls)
    }

    @Test
    fun protectsUrlsNumbersAndAppliesGlossary() = runBlocking {
        val translator = object : Translator {
            override val engineId: String = "echo"
            override fun translate(text: String, direction: TranslationDirection): TranslationOutcome =
                TranslationOutcome.Success(text.replace("hello", "سلام"), engineId, direction)
        }
        val pipeline = TranslationPipeline(InMemoryTranslationCache())
        val request = input(listOf("hello https://example.com price 42 brand")).copy(
            glossary = listOf(GlossaryHookTerm("brand", "برند")),
        )
        val events = pipeline.run(request, translator).toList()
        val translated = (events.last() as PipelineEvent.Finished).segments.single().translatedText
        assertEquals("سلام https://example.com price 42 برند", translated)
    }

    @Test
    fun reportsPartialFailure() = runBlocking {
        val translator = FakeTranslator()
        val pipeline = TranslationPipeline(InMemoryTranslationCache())
        val events = pipeline.run(input(listOf("hello", "fail")), translator).toList()
        val finished = events.last() as PipelineEvent.Finished
        assertTrue(finished.partialFailure)
        assertEquals(1, finished.segments.size)
        val callsAfterFirst = translator.calls
        val second = pipeline.run(input(listOf("hello", "fail")), translator).toList()
        assertFalse((second.last() as PipelineEvent.Finished).fromCache)
        assertTrue(translator.calls > callsAfterFirst)
    }

    @Test
    fun cancelsBetweenProgressiveSegments() = runBlocking {
        val translator = FakeTranslator()
        val pipeline = TranslationPipeline(InMemoryTranslationCache())
        val events = mutableListOf<PipelineEvent>()
        var cancelled = false
        val job = launch {
            try {
                pipeline.run(input(listOf("hello", "hello", "hello")), translator).collect { event ->
                    events.add(event)
                    if (event is PipelineEvent.SegmentTranslated) {
                        throw CancellationException("user cancelled")
                    }
                }
            } catch (e: CancellationException) {
                cancelled = true
                throw e
            }
        }
        job.join()
        assertTrue(cancelled)
        assertFalse(events.any { it is PipelineEvent.Finished })
        assertEquals(1, translator.calls)
    }

    @Test
    fun cacheKeyInvalidatesWhenGlossaryVersionChanges() = runBlocking {
        val translator = FakeTranslator()
        val cache = InMemoryTranslationCache()
        val pipeline = TranslationPipeline(cache)
        val base = input(listOf("hello"))
        pipeline.run(base.copy(glossaryVersion = "1"), translator).toList()
        val callsAfterFirst = translator.calls
        val updated = pipeline.run(base.copy(glossaryVersion = "2"), translator).toList()
        assertFalse((updated.last() as PipelineEvent.Finished).fromCache)
        assertTrue(translator.calls > callsAfterFirst)
    }

    @Test
    fun cacheEvictsOldEntries() {
        val cache = InMemoryTranslationCache(maxEntries = 2)
        cache.put("a", emptyList())
        cache.put("b", emptyList())
        cache.get("a")
        cache.put("c", emptyList())
        assertEquals(2, cache.size())
        assertEquals(null, cache.get("b"))
    }
}
