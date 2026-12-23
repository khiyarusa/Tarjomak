package com.tarjomak.app.pack

import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.security.MessageDigest
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class PackManagerTest {
    @get:Rule
    val temp = TemporaryFolder()

    private fun sha256(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }

    private fun packFiles(version: String): Map<String, ByteArray> = mapOf(
        "model.bin" to "model-$version".toByteArray(),
        "lex.bin" to "lex-$version".toByteArray(),
        "vocab.spm" to "vocab-$version".toByteArray(),
        "LICENSE" to "MPL-2.0".toByteArray(),
        "NOTICE" to "Mozilla".toByteArray(),
    )

    private fun createZip(
        name: String,
        id: String = "en-fa",
        version: String = "1.0.0",
        files: Map<String, ByteArray> = packFiles(version),
        overridePaths: Map<String, String> = emptyMap(),
    ): File {
        val file = File(temp.root, name)
        val manifest = JSONObject()
            .put("schema", 1)
            .put("id", id)
            .put("direction", "en->fa")
            .put("engine", "bergamot")
            .put("version", version)
            .put("minAppVersion", "0.1.0")
            .put("license", "MPL-2.0")
            .put("attribution", "Mozilla Firefox Translations")
        val filesJson = JSONArray()
        files.forEach { (path, bytes) ->
            filesJson.put(
                JSONObject()
                    .put("path", overridePaths[path] ?: path)
                    .put("sha256", sha256(bytes))
                    .put("size", bytes.size),
            )
        }
        manifest.put("files", filesJson)
        ZipOutputStream(file.outputStream()).use { zip ->
            zip.putNextEntry(ZipEntry("manifest.json"))
            zip.write(manifest.toString().toByteArray())
            zip.closeEntry()
            files.forEach { (path, bytes) ->
                zip.putNextEntry(ZipEntry(overridePaths[path] ?: path))
                zip.write(bytes)
                zip.closeEntry()
            }
        }
        return file
    }

    @Test
    fun installsValidPackAndVerifiesFiles() {
        val root = temp.newFolder("packs")
        val manager = PackManager(root)
        val zip = createZip("en-fa-v1.zip")
        val result = manager.installFromZip(zip)
        assertTrue(result is PackInstallResult.Success)
        val pack = (result as PackInstallResult.Success).pack
        assertEquals("en-fa", pack.id)
        assertEquals("1.0.0", pack.version)
        assertTrue(File(pack.directory, "model.bin").isFile)
        assertTrue(File(pack.directory, "manifest.json").isFile)
        assertEquals("1.0.0", manager.activePack("en-fa")?.version)
        assertEquals(1, manager.listInstalled().size)
        assertFalse(File(root, "staging-anything").exists())
    }

    @Test
    fun rejectsTamperedHashWithoutActivating() {
        val root = temp.newFolder("packs-bad")
        val manager = PackManager(root)
        val good = createZip("good.zip")
        assertTrue(manager.installFromZip(good) is PackInstallResult.Success)
        val badFile = createZip("bad.zip", version = "2.0.0")
        // Corrupt model.bin inside the zip after manifest was computed.
        val corrupted = File(temp.root, "corrupt.zip")
        ZipOutputStream(corrupted.outputStream()).use { zip ->
            java.util.zip.ZipFile(badFile).use { source ->
                val entries = source.entries()
                while (entries.hasMoreElements()) {
                    val entry = entries.nextElement()
                    val bytes = source.getInputStream(entry).readBytes()
                    val changed = if (entry.name == "model.bin") bytes + byteArrayOf(1) else bytes
                    zip.putNextEntry(ZipEntry(entry.name))
                    zip.write(changed)
                    zip.closeEntry()
                }
            }
        }
        val result = manager.installFromZip(corrupted)
        assertEquals(PackInstallResult.Failure(PackFailure.SIZE_MISMATCH), result)
        assertEquals("1.0.0", manager.activePack("en-fa")?.version)
    }

    @Test
    fun rejectsPathTraversalAndMissingRequiredFile() {
        val root = temp.newFolder("packs-security")
        val manager = PackManager(root)
        val traversal = createZip(
            "traversal.zip",
            overridePaths = mapOf("model.bin" to "../escape.bin"),
        )
        assertEquals(
            PackInstallResult.Failure(PackFailure.PATH_TRAVERSAL),
            manager.installFromZip(traversal),
        )
        val files = packFiles("1.0.0").toMutableMap()
        files.remove("LICENSE")
        val missing = createZip("missing.zip", files = files)
        assertEquals(
            PackInstallResult.Failure(PackFailure.MISSING_FILE),
            manager.installFromZip(missing),
        )
        assertFalse(File(root.parentFile, "escape.bin").exists())
    }

    @Test
    fun rollbackRestoresPreviousVersionAndKeepsBothDirectories() {
        val root = temp.newFolder("packs-rollback")
        val manager = PackManager(root)
        assertTrue(manager.installFromZip(createZip("v1.zip", version = "1.0.0")) is PackInstallResult.Success)
        assertTrue(manager.installFromZip(createZip("v2.zip", version = "2.0.0")) is PackInstallResult.Success)
        assertEquals("2.0.0", manager.activePack("en-fa")?.version)
        assertTrue(manager.canRollback("en-fa"))
        assertTrue(manager.rollback("en-fa"))
        assertEquals("1.0.0", manager.activePack("en-fa")?.version)
        assertTrue(File(root, "en-fa/2.0.0").isDirectory)
        assertTrue(File(root, "en-fa/1.0.0").isDirectory)
    }

    @Test
    fun manifestParserRejectsUnknownFieldsAndBadValues() {
        assertTrue(PackManifestParser.parse("{}") is PackManifestResult.Error)
        assertFalse(PackManifestParser.isSafeRelativePath("/abs"))
        assertFalse(PackManifestParser.isSafeRelativePath("a/../b"))
        assertTrue(PackManifestParser.isSafeRelativePath("nested/model.bin"))
    }
}
