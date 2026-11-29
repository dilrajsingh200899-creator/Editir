package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CreatorProfileEntity
import com.example.data.ReelInsightEntity
import com.example.ui.components.IgBoostArrowIcon
import com.example.ui.components.IgEyeViewIcon
import com.example.ui.components.IgGridIcon
import com.example.ui.components.IgMenuHamburgerIcon
import com.example.ui.components.IgReelsIcon
import com.example.ui.components.IgTaggedIcon
import com.example.ui.components.IgThreadsIcon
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
  onOpenProfilePosts: (Int) -> Unit,
  onOpenReelPlayer: (Int) -> Unit,
  onOpenReelInsights: (Long) -> Unit,
  onQuickEditReel: (Long) -> Unit,
) {
  val igColors = LocalIgColors.current
  var selectedTab by remember { mutableIntStateOf(0) }

  Column(
    modifier =
      Modifier.fillMaxSize()
        .background(igColors.background)
        .windowInsetsPadding(WindowInsets.statusBars)
  ) {
    // Top Header Bar: [+]  podvaultshow ⌄  [Threads] [≡]
    Box(
      modifier = Modifier.fillMaxWidth().height(48.dp).padding(horizontal = 6.dp),
    ) {
      Box(
        modifier =
          Modifier.align(Alignment.CenterStart)
            .minimumInteractiveComponentSize()
            .testTag("profile_add_button")
            .clickable(onClick = onAddReel)
            .padding(10.dp),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Default.Add,
          contentDescription = "Create reel",
          tint = igColors.textPrimary,
          modifier = Modifier.size(27.dp),
        )
      }

      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier =
          Modifier.align(Alignment.Center)
            .padding(horizontal = 92.dp)
            .testTag("profile_account_switcher")
            .combinedClickable(
              onClick = onOpenAccountSwitcher,
              onLongClick = onEditProfile,
            ),
      ) {
        Text(
          text = profile.username,
          style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.5.sp, letterSpacing = (-0.4).sp),
          color = igColors.textPrimary,
          fontWeight = FontWeight.Bold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        if (profile.isVerified) {
          Spacer(modifier = Modifier.width(5.dp))
          VerifiedBadge(size = 15.dp)
        }
        Spacer(modifier = Modifier.width(3.dp))
        Icon(
          imageVector = Icons.Default.KeyboardArrowDown,
          contentDescription = "Switch account",
          tint = igColors.textPrimary,
          modifier = Modifier.size(18.dp),
        )
      }

      Row(
        modifier = Modifier.align(Alignment.CenterEnd),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .clickable(onClick = onOpenAccountSwitcher)
              .padding(8.dp),
          contentAlignment = Alignment.Center,
        ) {
          IgThreadsIcon(color = igColors.textPrimary, size = 23.dp)
        }
        Box(
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .testTag("profile_menu_button")
              .clickable(onClick = onOpenMenu)
              .padding(8.dp),
          contentAlignment = Alignment.Center,
        ) {
          IgMenuHamburgerIcon(color = igColors.textPrimary, size = 24.dp)
        }
      }
    }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 12.dp)) {
      item {
        // Avatar with floating Note bubble + Name above stats row
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .padding(start = 16.dp, end = 16.dp, top = 22.dp, bottom = 10.dp),
          verticalAlignment = Alignment.Top,
        ) {
          Box(modifier = Modifier.size(86.dp)) {
            StoryAvatarRing(
              avatarPath = profile.avatarPath,
              hasStoryRing = profile.hasStoryRing,
              contentDescription = "${profile.fullName} profile picture",
              size = 84.dp,
              onClick = onEditProfile,
            )

            // Floating Note thought pill overlapping top of avatar
            ProfileNoteBubble(
              text = "Obsessed\nwith...",
              modifier = Modifier.align(Alignment.TopCenter).offset(y = (-20).dp),
              onClick = onEditProfile,
            )

            // Bottom-right black/contrast '+' circle badge
            if (!profile.hasStoryRing) {
              Box(
                modifier =
                  Modifier.align(Alignment.BottomEnd)
                    .size(26.dp)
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
                  modifier = Modifier.size(15.dp),
                )
              }
            }
          }

          Spacer(modifier = Modifier.width(22.dp))

          Column(
            modifier =
              Modifier.weight(1f)
                .padding(top = 4.dp)
                .combinedClickable(
                  onClick = onEditProfile,
                  onLongClick = onEditProfile,
                ),
          ) {
            Text(
              text = profile.fullName,
              style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.5.sp),
              color = igColors.textPrimary,
              fontWeight = FontWeight.SemiBold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(7.dp))
            Row(
              modifier = Modifier.fillMaxWidth().padding(end = 10.dp),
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
      }

      item {
        // Category (optional), Bio, Link, and "+ Add banners" pill
        Column(
          modifier =
            Modifier.fillMaxWidth()
              .padding(horizontal = 16.dp)
              .combinedClickable(onClick = onEditProfile, onLongClick = onEditProfile)
        ) {
          if (profile.categoryLabel.isNotBlank()) {
            Text(
              text = profile.categoryLabel,
              style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.5.sp),
              color = igColors.textSecondary,
            )
            Spacer(modifier = Modifier.height(2.dp))
          }
          if (profile.bio.isNotBlank()) {
            Text(
              text = profile.bio,
              style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.8.sp, lineHeight = 18.5.sp),
              color = igColors.textPrimary,
            )
          }
          if (profile.websiteLink.isNotBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Outlined.Link,
                contentDescription = null,
                tint = igColors.linkBlue,
                modifier = Modifier.size(16.dp).rotate(-35f),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = profile.websiteLink,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.8.sp),
                color = igColors.linkBlue,
                fontWeight = FontWeight.Medium,
              )
            }
          }
          Spacer(modifier = Modifier.height(8.dp))
          Row(
            modifier =
              Modifier.clip(RoundedCornerShape(50))
                .border(1.dp, igColors.divider, RoundedCornerShape(50))
                .clickable(onClick = onEditProfile)
                .padding(horizontal = 11.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Default.Add,
              contentDescription = null,
              tint = igColors.textSecondary,
              modifier = Modifier.size(14.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = "Add banners",
              style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.5.sp),
              color = igColors.textSecondary,
              fontWeight = FontWeight.Medium,
            )
          }
        }
      }

      item {
        Spacer(modifier = Modifier.height(10.dp))
        // "Your dashboard" card with green trend arrow matching 2026 screenshot
        Box(
          modifier =
            Modifier.fillMaxWidth()
              .padding(horizontal = 16.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(igColors.surfaceCard)
              .testTag("professional_dashboard_card")
              .clickable(onClick = onOpenDashboard)
              .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
          Column(modifier = Modifier.fillMaxWidth()) {
            Text(
              text = "Your dashboard",
              style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.sp),
              color = igColors.textPrimary,
              fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(3.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
              IgBoostArrowIcon(color = igColors.growthGreen, size = 15.dp)
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "${Formatters.formatWithOneDecimalK(profile.reach30d)} views in the last 30 days.",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                color = igColors.textSecondary,
              )
            }
          }
        }
      }

      item {
        Spacer(modifier = Modifier.height(10.dp))
        // Equal-width "Edit profile" & "Share profile" buttons
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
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
        }
      }

      item {
        Spacer(modifier = Modifier.height(10.dp))
        // Profile Content Tabs (Grid / Reels / Tagged)
        Column(modifier = Modifier.fillMaxWidth()) {
          Row(modifier = Modifier.fillMaxWidth().height(42.dp)) {
            ProfileTabSlot(
              selected = selectedTab == 0,
              modifier = Modifier.weight(1f),
              onClick = { selectedTab = 0 },
            ) { color ->
              IgGridIcon(color = color, filled = selectedTab == 0, size = 22.dp)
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
                    if (selectedTab == 1) onOpenReelPlayer(flatIdx) else onOpenProfilePosts(flatIdx)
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
private fun ProfileNoteBubble(
  text: String,
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
) {
  val igColors = LocalIgColors.current
  val bubbleBg = if (igColors.isDark) igColors.surfaceElevated else Color.White
  val borderColor = igColors.divider.copy(alpha = 0.45f)

  Box(modifier = modifier.clickable(onClick = onClick)) {
    Surface(
      shape = RoundedCornerShape(16.dp),
      color = bubbleBg,
      shadowElevation = 4.dp,
      tonalElevation = 0.dp,
      border = BorderStroke(0.5.dp, borderColor),
    ) {
      Text(
        text = text,
        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, lineHeight = 13.sp),
        color = igColors.textSecondary,
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
      )
    }
    Surface(
      shape = CircleShape,
      color = bubbleBg,
      shadowElevation = 2.dp,
      border = BorderStroke(0.5.dp, borderColor),
      modifier = Modifier.align(Alignment.BottomStart).offset(x = 12.dp, y = 4.dp).size(8.dp),
    ) {}
    Surface(
      shape = CircleShape,
      color = bubbleBg,
      shadowElevation = 2.dp,
      border = BorderStroke(0.5.dp, borderColor),
      modifier = Modifier.align(Alignment.BottomStart).offset(x = 17.dp, y = 10.dp).size(4.5.dp),
    ) {}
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
        .height(34.dp)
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
            .width(46.dp)
            .height(2.dp)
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
        IgReelsIcon(color = Color.White, filled = true, size = 18.dp)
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
