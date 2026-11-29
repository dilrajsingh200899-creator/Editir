package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class ImportedMediaResult(
  val thumbnailPath: String,
  val durationSeconds: Int?,
)

object MediaHelper {
  suspend fun importPickedMedia(context: Context, uri: Uri): ImportedMediaResult? =
    withContext(Dispatchers.IO) {
      val mimeType = context.contentResolver.getType(uri).orEmpty()
      val outFile = File(context.filesDir, "media_${System.currentTimeMillis()}.jpg")

      if (mimeType.startsWith("video/")) {
        val retriever = MediaMetadataRetriever()
        try {
          retriever.setDataSource(context, uri)
          val durationMs =
            retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull()
          val frame =
            retriever.getFrameAtTime(500_000L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
              ?: retriever.frameAtTime
          if (frame != null) {
            saveCompressedBitmap(frame, outFile)
            frame.recycle()
            val sec = ((durationMs ?: 15_000L) / 1000L).toInt().coerceIn(3, 600)
            return@withContext ImportedMediaResult(outFile.absolutePath, sec)
          }
        } catch (_: Exception) {
          // Fallback below
        } finally {
          try {
            retriever.release()
          } catch (_: Exception) {}
        }
      }

      try {
        context.contentResolver.openInputStream(uri)?.use { input ->
          val decoded = BitmapFactory.decodeStream(input) ?: return@withContext null
          saveCompressedBitmap(decoded, outFile)
          decoded.recycle()
          return@withContext ImportedMediaResult(outFile.absolutePath, null)
        }
      } catch (_: Exception) {
        return@withContext null
      }
      null
    }

  private fun saveCompressedBitmap(bitmap: Bitmap, outFile: File) {
    val maxDim = 1080
    val scale =
      if (bitmap.width > maxDim || bitmap.height > maxDim) {
        minOf(maxDim.toFloat() / bitmap.width, maxDim.toFloat() / bitmap.height)
      } else 1f
    val target =
      if (scale < 1f) {
        Bitmap.createScaledBitmap(
          bitmap,
          (bitmap.width * scale).toInt().coerceAtLeast(1),
          (bitmap.height * scale).toInt().coerceAtLeast(1),
          true,
        )
      } else bitmap

    FileOutputStream(outFile).use { fos ->
      target.compress(Bitmap.CompressFormat.JPEG, 88, fos)
    }
    if (target !== bitmap) {
      target.recycle()
    }
  }
}
