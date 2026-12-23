package com.tarjomak.app.pack

import org.json.JSONArray
import org.json.JSONObject

data class PackFileEntry(
    val path: String,
    val sha256: String,
    val size: Long,
)

data class PackManifest(
    val schema: Int,
    val id: String,
    val direction: String,
    val engine: String,
    val version: String,
    val minAppVersion: String,
    val license: String,
    val attribution: String,
    val files: List<PackFileEntry>,
)

sealed interface PackManifestResult {
    data class Ok(val manifest: PackManifest) : PackManifestResult
    data class Error(val reason: PackFailure) : PackManifestResult
}

object PackManifestParser {
    private val idRegex = Regex("^[A-Za-z0-9_-]{1,64}$")
    private val langRegex = Regex("^[A-Za-z_-]{1,16}$")
    private val hashRegex = Regex("^[0-9a-fA-F]{64}$")
    private val allowedEngines = setOf("bergamot", "argos-opus", "mlkit-translate", "large-model-quality")
    val requiredFiles = listOf("model.bin", "lex.bin", "vocab.spm", "LICENSE", "NOTICE")

    fun parse(json: String): PackManifestResult {
        val root = try {
            JSONObject(json)
        } catch (_: Exception) {
            return PackManifestResult.Error(PackFailure.INVALID_MANIFEST)
        }
        if (root.optInt("schema", -1) != 1) {
            return PackManifestResult.Error(PackFailure.INVALID_MANIFEST)
        }
        val id = root.optString("id")
        if (!idRegex.matches(id)) return PackManifestResult.Error(PackFailure.INVALID_MANIFEST)
        val direction = root.optString("direction")
        val parts = direction.split("->")
        if (parts.size != 2 || !langRegex.matches(parts[0]) || !langRegex.matches(parts[1])) {
            return PackManifestResult.Error(PackFailure.INVALID_MANIFEST)
        }
        val engine = root.optString("engine")
        if (engine !in allowedEngines) return PackManifestResult.Error(PackFailure.INVALID_MANIFEST)
        val version = root.optString("version")
        if (version.isBlank()) return PackManifestResult.Error(PackFailure.INVALID_MANIFEST)
        val filesJson: JSONArray = root.optJSONArray("files")
            ?: return PackManifestResult.Error(PackFailure.INVALID_MANIFEST)
        if (filesJson.length() == 0) return PackManifestResult.Error(PackFailure.INVALID_MANIFEST)
        val files = mutableListOf<PackFileEntry>()
        val seen = mutableSetOf<String>()
        for (i in 0 until filesJson.length()) {
            val obj = filesJson.optJSONObject(i)
                ?: return PackManifestResult.Error(PackFailure.INVALID_MANIFEST)
            val path = obj.optString("path")
            if (!isSafeRelativePath(path)) return PackManifestResult.Error(PackFailure.PATH_TRAVERSAL)
            if (!seen.add(path)) return PackManifestResult.Error(PackFailure.INVALID_MANIFEST)
            val sha = obj.optString("sha256")
            if (!hashRegex.matches(sha)) return PackManifestResult.Error(PackFailure.INVALID_MANIFEST)
            val size = obj.optLong("size", 0L)
            if (size <= 0L) return PackManifestResult.Error(PackFailure.INVALID_MANIFEST)
            files.add(PackFileEntry(path, sha.lowercase(), size))
        }
        if (requiredFiles.any { it !in seen }) {
            return PackManifestResult.Error(PackFailure.MISSING_FILE)
        }
        return PackManifestResult.Ok(
            PackManifest(
                schema = 1,
                id = id,
                direction = direction,
                engine = engine,
                version = version,
                minAppVersion = root.optString("minAppVersion"),
                license = root.optString("license"),
                attribution = root.optString("attribution"),
                files = files,
            ),
        )
    }

    fun isSafeRelativePath(path: String): Boolean {
        if (path.isEmpty() || path.startsWith("/") || path.contains('\\')) return false
        return path.split('/').all { it.isNotEmpty() && it != "." && it != ".." }
    }
}
