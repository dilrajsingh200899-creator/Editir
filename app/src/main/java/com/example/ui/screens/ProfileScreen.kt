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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CreatorProfileEntity
import com.example.data.ReelInsightEntity
import com.example.ui.components.IgCreateIcon
import com.example.ui.components.IgEyeViewIcon
import com.example.ui.components.IgGridIcon
import com.example.ui.components.IgMenuHamburgerIcon
import com.example.ui.components.IgReelsIcon
import com.example.ui.components.IgTaggedIcon
import com.example.ui.components.MediaImage
import com.example.ui.components.StoryAvatarRing
import com.example.ui.components.VerifiedBadge
import com.example.ui.theme.LocalIgColors
import com.example.util.Formatters

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ProfileScreen(
  profile: CreatorProfileEntity,
  reels: List<ReelInsightEntity>,
  onOpenDashboard: () -> Unit,
  onEditProfile: () -> Unit,
  onOpenAccountSwitcher: () -> Unit,
  onOpenMenu: () -> Unit,
  onAddReel: () -> Unit,
  onOpenReelPlayer: (Int) -> Unit,
  onOpenReelInsights: (Long) -> Unit,
  onQuickEditReel: (Long) -> Unit,
) {
  val igColors = LocalIgColors.current
  var selectedTab by remember { mutableIntStateOf(1) }

  Column(
    modifier =
      Modifier.fillMaxSize()
        .background(igColors.background)
        .windowInsetsPadding(WindowInsets.statusBars)
  ) {
    // Authentic Instagram Top Header Bar
    Row(
      modifier = Modifier.fillMaxWidth().height(48.dp).padding(start = 16.dp, end = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier =
          Modifier.testTag("profile_account_switcher")
            .combinedClickable(
              onClick = onOpenAccountSwitcher,
              onLongClick = onEditProfile,
            ),
      ) {
        Text(
          text = profile.username,
          style = MaterialTheme.typography.titleLarge.copy(fontSize = 21.sp, letterSpacing = (-0.4).sp),
          color = igColors.textPrimary,
          fontWeight = FontWeight.Bold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        if (profile.isVerified) {
          Spacer(modifier = Modifier.width(5.dp))
          VerifiedBadge(size = 15.dp)
        }
        Spacer(modifier = Modifier.width(2.dp))
        Icon(
          imageVector = Icons.Default.KeyboardArrowDown,
          contentDescription = "Switch account",
          tint = igColors.textPrimary,
          modifier = Modifier.size(18.dp),
        )
      }

      Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .testTag("profile_add_button")
              .clickable(onClick = onAddReel)
              .padding(10.dp),
          contentAlignment = Alignment.Center,
        ) {
          IgCreateIcon(color = igColors.textPrimary, size = 23.dp)
        }
        Box(
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .testTag("profile_menu_button")
              .clickable(onClick = onOpenMenu)
              .padding(10.dp),
          contentAlignment = Alignment.Center,
        ) {
          IgMenuHamburgerIcon(color = igColors.textPrimary, size = 24.dp)
        }
      }
    }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 12.dp)) {
      item {
        // Avatar + Stats Row (exact Instagram proportions)
        Row(
          modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Box(modifier = Modifier.size(84.dp)) {
            StoryAvatarRing(
              avatarPath = profile.avatarPath,
              hasStoryRing = profile.hasStoryRing,
              contentDescription = "${profile.fullName} profile picture",
              size = 84.dp,
              onClick = onEditProfile,
            )
            if (!profile.hasStoryRing) {
              Box(
                modifier =
                  Modifier.align(Alignment.BottomEnd)
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(igColors.background)
                    .padding(2.dp)
                    .clip(CircleShape)
                    .background(igColors.blue),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Default.Add,
                  contentDescription = null,
                  tint = Color.White,
                  modifier = Modifier.size(14.dp),
                )
              }
            }
          }
          Spacer(modifier = Modifier.width(24.dp))
          Row(
            modifier =
              Modifier.weight(1f).combinedClickable(
                onClick = onEditProfile,
                onLongClick = onEditProfile,
              ),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            ProfileStatColumn(
              count = Formatters.formatCompact(profile.postsCount),
              label = if (profile.postsCount == 1L) "post" else "posts",
            )
            ProfileStatColumn(
              count = Formatters.formatCompact(profile.followersCount),
              label = if (profile.followersCount == 1L) "follower" else "followers",
            )
            ProfileStatColumn(
              count = Formatters.formatCompact(profile.followingCount),
              label = "following",
            )
          }
        }
      }

      item {
        // Name, Category, Bio, Link
        Column(
          modifier =
            Modifier.fillMaxWidth()
              .padding(horizontal = 16.dp)
              .combinedClickable(onClick = onEditProfile, onLongClick = onEditProfile)
        ) {
          Text(
            text = profile.fullName,
            style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.sp),
            color = igColors.textPrimary,
            fontWeight = FontWeight.SemiBold,
          )
          if (profile.categoryLabel.isNotBlank()) {
            Text(
              text = profile.categoryLabel,
              style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.5.sp),
              color = igColors.textSecondary,
            )
          }
          if (profile.bio.isNotBlank()) {
            Spacer(modifier = Modifier.height(1.dp))
            Text(
              text = profile.bio,
              style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.8.sp, lineHeight = 18.sp),
              color = igColors.textPrimary,
            )
          }
          if (profile.websiteLink.isNotBlank()) {
            Spacer(modifier = Modifier.height(3.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Outlined.Link,
                contentDescription = null,
                tint = igColors.linkBlue,
                modifier = Modifier.size(15.dp),
              )
              Spacer(modifier = Modifier.width(5.dp))
              Text(
                text = profile.websiteLink,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.8.sp),
                color = igColors.linkBlue,
                fontWeight = FontWeight.Medium,
              )
            }
          }
        }
      }

      item {
        Spacer(modifier = Modifier.height(11.dp))
        // Subtle, authentic Instagram Professional Dashboard box
        Box(
          modifier =
            Modifier.fillMaxWidth()
              .padding(horizontal = 16.dp)
              .clip(RoundedCornerShape(8.dp))
              .background(igColors.surfaceCard)
              .testTag("professional_dashboard_card")
              .clickable(onClick = onOpenDashboard)
              .padding(horizontal = 12.dp, vertical = 9.dp)
        ) {
          Column(modifier = Modifier.fillMaxWidth()) {
            Text(
              text = "Professional dashboard",
              style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.5.sp),
              color = igColors.textPrimary,
              fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(1.dp))
            Text(
              text = "${Formatters.formatCompact(profile.reach30d)} views in the last 30 days.",
              style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
              color = igColors.textSecondary,
            )
          }
        }
      }

      item {
        Spacer(modifier = Modifier.height(8.dp))
        // Action Buttons Row: Edit profile | Share profile | +Person
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          ProfileActionPill(
            text = "Edit profile",
            modifier = Modifier.weight(1f).testTag("edit_profile_button"),
            onClick = onEditProfile,
          )
          ProfileActionPill(
            text = "Share profile",
            modifier = Modifier.weight(1f),
            onClick = onOpenDashboard,
          )
          Box(
            modifier =
              Modifier.height(32.dp)
                .width(34.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(igColors.surfaceElevated)
                .clickable(onClick = onOpenDashboard),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Outlined.PersonAdd,
              contentDescription = "Discover creators",
              tint = igColors.textPrimary,
              modifier = Modifier.size(16.dp),
            )
          }
        }
      }

      item {
        Spacer(modifier = Modifier.height(12.dp))
        // Authentic Instagram Profile Content Tabs (Grid / Reels / Tagged)
        Column(modifier = Modifier.fillMaxWidth()) {
          Row(modifier = Modifier.fillMaxWidth().height(42.dp)) {
            ProfileTabSlot(
              selected = selectedTab == 0,
              modifier = Modifier.weight(1f),
              onClick = { selectedTab = 0 },
            ) { color ->
              IgGridIcon(color = color, size = 22.dp)
            }
            ProfileTabSlot(
              selected = selectedTab == 1,
              modifier = Modifier.weight(1f),
              onClick = { selectedTab = 1 },
            ) { color ->
              IgReelsIcon(color = color, filled = false, size = 23.dp)
            }
            ProfileTabSlot(
              selected = selectedTab == 2,
              modifier = Modifier.weight(1f),
              onClick = { selectedTab = 2 },
            ) { color ->
              IgTaggedIcon(color = color, size = 23.dp)
            }
          }
          HorizontalDivider(thickness = 0.5.dp, color = igColors.divider)
        }
      }

      if (reels.isEmpty()) {
        item {
          Column(
            modifier = Modifier.fillMaxWidth().padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            IgReelsIcon(color = igColors.textSecondary, filled = false, size = 40.dp)
            Spacer(modifier = Modifier.height(10.dp))
            Text(
              text = "No reels yet",
              style = MaterialTheme.typography.titleMedium,
              color = igColors.textPrimary,
            )
            Text(
              text = "Tap + above to add a video and customize its insights",
              style = MaterialTheme.typography.bodySmall,
              color = igColors.textSecondary,
            )
          }
        }
      } else {
        val rows = reels.chunked(3)
        items(rows.size) { rowIdx ->
          val rowReels = rows[rowIdx]
          Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 1.5.dp),
            horizontalArrangement = Arrangement.spacedBy(1.5.dp),
          ) {
            for (col in 0 until 3) {
              if (col < rowReels.size) {
                val reel = rowReels[col]
                val flatIdx = rowIdx * 3 + col
                ReelGridTile(
                  reel = reel,
                  isReelsTab = selectedTab == 1,
                  modifier = Modifier.weight(1f),
                  onClick = {
                    if (selectedTab == 1) onOpenReelPlayer(flatIdx) else onOpenReelInsights(reel.id)
                  },
                  onLongClick = { onQuickEditReel(reel.id) },
                )
              } else {
                Spacer(modifier = Modifier.weight(1f))
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ProfileStatColumn(count: String, label: String) {
  val igColors = LocalIgColors.current
  Column(horizontalAlignment = Alignment.Start) {
    Text(
      text = count,
      style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.5.sp),
      color = igColors.textPrimary,
      fontWeight = FontWeight.Bold,
    )
    Text(
      text = label,
      style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.5.sp),
      color = igColors.textPrimary,
    )
  }
}

@Composable
private fun ProfileActionPill(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
  val igColors = LocalIgColors.current
  Box(
    modifier =
      modifier
        .height(32.dp)
        .clip(RoundedCornerShape(8.dp))
        .background(igColors.surfaceElevated)
        .clickable(onClick = onClick),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.5.sp),
      color = igColors.textPrimary,
      fontWeight = FontWeight.SemiBold,
    )
  }
}

@Composable
private fun ProfileTabSlot(
  selected: Boolean,
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
  iconContent: @Composable (Color) -> Unit,
) {
  val igColors = LocalIgColors.current
  val iconColor = if (selected) igColors.textPrimary else igColors.textSecondary
  Box(modifier = modifier.fillMaxSize().clickable(onClick = onClick)) {
    Box(modifier = Modifier.align(Alignment.Center)) { iconContent(iconColor) }
    if (selected) {
      Box(
        modifier =
          Modifier.align(Alignment.BottomCenter)
            .fillMaxWidth(0.75f)
            .height(1.8.dp)
            .background(igColors.textPrimary)
      )
    }
  }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ReelGridTile(
  reel: ReelInsightEntity,
  isReelsTab: Boolean,
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
  onLongClick: () -> Unit,
) {
  Box(
    modifier =
      modifier
        .aspectRatio(if (isReelsTab) 9f / 16f else 3f / 4f)
        .background(Color(0xFF141414))
        .testTag("reel_grid_tile_${reel.id}")
        .combinedClickable(onClick = onClick, onLongClick = onLongClick)
  ) {
    MediaImage(
      path = reel.thumbnailPath,
      contentDescription = reel.title,
      modifier = Modifier.fillMaxSize(),
    )

    // Ultra-subtle edge scrim matching native Instagram Reels grid
    Box(
      modifier =
        Modifier.align(Alignment.BottomCenter)
          .fillMaxWidth()
          .height(30.dp)
          .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.28f))))
    )

    if (reel.isPinned) {
      Icon(
        imageVector = Icons.Default.PushPin,
        contentDescription = "Pinned reel",
        tint = Color.White,
        modifier = Modifier.align(Alignment.TopEnd).padding(6.dp).size(14.dp),
      )
    } else if (!isReelsTab) {
      Box(modifier = Modifier.align(Alignment.TopEnd).padding(6.dp)) {
        IgReelsIcon(color = Color.White, filled = false, size = 16.dp)
      }
    }

    Row(
      modifier = Modifier.align(Alignment.BottomStart).padding(horizontal = 6.dp, vertical = 5.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      IgEyeViewIcon(color = Color.White, size = 14.dp)
      Spacer(modifier = Modifier.width(4.dp))
      Text(
        text = Formatters.formatCompact(reel.viewsCount),
        style =
          MaterialTheme.typography.labelMedium.copy(
            fontSize = 12.sp,
            shadow = Shadow(color = Color.Black.copy(alpha = 0.65f), offset = Offset(0f, 1f), blurRadius = 3f),
          ),
        color = Color.White,
        fontWeight = FontWeight.SemiBold,
      )
    }
  }
}
