package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CreatorProfileEntity
import com.example.data.ReelInsightEntity
import com.example.ui.components.IgBackArrowIcon
import com.example.ui.theme.LocalIgColors

@Composable
fun ProfilePostsScreen(
  profile: CreatorProfileEntity,
  reels: List<ReelInsightEntity>,
  initialIndex: Int,
  onOpenReelPlayer: (Int) -> Unit,
  onOpenInsights: (Long) -> Unit,
  onEditReel: (Long) -> Unit,
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)

  val igColors = LocalIgColors.current
  val safeIndex = initialIndex.coerceIn(0, (reels.size - 1).coerceAtLeast(0))
  val listState = rememberLazyListState(initialFirstVisibleItemIndex = safeIndex)
  val activeReelIndex by remember {
    derivedStateOf {
      val layout = listState.layoutInfo
      val visible = layout.visibleItemsInfo
      val viewportCenter = (layout.viewportStartOffset + layout.viewportEndOffset) / 2
      visible.minByOrNull { kotlin.math.abs((it.offset + it.size / 2) - viewportCenter) }?.index
        ?: safeIndex
    }
  }

  Column(
    modifier =
      Modifier.fillMaxSize()
        .background(igColors.background)
        .windowInsetsPadding(WindowInsets.statusBars)
        .windowInsetsPadding(WindowInsets.navigationBars)
  ) {
    // Authentic Instagram "← Posts" header bar
    Row(
      modifier = Modifier.fillMaxWidth().height(50.dp).padding(horizontal = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier =
          Modifier.minimumInteractiveComponentSize()
            .testTag("posts_back_button")
            .clickable(onClick = onBack)
            .padding(10.dp),
        contentAlignment = Alignment.Center,
      ) {
        IgBackArrowIcon(color = igColors.textPrimary, size = 23.dp)
      }
      Spacer(modifier = Modifier.width(12.dp))
      Text(
        text = "Posts",
        style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp),
        color = igColors.textPrimary,
        fontWeight = FontWeight.Bold,
      )
    }

    LazyColumn(
      state = listState,
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(bottom = 16.dp),
    ) {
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
