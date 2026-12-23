package com.tarjomak.app.importer

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.exifinterface.media.ExifInterface
import java.io.IOException

data class DecodedImage(
    val bitmap: Bitmap,
    val originalWidth: Int,
    val originalHeight: Int,
    val sampleSize: Int,
    val rotationDegrees: Int,
)

sealed interface ImportLoadResult {
    data class Success(val image: DecodedImage) : ImportLoadResult
    data class Failure(val reason: ImportFailure) : ImportLoadResult
}

enum class ImportFailure {
    UNREADABLE,
    TOO_LARGE,
}

object ImageImporter {
    suspend fun load(
        context: Context,
        uri: Uri,
        maxLongEdge: Int = ImageBoundsPolicy.MAX_OCR_LONG_EDGE,
    ): ImportLoadResult {
        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, bounds)
            } ?: return ImportLoadResult.Failure(ImportFailure.UNREADABLE)

            val decision = ImageBoundsPolicy.evaluate(bounds.outWidth, bounds.outHeight, maxLongEdge)
            val allowed = when (decision) {
                is BoundsDecision.Rejected -> {
                    return ImportLoadResult.Failure(
                        if (decision.reason == RejectReason.TOO_LARGE) {
                            ImportFailure.TOO_LARGE
                        } else {
                            ImportFailure.UNREADABLE
                        },
                    )
                }
                is BoundsDecision.Allowed -> decision
            }

            val options = BitmapFactory.Options().apply {
                inSampleSize = allowed.sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            val decoded = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, options)
            } ?: return ImportLoadResult.Failure(ImportFailure.UNREADABLE)

            val orientation = readOrientation(context, uri)
            val (oriented, rotation) = orient(decoded, orientation)
            ImportLoadResult.Success(
                DecodedImage(
                    bitmap = oriented,
                    originalWidth = allowed.sourceWidth,
                    originalHeight = allowed.sourceHeight,
                    sampleSize = allowed.sampleSize,
                    rotationDegrees = rotation,
                ),
            )
        } catch (_: IOException) {
            ImportLoadResult.Failure(ImportFailure.UNREADABLE)
        } catch (_: SecurityException) {
            ImportLoadResult.Failure(ImportFailure.UNREADABLE)
        } catch (_: OutOfMemoryError) {
            ImportLoadResult.Failure(ImportFailure.TOO_LARGE)
        }
    }

    private fun readOrientation(context: Context, uri: Uri): Int {
        return try {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                ExifInterface(stream).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL,
                )
            } ?: ExifInterface.ORIENTATION_NORMAL
        } catch (_: IOException) {
            ExifInterface.ORIENTATION_NORMAL
        } catch (_: RuntimeException) {
            ExifInterface.ORIENTATION_NORMAL
        }
    }

    private fun orient(bitmap: Bitmap, orientation: Int): Pair<Bitmap, Int> {
        val matrix = Matrix()
        var rotation = 0
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> {
                rotation = 90
                matrix.postRotate(90f)
            }
            ExifInterface.ORIENTATION_ROTATE_180 -> {
                rotation = 180
                matrix.postRotate(180f)
            }
            ExifInterface.ORIENTATION_ROTATE_270 -> {
                rotation = 270
                matrix.postRotate(270f)
            }
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
            ExifInterface.ORIENTATION_TRANSPOSE -> {
                rotation = 90
                matrix.postRotate(90f)
                matrix.postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_TRANSVERSE -> {
                rotation = 270
                matrix.postRotate(270f)
                matrix.postScale(-1f, 1f)
            }
            else -> return bitmap to 0
        }
        val transformed = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        if (transformed !== bitmap) {
            bitmap.recycle()
        }
        return transformed to rotation
    }
}
