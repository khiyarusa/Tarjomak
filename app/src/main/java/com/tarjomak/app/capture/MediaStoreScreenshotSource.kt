package com.tarjomak.app.capture

import android.content.Context
import android.net.Uri
import android.os.Build
import android.provider.MediaStore

/** Queries only recent MediaStore image rows; never scans the whole gallery. */
class MediaStoreScreenshotSource(private val context: Context) {
    fun queryRecent(sinceSeconds: Long, limit: Int = 20): List<ImageCandidate> {
        if (sinceSeconds <= 0L || limit <= 0) return emptyList()
        return try {
            val projection = buildList {
                add(MediaStore.Images.Media._ID)
                add(MediaStore.Images.Media.DISPLAY_NAME)
                add(MediaStore.Images.Media.WIDTH)
                add(MediaStore.Images.Media.HEIGHT)
                add(MediaStore.Images.Media.DATE_ADDED)
                add(MediaStore.Images.Media.MIME_TYPE)
                add(MediaStore.Images.Media.SIZE)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    add(MediaStore.Images.Media.RELATIVE_PATH)
                } else {
                    @Suppress("DEPRECATION")
                    add(MediaStore.Images.Media.DATA)
                }
            }.toTypedArray()
            val selection = "${MediaStore.Images.Media.DATE_ADDED} >= ?"
            val sortOrder = "${MediaStore.Images.Media.DATE_ADDED} DESC"
            val candidates = mutableListOf<ImageCandidate>()
            context.contentResolver.query(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                projection,
                selection,
                arrayOf(sinceSeconds.toString()),
                sortOrder,
            )?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
                val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)
                val widthCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.WIDTH)
                val heightCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.HEIGHT)
                val dateCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_ADDED)
                val mimeCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.MIME_TYPE)
                val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.SIZE)
                val pathCol = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    cursor.getColumnIndex(MediaStore.Images.Media.RELATIVE_PATH)
                } else {
                    @Suppress("DEPRECATION")
                    cursor.getColumnIndex(MediaStore.Images.Media.DATA)
                }
                while (cursor.moveToNext() && candidates.size < limit) {
                    val rawPath = if (pathCol >= 0) cursor.getString(pathCol) else null
                    val relative = when {
                        rawPath == null -> null
                        Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q -> rawPath
                        else -> rawPath.substringBeforeLast('/', "")
                    }
                    candidates.add(
                        ImageCandidate(
                            id = cursor.getLong(idCol),
                            displayName = cursor.getString(nameCol).orEmpty(),
                            relativePath = relative,
                            width = cursor.getInt(widthCol),
                            height = cursor.getInt(heightCol),
                            dateAddedMs = cursor.getLong(dateCol) * 1000L,
                            mimeType = cursor.getString(mimeCol),
                            sizeBytes = cursor.getLong(sizeCol),
                        ),
                    )
                }
            }
            candidates
        } catch (_: SecurityException) {
            emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun queryUri(uri: Uri): ImageCandidate? {
        return try {
            val projection = arrayOf(
                MediaStore.Images.Media._ID,
                MediaStore.Images.Media.DISPLAY_NAME,
                MediaStore.Images.Media.WIDTH,
                MediaStore.Images.Media.HEIGHT,
                MediaStore.Images.Media.DATE_ADDED,
                MediaStore.Images.Media.MIME_TYPE,
                MediaStore.Images.Media.SIZE,
            )
            context.contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
                if (!cursor.moveToFirst()) return null
                ImageCandidate(
                    id = cursor.getLong(cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)),
                    displayName = cursor.getString(cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)).orEmpty(),
                    relativePath = null,
                    width = cursor.getInt(cursor.getColumnIndexOrThrow(MediaStore.Images.Media.WIDTH)),
                    height = cursor.getInt(cursor.getColumnIndexOrThrow(MediaStore.Images.Media.HEIGHT)),
                    dateAddedMs = cursor.getLong(cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_ADDED)) * 1000L,
                    mimeType = cursor.getString(cursor.getColumnIndexOrThrow(MediaStore.Images.Media.MIME_TYPE)),
                    sizeBytes = cursor.getLong(cursor.getColumnIndexOrThrow(MediaStore.Images.Media.SIZE)),
                )
            }
        } catch (_: Exception) {
            null
        }
    }
}
