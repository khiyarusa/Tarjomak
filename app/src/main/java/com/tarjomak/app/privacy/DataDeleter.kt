package com.tarjomak.app.privacy

import android.content.Context
import com.tarjomak.app.data.SettingsStore
import java.io.File

object DataDeleter {
    fun deleteFiles(root: File, names: List<String>): Int {
        var deleted = 0
        for (name in names) {
            val target = File(root, name)
            if (target.exists() && target.deleteRecursively()) {
                deleted += 1
            }
        }
        return deleted
    }

    /** Deletes history, glossary, history images, exports and own-export registry; keeps packs. */
    fun deletePersonalData(context: Context): Int {
        var deleted = deleteFiles(
            context.filesDir,
            listOf("history.json", "history.json.tmp", "glossary.json", "glossary.json.tmp", "history_images"),
        )
        deleted += deleteFiles(
            context.cacheDir,
            listOf("exports"),
        )
        context.cacheDir.listFiles()?.forEach { file ->
            if (file.isFile && file.name.endsWith(".zip") && file.name.startsWith("pack-import-")) {
                if (file.delete()) deleted += 1
            }
        }
        context.getSharedPreferences("tarjomak_own_exports", Context.MODE_PRIVATE).edit().clear().apply()
        SettingsStore(context).apply {
            historyEnabled = false
            saveImagesInHistory = false
            biometricLock = false
            clearPauseToday()
        }
        return deleted
    }

    fun deleteModelPacks(context: Context): Int = deleteFiles(context.filesDir, listOf("model_packs"))
}
