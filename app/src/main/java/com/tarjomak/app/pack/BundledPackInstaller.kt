package com.tarjomak.app.pack

import android.content.Context
import java.io.File
import java.io.IOException

/** Installs optional bundled pack assets (full build only) on first use. */
object BundledPackInstaller {
    fun installBundledIfPresent(
        context: Context,
        manager: PackManager,
        assetName: String = "packs/en-fa.zip",
    ): PackInstallResult? {
        return try {
            context.assets.open(assetName).use { input ->
                val temp = File(context.cacheDir, "bundled-pack-${System.nanoTime()}.zip")
                try {
                    temp.outputStream().use { output -> input.copyTo(output) }
                    manager.installFromZip(temp)
                } finally {
                    temp.delete()
                }
            }
        } catch (_: IOException) {
            null
        }
    }
}
