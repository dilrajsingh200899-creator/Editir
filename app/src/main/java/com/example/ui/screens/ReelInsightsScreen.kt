package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.MoreVert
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LabelValue
import com.example.data.ReelInsightEntity
import com.example.ui.ReelEditorTab
import com.example.ui.components.DonutSplitChart
import com.example.ui.components.HorizontalBreakdownList
import com.example.ui.components.IgBackArrowIcon
import com.example.ui.components.IgBookmarkIcon
import com.example.ui.components.IgBoostArrowIcon
import com.example.ui.components.IgCommentIcon
import com.example.ui.components.IgHeartIcon
import com.example.ui.components.IgInfoIcon
import com.example.ui.components.IgPlayOutlineIcon
import com.example.ui.components.IgRepostIcon
import com.example.ui.components.IgShareIcon
import com.example.ui.components.IgSkipClockIcon
import com.example.ui.components.MediaImage
import com.example.ui.components.RetentionCurveChart
import com.example.ui.components.ViewsOverTimeLineChart
import com.example.ui.theme.LocalIgColors
import com.example.util.Formatters
import kotlin.math.roundToInt

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ReelInsightsScreen(
  reel: ReelInsightEntity,
  onEditReel: (ReelEditorTab) -> Unit,
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)

  val igColors = LocalIgColors.current
  var mainTab by remember { mutableIntStateOf(0) } // 0 = Overview, 1 = Engagement, 2 = Audience
  var viewsFilter by remember { mutableIntStateOf(0) } // 0 = All, 1 = Followers, 2 = Non-followers
  var audienceSubTab by remember { mutableIntStateOf(0) }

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
  val filteredScale =
    when (viewsFilter) {
      1 -> followersPct / 100f
      2 -> reel.nonFollowersPct.coerceIn(1f, 99f) / 100f
      else -> 1f
    }
  val baseChartMax =
    if (reel.viewsChartMaxOverride > 0L) reel.viewsChartMaxOverride else reel.viewsCount
  val scaledChartMax = (baseChartMax * filteredScale).roundToInt().toLong().coerceAtLeast(1L)

  // Compute authentic engagement rates relative to views
  val denom = reel.viewsCount.coerceAtLeast(1L).toFloat()
  val likeRate = ((reel.likesCount / denom) * 100f).coerceIn(0f, 100f)
  val saveRate = ((reel.savesCount / denom) * 100f).coerceIn(0f, 100f)
  val shareRate = ((reel.sharesCount / denom) * 100f).coerceIn(0f, 100f)
  val commentRate = ((reel.commentsCount / denom) * 100f).coerceIn(0f, 100f)
  val avgRet = retentionPts.getOrElse(1) { 0.8f }
  val skipRate = ((1f - avgRet) * 45f).coerceIn(0f, 95f)

  val repostsDisplayCount = 0L

  Column(
    modifier =
      Modifier.fillMaxSize()
        .background(igColors.background)
        .windowInsetsPadding(WindowInsets.statusBars)
        .windowInsetsPadding(WindowInsets.navigationBars)
  ) {
    // Authentic Instagram Reel Insights Top Bar (ArrowLeft, Title, Boost Arrow, MoreVert)
    Row(
      modifier = Modifier.fillMaxWidth().height(52.dp).padding(horizontal = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .testTag("reel_insights_back")
              .clickable(onClick = onBack)
              .padding(10.dp),
          contentAlignment = Alignment.Center,
        ) {
          IgBackArrowIcon(color = igColors.textPrimary, size = 22.dp)
        }
        Spacer(modifier = Modifier.width(10.dp))
        Text(
          text = "Reel insights",
          style = MaterialTheme.typography.titleLarge.copy(fontSize = 19.5.sp),
          color = igColors.textPrimary,
          fontWeight = FontWeight.Bold,
        )
      }
      Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .clickable { onEditReel(ReelEditorTab.GRAPHS) }
              .padding(10.dp),
          contentAlignment = Alignment.Center,
        ) {
          IgBoostArrowIcon(color = igColors.textPrimary, size = 21.dp)
        }
        Icon(
          imageVector = Icons.Default.MoreVert,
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
    }

    BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
      val viewportH = maxHeight
      val thumbSize = (maxWidth * 0.59f).coerceIn(180.dp, viewportH * 0.34f)
      val heroTopPad = (viewportH * 0.018f).coerceIn(10.dp, 18.dp)
      val heroIconGap = (viewportH * 0.036f).coerceIn(20.dp, 30.dp)
      val heroBottomPad = (viewportH * 0.026f).coerceIn(14.dp, 24.dp)
      val tabsHeight = (viewportH * 0.066f).coerceIn(44.dp, 52.dp)
      val summaryTopPad = (viewportH * 0.032f).coerceIn(18.dp, 28.dp)
      val summaryCardMinH = (viewportH * 0.114f).coerceIn(75.dp, 98.dp)
      val summaryRowGap = (viewportH * 0.018f).coerceIn(12.dp, 16.dp)
      val summaryBottomPad = (viewportH * 0.030f).coerceIn(16.dp, 28.dp)
      val chartTopGap = (viewportH * 0.024f).coerceIn(14.dp, 22.dp)

      LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 32.dp)) {
        item {
          // Centered Reel Cover Thumbnail + 5-Icon Count Row matching 2026 Instagram layout
          Column(
            modifier =
              Modifier.fillMaxWidth()
                .combinedClickable(
                  onClick = {},
                  onLongClick = { onEditReel(ReelEditorTab.MEDIA) },
                )
                .padding(top = heroTopPad, bottom = heroBottomPad, start = 16.dp, end = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Box(
              modifier =
                Modifier.size(thumbSize)
                  .clip(RoundedCornerShape(10.dp))
                  .clickable { onEditReel(ReelEditorTab.MEDIA) }
            ) {
              MediaImage(
                path = reel.thumbnailPath,
                contentDescription = reel.title,
                modifier = Modifier.fillMaxSize(),
              )
            }
            Spacer(modifier = Modifier.height(heroIconGap))
            Row(
              modifier =
                Modifier.fillMaxWidth()
                  .combinedClickable(
                    onClick = {},
                    onLongClick = { onEditReel(ReelEditorTab.METRICS) },
                  )
                  .padding(horizontal = 4.dp),
              horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
              HeroCountSlot(value = Formatters.formatCompact(reel.likesCount)) {
                IgHeartIcon(color = igColors.textPrimary, filled = false, size = 23.dp)
              }
              HeroCountSlot(value = Formatters.formatCompact(reel.commentsCount)) {
                IgCommentIcon(color = igColors.textPrimary, size = 23.dp)
              }
              HeroCountSlot(value = Formatters.formatCompact(repostsDisplayCount)) {
                IgRepostIcon(color = igColors.textPrimary, size = 23.dp)
              }
              HeroCountSlot(value = Formatters.formatCompact(reel.sharesCount)) {
                IgShareIcon(color = igColors.textPrimary, size = 23.dp)
              }
              HeroCountSlot(value = Formatters.formatCompact(reel.savesCount)) {
                IgBookmarkIcon(color = igColors.textPrimary, size = 23.dp)
              }
            }
          }
        }

        stickyHeader {
          // Sticky Overview / Engagement / Audience Tab Bar
          Column(modifier = Modifier.fillMaxWidth().background(igColors.background)) {
            Row(modifier = Modifier.fillMaxWidth().height(tabsHeight)) {
              listOf("Overview", "Engagement", "Audience").forEachIndexed { idx, label ->
              val selected = mainTab == idx
              Box(
                modifier =
                  Modifier.weight(1f)
                    .fillMaxSize()
                    .clickable { mainTab = idx },
              ) {
                Text(
                  text = label,
                  style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.5.sp),
                  color = if (selected) igColors.textPrimary else igColors.textSecondary,
                  fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                  modifier = Modifier.align(Alignment.Center),
                )
                if (selected) {
                  Box(
                    modifier =
                      Modifier.align(Alignment.BottomCenter)
                        .fillMaxWidth(0.62f)
                        .height(2.dp)
                        .background(igColors.textPrimary)
                  )
                }
              }
            }
          }
          HorizontalDivider(thickness = 0.5.dp, color = igColors.divider)
        }
      }

      when (mainTab) {
        0 -> {
          // OVERVIEW TAB (Exact native Instagram layout)
          item {
            Column(
              modifier =
                Modifier.fillMaxWidth()
                  .combinedClickable(
                    onClick = {},
                    onLongClick = { onEditReel(ReelEditorTab.METRICS) },
                  )
                  .padding(start = 16.dp, end = 16.dp, top = summaryTopPad, bottom = summaryBottomPad)
            ) {
              SectionHeaderWithInfo(title = "Summary")
              Spacer(modifier = Modifier.height(16.dp))
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                SummaryMetricCard(
                  label = "Views",
                  value = Formatters.formatExact(reel.viewsCount),
                  minHeight = summaryCardMinH,
                  modifier = Modifier.weight(1f),
                  onClick = { onEditReel(ReelEditorTab.METRICS) },
                )
                SummaryMetricCard(
                  label = "Viewers",
                  value = Formatters.formatExact(reel.accountsReached),
                  minHeight = summaryCardMinH,
                  modifier = Modifier.weight(1f),
                  onClick = { onEditReel(ReelEditorTab.METRICS) },
                )
              }
              Spacer(modifier = Modifier.height(summaryRowGap))
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                SummaryMetricCard(
                  label = "Average watch time",
                  value = formatShortSeconds(reel.avgWatchTimeSeconds),
                  minHeight = summaryCardMinH,
                  modifier = Modifier.weight(1f),
                  onClick = { onEditReel(ReelEditorTab.METRICS) },
                )
                SummaryMetricCard(
                  label = "Follows",
                  value = Formatters.formatExact(reel.followsFromReel),
                  minHeight = summaryCardMinH,
                  modifier = Modifier.weight(1f),
                  onClick = { onEditReel(ReelEditorTab.METRICS) },
                )
              }
            }
          }

          item {
            Column(
              modifier =
                Modifier.fillMaxWidth()
                  .combinedClickable(
                    onClick = {},
                    onLongClick = { onEditReel(ReelEditorTab.GRAPHS) },
                  )
                  .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
              SectionHeaderWithInfo(title = "Views over time")
              Spacer(modifier = Modifier.height(14.dp))
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("All", "Followers", "Non-followers").forEachIndexed { idx, label ->
                  val selected = viewsFilter == idx
                  Box(
                    modifier =
                      Modifier.clip(RoundedCornerShape(50))
                        .background(if (selected) igColors.surfaceElevated else igColors.background)
                        .border(
                          width = if (selected) 0.dp else 1.dp,
                          color = if (selected) Color.Transparent else igColors.divider,
                          shape = RoundedCornerShape(50),
                        )
                        .clickable { viewsFilter = idx }
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                  ) {
                    Text(
                      text = label,
                      style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.5.sp),
                      color = igColors.textPrimary,
                      fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    )
                  }
                }
              }
              Spacer(modifier = Modifier.height(chartTopGap))
              val xAxisLabels =
                remember(reel.viewsXAxisLabelsCsv) {
                  val parts = reel.viewsXAxisLabelsCsv.split(",").map { it.trim() }
                  Triple(
                    parts.getOrElse(0) { "0" }.ifEmpty { "0" },
                    parts.getOrElse(1) { "3h" }.ifEmpty { "3h" },
                    parts.getOrElse(2) { "6h" }.ifEmpty { "6h" },
                  )
                }
              ViewsOverTimeLineChart(
                primaryPoints = viewsPts,
                typicalPoints = typicalPts,
                maxTotalValue = scaledChartMax,
                primaryLabel = "This reel",
                typicalLabel = "Your typical reel",
                xStartLabel = xAxisLabels.first,
                xMidLabel = xAxisLabels.second,
                xEndLabel = xAxisLabels.third,
                primaryProgressFraction = reel.viewsProgressFraction,
              )
            }
          }

          item {
            Spacer(modifier = Modifier.height(14.dp))
            Column(
              modifier =
                Modifier.fillMaxWidth()
                  .combinedClickable(
                    onClick = {},
                    onLongClick = { onEditReel(ReelEditorTab.METRICS) },
                  )
                  .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
              SectionHeaderWithInfo(title = "What impacts your views")
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = "Rates are listed in order of importance to reach.",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                color = igColors.textSecondary,
              )
              Spacer(modifier = Modifier.height(14.dp))

              ImpactRateRow(
                label = "Skip rate",
                rate = Formatters.formatPercent(skipRate),
                statusLabel = if (skipRate < 15f) "Lower" else "Typical",
                isPositive = skipRate < 15f,
              ) {
                IgSkipClockIcon(color = igColors.textPrimary, size = 21.dp)
              }
              ImpactRateRow(
                label = "Share rate",
                rate = Formatters.formatPercent(shareRate),
                statusLabel = if (shareRate >= 1.0f) "Higher" else "Typical",
                isPositive = shareRate >= 1.0f,
              ) {
                IgShareIcon(color = igColors.textPrimary, size = 20.dp)
              }
              ImpactRateRow(
                label = "Like rate",
                rate = Formatters.formatPercent(likeRate),
                statusLabel = if (likeRate >= 5.0f) "Higher" else "Typical",
                isPositive = likeRate >= 5.0f,
              ) {
                IgHeartIcon(color = igColors.textPrimary, filled = false, size = 21.dp)
              }
              ImpactRateRow(
                label = "Save rate",
                rate = Formatters.formatPercent(saveRate),
                statusLabel = if (saveRate >= 1.5f) "Higher" else "Typical",
                isPositive = saveRate >= 1.5f,
              ) {
                IgBookmarkIcon(color = igColors.textPrimary, size = 20.dp)
              }
              ImpactRateRow(
                label = "Repost rate",
                rate = "0.0%",
                statusLabel = "Typical",
                isPositive = false,
              ) {
                IgRepostIcon(color = igColors.textPrimary, size = 21.dp)
              }
              ImpactRateRow(
                label = "Comment rate",
                rate = Formatters.formatPercent(commentRate),
                statusLabel = if (commentRate >= 0.5f) "Higher" else "Typical",
                isPositive = commentRate >= 0.5f,
              ) {
                IgCommentIcon(color = igColors.textPrimary, size = 20.dp)
              }
            }
          }

          item {
            Column(
              modifier =
                Modifier.fillMaxWidth()
                  .combinedClickable(
                    onClick = {},
                    onLongClick = { onEditReel(ReelEditorTab.GRAPHS) },
                  )
                  .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
              SectionHeaderWithInfo(title = "How long people watched your reel")
              Spacer(modifier = Modifier.height(14.dp))
              Box(
                modifier =
                  Modifier.align(Alignment.CenterHorizontally)
                    .width(96.dp)
                    .height(106.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onEditReel(ReelEditorTab.MEDIA) },
                contentAlignment = Alignment.Center,
              ) {
                MediaImage(
                  path = reel.thumbnailPath,
                  contentDescription = reel.title,
                  modifier = Modifier.fillMaxSize(),
                )
                IgPlayOutlineIcon(color = Color.White, size = 28.dp)
              }
              Spacer(modifier = Modifier.height(16.dp))
              RetentionCurveChart(
                retentionPoints = retentionPts,
                durationSeconds = reel.durationSeconds,
                useLinearCurve = true,
                solidLineColor = igColors.magenta,
              )
            }
          }

          item {
            Column(
              modifier =
                Modifier.fillMaxWidth()
                  .combinedClickable(
                    onClick = {},
                    onLongClick = { onEditReel(ReelEditorTab.AUDIENCE) },
                  )
                  .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
              SectionHeaderWithInfo(title = "Top sources of views")
              Spacer(modifier = Modifier.height(14.dp))
              HorizontalBreakdownList(
                items = trafficSources,
                perItemColors = List(trafficSources.size) { igColors.magenta },
              )
            }
          }

          item {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
              Text(
                text = "Ad",
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp),
                color = igColors.textPrimary,
                fontWeight = FontWeight.Bold,
              )
              Spacer(modifier = Modifier.height(12.dp))
              Row(
                modifier =
                  Modifier.fillMaxWidth()
                    .clickable { onEditReel(ReelEditorTab.METRICS) }
                    .padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  IgBoostArrowIcon(color = igColors.textPrimary, size = 21.dp)
                  Spacer(modifier = Modifier.width(12.dp))
                  Text(
                    text = "Boost this reel",
                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.5.sp),
                    color = igColors.textPrimary,
                  )
                }
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                  contentDescription = null,
                  tint = igColors.textSecondary,
                  modifier = Modifier.size(22.dp),
                )
              }
            }
          }
        }

        1 -> {
          // ENGAGEMENT TAB matching 2026 Instagram screenshots (Actions after viewing -> Interactions -> When people liked your reel)
          item {
            val likeTimingPts = Formatters.parseFloatList(reel.likeTimingCurveCsv, 21)
            Column(
              modifier =
                Modifier.fillMaxWidth()
                  .combinedClickable(
                    onClick = {},
                    onLongClick = { onEditReel(ReelEditorTab.METRICS) },
                  )
                  .padding(horizontal = 16.dp, vertical = 18.dp)
            ) {
              SectionHeaderWithInfo(title = "Actions after viewing")
              Spacer(modifier = Modifier.height(16.dp))
              InsightBreakdownRow("Profile visits", Formatters.formatExact(reel.profileVisits), isLarge = true)
              Spacer(modifier = Modifier.height(18.dp))
              InsightBreakdownRow("Follows", Formatters.formatExact(reel.followsFromReel), isLarge = true)

              Spacer(modifier = Modifier.height(28.dp))

              SectionHeaderWithInfo(title = "Interactions")
              Spacer(modifier = Modifier.height(16.dp))
              InsightBreakdownRow("Likes", Formatters.formatExact(reel.likesCount), isLarge = true)
              Spacer(modifier = Modifier.height(18.dp))
              InsightBreakdownRow("Comments", Formatters.formatExact(reel.commentsCount), isLarge = true)
              Spacer(modifier = Modifier.height(18.dp))
              InsightBreakdownRow("Reposts", Formatters.formatExact(repostsDisplayCount), isLarge = true)
              Spacer(modifier = Modifier.height(18.dp))
              InsightBreakdownRow("Shares", Formatters.formatExact(reel.sharesCount), isLarge = true)
              Spacer(modifier = Modifier.height(18.dp))
              InsightBreakdownRow("Saves", Formatters.formatExact(reel.savesCount), isLarge = true)

              Spacer(modifier = Modifier.height(28.dp))

              Column(
                modifier =
                  Modifier.fillMaxWidth()
                    .combinedClickable(
                      onClick = {},
                      onLongClick = { onEditReel(ReelEditorTab.GRAPHS) },
                    )
              ) {
                SectionHeaderWithInfo(title = "When people liked your reel")
                Spacer(modifier = Modifier.height(18.dp))
                Box(
                  modifier =
                    Modifier.align(Alignment.CenterHorizontally)
                      .width(96.dp)
                      .height(114.dp)
                      .clip(RoundedCornerShape(10.dp))
                      .clickable { onEditReel(ReelEditorTab.MEDIA) },
                  contentAlignment = Alignment.Center,
                ) {
                  MediaImage(
                    path = reel.thumbnailPath,
                    contentDescription = reel.title,
                    modifier = Modifier.fillMaxSize(),
                  )
                  IgPlayOutlineIcon(color = Color.White, size = 28.dp)
                }

                Spacer(modifier = Modifier.height(22.dp))

                RetentionCurveChart(
                  retentionPoints = likeTimingPts,
                  durationSeconds = reel.durationSeconds,
                  tooltipSuffix = "of likes",
                  useLinearCurve = true,
                  solidLineColor = igColors.magenta,
                )
              }
            }
          }
        }

        else -> {
          // AUDIENCE TAB matching 2026 Instagram screenshots
          item {
            val followerSplitItems =
              listOf(
                LabelValue("Followers", followersPct),
                LabelValue("Non-followers", reel.nonFollowersPct),
              )
            Column(
              modifier =
                Modifier.fillMaxWidth()
                  .combinedClickable(
                    onClick = {},
                    onLongClick = { onEditReel(ReelEditorTab.AUDIENCE) },
                  )
                  .padding(horizontal = 16.dp, vertical = 18.dp)
            ) {
              SectionHeaderWithInfo(title = "Who viewed your reel")
              Spacer(modifier = Modifier.height(16.dp))
              HorizontalBreakdownList(
                items = followerSplitItems,
                perItemColors = listOf(igColors.magenta, igColors.violet),
              )

              Spacer(modifier = Modifier.height(24.dp))

              SectionHeaderWithInfo(title = "Audience details")
              Spacer(modifier = Modifier.height(14.dp))
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Age", "Country", "Gender").forEachIndexed { idx, label ->
                  val selected = audienceSubTab == idx
                  Box(
                    modifier =
                      Modifier.clip(RoundedCornerShape(50))
                        .background(if (selected) igColors.surfaceElevated else igColors.background)
                        .border(
                          width = if (selected) 0.dp else 1.dp,
                          color = if (selected) Color.Transparent else igColors.divider,
                          shape = RoundedCornerShape(50),
                        )
                        .clickable { audienceSubTab = idx }
                        .padding(horizontal = 18.dp, vertical = 9.dp)
                  ) {
                    Text(
                      text = label,
                      style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.sp),
                      color = igColors.textPrimary,
                      fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    )
                  }
                }
              }
              Spacer(modifier = Modifier.height(18.dp))
              when (audienceSubTab) {
                0 ->
                  HorizontalBreakdownList(
                    items = ageGroups,
                    perItemColors = List(ageGroups.size) { igColors.magenta },
                  )
                1 ->
                  HorizontalBreakdownList(
                    items = countries,
                    perItemColors = List(countries.size) { igColors.magenta },
                  )
                else ->
                  HorizontalBreakdownList(
                    items = genderItems,
                    perItemColors = listOf(igColors.magenta, igColors.violet),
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
private fun HeroCountSlot(value: String, iconContent: @Composable () -> Unit) {
  val igColors = LocalIgColors.current
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Box(modifier = Modifier.size(25.dp), contentAlignment = Alignment.Center) { iconContent() }
    Spacer(modifier = Modifier.height(7.dp))
    Text(
      text = value,
      style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.sp),
      color = igColors.textPrimary,
      fontWeight = FontWeight.Medium,
    )
  }
}

@Composable
private fun SectionHeaderWithInfo(title: String) {
  val igColors = LocalIgColors.current
  Row(verticalAlignment = Alignment.CenterVertically) {
    Text(
      text = title,
      style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.5.sp),
      color = igColors.textPrimary,
      fontWeight = FontWeight.Bold,
    )
    Spacer(modifier = Modifier.width(7.dp))
    IgInfoIcon(color = igColors.textPrimary, size = 16.dp)
  }
}

@Composable
private fun SummaryMetricCard(
  label: String,
  value: String,
  minHeight: Dp = 76.dp,
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
) {
  val igColors = LocalIgColors.current
  val cardShape = RoundedCornerShape(16.dp)
  Surface(
    onClick = onClick,
    modifier = modifier,
    shape = cardShape,
    color = igColors.summaryCardSurface,
    shadowElevation = if (igColors.isDark) 0.dp else 2.dp,
  ) {
    Column(
      modifier = Modifier.defaultMinSize(minHeight = minHeight).padding(horizontal = 16.dp, vertical = 15.dp),
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
        color = igColors.textSecondary,
      )
      Spacer(modifier = Modifier.height(12.dp))
      Text(
        text = value,
        style = MaterialTheme.typography.titleMedium.copy(fontSize = 19.5.sp),
        color = igColors.textPrimary,
        fontWeight = FontWeight.SemiBold,
      )
    }
  }
}

@Composable
private fun ImpactRateRow(
  label: String,
  rate: String,
  statusLabel: String,
  isPositive: Boolean,
  iconContent: @Composable () -> Unit,
) {
  val igColors = LocalIgColors.current
  Row(
    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Box(
        modifier =
          Modifier.size(44.dp)
            .clip(CircleShape)
            .background(igColors.surfaceCard),
        contentAlignment = Alignment.Center,
      ) {
        iconContent()
      }
      Spacer(modifier = Modifier.width(14.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.5.sp),
        color = igColors.textPrimary,
        fontWeight = FontWeight.Medium,
      )
    }
    Column(horizontalAlignment = Alignment.End) {
      Text(
        text = rate,
        style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.5.sp),
        color = igColors.textPrimary,
        fontWeight = FontWeight.SemiBold,
      )
      Text(
        text = statusLabel,
        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
        color = if (isPositive) igColors.growthGreen else igColors.textSecondary,
      )
    }
  }
}

@Composable
private fun InsightBreakdownRow(label: String, value: String, isLarge: Boolean = false) {
  val igColors = LocalIgColors.current
  val fontSize = if (isLarge) 15.5.sp else 14.5.sp
  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodyMedium.copy(fontSize = fontSize),
      color = igColors.textPrimary,
    )
    Text(
      text = value,
      style = MaterialTheme.typography.titleSmall.copy(fontSize = fontSize),
      color = igColors.textPrimary,
      fontWeight = FontWeight.SemiBold,
    )
  }
}

private fun formatShortSeconds(avgSec: Float): String {
  val s = avgSec.roundToInt().coerceAtLeast(0)
  return if (s >= 60) {
    "${s / 60}m ${s % 60}s"
  } else {
    "${s}s"
  }
}
