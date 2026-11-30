package com.example.ui.sheets

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AiGraphRequest
import com.example.data.LabelValue
import com.example.data.ReelInsightEntity
import com.example.ui.AiGraphUiState
import com.example.ui.CurvePreset
import com.example.ui.ReelEditorTab
import com.example.ui.RetentionPreset
import com.example.ui.components.InteractiveGraphBuilderCanvas
import com.example.ui.components.MediaImage
import com.example.ui.theme.LocalIgColors
import com.example.util.Formatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditReelInsightsSheet(
  reel: ReelInsightEntity,
  initialTab: ReelEditorTab,
  aiGraphState: AiGraphUiState,
  onGenerateAiGraphs: (AiGraphRequest) -> Unit,
  onResetAiGraphState: () -> Unit,
  onAutoBalance: (ReelInsightEntity, Long) -> ReelInsightEntity,
  onPickMedia: (Uri, (String, String, Int?) -> Unit) -> Unit,
  onSave: (ReelInsightEntity) -> Unit,
  onDelete: (Long) -> Unit,
  onDismiss: () -> Unit,
) {
  val igColors = LocalIgColors.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var activeTab by remember(reel.id, initialTab) { mutableStateOf(initialTab) }

  // Editable state
  var title by remember(reel) { mutableStateOf(reel.title) }
  var audioLabel by remember(reel) { mutableStateOf(reel.audioLabel) }
  var postedDate by remember(reel) { mutableStateOf(reel.postedDateLabel) }
  var durationStr by remember(reel) { mutableStateOf(reel.durationSeconds.toString()) }
  var thumbnailPath by remember(reel) { mutableStateOf(reel.thumbnailPath) }
  var videoPath by remember(reel) { mutableStateOf(reel.videoPath) }
  var isPinned by remember(reel) { mutableStateOf(reel.isPinned) }

  var viewsStr by remember(reel) { mutableStateOf(reel.viewsCount.toString()) }
  var initialStr by remember(reel) { mutableStateOf(reel.initialPlaysCount.toString()) }
  var replaysStr by remember(reel) { mutableStateOf(reel.replaysCount.toString()) }
  var likesStr by remember(reel) { mutableStateOf(reel.likesCount.toString()) }
  var commentsStr by remember(reel) { mutableStateOf(reel.commentsCount.toString()) }
  var sharesStr by remember(reel) { mutableStateOf(reel.sharesCount.toString()) }
  var savesStr by remember(reel) { mutableStateOf(reel.savesCount.toString()) }
  var reachStr by remember(reel) { mutableStateOf(reel.accountsReached.toString()) }
  var visitsStr by remember(reel) { mutableStateOf(reel.profileVisits.toString()) }
  var followsStr by remember(reel) { mutableStateOf(reel.followsFromReel.toString()) }
  var avgWatchStr by remember(reel) { mutableStateOf(reel.avgWatchTimeSeconds.toInt().toString()) }
  var nonFollowersPct by remember(reel) { mutableFloatStateOf(reel.nonFollowersPct) }

  var viewsPoints by
    remember(reel) { mutableStateOf(Formatters.parseFloatList(reel.viewsTrendCsv, 10)) }
  var typicalPoints by
    remember(reel) { mutableStateOf(Formatters.parseFloatList(reel.typicalTrendCsv, 10)) }
  var retentionPoints by
    remember(reel) { mutableStateOf(Formatters.parseFloatList(reel.retentionCurveCsv, 10)) }
  var likeTimingPoints by
    remember(reel) { mutableStateOf(Formatters.parseFloatList(reel.likeTimingCurveCsv, 21)) }
  val initialXLabels =
    remember(reel) {
      val parts = reel.viewsXAxisLabelsCsv.split(",").map { it.trim() }
      Triple(
        parts.getOrElse(0) { "0" }.ifEmpty { "0" },
        parts.getOrElse(1) { "3h" }.ifEmpty { "3h" },
        parts.getOrElse(2) { "6h" }.ifEmpty { "6h" },
      )
    }
  var xStartLabel by remember(reel) { mutableStateOf(initialXLabels.first) }
  var xMidLabel by remember(reel) { mutableStateOf(initialXLabels.second) }
  var xEndLabel by remember(reel) { mutableStateOf(initialXLabels.third) }
  var viewsProgressFraction by remember(reel) { mutableFloatStateOf(reel.viewsProgressFraction) }
  var viewsChartMaxStr by
    remember(reel) {
      mutableStateOf(if (reel.viewsChartMaxOverride > 0L) reel.viewsChartMaxOverride.toString() else "")
    }

  val initialTraffic = remember(reel) { Formatters.parseLabelValues(reel.trafficSourcesCsv) }
  var reelsTabPct by
    remember(reel) { mutableFloatStateOf(initialTraffic.getOrNull(0)?.value ?: 60f) }
  var explorePct by
    remember(reel) { mutableFloatStateOf(initialTraffic.getOrNull(1)?.value ?: 18f) }
  var profilePct by
    remember(reel) { mutableFloatStateOf(initialTraffic.getOrNull(2)?.value ?: 10f) }
  var feedPct by remember(reel) { mutableFloatStateOf(initialTraffic.getOrNull(3)?.value ?: 8f) }
  var genderMalePct by remember(reel) { mutableFloatStateOf(reel.genderMalePct) }
  var topCountriesCsv by remember(reel) { mutableStateOf(reel.topCountriesCsv) }
  var aiTimelineNote by remember(reel) { mutableStateOf("24 hours ago (Nov 29 - Dec 1)") }

  LaunchedEffect(aiGraphState) {
    if (aiGraphState is AiGraphUiState.Success) {
      val generated = aiGraphState.data
      viewsPoints = generated.viewsTrend
      typicalPoints = generated.typicalTrend
      retentionPoints = generated.retentionCurve
      likeTimingPoints = generated.likeTimingCurve
      xStartLabel = generated.xStartLabel
      xMidLabel = generated.xMidLabel
      xEndLabel = generated.xEndLabel
      viewsProgressFraction = generated.viewsProgressFraction
      viewsChartMaxStr =
        if (generated.viewsChartMaxOverride > 0L) generated.viewsChartMaxOverride.toString() else ""
      reachStr = generated.accountsReached.toString()
      visitsStr = generated.profileVisits.toString()
      followsStr = generated.followsFromReel.toString()
      avgWatchStr = generated.avgWatchTimeSeconds.toInt().toString()
      nonFollowersPct = generated.nonFollowersPct
      reelsTabPct = generated.reelsTabPct
      explorePct = generated.explorePct
      profilePct = generated.profilePct
      feedPct = generated.feedPct
    }
  }

  val mediaPicker =
    rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
      if (uri != null) {
        onPickMedia(uri) { savedThumb, savedVideo, videoDuration ->
          if (savedThumb.isNotBlank()) thumbnailPath = savedThumb
          videoPath = savedVideo
          if (videoDuration != null) {
            durationStr = videoDuration.toString()
          }
        }
      }
    }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = igColors.surface,
    contentColor = igColors.textPrimary,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 18.dp)
          .padding(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = "Edit Reel Insights & Graphs",
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
      )

      // 5 Editor Tabs including AI Auto-Graph
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
      ) {
        listOf(
          ReelEditorTab.AI to "AI ✨",
          ReelEditorTab.METRICS to "Metrics",
          ReelEditorTab.GRAPHS to "Graphs",
          ReelEditorTab.AUDIENCE to "Audience",
          ReelEditorTab.MEDIA to "Video",
        ).forEach { (tab, label) ->
          val selected = activeTab == tab
          val tabBg =
            when {
              selected -> igColors.textPrimary
              tab == ReelEditorTab.AI -> igColors.magenta.copy(alpha = 0.14f)
              else -> igColors.surfaceElevated
            }
          val tabTextColor =
            when {
              selected -> igColors.background
              tab == ReelEditorTab.AI -> igColors.magenta
              else -> igColors.textPrimary
            }
          Box(
            modifier =
              Modifier.weight(1f)
                .clip(RoundedCornerShape(8.dp))
                .background(tabBg)
                .clickable { activeTab = tab }
                .padding(vertical = 8.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = label,
              style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp),
              color = tabTextColor,
              fontWeight = FontWeight.SemiBold,
              maxLines = 1,
            )
          }
        }
      }

      when (activeTab) {
        ReelEditorTab.AI -> {
          Text(
            text = "AI Auto-Graph Generator",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text =
              "Enter your Views, Likes, Saves, Shares & timeline — AI automatically builds all 4 Instagram graphs (Views over time, Typical reel, Watch retention, When people liked) and audience metrics.",
            style = MaterialTheme.typography.bodySmall,
            color = igColors.textSecondary,
          )

          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
              value = viewsStr,
              onValueChange = { viewsStr = it.filter(Char::isDigit) },
              label = { Text("Views") },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              singleLine = true,
              modifier = Modifier.weight(1f).testTag("ai_views_input"),
            )
            OutlinedTextField(
              value = likesStr,
              onValueChange = { likesStr = it.filter(Char::isDigit) },
              label = { Text("Likes") },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              singleLine = true,
              modifier = Modifier.weight(1f).testTag("ai_likes_input"),
            )
          }

          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
              value = savesStr,
              onValueChange = { savesStr = it.filter(Char::isDigit) },
              label = { Text("Saves") },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              singleLine = true,
              modifier = Modifier.weight(1f).testTag("ai_saves_input"),
            )
            OutlinedTextField(
              value = sharesStr,
              onValueChange = { sharesStr = it.filter(Char::isDigit) },
              label = { Text("Shares") },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              singleLine = true,
              modifier = Modifier.weight(1f).testTag("ai_shares_input"),
            )
            OutlinedTextField(
              value = commentsStr,
              onValueChange = { commentsStr = it.filter(Char::isDigit) },
              label = { Text("Comments") },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              singleLine = true,
              modifier = Modifier.weight(1f),
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            listOf(
              "24h" to "24 hours ago (Nov 29 - Dec 1), partial cutoff",
              "6h" to "6 hours ago (0 / 3h / 6h), fast early views",
              "7d" to "7 days ago (0 / 3d / 7d), steady Explore growth",
              "30d" to "30 days ago (0 / 15d / 30d), viral long tail",
            ).forEach { (chipLabel, notePreset) ->
              val selected = aiTimelineNote.startsWith(notePreset.take(8))
              Box(
                modifier =
                  Modifier.weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (selected) igColors.textPrimary else igColors.surfaceElevated)
                    .clickable { aiTimelineNote = notePreset }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = chipLabel,
                  style = MaterialTheme.typography.labelMedium,
                  color = if (selected) igColors.background else igColors.textPrimary,
                  fontWeight = FontWeight.SemiBold,
                )
              }
            }
          }

          OutlinedTextField(
            value = aiTimelineNote,
            onValueChange = { aiTimelineNote = it },
            label = { Text("Upload time / graph style note") },
            placeholder = { Text("e.g. 24h ago Nov 29 - Dec 1, viral shares") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("ai_timeline_note_input"),
          )

          Button(
            onClick = {
              onGenerateAiGraphs(
                AiGraphRequest(
                  views = viewsStr.toLongOrNull() ?: reel.viewsCount,
                  likes = likesStr.toLongOrNull() ?: reel.likesCount,
                  comments = commentsStr.toLongOrNull() ?: reel.commentsCount,
                  shares = sharesStr.toLongOrNull() ?: reel.sharesCount,
                  saves = savesStr.toLongOrNull() ?: reel.savesCount,
                  durationSeconds = durationStr.toIntOrNull() ?: reel.durationSeconds,
                  postedDateLabel = postedDate,
                  timelineNotes = aiTimelineNote,
                )
              )
            },
            enabled = aiGraphState !is AiGraphUiState.Loading,
            colors = ButtonDefaults.buttonColors(containerColor = igColors.magenta),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth().height(46.dp).testTag("ai_generate_graphs_button"),
          ) {
            if (aiGraphState is AiGraphUiState.Loading) {
              CircularProgressIndicator(
                color = Color.White,
                strokeWidth = 2.dp,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text("Building graphs with AI...", color = Color.White, fontWeight = FontWeight.SemiBold)
            } else {
              Icon(
                Icons.Outlined.AutoAwesome,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text("Auto-generate graphs with AI", color = Color.White, fontWeight = FontWeight.SemiBold)
            }
          }

          when (aiGraphState) {
            is AiGraphUiState.Success -> {
              Box(
                modifier =
                  Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(igColors.growthGreen.copy(alpha = 0.14f))
                    .padding(12.dp)
              ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                  Text(
                    text = "All 4 graphs & metrics ready (${xStartLabel} – ${xEndLabel})",
                    style = MaterialTheme.typography.labelLarge,
                    color = igColors.growthGreen,
                    fontWeight = FontWeight.Bold,
                  )
                  Text(
                    text = aiGraphState.data.summaryNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = igColors.textPrimary,
                  )
                  Text(
                    text = "Tap 'Save insights' below to apply, or switch to Graphs tab to inspect.",
                    style = MaterialTheme.typography.labelSmall,
                    color = igColors.textSecondary,
                  )
                }
              }
            }
            is AiGraphUiState.Error -> {
              Box(
                modifier =
                  Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(igColors.heartRed.copy(alpha = 0.12f))
                    .padding(12.dp)
              ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                  Text(
                    text = aiGraphState.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = igColors.heartRed,
                  )
                  TextButton(onClick = onResetAiGraphState) {
                    Text("Dismiss", color = igColors.textPrimary)
                  }
                }
              }
            }
            else -> Unit
          }
        }

        ReelEditorTab.METRICS -> {
          // 1-tap Presets + Auto-balance
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            listOf("25K" to 25_000L, "250K" to 250_000L, "1.4M" to 1_428_390L, "5.2M" to 5_240_000L)
              .forEach { (label, target) ->
                Box(
                  modifier =
                    Modifier.weight(1f)
                      .clip(RoundedCornerShape(8.dp))
                      .background(igColors.surfaceElevated)
                      .clickable {
                        val balanced = onAutoBalance(reel, target)
                        viewsStr = balanced.viewsCount.toString()
                        initialStr = balanced.initialPlaysCount.toString()
                        replaysStr = balanced.replaysCount.toString()
                        likesStr = balanced.likesCount.toString()
                        commentsStr = balanced.commentsCount.toString()
                        sharesStr = balanced.sharesCount.toString()
                        savesStr = balanced.savesCount.toString()
                        reachStr = balanced.accountsReached.toString()
                        visitsStr = balanced.profileVisits.toString()
                        followsStr = balanced.followsFromReel.toString()
                        avgWatchStr = balanced.avgWatchTimeSeconds.toInt().toString()
                      }
                      .padding(vertical = 8.dp),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                }
              }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            OutlinedTextField(
              value = viewsStr,
              onValueChange = { viewsStr = it.filter(Char::isDigit) },
              label = { Text("Total Views / Plays") },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              singleLine = true,
              modifier = Modifier.weight(1f).testTag("edit_reel_views_input"),
            )
            OutlinedButton(
              onClick = {
                val target = viewsStr.toLongOrNull() ?: reel.viewsCount
                val balanced = onAutoBalance(reel, target)
                initialStr = balanced.initialPlaysCount.toString()
                replaysStr = balanced.replaysCount.toString()
                likesStr = balanced.likesCount.toString()
                commentsStr = balanced.commentsCount.toString()
                sharesStr = balanced.sharesCount.toString()
                savesStr = balanced.savesCount.toString()
                reachStr = balanced.accountsReached.toString()
                visitsStr = balanced.profileVisits.toString()
                followsStr = balanced.followsFromReel.toString()
                avgWatchStr = balanced.avgWatchTimeSeconds.toInt().toString()
              },
              modifier = Modifier.padding(top = 6.dp),
            ) {
              Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("Auto-fill")
            }
          }

          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
              value = initialStr,
              onValueChange = { initialStr = it.filter(Char::isDigit) },
              label = { Text("Initial plays") },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              singleLine = true,
              modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
              value = replaysStr,
              onValueChange = { replaysStr = it.filter(Char::isDigit) },
              label = { Text("Replays") },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              singleLine = true,
              modifier = Modifier.weight(1f),
            )
          }

          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
              value = likesStr,
              onValueChange = { likesStr = it.filter(Char::isDigit) },
              label = { Text("Likes") },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              singleLine = true,
              modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
              value = commentsStr,
              onValueChange = { commentsStr = it.filter(Char::isDigit) },
              label = { Text("Comments") },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              singleLine = true,
              modifier = Modifier.weight(1f),
            )
          }

          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
              value = sharesStr,
              onValueChange = { sharesStr = it.filter(Char::isDigit) },
              label = { Text("Shares") },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              singleLine = true,
              modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
              value = savesStr,
              onValueChange = { savesStr = it.filter(Char::isDigit) },
              label = { Text("Saves") },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              singleLine = true,
              modifier = Modifier.weight(1f),
            )
          }

          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
              value = reachStr,
              onValueChange = { reachStr = it.filter(Char::isDigit) },
              label = { Text("Accounts reached") },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              singleLine = true,
              modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
              value = avgWatchStr,
              onValueChange = { avgWatchStr = it.filter(Char::isDigit) },
              label = { Text("Avg watch (sec)") },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              singleLine = true,
              modifier = Modifier.weight(1f),
            )
          }

          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
              value = visitsStr,
              onValueChange = { visitsStr = it.filter(Char::isDigit) },
              label = { Text("Profile visits") },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              singleLine = true,
              modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
              value = followsStr,
              onValueChange = { followsStr = it.filter(Char::isDigit) },
              label = { Text("New follows") },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              singleLine = true,
              modifier = Modifier.weight(1f),
            )
          }

          Column {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text("Non-followers views share", style = MaterialTheme.typography.bodyMedium)
              Text(
                Formatters.formatPercent(nonFollowersPct),
                style = MaterialTheme.typography.labelLarge,
                color = igColors.violet,
              )
            }
            Slider(
              value = nonFollowersPct,
              onValueChange = { nonFollowersPct = it },
              valueRange = 5f..98f,
              colors = SliderDefaults.colors(thumbColor = igColors.magenta, activeTrackColor = igColors.magenta),
            )
          }
        }

        ReelEditorTab.GRAPHS -> {
          Text(
            text = "Views over time curve",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
          )
          InteractiveGraphBuilderCanvas(
            points = viewsPoints,
            onPointsChanged = { viewsPoints = it },
            lineColorStart = igColors.magenta,
            lineColorEnd = igColors.violet,
            presets =
              listOf(
                "24h" to listOf(0.0f, 0.03f, 0.03f, 0.03f, 0.03f, 0.07f, 0.11f, 0.13f, 0.13f, 0.13f),
                "Viral" to CurvePreset.VIRAL_SPIKE.points,
                "Climb" to CurvePreset.STEADY_CLIMB.points,
                "Early" to CurvePreset.EARLY_PEAK.points,
              ),
          )

          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "Views timeline (24h dates / 1d / 7d / 30d)",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            listOf(
              Triple("6h", Triple("0", "3h", "6h"), 1.0f),
              Triple("24h", Triple("Nov 29", "Nov 30", "Dec 1"), 0.38f),
              Triple("7d", Triple("0", "3d", "7d"), 1.0f),
              Triple("30d", Triple("0", "15d", "30d"), 1.0f),
              Triple("90d", Triple("0", "45d", "90d"), 1.0f),
            ).forEach { (chipLabel, triple, defaultProgress) ->
              val selected = xEndLabel.equals(triple.third, ignoreCase = true)
              Box(
                modifier =
                  Modifier.weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (selected) igColors.textPrimary else igColors.surfaceElevated)
                    .clickable {
                      xStartLabel = triple.first
                      xMidLabel = triple.second
                      xEndLabel = triple.third
                      viewsProgressFraction = defaultProgress
                    }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = chipLabel,
                  style = MaterialTheme.typography.labelMedium,
                  color = if (selected) igColors.background else igColors.textPrimary,
                  fontWeight = FontWeight.SemiBold,
                )
              }
            }
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            OutlinedTextField(
              value = xStartLabel,
              onValueChange = { xStartLabel = it },
              label = { Text("Start") },
              singleLine = true,
              modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
              value = xMidLabel,
              onValueChange = { xMidLabel = it },
              label = { Text("Middle") },
              singleLine = true,
              modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
              value = xEndLabel,
              onValueChange = { xEndLabel = it },
              label = { Text("End") },
              singleLine = true,
              modifier = Modifier.weight(1f),
            )
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Column(modifier = Modifier.weight(1.3f)) {
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("This reel cutoff", style = MaterialTheme.typography.bodySmall)
                Text(
                  "${(viewsProgressFraction * 100).toInt()}%",
                  style = MaterialTheme.typography.labelMedium,
                  color = igColors.magenta,
                )
              }
              Slider(
                value = viewsProgressFraction,
                onValueChange = { viewsProgressFraction = it },
                valueRange = 0.15f..1.0f,
                colors =
                  SliderDefaults.colors(
                    thumbColor = igColors.magenta,
                    activeTrackColor = igColors.magenta,
                  ),
              )
            }
            OutlinedTextField(
              value = viewsChartMaxStr,
              onValueChange = { viewsChartMaxStr = it.filter(Char::isDigit) },
              label = { Text("Y-max (e.g. 200)") },
              placeholder = { Text("Auto") },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              singleLine = true,
              modifier = Modifier.weight(1f),
            )
          }

          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "Typical reels comparison baseline",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
          )
          InteractiveGraphBuilderCanvas(
            points = typicalPoints,
            onPointsChanged = { typicalPoints = it },
            lineColorStart = igColors.mutedBaseline,
            lineColorEnd = igColors.textSecondary,
            presets =
              listOf(
                "24h Flat" to listOf(0.0f, 0.25f, 0.27f, 0.42f, 0.85f, 0.85f, 0.85f, 0.85f, 0.85f, 0.85f),
                "Steady" to listOf(0.05f, 0.15f, 0.24f, 0.31f, 0.37f, 0.42f, 0.46f, 0.49f, 0.52f, 0.55f),
                "Low" to listOf(0.04f, 0.09f, 0.14f, 0.18f, 0.21f, 0.24f, 0.26f, 0.28f, 0.29f, 0.30f),
                "High" to listOf(0.10f, 0.28f, 0.45f, 0.58f, 0.67f, 0.72f, 0.75f, 0.77f, 0.78f, 0.80f),
              ),
          )

          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "Audience retention curve",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
          )
          InteractiveGraphBuilderCanvas(
            points = retentionPoints,
            onPointsChanged = { retentionPoints = it },
            lineColorStart = igColors.blue,
            lineColorEnd = igColors.violet,
            presets =
              listOf(
                "Hook" to RetentionPreset.HIGH_HOOK.points,
                "Hold" to RetentionPreset.STEADY_HOLD.points,
                "Drop" to RetentionPreset.SHARP_DROP.points,
                "Loop" to RetentionPreset.REWATCH_LOOP.points,
              ),
          )

          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "When people liked your reel curve",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
          )
          InteractiveGraphBuilderCanvas(
            points = likeTimingPoints,
            onPointsChanged = { likeTimingPoints = it },
            lineColorStart = igColors.magenta,
            lineColorEnd = igColors.magenta,
            presets =
              listOf(
                "Start" to listOf(1.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f),
                "Early" to listOf(1.0f, 0.5f, 0.1f, 0.02f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f),
                "Mid" to listOf(0.2f, 0.4f, 0.85f, 1.0f, 0.7f, 0.35f, 0.15f, 0.05f, 0.0f, 0.0f),
                "Steady" to listOf(0.8f, 0.75f, 0.7f, 0.65f, 0.6f, 0.55f, 0.5f, 0.45f, 0.4f, 0.35f),
              ),
          )
        }

        ReelEditorTab.AUDIENCE -> {
          Text("Traffic sources", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
          TrafficSlider("Reels tab", reelsTabPct) { reelsTabPct = it }
          TrafficSlider("Explore", explorePct) { explorePct = it }
          TrafficSlider("Profile", profilePct) { profilePct = it }
          TrafficSlider("Feed", feedPct) { feedPct = it }

          Spacer(modifier = Modifier.height(4.dp))
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Gender split (Men %)", style = MaterialTheme.typography.bodyMedium)
            Text(
              "${genderMalePct.toInt()}% Men / ${(100 - genderMalePct).toInt()}% Women",
              style = MaterialTheme.typography.labelLarge,
              color = igColors.blue,
            )
          }
          Slider(
            value = genderMalePct,
            onValueChange = { genderMalePct = it },
            valueRange = 5f..95f,
            colors = SliderDefaults.colors(thumbColor = igColors.blue, activeTrackColor = igColors.blue),
          )

          OutlinedTextField(
            value = topCountriesCsv,
            onValueChange = { topCountriesCsv = it },
            label = { Text("Top countries (Name:Pct,...)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
        }

        ReelEditorTab.MEDIA -> {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            MediaImage(
              path = thumbnailPath,
              contentDescription = title,
              modifier = Modifier.width(64.dp).height(96.dp).clip(RoundedCornerShape(10.dp)),
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
              OutlinedButton(
                onClick = {
                  mediaPicker.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                  )
                }
              ) {
                Icon(Icons.Outlined.VideoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Pick video or cover")
              }
              Text(
                text =
                  if (videoPath.isNotBlank()) "Playable video attached (${durationStr}s)"
                  else "Cover image only",
                style = MaterialTheme.typography.bodySmall,
                color = if (videoPath.isNotBlank()) igColors.growthGreen else igColors.textSecondary,
              )
            }
          }

          OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Caption / Reel title") },
            minLines = 2,
            maxLines = 3,
            modifier = Modifier.fillMaxWidth(),
          )
          OutlinedTextField(
            value = audioLabel,
            onValueChange = { audioLabel = it },
            label = { Text("Audio name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
              value = postedDate,
              onValueChange = { postedDate = it },
              label = { Text("Date posted") },
              singleLine = true,
              modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
              value = durationStr,
              onValueChange = { durationStr = it.filter(Char::isDigit) },
              label = { Text("Duration (sec)") },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              singleLine = true,
              modifier = Modifier.weight(1f),
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text("Pin to top of Reels grid", style = MaterialTheme.typography.bodyLarge)
            Switch(checked = isPinned, onCheckedChange = { isPinned = it })
          }

          TextButton(
            onClick = {
              onDelete(reel.id)
              onDismiss()
            }
          ) {
            Icon(Icons.Outlined.DeleteOutline, contentDescription = null, tint = igColors.heartRed)
            Spacer(modifier = Modifier.width(6.dp))
            Text("Delete this reel", color = igColors.heartRed)
          }
        }
      }

      Button(
        onClick = {
          val v = viewsStr.toLongOrNull() ?: reel.viewsCount
          val l = likesStr.toLongOrNull() ?: reel.likesCount
          val c = commentsStr.toLongOrNull() ?: reel.commentsCount
          val sh = sharesStr.toLongOrNull() ?: reel.sharesCount
          val sv = savesStr.toLongOrNull() ?: reel.savesCount
          val avgSec = avgWatchStr.toFloatOrNull() ?: reel.avgWatchTimeSeconds
          val totalWatch = (v * avgSec * 0.65f).toLong().coerceAtLeast(60L)
          val storiesPct = (100f - (reelsTabPct + explorePct + profilePct + feedPct)).coerceAtLeast(1f)
          val trafficCsv =
            Formatters.encodeLabelValues(
              listOf(
                LabelValue("Reels tab", reelsTabPct),
                LabelValue("Explore", explorePct),
                LabelValue("Profile", profilePct),
                LabelValue("Feed", feedPct),
                LabelValue("Stories", storiesPct),
              )
            )

          onSave(
            reel.copy(
              title = title.trim().ifEmpty { reel.title },
              audioLabel = audioLabel.trim().ifEmpty { reel.audioLabel },
              postedDateLabel = postedDate.trim().ifEmpty { reel.postedDateLabel },
              durationSeconds = (durationStr.toIntOrNull() ?: reel.durationSeconds).coerceIn(3, 600),
              thumbnailPath = thumbnailPath,
              videoPath = videoPath,
              isPinned = isPinned,
              viewsCount = v,
              initialPlaysCount = initialStr.toLongOrNull() ?: reel.initialPlaysCount,
              replaysCount = replaysStr.toLongOrNull() ?: reel.replaysCount,
              likesCount = l,
              commentsCount = c,
              sharesCount = sh,
              savesCount = sv,
              accountsReached = reachStr.toLongOrNull() ?: reel.accountsReached,
              accountsEngaged = l + c + sh + sv,
              profileVisits = visitsStr.toLongOrNull() ?: reel.profileVisits,
              followsFromReel = followsStr.toLongOrNull() ?: reel.followsFromReel,
              avgWatchTimeSeconds = avgSec,
              watchTimeSeconds = totalWatch,
              nonFollowersPct = nonFollowersPct,
              viewsTrendCsv = Formatters.encodeFloatList(viewsPoints),
              typicalTrendCsv = Formatters.encodeFloatList(typicalPoints),
              retentionCurveCsv = Formatters.encodeFloatList(retentionPoints),
              likeTimingCurveCsv = Formatters.encodeFloatList(likeTimingPoints),
              viewsXAxisLabelsCsv =
                "${xStartLabel.trim().ifEmpty { "0" }},${xMidLabel.trim().ifEmpty { "3h" }},${xEndLabel.trim().ifEmpty { "6h" }}",
              viewsProgressFraction = viewsProgressFraction.coerceIn(0.15f, 1.0f),
              viewsChartMaxOverride = viewsChartMaxStr.toLongOrNull()?.coerceAtLeast(0L) ?: 0L,
              trafficSourcesCsv = trafficCsv,
              genderMalePct = genderMalePct,
              topCountriesCsv = topCountriesCsv,
            )
          )
          onDismiss()
        },
        colors = ButtonDefaults.buttonColors(containerColor = igColors.blue),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("save_reel_insights_button"),
      ) {
        Text("Save insights", color = Color.White, fontWeight = FontWeight.SemiBold)
      }
    }
  }
}

@Composable
private fun TrafficSlider(label: String, value: Float, onValueChange: (Float) -> Unit) {
  val igColors = LocalIgColors.current
  Column {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
      Text(label, style = MaterialTheme.typography.bodySmall)
      Text("${value.toInt()}%", style = MaterialTheme.typography.labelMedium, color = igColors.magenta)
    }
    Slider(
      value = value,
      onValueChange = onValueChange,
      valueRange = 1f..90f,
      colors = SliderDefaults.colors(thumbColor = igColors.magenta, activeTrackColor = igColors.magenta),
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddReelSheet(
  onPickMedia: (Uri, (String, String, Int?) -> Unit) -> Unit,
  onCreateReel: (
    title: String,
    thumbnailPath: String,
    videoPath: String,
    durationSec: Int,
    views: Long,
    preset: CurvePreset,
  ) -> Unit,
  onDismiss: () -> Unit,
) {
  val igColors = LocalIgColors.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  var title by remember { mutableStateOf("") }
  var viewsStr by remember { mutableStateOf("248500") }
  var durationStr by remember { mutableStateOf("21") }
  var thumbnailPath by remember { mutableStateOf("res:reel_1") }
  var videoPath by remember { mutableStateOf("") }
  var selectedCurve by remember { mutableStateOf(CurvePreset.VIRAL_SPIKE) }

  val mediaPicker =
    rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
      if (uri != null) {
        onPickMedia(uri) { savedThumb, savedVideo, videoDuration ->
          if (savedThumb.isNotBlank()) thumbnailPath = savedThumb
          videoPath = savedVideo
          if (videoDuration != null) {
            durationStr = videoDuration.toString()
          }
        }
      }
    }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = igColors.surface,
    contentColor = igColors.textPrimary,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 18.dp)
          .padding(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = "Add Video & Insights",
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        MediaImage(
          path = thumbnailPath,
          contentDescription = "New reel cover",
          modifier = Modifier.width(66.dp).height(98.dp).clip(RoundedCornerShape(10.dp)),
        )
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          OutlinedButton(
            onClick = {
              mediaPicker.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
              )
            },
            modifier = Modifier.testTag("pick_video_button"),
          ) {
            Icon(Icons.Outlined.VideoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Choose video or photo")
          }
          Text(
            text =
              if (videoPath.isNotBlank()) "Video ready (${durationStr}s) — plays automatically in Reels & Posts"
              else "Extracts video cover & saves playable video automatically",
            style = MaterialTheme.typography.bodySmall,
            color = if (videoPath.isNotBlank()) igColors.growthGreen else igColors.textSecondary,
          )
        }
      }

      OutlinedTextField(
        value = title,
        onValueChange = { title = it },
        label = { Text("Reel caption") },
        placeholder = { Text("Late night cinematic edit ✨") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("new_reel_title_input"),
      )

      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
          value = viewsStr,
          onValueChange = { viewsStr = it.filter(Char::isDigit) },
          label = { Text("Target views") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
          modifier = Modifier.weight(1f).testTag("new_reel_views_input"),
        )
        OutlinedTextField(
          value = durationStr,
          onValueChange = { durationStr = it.filter(Char::isDigit) },
          label = { Text("Duration (sec)") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
          modifier = Modifier.weight(1f),
        )
      }

      Text("Graph growth pattern", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(
          CurvePreset.VIRAL_SPIKE,
          CurvePreset.STEADY_CLIMB,
          CurvePreset.EARLY_PEAK,
          CurvePreset.ALGORITHM_WAVE,
        ).forEach { preset ->
          val selected = preset == selectedCurve
          Box(
            modifier =
              Modifier.weight(1f)
                .clip(RoundedCornerShape(8.dp))
                .background(if (selected) igColors.textPrimary else igColors.surfaceElevated)
                .clickable { selectedCurve = preset }
                .padding(vertical = 8.dp, horizontal = 4.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = preset.label.substringBefore(" "),
              style = MaterialTheme.typography.labelSmall,
              color = if (selected) igColors.background else igColors.textPrimary,
              fontWeight = FontWeight.SemiBold,
            )
          }
        }
      }

      Button(
        onClick = {
          onCreateReel(
            title,
            thumbnailPath,
            videoPath,
            (durationStr.toIntOrNull() ?: 21).coerceIn(3, 600),
            viewsStr.toLongOrNull() ?: 125_000L,
            selectedCurve,
          )
          onDismiss()
        },
        colors = ButtonDefaults.buttonColors(containerColor = igColors.blue),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("create_reel_confirm_button"),
      ) {
        Text("Publish & open insights", color = Color.White, fontWeight = FontWeight.SemiBold)
      }
    }
  }
}
