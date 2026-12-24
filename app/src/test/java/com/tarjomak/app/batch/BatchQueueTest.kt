package com.tarjomak.app.batch

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BatchQueueTest {
    @Test
    fun processesSequentiallyAndTracksProgress() {
        val queue = BatchQueue()
        assertEquals(0, queue.all().size)
        queue.enqueue(listOf("a" to "uri:a", "b" to "uri:b"))
        assertEquals(2, queue.progress().total)
        assertTrue(queue.progress().active)
        val first = queue.nextQueued()
        assertEquals("a", first?.id)
        assertEquals(BatchItemState.PROCESSING, first?.state)
        queue.markDone("a", "Hello", "سلام")
        val second = queue.nextQueued()
        assertEquals("b", second?.id)
        queue.markFailed("b", "unreadable")
        assertNull(queue.nextQueued())
        val progress = queue.progress()
        assertEquals(2, progress.completed)
        assertFalse(progress.active)
        assertEquals(BatchItemState.DONE, queue.all()[0].state)
        assertEquals(BatchItemState.FAILED, queue.all()[1].state)
    }

    @Test
    fun cancelMarksPendingAndProcessingCancelled() {
        val queue = BatchQueue()
        queue.enqueue(listOf("a" to "u1", "b" to "u2", "c" to "u3"))
        queue.nextQueued()
        queue.markDone("a", "one", "یک")
        queue.nextQueued()
        queue.cancelPending()
        assertEquals(BatchItemState.DONE, queue.all()[0].state)
        assertEquals(BatchItemState.CANCELLED, queue.all()[1].state)
        assertEquals(BatchItemState.CANCELLED, queue.all()[2].state)
        assertNull(queue.nextQueued())
        val progress = queue.progress()
        assertEquals(3, progress.completed)
        assertFalse(progress.active)
    }

    @Test
    fun clearResetsQueue() {
        val queue = BatchQueue()
        queue.enqueue(listOf("a" to "u1"))
        queue.clear()
        assertTrue(queue.all().isEmpty())
        assertEquals(BatchProgress(0, 0, false), queue.progress())
    }
}
