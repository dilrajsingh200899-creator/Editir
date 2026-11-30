package com.example.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.VolumeOff
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CreatorProfileEntity
import com.example.data.ReelInsightEntity
import com.example.ui.components.IgBookmarkIcon
import com.example.ui.components.IgCommentIcon
import com.example.ui.components.IgEyeViewIcon
import com.example.ui.components.IgHeartIcon
import com.example.ui.components.IgMusicNoteIcon
import com.example.ui.components.IgPlusIcon
import com.example.ui.components.IgRepostIcon
import com.example.ui.components.IgShareIcon
import com.example.ui.components.MediaImage
import com.example.ui.components.ReelVideoPlayer
import com.example.ui.components.StoryAvatarRing
import com.example.ui.components.VerifiedBadge
import com.example.ui.theme.LocalIgColors
import com.example.util.Formatters

private data class SuggestedStory(val username: String, val avatarPath: String)

private val suggestedHomeStories =
  listOf(
    SuggestedStory("im._harsh0", "res:reel_1"),
    SuggestedStory("_draft.of.m08_", "res:reel_2"),
    SuggestedStory("__kahlon_19", "res:reel_3"),
    SuggestedStory("alex.clips", "res:avatar"),
  )

@Composable
fun HomeFeedScreen(
  profile: CreatorProfileEntity,
  reels: List<ReelInsightEntity>,
  onOpenInsights: (Long) -> Unit,
  onEditReel: (Long) -> Unit,
  onOpenDashboard: () -> Unit,
  onAddReel: () -> Unit,
  onOpenReelPlayer: (Int) -> Unit,
) {
  val igColors = LocalIgColors.current
  val listState = rememberLazyListState()
  val activeReelIndex by remember {
    derivedStateOf {
      val layout = listState.layoutInfo
      val visible = layout.visibleItemsInfo.filter { it.index >= 1 }
      val viewportCenter = (layout.viewportStartOffset + layout.viewportEndOffset) / 2
      val closest = visible.minByOrNull { kotlin.math.abs((it.offset + it.size / 2) - viewportCenter) }
      (closest?.index?.minus(1)) ?: 0
    }
  }

  Column(
    modifier =
      Modifier.fillMaxSize()
        .background(igColors.background)
        .windowInsetsPadding(WindowInsets.statusBars)
  ) {
    // Authentic 2026 Instagram Home Top Bar: [+]   Instagram ⌄   [♥•]
    Box(
      modifier = Modifier.fillMaxWidth().height(50.dp).padding(horizontal = 8.dp),
    ) {
      Box(
        modifier =
          Modifier.align(Alignment.CenterStart)
            .minimumInteractiveComponentSize()
            .clickable(onClick = onAddReel)
            .padding(10.dp),
        contentAlignment = Alignment.Center,
      ) {
        IgPlusIcon(color = igColors.textPrimary, size = 25.dp)
      }

      Row(
        modifier =
          Modifier.align(Alignment.Center)
            .clickable(onClick = onOpenDashboard)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Instagram",
          color = igColors.textPrimary,
          fontFamily = FontFamily.Serif,
          fontStyle = FontStyle.Italic,
          fontWeight = FontWeight.Bold,
          fontSize = 24.sp,
          letterSpacing = (-0.5).sp,
        )
      }

      Box(
        modifier =
          Modifier.align(Alignment.CenterEnd)
            .minimumInteractiveComponentSize()
            .clickable(onClick = onOpenDashboard)
            .padding(10.dp),
        contentAlignment = Alignment.Center,
      ) {
        IgHeartIcon(
          color = igColors.textPrimary,
          filled = false,
          size = 24.dp,
        )
        Box(
          modifier =
            Modifier.align(Alignment.TopEnd)
              .size(7.dp)
              .clip(CircleShape)
              .background(igColors.heartRed)
        )
      }
    }

    LazyColumn(
      state = listState,
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(bottom = 14.dp),
    ) {
      item {
        LazyRow(
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
          horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          item {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Box(modifier = Modifier.size(74.dp)) {
                StoryAvatarRing(
                  avatarPath = profile.avatarPath,
                  hasStoryRing = profile.hasStoryRing,
                  contentDescription = "Your story",
                  size = 74.dp,
                  onClick = onOpenDashboard,
                )
                Box(
                  modifier =
                    Modifier.align(Alignment.BottomEnd)
                      .size(24.dp)
                      .clip(CircleShape)
                      .background(igColors.background)
                      .padding(2.dp)
                      .clip(CircleShape)
                      .background(igColors.textPrimary),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    tint = igColors.background,
                    modifier = Modifier.size(14.dp),
                  )
                }
              }
              Spacer(modifier = Modifier.height(5.dp))
              Text(
                text = "Your story",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                color = igColors.textPrimary,
                maxLines = 1,
              )
            }
          }

          items(suggestedHomeStories) { story ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Box(modifier = Modifier.size(76.dp)) {
                StoryAvatarRing(
                  avatarPath = story.avatarPath,
                  hasStoryRing = false,
                  contentDescription = story.username,
                  size = 74.dp,
                  onClick = onOpenDashboard,
                )
                Box(
                  modifier =
                    Modifier.align(Alignment.BottomCenter)
                      .clip(RoundedCornerShape(12.dp))
                      .background(igColors.background)
                      .border(0.8.dp, igColors.divider, RoundedCornerShape(12.dp))
                      .padding(horizontal = 9.dp, vertical = 2.5.dp),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    imageVector = Icons.Outlined.PersonAdd,
                    contentDescription = null,
                    tint = igColors.textPrimary,
                    modifier = Modifier.size(13.dp),
                  )
                }
              }
              Spacer(modifier = Modifier.height(5.dp))
              Text(
                text = story.username,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                color = igColors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }

      itemsIndexed(reels, key = { _, r -> r.id }) { index, reel ->
        InstagramPostCard(
          profile = profile,
          reel = reel,
          isVideoActive = (activeReelIndex == index),
          onOpenReelPlayer = { onOpenReelPlayer(index) },
          onOpenInsights = { onOpenInsights(reel.id) },
          onEditReel = { onEditReel(reel.id) },
        )
      }
    }
  }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun InstagramPostCard(
  profile: CreatorProfileEntity,
  reel: ReelInsightEntity,
  isVideoActive: Boolean = false,
  onOpenReelPlayer: () -> Unit,
  onOpenInsights: () -> Unit,
  onEditReel: () -> Unit,
) {
  val igColors = LocalIgColors.current
  var isLiked by remember { mutableStateOf(false) }
  var isMuted by remember { mutableStateOf(true) }
  var isCaptionExpanded by remember { mutableStateOf(false) }
  val totalLikes = reel.likesCount + if (isLiked) 1L else 0L
  val formattedAudio =
    if (reel.audioLabel.startsWith("Original audio", ignoreCase = true)) {
      "${profile.username} • Original audio"
    } else {
      reel.audioLabel
    }

  Column(modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp)) {
    // Post header: avatar + username + audio + vertical 3-dots
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 9.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
        MediaImage(
          path = profile.avatarPath,
          contentDescription = profile.username,
          modifier = Modifier.size(34.dp).clip(CircleShape),
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = profile.username,
              style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.5.sp),
              color = igColors.textPrimary,
              fontWeight = FontWeight.SemiBold,
            )
            if (profile.isVerified) {
              Spacer(modifier = Modifier.width(4.dp))
              VerifiedBadge(size = 12.dp)
            }
          }
          Row(verticalAlignment = Alignment.CenterVertically) {
            IgMusicNoteIcon(color = igColors.textPrimary, size = 12.dp)
            Spacer(modifier = Modifier.width(3.dp))
            Text(
              text = formattedAudio,
              style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
              color = igColors.textPrimary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }
      Icon(
        imageVector = Icons.Default.MoreVert,
        contentDescription = "Edit post insights",
        tint = igColors.textPrimary,
        modifier =
          Modifier.minimumInteractiveComponentSize()
            .clickable(onClick = onEditReel)
            .padding(8.dp)
            .size(20.dp),
      )
    }

    // 4:5 Post media with duration top-right and mute speaker circle bottom-right
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .aspectRatio(4f / 5f)
          .background(Color.Black)
          .combinedClickable(onClick = onOpenReelPlayer, onLongClick = onEditReel)
    ) {
      ReelVideoPlayer(
        videoPath = reel.videoPath,
        thumbnailPath = reel.thumbnailPath,
        isPlaying = isVideoActive,
        isMuted = isMuted,
        contentDescription = reel.title,
        modifier = Modifier.fillMaxSize(),
      )
      Text(
        text = Formatters.formatDuration(reel.durationSeconds),
        style =
          MaterialTheme.typography.labelMedium.copy(
            fontSize = 12.5.sp,
            shadow = Shadow(color = Color.Black.copy(alpha = 0.7f), offset = Offset(0f, 1f), blurRadius = 3f),
          ),
        color = Color.White,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.align(Alignment.TopEnd).padding(horizontal = 10.dp, vertical = 8.dp),
      )
      Box(
        modifier =
          Modifier.align(Alignment.BottomEnd)
            .padding(12.dp)
            .size(28.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.58f))
            .clickable { isMuted = !isMuted },
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector =
            if (isMuted) Icons.AutoMirrored.Outlined.VolumeOff
            else Icons.AutoMirrored.Outlined.VolumeUp,
          contentDescription = if (isMuted) "Unmute video" else "Mute video",
          tint = Color.White,
          modifier = Modifier.size(15.dp),
        )
      }
    }

    // 2026 Instagram Insights + Boost post Row: 👁️ 307 · View insights   [Boost post]
    Row(
      modifier =
        Modifier.fillMaxWidth()
          .clickable(onClick = onOpenInsights)
          .padding(horizontal = 14.dp, vertical = 9.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        IgEyeViewIcon(color = igColors.textPrimary, size = 16.dp)
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = "${Formatters.formatShortCount(reel.viewsCount)} \u00B7 View insights",
          style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.sp),
          color = igColors.textPrimary,
          fontWeight = FontWeight.Medium,
        )
      }
      Box(
        modifier =
          Modifier.height(34.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF4A5DF9))
            .clickable(onClick = onOpenInsights)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = "Boost post",
          style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.5.sp),
          color = Color.White,
          fontWeight = FontWeight.SemiBold,
        )
      }
    }
    HorizontalDivider(thickness = 0.5.dp, color = igColors.divider)

    // Action Icons Row with inline counts: ♡ 27   💬   🔁   ✈️   🔖
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.clickable { isLiked = !isLiked },
        ) {
          IgHeartIcon(
            color = if (isLiked) igColors.heartRed else igColors.textPrimary,
            filled = isLiked,
            size = 23.dp,
          )
          if (totalLikes > 0) {
            Spacer(modifier = Modifier.width(5.dp))
            Text(
              text = Formatters.formatShortCount(totalLikes),
              style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.5.sp),
              color = igColors.textPrimary,
              fontWeight = FontWeight.SemiBold,
            )
          }
        }
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.clickable(onClick = onEditReel),
        ) {
          IgCommentIcon(color = igColors.textPrimary, size = 22.dp)
          if (reel.commentsCount > 0) {
            Spacer(modifier = Modifier.width(5.dp))
            Text(
              text = Formatters.formatShortCount(reel.commentsCount),
              style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.5.sp),
              color = igColors.textPrimary,
              fontWeight = FontWeight.SemiBold,
            )
          }
        }
        IgRepostIcon(color = igColors.textPrimary, size = 22.dp)
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.clickable(onClick = onOpenInsights),
        ) {
          IgShareIcon(color = igColors.textPrimary, size = 22.dp)
          if (reel.sharesCount > 0) {
            Spacer(modifier = Modifier.width(5.dp))
            Text(
              text = Formatters.formatShortCount(reel.sharesCount),
              style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.5.sp),
              color = igColors.textPrimary,
              fontWeight = FontWeight.SemiBold,
            )
          }
        }
      }
      IgBookmarkIcon(color = igColors.textPrimary, size = 22.dp)
    }

    // Username + Caption + "... more" + Date
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .padding(horizontal = 14.dp)
          .clickable { isCaptionExpanded = !isCaptionExpanded }
    ) {
      Text(
        text =
          buildAnnotatedString {
            withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = igColors.textPrimary)) {
              append("${profile.username} ")
            }
            withStyle(SpanStyle(color = igColors.textPrimary)) { append(reel.title) }
          },
        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.5.sp, lineHeight = 18.sp),
        maxLines = if (isCaptionExpanded) Int.MAX_VALUE else 2,
        overflow = TextOverflow.Ellipsis,
      )
      Spacer(modifier = Modifier.height(3.dp))
      Text(
        text = reel.postedDateLabel,
        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
        color = igColors.textSecondary,
      )
    }
  }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SearchExploreScreen(
  reels: List<ReelInsightEntity>,
  onOpenInsights: (Long) -> Unit,
  onEditReel: (Long) -> Unit,
) {
  val igColors = LocalIgColors.current
  var query by remember { mutableStateOf("") }
  val filtered =
    remember(reels, query) {
      if (query.isBlank()) reels.sortedByDescending { it.viewsCount }
      else reels.filter { it.title.contains(query, ignoreCase = true) }
    }

  Column(
    modifier =
      Modifier.fillMaxSize()
        .background(igColors.background)
        .windowInsetsPadding(WindowInsets.statusBars)
  ) {
    Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp)) {
      OutlinedTextField(
        value = query,
        onValueChange = { query = it },
        placeholder = { Text("Search", color = igColors.textSecondary) },
        singleLine = true,
        shape = RoundedCornerShape(10.dp),
        colors =
          OutlinedTextFieldDefaults.colors(
            focusedContainerColor = igColors.surfaceElevated,
            unfocusedContainerColor = igColors.surfaceElevated,
            focusedBorderColor = Color.Transparent,
            unfocusedBorderColor = Color.Transparent,
            focusedTextColor = igColors.textPrimary,
            unfocusedTextColor = igColors.textPrimary,
          ),
        modifier = Modifier.fillMaxWidth(),
      )
    }

    LazyColumn(modifier = Modifier.fillMaxSize()) {
      val rows = filtered.chunked(3)
      items(rows.size) { rowIdx ->
        val row = rows[rowIdx]
        Row(
          modifier = Modifier.fillMaxWidth().padding(bottom = 1.5.dp),
          horizontalArrangement = Arrangement.spacedBy(1.5.dp),
        ) {
          for (col in 0 until 3) {
            if (col < row.size) {
              val item = row[col]
              Box(
                modifier =
                  Modifier.weight(1f)
                    .aspectRatio(9f / 14f)
                    .combinedClickable(
                      onClick = { onOpenInsights(item.id) },
                      onLongClick = { onEditReel(item.id) },
                    )
              ) {
                MediaImage(
                  path = item.thumbnailPath,
                  contentDescription = item.title,
                  modifier = Modifier.fillMaxSize(),
                )
                Box(
                  modifier =
                    Modifier.align(Alignment.BottomCenter)
                      .fillMaxWidth()
                      .height(30.dp)
                      .background(
                        Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.28f)))
                      )
                )
                Row(
                  modifier = Modifier.align(Alignment.BottomStart).padding(6.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  IgEyeViewIcon(color = Color.White, size = 13.dp)
                  Spacer(modifier = Modifier.width(3.dp))
                  Text(
                    text = Formatters.formatCompact(item.viewsCount),
                    style =
                      MaterialTheme.typography.labelSmall.copy(
                        shadow = Shadow(color = Color.Black.copy(alpha = 0.65f), offset = Offset(0f, 1f), blurRadius = 3f)
                      ),
                    color = Color.White,
                  )
                }
              }
            } else {
              Spacer(modifier = Modifier.weight(1f))
            }
          }
        }
      }
    }
  }
}
