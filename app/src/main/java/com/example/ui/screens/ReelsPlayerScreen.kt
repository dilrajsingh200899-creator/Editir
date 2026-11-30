package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.automirrored.outlined.VolumeOff
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CreatorProfileEntity
import com.example.data.ReelInsightEntity
import com.example.ui.components.IgCommentIcon
import com.example.ui.components.IgHeartIcon
import com.example.ui.components.IgMusicNoteIcon
import com.example.ui.components.IgShareIcon
import com.example.ui.components.MediaImage
import com.example.ui.components.ReelVideoPlayer
import com.example.ui.components.VerifiedBadge
import com.example.ui.theme.LocalIgColors
import com.example.util.Formatters
import kotlinx.coroutines.delay

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ReelsPlayerScreen(
  profile: CreatorProfileEntity,
  reels: List<ReelInsightEntity>,
  initialIndex: Int,
  onOpenInsights: (Long) -> Unit,
  onEditReel: (Long) -> Unit,
) {
  if (reels.isEmpty()) {
    Box(modifier = Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
      Text("Tap + to add your first reel", color = Color.White)
    }
    return
  }

  val safeInitial = initialIndex.coerceIn(0, reels.lastIndex)
  val pagerState = rememberPagerState(initialPage = safeInitial, pageCount = { reels.size })

  VerticalPager(state = pagerState, modifier = Modifier.fillMaxSize().background(Color.Black)) { page ->
    val reel = reels[page]
    ReelFullscreenItem(
      profile = profile,
      reel = reel,
      isActivePage = (pagerState.currentPage == page),
      onOpenInsights = { onOpenInsights(reel.id) },
      onEditReel = { onEditReel(reel.id) },
    )
  }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ReelFullscreenItem(
  profile: CreatorProfileEntity,
  reel: ReelInsightEntity,
  isActivePage: Boolean,
  onOpenInsights: () -> Unit,
  onEditReel: () -> Unit,
) {
  val igColors = LocalIgColors.current
  var liked by remember { mutableStateOf(false) }
  var isMuted by remember { mutableStateOf(false) }
  var isPaused by remember { mutableStateOf(false) }
  var showSoundIndicator by remember { mutableStateOf(false) }

  LaunchedEffect(showSoundIndicator) {
    if (showSoundIndicator) {
      delay(850L)
      showSoundIndicator = false
    }
  }

  LaunchedEffect(isActivePage) {
    if (!isActivePage) {
      isPaused = false
    }
  }

  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(Color.Black)
        .combinedClickable(
          onClick = {
            if (isPaused) {
              isPaused = false
            } else {
              isMuted = !isMuted
              showSoundIndicator = true
            }
          },
          onLongClick = { isPaused = !isPaused },
        )
  ) {
    ReelVideoPlayer(
      videoPath = reel.videoPath,
      thumbnailPath = reel.thumbnailPath,
      isPlaying = isActivePage && !isPaused,
      isMuted = isMuted,
      contentDescription = reel.title,
      modifier = Modifier.fillMaxSize(),
    )

    Box(
      modifier =
        Modifier.fillMaxWidth()
          .height(96.dp)
          .align(Alignment.TopCenter)
          .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.50f), Color.Transparent)))
    )
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .height(250.dp)
          .align(Alignment.BottomCenter)
          .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f))))
    )

    AnimatedVisibility(
      visible = showSoundIndicator || isPaused,
      enter = fadeIn(),
      exit = fadeOut(),
      modifier = Modifier.align(Alignment.Center),
    ) {
      Box(
        modifier =
          Modifier.size(62.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.55f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector =
            when {
              isPaused -> Icons.Outlined.Pause
              isMuted -> Icons.AutoMirrored.Outlined.VolumeOff
              else -> Icons.AutoMirrored.Outlined.VolumeUp
            },
          contentDescription = null,
          tint = Color.White,
          modifier = Modifier.size(28.dp),
        )
      }
    }

    Row(
      modifier =
        Modifier.fillMaxWidth()
          .windowInsetsPadding(WindowInsets.statusBars)
          .padding(horizontal = 16.dp, vertical = 10.dp)
          .align(Alignment.TopCenter),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = "Reels",
        style = MaterialTheme.typography.titleLarge,
        color = Color.White,
        fontWeight = FontWeight.Bold,
      )
      if (reel.videoPath.isNotBlank()) {
        Box(
          modifier =
            Modifier.size(34.dp)
              .clip(CircleShape)
              .background(Color.Black.copy(alpha = 0.42f))
              .clickable {
                isMuted = !isMuted
                showSoundIndicator = true
              },
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector =
              if (isMuted) Icons.AutoMirrored.Outlined.VolumeOff
              else Icons.AutoMirrored.Outlined.VolumeUp,
            contentDescription = if (isMuted) "Unmute audio" else "Mute audio",
            tint = Color.White,
            modifier = Modifier.size(18.dp),
          )
        }
      }
    }

    Column(
      modifier = Modifier.align(Alignment.BottomEnd).padding(end = 12.dp, bottom = 62.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .clickable { liked = !liked }
              .padding(6.dp),
          contentAlignment = Alignment.Center,
        ) {
          IgHeartIcon(
            color = if (liked) igColors.heartRed else Color.White,
            filled = liked,
            size = 26.dp,
          )
        }
        Text(
          text = Formatters.formatCompact(reel.likesCount + if (liked) 1 else 0),
          style = MaterialTheme.typography.labelMedium,
          color = Color.White,
        )
      }
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        IgCommentIcon(color = Color.White, size = 24.dp)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = Formatters.formatCompact(reel.commentsCount),
          style = MaterialTheme.typography.labelMedium,
          color = Color.White,
        )
      }
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        IgShareIcon(color = Color.White, size = 24.dp)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = Formatters.formatCompact(reel.sharesCount),
          style = MaterialTheme.typography.labelMedium,
          color = Color.White,
        )
      }
      Icon(
        imageVector = Icons.Default.MoreVert,
        contentDescription = "Edit reel",
        tint = Color.White,
        modifier =
          Modifier.minimumInteractiveComponentSize()
            .clickable(onClick = onEditReel)
            .padding(6.dp)
            .size(22.dp),
      )
      Box(
        modifier =
          Modifier.size(26.dp)
            .clip(RoundedCornerShape(6.dp))
            .border(1.5.dp, Color.White, RoundedCornerShape(6.dp))
      ) {
        MediaImage(
          path = profile.avatarPath,
          contentDescription = "Audio cover",
          modifier = Modifier.fillMaxSize(),
        )
      }
    }

    Column(
      modifier =
        Modifier.align(Alignment.BottomStart)
          .fillMaxWidth(0.78f)
          .padding(start = 14.dp, bottom = 62.dp)
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        MediaImage(
          path = profile.avatarPath,
          contentDescription = profile.username,
          modifier = Modifier.size(32.dp).clip(CircleShape),
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
          text = profile.username,
          style = MaterialTheme.typography.titleSmall,
          color = Color.White,
          fontWeight = FontWeight.SemiBold,
        )
        if (profile.isVerified) {
          Spacer(modifier = Modifier.width(4.dp))
          VerifiedBadge(size = 13.dp)
        }
      }
      Spacer(modifier = Modifier.height(8.dp))
      Text(
        text = reel.title,
        style = MaterialTheme.typography.bodyMedium,
        color = Color.White,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
      Spacer(modifier = Modifier.height(8.dp))
      Row(verticalAlignment = Alignment.CenterVertically) {
        IgMusicNoteIcon(color = Color.White, size = 13.dp)
        Spacer(modifier = Modifier.width(4.dp))
        Text(
          text = reel.audioLabel,
          style = MaterialTheme.typography.bodySmall,
          color = Color.White.copy(alpha = 0.9f),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }

    Row(
      modifier =
        Modifier.align(Alignment.BottomCenter)
          .fillMaxWidth()
          .background(Color.Black.copy(alpha = 0.72f))
          .testTag("reel_player_view_insights")
          .clickable(onClick = onOpenInsights)
          .padding(horizontal = 16.dp, vertical = 11.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = Icons.Outlined.BarChart,
          contentDescription = null,
          tint = Color.White,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = "View insights",
          style = MaterialTheme.typography.labelLarge,
          color = Color.White,
          fontWeight = FontWeight.SemiBold,
        )
      }
      Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
          text = "${Formatters.formatCompact(reel.viewsCount)} views",
          style = MaterialTheme.typography.bodySmall,
          color = Color.White.copy(alpha = 0.75f),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Icon(
          imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
          contentDescription = null,
          tint = Color.White.copy(alpha = 0.75f),
          modifier = Modifier.size(12.dp),
        )
      }
    }
  }
}
