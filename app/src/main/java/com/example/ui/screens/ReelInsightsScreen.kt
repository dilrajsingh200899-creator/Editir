package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Info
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LabelValue
import com.example.data.ReelInsightEntity
import com.example.ui.ReelEditorTab
import com.example.ui.components.DonutSplitChart
import com.example.ui.components.HorizontalBreakdownList
import com.example.ui.components.IgBookmarkIcon
import com.example.ui.components.IgCommentIcon
import com.example.ui.components.IgShareIcon
import com.example.ui.components.MediaImage
import com.example.ui.components.RetentionCurveChart
import com.example.ui.components.ViewsOverTimeLineChart
import com.example.ui.theme.LocalIgColors
import com.example.util.Formatters

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ReelInsightsScreen(
  reel: ReelInsightEntity,
  onEditReel: (ReelEditorTab) -> Unit,
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)

  val igColors = LocalIgColors.current
  var audienceTab by remember { mutableIntStateOf(0) }

  val viewsPts = Formatters.parseFloatList(reel.viewsTrendCsv, 10)
  val typicalPts = Formatters.parseFloatList(reel.typicalTrendCsv, 10)
  val retentionPts = Formatters.parseFloatList(reel.retentionCurveCsv, 10)
  val trafficSources = Formatters.parseLabelValues(reel.trafficSourcesCsv)
  val countries = Formatters.parseLabelValues(reel.topCountriesCsv)
  val ageGroups = Formatters.parseLabelValues(reel.ageGroupsCsv)
  val genderItems =
    listOf(
      LabelValue("Men", reel.genderMalePct),
      LabelValue("Women", (100f - reel.genderMalePct).coerceAtLeast(0f)),
    )

  val followersPct = (100f - reel.nonFollowersPct).coerceIn(1f, 99f)

  Column(
    modifier =
      Modifier.fillMaxSize()
        .background(igColors.background)
        .windowInsetsPadding(WindowInsets.statusBars)
        .windowInsetsPadding(WindowInsets.navigationBars)
  ) {
    // Top Bar
    Row(
      modifier = Modifier.fillMaxWidth().height(50.dp).padding(horizontal = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = Icons.AutoMirrored.Filled.ArrowBack,
          contentDescription = "Back",
          tint = igColors.textPrimary,
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .testTag("reel_insights_back")
              .clickable(onClick = onBack)
              .padding(10.dp)
              .size(23.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = "Reel insights",
          style = MaterialTheme.typography.titleLarge.copy(fontSize = 19.sp),
          color = igColors.textPrimary,
          fontWeight = FontWeight.Bold,
        )
      }
      Icon(
        imageVector = Icons.Default.MoreHoriz,
        contentDescription = "Edit reel insights",
        tint = igColors.textPrimary,
        modifier =
          Modifier.minimumInteractiveComponentSize()
            .testTag("reel_insights_edit_button")
            .clickable { onEditReel(ReelEditorTab.METRICS) }
            .padding(10.dp)
            .size(22.dp),
      )
    }
    HorizontalDivider(thickness = 0.5.dp, color = igColors.divider)

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 32.dp)) {
      item {
        // Video Thumbnail + Caption + Posted Date Header
        Column(
          modifier =
            Modifier.fillMaxWidth()
              .combinedClickable(
                onClick = {},
                onLongClick = { onEditReel(ReelEditorTab.MEDIA) },
              )
              .padding(vertical = 14.dp, horizontal = 16.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Box(
            modifier =
              Modifier.width(70.dp)
                .height(108.dp)
                .clip(RoundedCornerShape(8.dp))
                .clickable { onEditReel(ReelEditorTab.MEDIA) }
          ) {
            MediaImage(
              path = reel.thumbnailPath,
              contentDescription = reel.title,
              modifier = Modifier.fillMaxSize(),
            )
          }
          Spacer(modifier = Modifier.height(10.dp))
          Text(
            text = reel.title,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.5.sp),
            color = igColors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = "${reel.postedDateLabel} • Duration ${Formatters.formatDuration(reel.durationSeconds)}",
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
            color = igColors.textSecondary,
          )
        }
      }

      item {
        // Authentic 5-Icon Hero Strip with custom Instagram Icons
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .combinedClickable(
                onClick = {},
                onLongClick = { onEditReel(ReelEditorTab.METRICS) },
              )
              .padding(horizontal = 12.dp, vertical = 8.dp),
          horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
          HeroStatSlot(value = Formatters.formatCompact(reel.viewsCount), label = "Views") {
            Icon(
              imageVector = Icons.Default.PlayArrow,
              contentDescription = "Views",
              tint = igColors.textPrimary,
              modifier = Modifier.size(22.dp),
            )
          }
          HeroStatSlot(value = Formatters.formatCompact(reel.likesCount), label = "Likes") {
            Icon(
              imageVector = Icons.Default.FavoriteBorder,
              contentDescription = "Likes",
              tint = igColors.textPrimary,
              modifier = Modifier.size(21.dp),
            )
          }
          HeroStatSlot(value = Formatters.formatCompact(reel.commentsCount), label = "Comments") {
            IgCommentIcon(color = igColors.textPrimary, size = 20.dp)
          }
          HeroStatSlot(value = Formatters.formatCompact(reel.sharesCount), label = "Shares") {
            IgShareIcon(color = igColors.textPrimary, size = 20.dp)
          }
          HeroStatSlot(value = Formatters.formatCompact(reel.savesCount), label = "Saves") {
            IgBookmarkIcon(color = igColors.textPrimary, size = 20.dp)
          }
        }
        Spacer(modifier = Modifier.height(8.dp))
        HorizontalDivider(thickness = 6.dp, color = igColors.surfaceCard)
      }

      item {
        // Views + Donut Split + Views Over Time Curve
        Column(
          modifier =
            Modifier.fillMaxWidth()
              .combinedClickable(
                onClick = {},
                onLongClick = { onEditReel(ReelEditorTab.METRICS) },
              )
              .padding(horizontal = 16.dp, vertical = 16.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text(
                text = "Views",
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.5.sp),
                color = igColors.textPrimary,
                fontWeight = FontWeight.Bold,
              )
              Spacer(modifier = Modifier.width(6.dp))
              Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = null,
                tint = igColors.textSecondary,
                modifier = Modifier.size(16.dp),
              )
            }
            Text(
              text = Formatters.formatExact(reel.viewsCount),
              style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp),
              color = igColors.textPrimary,
              fontWeight = FontWeight.Bold,
            )
          }

          Spacer(modifier = Modifier.height(16.dp))
          DonutSplitChart(
            centerValue = Formatters.formatCompact(reel.viewsCount),
            centerLabel = "Views",
            followersPct = followersPct,
            nonFollowersPct = reel.nonFollowersPct,
          )

          Spacer(modifier = Modifier.height(20.dp))
          HorizontalDivider(thickness = 0.5.dp, color = igColors.divider)
          Spacer(modifier = Modifier.height(16.dp))

          Column(
            modifier =
              Modifier.fillMaxWidth().combinedClickable(
                onClick = {},
                onLongClick = { onEditReel(ReelEditorTab.GRAPHS) },
              )
          ) {
            Text(
              text = "Views over time",
              style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.5.sp),
              color = igColors.textPrimary,
              fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(12.dp))
            ViewsOverTimeLineChart(
              primaryPoints = viewsPts,
              typicalPoints = typicalPts,
              maxTotalValue = reel.viewsCount,
              primaryLabel = "This reel",
              typicalLabel = "Your typical reels",
              xStartLabel = "Day 1",
              xMidLabel = "Day 15",
              xEndLabel = "Day 30",
            )
          }

          Spacer(modifier = Modifier.height(18.dp))
          HorizontalDivider(thickness = 0.5.dp, color = igColors.divider)
          Spacer(modifier = Modifier.height(14.dp))

          InsightBreakdownRow("Initial plays", Formatters.formatExact(reel.initialPlaysCount))
          Spacer(modifier = Modifier.height(10.dp))
          InsightBreakdownRow("Replays", Formatters.formatExact(reel.replaysCount))
          Spacer(modifier = Modifier.height(10.dp))
          InsightBreakdownRow("Watch time", Formatters.formatWatchTime(reel.watchTimeSeconds))
          Spacer(modifier = Modifier.height(10.dp))
          InsightBreakdownRow(
            "Average watch time",
            Formatters.formatAvgWatchTime(reel.avgWatchTimeSeconds),
          )
        }
        HorizontalDivider(thickness = 6.dp, color = igColors.surfaceCard)
      }

      item {
        // Retention Curve Section
        Column(
          modifier =
            Modifier.fillMaxWidth()
              .combinedClickable(
                onClick = {},
                onLongClick = { onEditReel(ReelEditorTab.GRAPHS) },
              )
              .padding(horizontal = 16.dp, vertical = 16.dp)
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = "Retention",
              style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp),
              color = igColors.textPrimary,
              fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
              imageVector = Icons.Outlined.Info,
              contentDescription = null,
              tint = igColors.textSecondary,
              modifier = Modifier.size(16.dp),
            )
          }
          Spacer(modifier = Modifier.height(3.dp))
          Text(
            text = "How long viewers watched this reel compared to its length",
            style = MaterialTheme.typography.bodySmall,
            color = igColors.textSecondary,
          )
          Spacer(modifier = Modifier.height(12.dp))
          RetentionCurveChart(
            retentionPoints = retentionPts,
            durationSeconds = reel.durationSeconds,
          )
        }
        HorizontalDivider(thickness = 6.dp, color = igColors.surfaceCard)
      }

      item {
        // How people found this reel
        Column(
          modifier =
            Modifier.fillMaxWidth()
              .combinedClickable(
                onClick = {},
                onLongClick = { onEditReel(ReelEditorTab.AUDIENCE) },
              )
              .padding(horizontal = 16.dp, vertical = 16.dp)
        ) {
          Text(
            text = "How people found this reel",
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp),
            color = igColors.textPrimary,
            fontWeight = FontWeight.Bold,
          )
          Spacer(modifier = Modifier.height(12.dp))
          HorizontalBreakdownList(
            items = trafficSources,
            barBrush = Brush.horizontalGradient(listOf(igColors.magenta, igColors.violet)),
          )
        }
        HorizontalDivider(thickness = 6.dp, color = igColors.surfaceCard)
      }

      item {
        // Interactions & Profile Activity
        Column(
          modifier =
            Modifier.fillMaxWidth()
              .combinedClickable(
                onClick = {},
                onLongClick = { onEditReel(ReelEditorTab.METRICS) },
              )
              .padding(horizontal = 16.dp, vertical = 16.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text(
                text = "Interactions",
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp),
                color = igColors.textPrimary,
                fontWeight = FontWeight.Bold,
              )
              Spacer(modifier = Modifier.width(6.dp))
              Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = null,
                tint = igColors.textSecondary,
                modifier = Modifier.size(16.dp),
              )
            }
            Text(
              text = Formatters.formatExact(reel.accountsEngaged),
              style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp),
              color = igColors.textPrimary,
              fontWeight = FontWeight.Bold,
            )
          }
          Spacer(modifier = Modifier.height(12.dp))
          InsightBreakdownRow("Accounts reached", Formatters.formatExact(reel.accountsReached))
          Spacer(modifier = Modifier.height(10.dp))
          InsightBreakdownRow("Likes", Formatters.formatExact(reel.likesCount))
          Spacer(modifier = Modifier.height(10.dp))
          InsightBreakdownRow("Saves", Formatters.formatExact(reel.savesCount))
          Spacer(modifier = Modifier.height(10.dp))
          InsightBreakdownRow("Shares", Formatters.formatExact(reel.sharesCount))
          Spacer(modifier = Modifier.height(10.dp))
          InsightBreakdownRow("Comments", Formatters.formatExact(reel.commentsCount))

          Spacer(modifier = Modifier.height(16.dp))
          HorizontalDivider(thickness = 0.5.dp, color = igColors.divider)
          Spacer(modifier = Modifier.height(14.dp))

          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = "Profile activity",
              style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp),
              color = igColors.textPrimary,
              fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
              imageVector = Icons.Outlined.Info,
              contentDescription = null,
              tint = igColors.textSecondary,
              modifier = Modifier.size(16.dp),
            )
          }
          Spacer(modifier = Modifier.height(10.dp))
          InsightBreakdownRow("Profile visits", Formatters.formatExact(reel.profileVisits))
          Spacer(modifier = Modifier.height(10.dp))
          InsightBreakdownRow("Follows", Formatters.formatExact(reel.followsFromReel))
        }
        HorizontalDivider(thickness = 6.dp, color = igColors.surfaceCard)
      }

      item {
        Column(
          modifier =
            Modifier.fillMaxWidth()
              .combinedClickable(
                onClick = {},
                onLongClick = { onEditReel(ReelEditorTab.AUDIENCE) },
              )
              .padding(horizontal = 16.dp, vertical = 16.dp)
        ) {
          Text(
            text = "Audience",
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp),
            color = igColors.textPrimary,
            fontWeight = FontWeight.Bold,
          )
          Spacer(modifier = Modifier.height(12.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Top countries", "Age range", "Gender").forEachIndexed { idx, label ->
              val selected = audienceTab == idx
              Box(
                modifier =
                  Modifier.clip(RoundedCornerShape(8.dp))
                    .background(if (selected) igColors.textPrimary else igColors.surfaceElevated)
                    .clickable { audienceTab = idx }
                    .padding(horizontal = 12.dp, vertical = 7.dp)
              ) {
                Text(
                  text = label,
                  style = MaterialTheme.typography.labelMedium,
                  color = if (selected) igColors.background else igColors.textPrimary,
                  fontWeight = FontWeight.SemiBold,
                )
              }
            }
          }
          Spacer(modifier = Modifier.height(14.dp))
          when (audienceTab) {
            0 ->
              HorizontalBreakdownList(
                items = countries,
                barBrush = Brush.horizontalGradient(listOf(igColors.blue, igColors.violet)),
              )
            1 ->
              HorizontalBreakdownList(
                items = ageGroups,
                barBrush = Brush.horizontalGradient(listOf(igColors.magenta, igColors.orange)),
              )
            else ->
              HorizontalBreakdownList(
                items = genderItems,
                barBrush = Brush.horizontalGradient(listOf(igColors.violet, igColors.magenta)),
              )
          }
        }
      }
    }
  }
}

@Composable
private fun HeroStatSlot(value: String, label: String, iconContent: @Composable () -> Unit) {
  val igColors = LocalIgColors.current
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Box(modifier = Modifier.size(24.dp), contentAlignment = Alignment.Center) { iconContent() }
    Spacer(modifier = Modifier.height(5.dp))
    Text(
      text = value,
      style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp),
      color = igColors.textPrimary,
      fontWeight = FontWeight.Bold,
    )
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp),
      color = igColors.textSecondary,
    )
  }
}

@Composable
private fun InsightBreakdownRow(label: String, value: String) {
  val igColors = LocalIgColors.current
  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.5.sp),
      color = igColors.textPrimary,
    )
    Text(
      text = value,
      style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.5.sp),
      color = igColors.textPrimary,
      fontWeight = FontWeight.SemiBold,
    )
  }
}
