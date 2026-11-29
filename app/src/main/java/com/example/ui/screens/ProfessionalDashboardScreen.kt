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
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CreatorProfileEntity
import com.example.data.ReelInsightEntity
import com.example.ui.DashboardTimeframe
import com.example.ui.components.DonutSplitChart
import com.example.ui.components.FollowerGrowthBarChart
import com.example.ui.components.IgEyeViewIcon
import com.example.ui.components.MediaImage
import com.example.ui.components.ViewsOverTimeLineChart
import com.example.ui.theme.LocalIgColors
import com.example.util.Formatters

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ProfessionalDashboardScreen(
  profile: CreatorProfileEntity,
  reels: List<ReelInsightEntity>,
  timeframe: DashboardTimeframe,
  onSelectTimeframe: (DashboardTimeframe) -> Unit,
  onOpenReelInsights: (Long) -> Unit,
  onEditDashboard: () -> Unit,
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)

  val igColors = LocalIgColors.current
  val m = timeframe.multiplier
  val scaledReach = (profile.reach30d * m).toLong()
  val scaledEngaged = (profile.engaged30d * m).toLong()
  val scaledVisits = (profile.profileVisits30d * m).toLong()
  val scaledTaps = (profile.externalLinkTaps30d * m).toLong()
  val followersPct = (100f - profile.nonFollowersReachPct).coerceIn(1f, 99f)

  val reachPts = Formatters.parseFloatList(profile.reachTrendCsv, 12)
  val typicalPts = Formatters.parseFloatList(profile.typicalTrendCsv, 12)
  val followerBars = Formatters.parseFloatList(profile.followerGrowthCsv, 7)

  Column(
    modifier =
      Modifier.fillMaxSize()
        .background(igColors.background)
        .windowInsetsPadding(WindowInsets.statusBars)
        .windowInsetsPadding(WindowInsets.navigationBars)
  ) {
    // Top App Bar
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
              .testTag("dashboard_back")
              .clickable(onClick = onBack)
              .padding(10.dp)
              .size(23.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = "Insights",
          style = MaterialTheme.typography.titleLarge.copy(fontSize = 19.sp),
          color = igColors.textPrimary,
          fontWeight = FontWeight.Bold,
        )
      }
      Icon(
        imageVector = Icons.Default.MoreHoriz,
        contentDescription = "Customize dashboard insights",
        tint = igColors.textPrimary,
        modifier =
          Modifier.minimumInteractiveComponentSize()
            .testTag("dashboard_edit_button")
            .clickable(onClick = onEditDashboard)
            .padding(10.dp)
            .size(22.dp),
      )
    }
    HorizontalDivider(thickness = 0.5.dp, color = igColors.divider)

    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(bottom = 28.dp),
    ) {
      item {
        // Timeframe Selector Chips (native Instagram pill style)
        LazyRow(
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          items(DashboardTimeframe.entries) { item ->
            val selected = item == timeframe
            Box(
              modifier =
                Modifier.clip(RoundedCornerShape(8.dp))
                  .background(if (selected) igColors.textPrimary else igColors.surfaceElevated)
                  .clickable { onSelectTimeframe(item) }
                  .padding(horizontal = 12.dp, vertical = 7.dp)
            ) {
              Text(
                text = item.label,
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                color = if (selected) igColors.background else igColors.textPrimary,
                fontWeight = FontWeight.SemiBold,
              )
            }
          }
        }
      }

      item {
        // Flat Native Instagram Insights Overview List
        Column(
          modifier =
            Modifier.fillMaxWidth()
              .combinedClickable(onClick = {}, onLongClick = onEditDashboard)
              .padding(horizontal = 16.dp, vertical = 6.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "Insights overview",
              style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.5.sp),
              color = igColors.textPrimary,
              fontWeight = FontWeight.Bold,
            )
            Icon(
              imageVector = Icons.Outlined.Info,
              contentDescription = null,
              tint = igColors.textSecondary,
              modifier = Modifier.size(18.dp),
            )
          }
          Spacer(modifier = Modifier.height(10.dp))

          DashboardMetricRow(
            title = "Views",
            value = Formatters.formatExact(scaledReach),
            delta = "+${Formatters.formatPercent(profile.reachGrowthPct)}",
            onClick = onEditDashboard,
          )
          HorizontalDivider(thickness = 0.5.dp, color = igColors.divider)
          DashboardMetricRow(
            title = "Interactions",
            value = Formatters.formatExact(scaledEngaged),
            delta = "+${Formatters.formatPercent(profile.engagedGrowthPct)}",
            onClick = onEditDashboard,
          )
          HorizontalDivider(thickness = 0.5.dp, color = igColors.divider)
          DashboardMetricRow(
            title = "Total followers",
            value = Formatters.formatExact(profile.followersCount),
            delta = "+${Formatters.formatPercent(profile.followersGrowthPct)}",
            onClick = onEditDashboard,
          )
        }
      }

      item {
        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider(thickness = 6.dp, color = igColors.surfaceCard)
        Spacer(modifier = Modifier.height(16.dp))

        // Donut Split Chart
        Column(
          modifier =
            Modifier.fillMaxWidth()
              .combinedClickable(onClick = {}, onLongClick = onEditDashboard)
              .padding(horizontal = 16.dp)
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
          Spacer(modifier = Modifier.height(14.dp))
          DonutSplitChart(
            centerValue = Formatters.formatCompact(scaledReach),
            centerLabel = "Views",
            followersPct = followersPct,
            nonFollowersPct = profile.nonFollowersReachPct,
          )
        }
      }

      item {
        Spacer(modifier = Modifier.height(18.dp))
        HorizontalDivider(thickness = 0.5.dp, color = igColors.divider)
        Spacer(modifier = Modifier.height(16.dp))

        Column(
          modifier =
            Modifier.fillMaxWidth()
              .combinedClickable(onClick = {}, onLongClick = onEditDashboard)
              .padding(horizontal = 16.dp)
        ) {
          Text(
            text = "Views over time",
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp),
            color = igColors.textPrimary,
            fontWeight = FontWeight.Bold,
          )
          Spacer(modifier = Modifier.height(12.dp))
          ViewsOverTimeLineChart(
            primaryPoints = reachPts,
            typicalPoints = typicalPts,
            maxTotalValue = (scaledReach / 5L).coerceAtLeast(100L),
            primaryLabel = timeframe.label,
            typicalLabel = "Previous period",
            xStartLabel = "Nov 1",
            xMidLabel = "Nov 15",
            xEndLabel = "Nov 29",
          )
        }
      }

      item {
        Spacer(modifier = Modifier.height(18.dp))
        HorizontalDivider(thickness = 6.dp, color = igColors.surfaceCard)
        Spacer(modifier = Modifier.height(16.dp))

        Column(
          modifier =
            Modifier.fillMaxWidth()
              .combinedClickable(onClick = {}, onLongClick = onEditDashboard)
              .padding(horizontal = 16.dp)
        ) {
          Text(
            text = "Profile activity",
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp),
            color = igColors.textPrimary,
            fontWeight = FontWeight.Bold,
          )
          Spacer(modifier = Modifier.height(12.dp))
          SimpleKeyValueRow("Profile visits", Formatters.formatExact(scaledVisits))
          Spacer(modifier = Modifier.height(10.dp))
          SimpleKeyValueRow("External link taps", Formatters.formatExact(scaledTaps))

          Spacer(modifier = Modifier.height(20.dp))
          HorizontalDivider(thickness = 0.5.dp, color = igColors.divider)
          Spacer(modifier = Modifier.height(16.dp))

          Text(
            text = "Follower growth",
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp),
            color = igColors.textPrimary,
            fontWeight = FontWeight.Bold,
          )
          Spacer(modifier = Modifier.height(12.dp))
          FollowerGrowthBarChart(values = followerBars)
        }
      }

      item {
        Spacer(modifier = Modifier.height(18.dp))
        HorizontalDivider(thickness = 6.dp, color = igColors.surfaceCard)
        Spacer(modifier = Modifier.height(16.dp))

        Column(modifier = Modifier.fillMaxWidth()) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "Content you shared",
              style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp),
              color = igColors.textPrimary,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = "${reels.size} reels",
              style = MaterialTheme.typography.bodySmall,
              color = igColors.textSecondary,
            )
          }
          Spacer(modifier = Modifier.height(12.dp))
          LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            items(reels, key = { it.id }) { reel ->
              Box(
                modifier =
                  Modifier.width(106.dp)
                    .aspectRatio(9f / 16f)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onOpenReelInsights(reel.id) }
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
                      .background(
                        Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.30f)))
                      )
                )
                Row(
                  modifier = Modifier.align(Alignment.BottomStart).padding(6.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  IgEyeViewIcon(color = Color.White, size = 13.dp)
                  Spacer(modifier = Modifier.width(3.dp))
                  Text(
                    text = Formatters.formatCompact(reel.viewsCount),
                    style =
                      MaterialTheme.typography.labelMedium.copy(
                        fontSize = 11.5.sp,
                        shadow = Shadow(color = Color.Black.copy(alpha = 0.65f), offset = Offset(0f, 1f), blurRadius = 3f),
                      ),
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun DashboardMetricRow(
  title: String,
  value: String,
  delta: String,
  onClick: () -> Unit,
) {
  val igColors = LocalIgColors.current
  Row(
    modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 12.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = title,
      style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp),
      color = igColors.textPrimary,
    )
    Row(verticalAlignment = Alignment.CenterVertically) {
      Column(horizontalAlignment = Alignment.End) {
        Text(
          text = value,
          style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp),
          color = igColors.textPrimary,
          fontWeight = FontWeight.SemiBold,
        )
        Text(
          text = delta,
          style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
          color = igColors.textSecondary,
        )
      }
      Spacer(modifier = Modifier.width(8.dp))
      Icon(
        imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
        contentDescription = null,
        tint = igColors.textSecondary,
        modifier = Modifier.size(12.dp),
      )
    }
  }
}

@Composable
private fun SimpleKeyValueRow(label: String, value: String) {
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
