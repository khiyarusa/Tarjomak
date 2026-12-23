package com.tarjomak.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class GlossaryStoreTest {
    @get:Rule
    val temp = TemporaryFolder()

    @Test
    fun crudPersistsAndDetectsConflicts() {
        val file = File(temp.root, "glossary.json")
        val store = GlossaryStore(file)
        assertTrue(store.all().isEmpty())
        val added = store.add("brand", "برند")
        assertTrue(added is GlossaryMutationResult.Added)
        val entry = (added as GlossaryMutationResult.Added).entry
        assertEquals(1, store.all().size)

        val duplicate = store.add("BRAND", "برند")
        assertTrue(duplicate is GlossaryMutationResult.Duplicate)
        val conflict = store.add("brand", "نام تجاری")
        assertTrue(conflict is GlossaryMutationResult.Conflict)
        assertEquals(1, store.all().size)

        val reloaded = GlossaryStore(file)
        assertEquals(listOf(entry), reloaded.all())
        assertTrue(reloaded.update(entry.id, "brand", "نشان", "any", false) is GlossaryMutationResult.Added)
        assertEquals("نشان", GlossaryStore(file).all().single().target)
        assertTrue(reloaded.delete(entry.id))
        assertFalse(reloaded.delete("missing"))
        assertTrue(GlossaryStore(file).all().isEmpty())
    }

    @Test
    fun importExportRoundTripsAndRejectsBadInput() {
        val file = File(temp.root, "glossary.json")
        val store = GlossaryStore(file)
        store.add("API", "رابط", "en->fa", true)
        store.add("cat", "گربه")
        val exported = store.exportJson()

        val imported = GlossaryStore(File(temp.root, "imported.json"))
        val result = imported.importJson(exported)
        assertTrue(result is GlossaryImportResult.Ok)
        assertEquals(2, (result as GlossaryImportResult.Ok).count)
        assertEquals(2, imported.all().size)

        assertTrue(imported.importJson("{") is GlossaryImportResult.Error)
        assertTrue(imported.importJson("{\"schema\":2,\"entries\":[]}") is GlossaryImportResult.Error)
        assertTrue(
            imported.importJson(
                "{\"schema\":1,\"entries\":[{\"source\":\"cat\",\"target\":\"گربه دیگر\",\"direction\":\"any\"}]}",
            ) is GlossaryImportResult.Error,
        )
        assertEquals(2, imported.all().size)
    }

    @Test
    fun invalidEntriesAreRejected() {
        val store = GlossaryStore(File(temp.root, "glossary.json"))
        assertTrue(store.add("  ", "x") is GlossaryMutationResult.Invalid)
        assertTrue(store.add("x", "  ") is GlossaryMutationResult.Invalid)
        assertTrue(store.add("a".repeat(201), "x") is GlossaryMutationResult.Invalid)
    }
}
