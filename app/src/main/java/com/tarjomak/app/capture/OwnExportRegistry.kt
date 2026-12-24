package com.tarjomak.app.capture

import android.content.Context

/** Remembers our own exported image ids/paths so suggestions never loop. */
class OwnExportRegistry(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences("tarjomak_own_exports", Context.MODE_PRIVATE)

    fun markExport(id: Long? = null, path: String? = null) {
        val editor = prefs.edit()
        if (id != null) {
            val existing = prefs.getStringSet(KEY_IDS, emptySet()).orEmpty().toMutableList()
            existing.add(id.toString())
            editor.putStringSet(KEY_IDS, existing.takeLast(200).toSet())
        }
        if (!path.isNullOrBlank()) {
            val existing = prefs.getStringSet(KEY_PATHS, emptySet()).orEmpty().toMutableList()
            existing.add(path)
            editor.putStringSet(KEY_PATHS, existing.takeLast(200).toSet())
        }
        editor.apply()
    }

    fun ids(): Set<Long> = prefs.getStringSet(KEY_IDS, emptySet()).orEmpty().mapNotNull { it.toLongOrNull() }.toSet()

    fun paths(): Set<String> = prefs.getStringSet(KEY_PATHS, emptySet()).orEmpty()

    fun clear() {
        prefs.edit().clear().apply()
    }

    private companion object {
        const val KEY_IDS = "ids"
        const val KEY_PATHS = "paths"
    }
}
