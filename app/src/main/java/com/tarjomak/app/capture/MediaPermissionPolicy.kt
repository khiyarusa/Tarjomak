package com.tarjomak.app.capture

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat

enum class MediaAccessLevel {
    FULL,
    PARTIAL,
    DENIED,
}

object MediaPermissionPolicy {
    fun evaluate(
        apiLevel: Int,
        mediaImagesGranted: Boolean,
        externalStorageGranted: Boolean,
        visualUserSelectedGranted: Boolean,
    ): MediaAccessLevel {
        return if (apiLevel >= 33) {
            when {
                mediaImagesGranted -> MediaAccessLevel.FULL
                apiLevel >= 34 && visualUserSelectedGranted -> MediaAccessLevel.PARTIAL
                else -> MediaAccessLevel.DENIED
            }
        } else {
            if (externalStorageGranted) MediaAccessLevel.FULL else MediaAccessLevel.DENIED
        }
    }

    fun permissionsToRequest(apiLevel: Int): List<String> = when {
        apiLevel >= 34 -> listOf(
            Manifest.permission.READ_MEDIA_IMAGES,
            Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED,
            Manifest.permission.POST_NOTIFICATIONS,
        )
        apiLevel >= 33 -> listOf(
            Manifest.permission.READ_MEDIA_IMAGES,
            Manifest.permission.POST_NOTIFICATIONS,
        )
        else -> listOf(Manifest.permission.READ_EXTERNAL_STORAGE)
    }

    fun currentLevel(context: Context): MediaAccessLevel {
        val api = Build.VERSION.SDK_INT
        fun granted(permission: String): Boolean =
            ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
        val media = api >= 33 && granted(Manifest.permission.READ_MEDIA_IMAGES)
        @Suppress("DEPRECATION")
        val external = api < 33 && granted(Manifest.permission.READ_EXTERNAL_STORAGE)
        val visualSelected = api >= 34 && granted(Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED)
        return evaluate(api, media, external, visualSelected)
    }
}
