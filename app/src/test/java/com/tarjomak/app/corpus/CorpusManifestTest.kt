package com.tarjomak.app.corpus

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CorpusManifestTest {
    @Test
    fun manifestHasCoverageAndOnlyDummyData() {
        val stream = checkNotNull(javaClass.getResourceAsStream("/corpus/quality_manifest.json"))
        val root = JSONObject(stream.bufferedReader().use { it.readText() })
        val cases = root.getJSONArray("cases")
        assertTrue(cases.length() >= 120)
        val ids = mutableSetOf<String>()
        val domains = mutableSetOf<String>()
        val themes = mutableSetOf<String>()
        for (i in 0 until cases.length()) {
            val case = cases.getJSONObject(i)
            assertTrue(ids.add(case.getString("id")))
            assertTrue(case.getBoolean("dummyData"))
            domains.add(case.getString("domain"))
            themes.add(case.getString("theme"))
            assertTrue(case.getInt("imageWidth") > 0)
            assertTrue(case.getInt("imageHeight") > 0)
        }
        assertEquals(12, domains.size)
        assertTrue(themes.containsAll(setOf("light", "dark")))
        assertEquals(126, cases.length())
        assertEquals(0.92, root.getJSONObject("ocrGates").getDouble("blockRecall"), 0.0001)
        assertEquals(4.0, root.getJSONObject("mtGates").getDouble("humanAdequacyMedian"), 0.0001)
    }
}
