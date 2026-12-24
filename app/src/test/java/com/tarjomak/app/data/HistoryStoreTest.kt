package com.tarjomak.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class HistoryStoreTest {
    @get:Rule
    val temp = TemporaryFolder()

    @Test
    fun addSearchFavoriteDeleteAndPersist() {
        val file = File(temp.root, "history.json")
        val store = HistoryStore(file)
        val a = store.add("Hello world", "سلام دنیا", "EN_FA", "ocr1", "model1")
        val b = store.add("Settings", "تنظیمات", "EN_FA", "ocr1", "model1")
        assertTrue(a != null && b != null)
        assertEquals(2, store.all().size)
        assertEquals(2, HistoryStore(file).all().size)

        assertEquals(1, store.search("hello").size)
        assertEquals(1, store.search("تنظیم").size)
        assertEquals(2, store.search("").size)
        assertTrue(store.toggleFavorite(a!!.id))
        assertEquals(1, store.search("", favoritesOnly = true).size)
        assertTrue(HistoryStore(file).search("", favoritesOnly = true).single().favorite)

        assertTrue(store.delete(b!!.id))
        assertFalse(store.delete("missing"))
        assertEquals(1, HistoryStore(file).all().size)
        store.deleteAll()
        assertTrue(HistoryStore(file).all().isEmpty())
    }

    @Test
    fun directionFilterUndoRestoreAndExportImportRoundTrip() {
        val store = HistoryStore(File(temp.root, "history.json"))
        val a = store.add("Hello", "سلام", "EN_FA")!!
        val b = store.add("سلام", "Hello", "FA_EN")!!
        store.toggleFavorite(a.id)
        val favoriteSnapshot = store.all().first { it.id == a.id }
        assertEquals(1, store.search("", direction = "EN_FA").size)
        assertEquals(2, store.search("", direction = null).size)
        store.delete(a.id)
        assertEquals(1, store.all().size)
        val restored = store.restore(favoriteSnapshot)!!
        assertEquals(2, store.all().size)
        assertEquals(true, restored.favorite)
        val exported = store.exportJson()
        val other = HistoryStore(File(temp.root, "imported.json"))
        assertEquals(2, other.importJson(exported))
        assertEquals(2, other.all().size)
        assertEquals(null, other.importJson("{bad"))
        assertEquals(2, store.search("hello").size)
    }

    @Test
    fun pruneOlderThanAndSizeBytesAreReported() {
        val file = File(temp.root, "history.json")
        val store = HistoryStore(file)
        store.add("old", "قدیمی", "EN_FA", createdAt = 1_000L)
        store.add("new", "جدید", "FA_EN", createdAt = 10_000L)
        assertTrue(store.sizeBytes() > 0L)
        assertEquals(1, store.pruneOlderThan(5_000L))
        assertEquals(1, store.all().size)
        assertEquals("new", store.all().single().originalText)
        assertEquals(0, store.pruneOlderThan(5_000L))
    }

    @Test
    fun blankAndOversizedInputsAreHandled() {
        val store = HistoryStore(File(temp.root, "history.json"))
        assertEquals(null, store.add("  ", "  ", "EN_FA"))
        assertTrue(store.add("x".repeat(5000), "y", "EN_FA") != null)
        assertFalse(store.toggleFavorite("missing"))
    }
}
