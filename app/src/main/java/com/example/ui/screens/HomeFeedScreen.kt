package com.example.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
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
import com.example.ui.components.IgShareIcon
import com.example.ui.components.MediaImage
import com.example.ui.components.StoryAvatarRing
import com.example.ui.components.VerifiedBadge
import com.example.ui.theme.LocalIgColors
import com.example.util.Formatters

@Composable
fun HomeFeedScreen(
  profile: CreatorProfileEntity,
  reels: List<ReelInsightEntity>,
  onOpenInsights: (Long) -> Unit,
  onEditReel: (Long) -> Unit,
  onOpenDashboard: () -> Unit,
  onOpenReelPlayer: (Int) -> Unit,
) {
  val igColors = LocalIgColors.current

  Column(
    modifier =
      Modifier.fillMaxSize()
        .background(igColors.background)
        .windowInsetsPadding(WindowInsets.statusBars)
  ) {
    // Authentic Instagram Home Top Bar
    Row(
      modifier = Modifier.fillMaxWidth().height(48.dp).padding(horizontal = 16.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = "Instagram",
        color = igColors.textPrimary,
        fontFamily = FontFamily.Serif,
        fontStyle = FontStyle.Italic,
        fontWeight = FontWeight.Bold,
        fontSize = 25.sp,
        letterSpacing = (-0.5).sp,
      )
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(20.dp)) {
        Icon(
          imageVector = Icons.Outlined.FavoriteBorder,
          contentDescription = "Activity & Insights",
          tint = igColors.textPrimary,
          modifier = Modifier.size(24.dp).clickable(onClick = onOpenDashboard),
        )
        Box(modifier = Modifier.clickable(onClick = onOpenDashboard)) {
          IgShareIcon(color = igColors.textPrimary, size = 22.dp)
        }
      }
    }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 14.dp)) {
      item {
        LazyRow(
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
          horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          item {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              StoryAvatarRing(
                avatarPath = profile.avatarPath,
                hasStoryRing = profile.hasStoryRing,
                contentDescription = "Your story",
                size = 68.dp,
                onClick = onOpenDashboard,
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = "Your story",
                style = MaterialTheme.typography.bodySmall,
                color = igColors.textSecondary,
                maxLines = 1,
              )
            }
          }
          items(reels) { reel ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              StoryAvatarRing(
                avatarPath = reel.thumbnailPath,
                hasStoryRing = true,
                contentDescription = reel.title,
                size = 68.dp,
                onClick = { onOpenInsights(reel.id) },
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = Formatters.formatCompact(reel.viewsCount),
                style = MaterialTheme.typography.bodySmall,
                color = igColors.textPrimary,
                maxLines = 1,
              )
            }
          }
        }
        HorizontalDivider(thickness = 0.5.dp, color = igColors.divider)
      }

      itemsIndexed(reels, key = { _, r -> r.id }) { index, reel ->
        FeedPostCard(
          profile = profile,
          reel = reel,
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
private fun FeedPostCard(
  profile: CreatorProfileEntity,
  reel: ReelInsightEntity,
  onOpenReelPlayer: () -> Unit,
  onOpenInsights: () -> Unit,
  onEditReel: () -> Unit,
) {
  val igColors = LocalIgColors.current
  var isLiked by remember { mutableStateOf(false) }

  Column(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 9.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
        MediaImage(
          path = profile.avatarPath,
          contentDescription = profile.username,
          modifier = Modifier.size(32.dp).clip(CircleShape),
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
          Text(
            text = reel.audioLabel,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
            color = igColors.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
      Icon(
        imageVector = Icons.Default.MoreHoriz,
        contentDescription = "Edit post insights",
        tint = igColors.textPrimary,
        modifier =
          Modifier.minimumInteractiveComponentSize()
            .clickable(onClick = onEditReel)
            .padding(8.dp)
            .size(20.dp),
      )
    }

    Box(
      modifier =
        Modifier.fillMaxWidth()
          .aspectRatio(4f / 5f)
          .background(Color.Black)
          .combinedClickable(onClick = onOpenReelPlayer, onLongClick = onEditReel)
    ) {
      MediaImage(
        path = reel.thumbnailPath,
        contentDescription = reel.title,
        modifier = Modifier.fillMaxSize(),
      )
    }

    // Authentic Instagram Creator Insights Bar
    Row(
      modifier =
        Modifier.fillMaxWidth()
          .clickable(onClick = onOpenInsights)
          .padding(horizontal = 14.dp, vertical = 8.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = "View insights",
        style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.5.sp),
        color = igColors.blue,
        fontWeight = FontWeight.SemiBold,
      )
      Box(
        modifier =
          Modifier.clip(RoundedCornerShape(8.dp))
            .background(igColors.blue)
            .clickable(onClick = onOpenInsights)
            .padding(horizontal = 14.dp, vertical = 6.dp)
      ) {
        Text(
          text = "Boost reel",
          style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.5.sp),
          color = Color.White,
          fontWeight = FontWeight.SemiBold,
        )
      }
    }
    HorizontalDivider(thickness = 0.5.dp, color = igColors.divider)

    // Action Icons Row
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 9.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
          contentDescription = "Like",
          tint = if (isLiked) igColors.heartRed else igColors.textPrimary,
          modifier = Modifier.size(24.dp).clickable { isLiked = !isLiked },
        )
        IgCommentIcon(color = igColors.textPrimary, size = 22.dp)
        IgShareIcon(color = igColors.textPrimary, size = 22.dp)
      }
      IgBookmarkIcon(color = igColors.textPrimary, size = 22.dp)
    }

    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp)) {
      Text(
        text = "${Formatters.formatExact(reel.likesCount + if (isLiked) 1 else 0)} likes",
        style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.5.sp),
        color = igColors.textPrimary,
        fontWeight = FontWeight.SemiBold,
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text =
          buildAnnotatedString {
            withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = igColors.textPrimary)) {
              append("${profile.username} ")
            }
            withStyle(SpanStyle(color = igColors.textPrimary)) { append(reel.title) }
          },
        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.5.sp),
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
      Spacer(modifier = Modifier.height(3.dp))
      Text(
        text = reel.postedDateLabel,
        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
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
