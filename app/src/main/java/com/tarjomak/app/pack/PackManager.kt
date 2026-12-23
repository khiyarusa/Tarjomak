package com.tarjomak.app.pack

import android.content.Context
import org.json.JSONObject
import java.io.File
import java.io.InputStream
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.security.MessageDigest
import java.util.UUID
import java.util.zip.ZipFile

data class InstalledPack(
    val id: String,
    val direction: String,
    val version: String,
    val engine: String,
    val sizeBytes: Long,
    val directory: File,
)

enum class PackFailure {
    INVALID_ZIP,
    INVALID_MANIFEST,
    MISSING_FILE,
    HASH_MISMATCH,
    SIZE_MISMATCH,
    PATH_TRAVERSAL,
    TOO_LARGE,
    IO,
}

enum class PackInstallPhase { IDLE, COPYING, VERIFYING, ACTIVATING, READY, FAILED }

sealed interface PackInstallResult {
    data class Success(val pack: InstalledPack) : PackInstallResult
    data class Failure(val reason: PackFailure) : PackInstallResult
}

/**
 * Offline pack installer: copy → verify SHA-256/size → atomic activate.
 * Keeps previous version directories for rollback and never leaves temp files.
 */
class PackManager(private val rootDir: File) {
    constructor(context: Context) : this(File(context.filesDir, "model_packs"))

    private val activeFile = File(rootDir, "active.json")

    fun listInstalled(): List<InstalledPack> = readActive().mapNotNull { (id, version) ->
        readInstalled(id, version)
    }.sortedBy { it.id }

    fun activePack(id: String): InstalledPack? {
        val version = readActive()[id] ?: return null
        return readInstalled(id, version)
    }

    fun canRollback(id: String): Boolean {
        val active = readActive()[id] ?: return false
        return versionDirectories(id).any { it.name != active }
    }

    fun rollback(id: String): Boolean {
        val active = readActive()[id] ?: return false
        val previous = versionDirectories(id).firstOrNull { it.name != active } ?: return false
        val updated = readActive().toMutableMap()
        updated[id] = previous.name
        return writeActive(updated)
    }

    fun deletePack(id: String): Boolean {
        val active = readActive().toMutableMap()
        active.remove(id)
        val removedActive = writeActive(active)
        val removed = File(rootDir, id).deleteRecursively()
        return removedActive && removed
    }

    fun installFromZip(zipFile: File): PackInstallResult {
        if (!zipFile.exists() || !zipFile.isFile) return PackInstallResult.Failure(PackFailure.INVALID_ZIP)
        rootDir.mkdirs()
        val staging = File(rootDir, "staging-${UUID.randomUUID()}")
        var manifest: PackManifest? = null
        var totalBytes = 0L
        try {
            ZipFile(zipFile).use { zip ->
                val manifestEntry = zip.getEntry("manifest.json")
                    ?: return PackInstallResult.Failure(PackFailure.INVALID_MANIFEST)
                if (manifestEntry.isDirectory) return PackInstallResult.Failure(PackFailure.INVALID_MANIFEST)
                val manifestText = readManifestText(zip.getInputStream(manifestEntry))
                    ?: return PackInstallResult.Failure(PackFailure.TOO_LARGE)
                val parsed = when (val result = PackManifestParser.parse(manifestText)) {
                    is PackManifestResult.Ok -> result.manifest
                    is PackManifestResult.Error -> return PackInstallResult.Failure(result.reason)
                }
                manifest = parsed
                if (!staging.mkdirs()) return PackInstallResult.Failure(PackFailure.IO)
                val manifestFile = File(staging, "manifest.json")
                manifestFile.writeText(manifestText)
                val stagingCanonical = staging.canonicalFile.toPath()
                for (entry in parsed.files) {
                    if (entry.size > MAX_FILE_BYTES || totalBytes + entry.size > MAX_TOTAL_BYTES) {
                        return PackInstallResult.Failure(PackFailure.TOO_LARGE)
                    }
                    totalBytes += entry.size
                    val zipEntry = zip.getEntry(entry.path)
                        ?: return PackInstallResult.Failure(PackFailure.MISSING_FILE)
                    if (zipEntry.isDirectory) return PackInstallResult.Failure(PackFailure.MISSING_FILE)
                    val outFile = File(staging, entry.path)
                    if (!outFile.canonicalFile.toPath().startsWith(stagingCanonical)) {
                        return PackInstallResult.Failure(PackFailure.PATH_TRAVERSAL)
                    }
                    outFile.parentFile?.mkdirs()
                    val digest = MessageDigest.getInstance("SHA-256")
                    var count = 0L
                    zip.getInputStream(zipEntry).use { input ->
                        outFile.outputStream().use { output ->
                            val buffer = ByteArray(8192)
                            while (true) {
                                val read = input.read(buffer)
                                if (read < 0) break
                                count += read
                                if (count > entry.size) return PackInstallResult.Failure(PackFailure.SIZE_MISMATCH)
                                digest.update(buffer, 0, read)
                                output.write(buffer, 0, read)
                            }
                        }
                    }
                    if (count != entry.size) return PackInstallResult.Failure(PackFailure.SIZE_MISMATCH)
                    val actualHash = digest.digest().joinToString("") { "%02x".format(it) }
                    if (!actualHash.equals(entry.sha256, ignoreCase = true)) {
                        return PackInstallResult.Failure(PackFailure.HASH_MISMATCH)
                    }
                }
            }
            val verified = manifest ?: return PackInstallResult.Failure(PackFailure.INVALID_MANIFEST)
            val destination = File(rootDir, "${verified.id}/${verified.version}")
            destination.parentFile?.mkdirs()
            if (destination.exists() && !destination.deleteRecursively()) {
                return PackInstallResult.Failure(PackFailure.IO)
            }
            if (!staging.renameTo(destination)) {
                try {
                    staging.copyRecursively(destination, overwrite = true)
                } catch (_: Exception) {
                    return PackInstallResult.Failure(PackFailure.IO)
                }
                staging.deleteRecursively()
            }
            val active = readActive().toMutableMap()
            active[verified.id] = verified.version
            if (!writeActive(active)) return PackInstallResult.Failure(PackFailure.IO)
            return PackInstallResult.Success(
                InstalledPack(
                    id = verified.id,
                    direction = verified.direction,
                    version = verified.version,
                    engine = verified.engine,
                    sizeBytes = totalBytes,
                    directory = destination,
                ),
            )
        } catch (_: Exception) {
            return PackInstallResult.Failure(PackFailure.IO)
        } finally {
            if (staging.exists()) staging.deleteRecursively()
        }
    }

    private fun readManifestText(input: InputStream): String? {
        return input.use { stream ->
            val buffer = ByteArray(8192)
            val output = java.io.ByteArrayOutputStream()
            var total = 0
            while (true) {
                val read = stream.read(buffer)
                if (read < 0) break
                total += read
                if (total > MAX_MANIFEST_BYTES) return@use null
                output.write(buffer, 0, read)
            }
            output.toString(Charsets.UTF_8.name())
        }
    }

    private fun readInstalled(id: String, version: String): InstalledPack? {
        val dir = File(rootDir, "$id/$version")
        val manifestFile = File(dir, "manifest.json")
        if (!manifestFile.isFile) return null
        val parsed = when (val result = PackManifestParser.parse(manifestFile.readText())) {
            is PackManifestResult.Ok -> result.manifest
            is PackManifestResult.Error -> return null
        }
        if (parsed.id != id || parsed.version != version) return null
        return InstalledPack(
            id = parsed.id,
            direction = parsed.direction,
            version = parsed.version,
            engine = parsed.engine,
            sizeBytes = parsed.files.sumOf { it.size },
            directory = dir,
        )
    }

    private fun versionDirectories(id: String): List<File> {
        val active = readActive()[id]
        return File(rootDir, id).listFiles()
            ?.filter { it.isDirectory && it.name != active }
            ?.sortedByDescending { it.lastModified() }
            ?: emptyList()
    }

    private fun readActive(): Map<String, String> {
        if (!activeFile.isFile) return emptyMap()
        return try {
            val json = JSONObject(activeFile.readText())
            val keys = json.keys()
            val result = mutableMapOf<String, String>()
            while (keys.hasNext()) {
                val key = keys.next()
                val value = json.optString(key)
                if (key.isNotBlank() && value.isNotBlank()) result[key] = value
            }
            result
        } catch (_: Exception) {
            emptyMap()
        }
    }

    private fun writeActive(active: Map<String, String>): Boolean {
        return try {
            rootDir.mkdirs()
            val json = JSONObject()
            active.forEach { (key, value) -> json.put(key, value) }
            val temp = File(rootDir, "active.json.tmp")
            temp.writeText(json.toString())
            try {
                Files.move(
                    temp.toPath(),
                    activeFile.toPath(),
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE,
                )
            } catch (_: Exception) {
                Files.move(temp.toPath(), activeFile.toPath(), StandardCopyOption.REPLACE_EXISTING)
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    private companion object {
        const val MAX_MANIFEST_BYTES = 1024 * 1024
        const val MAX_FILE_BYTES = 256L * 1024 * 1024
        const val MAX_TOTAL_BYTES = 512L * 1024 * 1024
    }
}
