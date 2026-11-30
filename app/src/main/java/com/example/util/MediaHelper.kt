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
  val videoPath: String = "",
  val durationSeconds: Int? = null,
)

object MediaHelper {
  suspend fun importPickedMedia(context: Context, uri: Uri): ImportedMediaResult? =
    withContext(Dispatchers.IO) {
      val mimeType = context.contentResolver.getType(uri).orEmpty()
      val ts = System.currentTimeMillis()
      val thumbFile = File(context.filesDir, "media_$ts.jpg")

      val looksLikeVideo =
        mimeType.startsWith("video/") ||
          uri.toString().contains("video", ignoreCase = true)

      if (looksLikeVideo) {
        val videoFile = File(context.filesDir, "video_$ts.mp4")
        val copiedVideo = copyUriToFile(context, uri, videoFile)

        val retriever = MediaMetadataRetriever()
        try {
          if (copiedVideo) {
            retriever.setDataSource(videoFile.absolutePath)
          } else {
            retriever.setDataSource(context, uri)
          }
          val durationMs =
            retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull()
          val frame =
            retriever.getFrameAtTime(500_000L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
              ?: retriever.frameAtTime
          if (frame != null) {
            saveCompressedBitmap(frame, thumbFile)
            frame.recycle()
          }
          val sec = ((durationMs ?: 15_000L) / 1000L).toInt().coerceIn(3, 600)
          if (copiedVideo || thumbFile.exists()) {
            return@withContext ImportedMediaResult(
              thumbnailPath = if (thumbFile.exists()) thumbFile.absolutePath else "",
              videoPath = if (copiedVideo) videoFile.absolutePath else "",
              durationSeconds = sec,
            )
          }
        } catch (_: Exception) {
          if (copiedVideo) {
            return@withContext ImportedMediaResult(
              thumbnailPath = if (thumbFile.exists()) thumbFile.absolutePath else "",
              videoPath = videoFile.absolutePath,
              durationSeconds = 15,
            )
          }
        } finally {
          try {
            retriever.release()
          } catch (_: Exception) {}
        }
      }

      try {
        context.contentResolver.openInputStream(uri)?.use { input ->
          val decoded = BitmapFactory.decodeStream(input) ?: return@withContext null
          saveCompressedBitmap(decoded, thumbFile)
          decoded.recycle()
          return@withContext ImportedMediaResult(
            thumbnailPath = thumbFile.absolutePath,
            videoPath = "",
            durationSeconds = null,
          )
        }
      } catch (_: Exception) {
        return@withContext null
      }
      null
    }

  private fun copyUriToFile(context: Context, uri: Uri, destFile: File): Boolean {
    return try {
      context.contentResolver.openInputStream(uri)?.use { input ->
        FileOutputStream(destFile).use { output ->
          val buffer = ByteArray(16 * 1024)
          while (true) {
            val read = input.read(buffer)
            if (read <= 0) break
            output.write(buffer, 0, read)
          }
          output.flush()
        }
      }
      destFile.exists() && destFile.length() > 0L
    } catch (_: Exception) {
      if (destFile.exists()) destFile.delete()
      false
    }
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
