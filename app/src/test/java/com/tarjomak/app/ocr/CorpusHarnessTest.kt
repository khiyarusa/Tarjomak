package com.tarjomak.app.ocr

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Corpus harness v1: validates mapping shapes against a small golden fixture. */
class CorpusHarnessTest {
    private fun parseBox(obj: JSONObject) = NormalizedBox(
        x = obj.getDouble("x").toFloat(),
        y = obj.getDouble("y").toFloat(),
        width = obj.getDouble("width").toFloat(),
        height = obj.getDouble("height").toFloat(),
    )

    private fun parseResult(case: JSONObject): OcrResult {
        val blocksJson = case.getJSONArray("blocks")
        val blocks = (0 until blocksJson.length()).map { b ->
            val block = blocksJson.getJSONObject(b)
            val linesJson = block.optJSONArray("lines")
            val lines = if (linesJson == null) {
                emptyList()
            } else {
                (0 until linesJson.length()).map { l ->
                    val line = linesJson.getJSONObject(l)
                    val elementsJson = line.optJSONArray("elements")
                    val elements = if (elementsJson == null) {
                        emptyList()
                    } else {
                        (0 until elementsJson.length()).map { e ->
                            val element = elementsJson.getJSONObject(e)
                            OcrElement(
                                text = element.getString("text"),
                                box = parseBox(element.getJSONObject("box")),
                                confidence = element.getDouble("confidence").toFloat(),
                            )
                        }
                    }
                    OcrLine(
                        text = line.getString("text"),
                        box = parseBox(line.getJSONObject("box")),
                        confidence = line.getDouble("confidence").toFloat(),
                        angle = line.optDouble("angle", 0.0).toFloat(),
                        elements = elements,
                    )
                }
            }
            OcrBlock(
                text = block.getString("text"),
                box = parseBox(block.getJSONObject("box")),
                confidence = block.getDouble("confidence").toFloat(),
                lines = lines,
            )
        }
        return OcrResult(
            engineId = "corpus-fixture",
            engineVersion = "1",
            imageWidth = case.getInt("imageWidth"),
            imageHeight = case.getInt("imageHeight"),
            blocks = blocks,
        )
    }

    @Test
    fun goldenFixtureMapsAndValidates() {
        val stream = checkNotNull(javaClass.getResourceAsStream("/corpus/harness_v1.json")) {
            "missing harness_v1.json"
        }
        val root = JSONObject(stream.bufferedReader().use { it.readText() })
        assertEquals(1, root.getInt("schema"))
        val cases = root.getJSONArray("cases")
        var totalBlocks = 0
        var totalLines = 0
        var totalElements = 0
        for (i in 0 until cases.length()) {
            val result = parseResult(cases.getJSONObject(i))
            assertEquals(OcrValidation.Valid, OcrResultValidator.validate(result))
            totalBlocks += result.blocks.size
            totalLines += result.blocks.sumOf { it.lines.size }
            totalElements += result.blocks.sumOf { block -> block.lines.sumOf { it.elements.size } }
        }
        assertEquals(3, cases.length())
        assertEquals(4, totalBlocks)
        assertEquals(2, totalLines)
        assertEquals(3, totalElements)
        assertTrue(totalBlocks >= 3)
    }
}
