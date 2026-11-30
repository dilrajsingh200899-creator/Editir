package com.example.ui.components

import android.graphics.Matrix
import android.graphics.SurfaceTexture
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.view.Surface
import android.view.TextureView
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import java.io.File

@Composable
fun ReelVideoPlayer(
  videoPath: String,
  thumbnailPath: String,
  isPlaying: Boolean,
  isMuted: Boolean,
  contentDescription: String?,
  modifier: Modifier = Modifier,
) {
  val hasValidVideo = remember(videoPath) { videoPath.isNotBlank() && File(videoPath).exists() }
  if (!hasValidVideo) {
    MediaImage(
      path = thumbnailPath,
      contentDescription = contentDescription,
      modifier = modifier,
    )
    return
  }

  val lifecycleOwner = LocalLifecycleOwner.current
  var isLifecycleResumed by remember {
    mutableStateOf(lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED))
  }
  DisposableEffect(lifecycleOwner) {
    val observer = LifecycleEventObserver { _, event ->
      when (event) {
        Lifecycle.Event.ON_RESUME -> isLifecycleResumed = true
        Lifecycle.Event.ON_PAUSE,
        Lifecycle.Event.ON_STOP -> isLifecycleResumed = false
        else -> Unit
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
  }

  val effectivePlay = isPlaying && isLifecycleResumed
  val latestPlay by rememberUpdatedState(effectivePlay)
  val latestMuted by rememberUpdatedState(isMuted)

  var mediaPlayer by remember(videoPath) { mutableStateOf<MediaPlayer?>(null) }
  var isPrepared by remember(videoPath) { mutableStateOf(false) }
  var isFirstFrameRendered by remember(videoPath) { mutableStateOf(false) }
  var videoWidth by remember(videoPath) { mutableIntStateOf(0) }
  var videoHeight by remember(videoPath) { mutableIntStateOf(0) }

  LaunchedEffect(effectivePlay, isMuted, isPrepared, mediaPlayer) {
    val mp = mediaPlayer ?: return@LaunchedEffect
    if (!isPrepared) return@LaunchedEffect
    try {
      val vol = if (isMuted) 0f else 1f
      mp.setVolume(vol, vol)
      if (effectivePlay) {
        if (!mp.isPlaying) {
          mp.start()
        }
      } else {
        if (mp.isPlaying) {
          mp.pause()
        }
      }
    } catch (_: IllegalStateException) {}
  }

  DisposableEffect(videoPath) {
    onDispose {
      val mp = mediaPlayer
      mediaPlayer = null
      isPrepared = false
      if (mp != null) {
        try {
          if (mp.isPlaying) mp.stop()
        } catch (_: Exception) {}
        try {
          mp.release()
        } catch (_: Exception) {}
      }
    }
  }

  Box(modifier = modifier) {
    AndroidView(
      factory = { context ->
        TextureView(context).apply {
          isOpaque = false
          surfaceTextureListener =
            object : TextureView.SurfaceTextureListener {
              private var surface: Surface? = null

              override fun onSurfaceTextureAvailable(
                st: SurfaceTexture,
                width: Int,
                height: Int,
              ) {
                val createdSurface = Surface(st)
                surface = createdSurface
                val mp = MediaPlayer()
                mediaPlayer = mp
                isPrepared = false
                try {
                  mp.setAudioAttributes(
                    AudioAttributes.Builder()
                      .setUsage(AudioAttributes.USAGE_MEDIA)
                      .setContentType(AudioAttributes.CONTENT_TYPE_MOVIE)
                      .build()
                  )
                  mp.setDataSource(videoPath)
                  mp.setSurface(createdSurface)
                  mp.isLooping = true
                  mp.setOnVideoSizeChangedListener { _, vw, vh ->
                    videoWidth = vw
                    videoHeight = vh
                    applyCenterCropMatrix(this@apply, this@apply.width, this@apply.height, vw, vh)
                  }
                  mp.setOnInfoListener { _, what, _ ->
                    if (what == MediaPlayer.MEDIA_INFO_VIDEO_RENDERING_START) {
                      isFirstFrameRendered = true
                    }
                    false
                  }
                  mp.setOnErrorListener { _, _, _ ->
                    isPrepared = false
                    true
                  }
                  mp.setOnPreparedListener { preparedMp ->
                    isPrepared = true
                    if (videoWidth > 0 && videoHeight > 0) {
                      applyCenterCropMatrix(
                        this@apply,
                        this@apply.width,
                        this@apply.height,
                        videoWidth,
                        videoHeight,
                      )
                    }
                    val vol = if (latestMuted) 0f else 1f
                    preparedMp.setVolume(vol, vol)
                    if (latestPlay) {
                      preparedMp.start()
                      isFirstFrameRendered = true
                    }
                  }
                  mp.prepareAsync()
                } catch (_: Exception) {
                  try {
                    mp.release()
                  } catch (_: Exception) {}
                  mediaPlayer = null
                }
              }

              override fun onSurfaceTextureSizeChanged(
                st: SurfaceTexture,
                width: Int,
                height: Int,
              ) {
                if (videoWidth > 0 && videoHeight > 0) {
                  applyCenterCropMatrix(this@apply, width, height, videoWidth, videoHeight)
                }
              }

              override fun onSurfaceTextureDestroyed(st: SurfaceTexture): Boolean {
                val mp = mediaPlayer
                mediaPlayer = null
                isPrepared = false
                if (mp != null) {
                  try {
                    if (mp.isPlaying) mp.stop()
                  } catch (_: Exception) {}
                  try {
                    mp.release()
                  } catch (_: Exception) {}
                }
                surface?.release()
                surface = null
                return true
              }

              override fun onSurfaceTextureUpdated(st: SurfaceTexture) {
                if (!isFirstFrameRendered && isPrepared) {
                  isFirstFrameRendered = true
                }
              }
            }
        }
      },
      update = { view ->
        if (videoWidth > 0 && videoHeight > 0 && view.width > 0 && view.height > 0) {
          applyCenterCropMatrix(view, view.width, view.height, videoWidth, videoHeight)
        }
      },
      modifier = Modifier.fillMaxSize(),
    )

    // Cover thumbnail stays visible until the first video frame renders to prevent black flicker
    if (!isFirstFrameRendered) {
      MediaImage(
        path = thumbnailPath,
        contentDescription = contentDescription,
        modifier = Modifier.fillMaxSize(),
      )
    }
  }
}

private fun applyCenterCropMatrix(
  textureView: TextureView,
  viewWidth: Int,
  viewHeight: Int,
  videoWidth: Int,
  videoHeight: Int,
) {
  if (viewWidth <= 0 || viewHeight <= 0 || videoWidth <= 0 || videoHeight <= 0) return
  val maxScale = maxOf(viewWidth.toFloat() / videoWidth, viewHeight.toFloat() / videoHeight)
  val scaleX = (videoWidth * maxScale) / viewWidth
  val scaleY = (videoHeight * maxScale) / viewHeight
  val matrix = Matrix()
  matrix.setScale(scaleX, scaleY, viewWidth / 2f, viewHeight / 2f)
  textureView.setTransform(matrix)
}
