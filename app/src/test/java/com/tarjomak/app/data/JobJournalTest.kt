package com.tarjomak.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class JobJournalTest {
    @get:Rule
    val temp = TemporaryFolder()

    @Test
    fun savesLoadsAndClearsJobRecord() {
        val file = File(temp.root, "job.json")
        val journal = JobJournal(file)
        assertNull(journal.load())
        val record = JobRecord("id1", "content://media/1", "EN_FA", "processing", 1_000_000L)
        assertTrue(journal.save(record))
        assertEquals(record, JobJournal(file).load(nowMs = 1_000_500L))
        journal.clear()
        assertNull(JobJournal(file).load(nowMs = 1_000_500L))
    }

    @Test
    fun ignoresExpiredAndCorruptJournal() {
        val file = File(temp.root, "job.json")
        val journal = JobJournal(file)
        val old = JobRecord("id1", "content://media/1", "EN_FA", "processing", 1L)
        assertTrue(journal.save(old))
        assertNull(journal.load(nowMs = 48L * 60L * 60L * 1000L))
        file.writeText("{broken")
        assertNull(journal.load())
        assertTrue(journal.save(old))
        file.writeText("{\"schema\":2}")
        assertNull(journal.load())
    }
}
