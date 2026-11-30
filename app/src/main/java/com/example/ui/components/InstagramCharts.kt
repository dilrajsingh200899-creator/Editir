package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LabelValue
import com.example.ui.theme.LocalIgColors
import com.example.util.Formatters
import kotlin.math.roundToInt

@Composable
fun DonutSplitChart(
  centerValue: String,
  centerLabel: String,
  followersPct: Float,
  nonFollowersPct: Float,
  modifier: Modifier = Modifier,
) {
  val igColors = LocalIgColors.current
  val total = (followersPct + nonFollowersPct).coerceAtLeast(1f)
  val targetFollowerSweep = (followersPct / total) * 360f
  val animatedSweep by
    animateFloatAsState(
      targetValue = targetFollowerSweep,
      animationSpec = tween(durationMillis = 700),
      label = "donut_sweep",
    )

  Column(modifier = modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
    Box(modifier = Modifier.size(164.dp), contentAlignment = Alignment.Center) {
      Canvas(modifier = Modifier.fillMaxSize().padding(12.dp)) {
        val strokeWidth = 10.dp.toPx()
        val gap = 4f
        val followerSweep = (animatedSweep - gap).coerceAtLeast(4f)
        val nonFollowerSweep = (360f - animatedSweep - gap).coerceAtLeast(4f)

        drawArc(
          brush = Brush.linearGradient(listOf(igColors.magenta, igColors.purple)),
          startAngle = -90f,
          sweepAngle = followerSweep,
          useCenter = false,
          style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
        )
        drawArc(
          brush = Brush.linearGradient(listOf(igColors.violet, igColors.deepViolet)),
          startAngle = -90f + animatedSweep,
          sweepAngle = nonFollowerSweep,
          useCenter = false,
          style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
        )
      }
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
          text = centerValue,
          style = MaterialTheme.typography.headlineMedium,
          color = igColors.textPrimary,
          fontWeight = FontWeight.Bold,
        )
        Text(
          text = centerLabel,
          style = MaterialTheme.typography.bodySmall,
          color = igColors.textSecondary,
        )
      }
    }

    Spacer(modifier = Modifier.height(14.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceEvenly,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      LegendDotItem(
        color = igColors.magenta,
        label = "Followers",
        value = Formatters.formatPercent(followersPct),
      )
      LegendDotItem(
        color = igColors.violet,
        label = "Non-followers",
        value = Formatters.formatPercent(nonFollowersPct),
      )
    }
  }
}

@Composable
private fun LegendDotItem(color: Color, label: String, value: String) {
  val igColors = LocalIgColors.current
  Row(verticalAlignment = Alignment.CenterVertically) {
    Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(color))
    Spacer(modifier = Modifier.width(8.dp))
    Column {
      Text(text = value, style = MaterialTheme.typography.titleSmall, color = igColors.textPrimary)
      Text(text = label, style = MaterialTheme.typography.bodySmall, color = igColors.textSecondary)
    }
  }
}

@Composable
fun ViewsOverTimeLineChart(
  primaryPoints: List<Float>,
  typicalPoints: List<Float>,
  maxTotalValue: Long,
  primaryLabel: String,
  typicalLabel: String,
  xStartLabel: String,
  xMidLabel: String,
  xEndLabel: String,
  modifier: Modifier = Modifier,
  primaryProgressFraction: Float = 1.0f,
) {
  val igColors = LocalIgColors.current
  var selectedIndex by remember(primaryPoints) { mutableIntStateOf(-1) }
  val pts = if (primaryPoints.size >= 2) primaryPoints else listOf(0.0f, 0.2f, 0.5f, 0.8f)
  val basePts = if (typicalPoints.size >= 2) typicalPoints else List(pts.size) { 0.35f }
  val clampedProgress = primaryProgressFraction.coerceIn(0.10f, 1.0f)

  Column(modifier = modifier.fillMaxWidth()) {
    if (selectedIndex in pts.indices) {
      val selectedVal = (maxTotalValue * pts[selectedIndex]).toLong()
      val baseIdx =
        ((selectedIndex.toFloat() / (pts.size - 1).coerceAtLeast(1)) * clampedProgress * (basePts.size - 1))
          .roundToInt()
          .coerceIn(0, basePts.lastIndex)
      val baseVal = (maxTotalValue * basePts[baseIdx]).toLong()
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(igColors.surfaceElevated)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "$primaryLabel: ${Formatters.formatExact(selectedVal)}",
          style = MaterialTheme.typography.labelLarge,
          color = igColors.magenta,
        )
        Text(
          text = "$typicalLabel: ${Formatters.formatCompact(baseVal)}",
          style = MaterialTheme.typography.labelMedium,
          color = igColors.textSecondary,
        )
      }
      Spacer(modifier = Modifier.height(8.dp))
    }

    Row(modifier = Modifier.fillMaxWidth().height(164.dp), verticalAlignment = Alignment.CenterVertically) {
      Column(
        modifier = Modifier.widthIn(min = 34.dp).fillMaxHeight().padding(end = 8.dp, top = 4.dp, bottom = 8.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.End,
      ) {
        Text(
          text = Formatters.formatCompact(maxTotalValue),
          style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp),
          color = igColors.textSecondary,
        )
        Text(
          text = Formatters.formatCompact(maxTotalValue / 2),
          style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp),
          color = igColors.textSecondary,
        )
        Text(
          text = "0",
          style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp),
          color = igColors.textSecondary,
        )
      }

      Canvas(
        modifier =
          Modifier.weight(1f)
            .fillMaxHeight()
            .pointerInput(pts, clampedProgress) {
              detectTapGestures { offset ->
                val activeW = (size.width.toFloat() * clampedProgress).coerceAtLeast(1f)
                val step = activeW / (pts.size - 1).coerceAtLeast(1)
                selectedIndex = (offset.x / step).roundToInt().coerceIn(0, pts.lastIndex)
              }
            }
            .pointerInput(pts, clampedProgress) {
              detectHorizontalDragGestures(
                onHorizontalDrag = { change, _ ->
                  val activeW = (size.width.toFloat() * clampedProgress).coerceAtLeast(1f)
                  val step = activeW / (pts.size - 1).coerceAtLeast(1)
                  selectedIndex = (change.position.x / step).roundToInt().coerceIn(0, pts.lastIndex)
                }
              )
            }
      ) {
        val w = size.width
        val h = size.height
        val topPad = 10.dp.toPx()
        val botPad = 12.dp.toPx()
        val usableH = (h - topPad - botPad).coerceAtLeast(10f)
        val primaryW = w * clampedProgress

        // Subtle horizontal grid lines
        for (i in 0..2) {
          val y = topPad + (usableH * i / 2f)
          drawLine(
            color = igColors.divider.copy(alpha = 0.75f),
            start = Offset(0f, y),
            end = Offset(w, y),
            strokeWidth = 0.8.dp.toPx(),
          )
        }

        // Typical baseline dashed curve (full timeline width)
        val basePath = buildLinearPath(basePts, w, topPad, usableH)
        drawPath(
          path = basePath,
          color = igColors.mutedBaseline,
          style =
            Stroke(
              width = 2.4.dp.toPx(),
              cap = StrokeCap.Round,
              join = StrokeJoin.Round,
              pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 12f), 0f),
            ),
        )

        // Solid Instagram Insights magenta-purple curve (stops at elapsed cutoff for recent reels)
        val primaryPath = buildLinearPath(pts, primaryW, topPad, usableH)
        drawPath(
          path = primaryPath,
          color = igColors.magenta,
          style =
            Stroke(
              width = 3.0.dp.toPx(),
              cap = StrokeCap.Round,
              join = StrokeJoin.Round,
            ),
        )

        // Scrubbing indicator
        if (selectedIndex in pts.indices) {
          val x = (primaryW / (pts.size - 1).coerceAtLeast(1)) * selectedIndex
          val y = topPad + usableH * (1f - pts[selectedIndex].coerceIn(0f, 1f))
          drawLine(
            color = igColors.textSecondary.copy(alpha = 0.5f),
            start = Offset(x, topPad),
            end = Offset(x, topPad + usableH),
            strokeWidth = 1.dp.toPx(),
          )
          drawCircle(color = igColors.background, radius = 6.dp.toPx(), center = Offset(x, y))
          drawCircle(color = igColors.magenta, radius = 4.dp.toPx(), center = Offset(x, y))
        }
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth().padding(start = 34.dp, top = 4.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(xStartLabel, style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp), color = igColors.textSecondary)
      Text(xMidLabel, style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp), color = igColors.textSecondary)
      Text(xEndLabel, style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp), color = igColors.textSecondary)
    }

    Spacer(modifier = Modifier.height(12.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(20.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(igColors.magenta))
        Spacer(modifier = Modifier.width(6.dp))
        Text(primaryLabel, style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp), color = igColors.textSecondary)
      }
      Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(igColors.mutedBaseline))
        Spacer(modifier = Modifier.width(6.dp))
        Text(typicalLabel, style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp), color = igColors.textSecondary)
      }
    }
  }
}

@Composable
fun RetentionCurveChart(
  retentionPoints: List<Float>,
  durationSeconds: Int,
  modifier: Modifier = Modifier,
  tooltipSuffix: String = "still watching",
  useLinearCurve: Boolean = false,
  solidLineColor: Color? = null,
) {
  val igColors = LocalIgColors.current
  val pts = if (retentionPoints.size >= 2) retentionPoints else listOf(1.0f, 0.8f, 0.6f, 0.45f)
  var selectedIndex by remember(pts) { mutableIntStateOf(-1) }

  Column(modifier = modifier.fillMaxWidth()) {
    if (selectedIndex in pts.indices) {
      val sec = ((durationSeconds.toFloat() * selectedIndex) / (pts.lastIndex.coerceAtLeast(1))).roundToInt()
      val pct = (pts[selectedIndex] * 100f).roundToInt()
      Text(
        text = "${Formatters.formatDuration(sec)} \u2022 $pct% $tooltipSuffix",
        style = MaterialTheme.typography.labelLarge,
        color = igColors.blue,
        modifier = Modifier.padding(bottom = 6.dp),
      )
    }

    Row(modifier = Modifier.fillMaxWidth().height(132.dp), verticalAlignment = Alignment.CenterVertically) {
      Column(
        modifier = Modifier.fillMaxHeight().padding(end = 8.dp, top = 4.dp, bottom = 8.dp),
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        Text("100%", style = MaterialTheme.typography.labelSmall, color = igColors.textSecondary)
        Text("50%", style = MaterialTheme.typography.labelSmall, color = igColors.textSecondary)
        Text("0%", style = MaterialTheme.typography.labelSmall, color = igColors.textSecondary)
      }

      Canvas(
        modifier =
          Modifier.weight(1f)
            .fillMaxHeight()
            .pointerInput(pts) {
              detectTapGestures { offset ->
                val step = size.width.toFloat() / (pts.size - 1).coerceAtLeast(1)
                selectedIndex = (offset.x / step).roundToInt().coerceIn(0, pts.lastIndex)
              }
            }
            .pointerInput(pts) {
              detectHorizontalDragGestures { change, _ ->
                val step = size.width.toFloat() / (pts.size - 1).coerceAtLeast(1)
                selectedIndex = (change.position.x / step).roundToInt().coerceIn(0, pts.lastIndex)
              }
            }
      ) {
        val w = size.width
        val h = size.height
        val topPad = 8.dp.toPx()
        val botPad = 8.dp.toPx()
        val usableH = (h - topPad - botPad).coerceAtLeast(10f)

        for (i in 0..2) {
          val y = topPad + (usableH * i / 2f)
          drawLine(igColors.divider.copy(alpha = 0.75f), Offset(0f, y), Offset(w, y), strokeWidth = 0.8.dp.toPx())
        }

        val path =
          if (useLinearCurve) {
            buildLinearPath(pts, w, topPad, usableH)
          } else {
            buildSmoothPath(pts, w, topPad, usableH)
          }
        val strokeStyle =
          Stroke(
            width = if (useLinearCurve) 3.2.dp.toPx() else 2.8.dp.toPx(),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
          )
        if (solidLineColor != null) {
          drawPath(path = path, color = solidLineColor, style = strokeStyle)
        } else {
          drawPath(
            path = path,
            brush = Brush.horizontalGradient(listOf(igColors.purple, igColors.magenta)),
            style = strokeStyle,
          )
        }

        if (selectedIndex in pts.indices) {
          val x = (w / (pts.size - 1).coerceAtLeast(1)) * selectedIndex
          val y = topPad + usableH * (1f - pts[selectedIndex].coerceIn(0f, 1f))
          drawCircle(color = igColors.background, radius = 5.5.dp.toPx(), center = Offset(x, y))
          drawCircle(color = igColors.magenta, radius = 3.5.dp.toPx(), center = Offset(x, y))
        }
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth().padding(start = 36.dp, top = 4.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text("0:00", style = MaterialTheme.typography.labelSmall, color = igColors.textSecondary)
      Text(
        Formatters.formatDuration(durationSeconds),
        style = MaterialTheme.typography.labelSmall,
        color = igColors.textSecondary,
      )
    }
  }
}

@Composable
fun FollowerGrowthBarChart(values: List<Float>, modifier: Modifier = Modifier) {
  val igColors = LocalIgColors.current
  val bars = if (values.isNotEmpty()) values else listOf(0.4f, 0.5f, 0.7f, 0.6f, 0.85f, 0.9f, 1.0f)
  val labels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

  Column(modifier = modifier.fillMaxWidth()) {
    Canvas(modifier = Modifier.fillMaxWidth().height(110.dp)) {
      val count = bars.size
      val slotWidth = size.width / count
      val barWidth = (slotWidth * 0.44f).coerceAtMost(24.dp.toPx())
      val maxH = size.height - 8.dp.toPx()

      bars.forEachIndexed { idx, value ->
        val barH = (maxH * value.coerceIn(0.08f, 1.0f))
        val left = idx * slotWidth + (slotWidth - barWidth) / 2f
        val top = size.height - barH
        drawRoundRect(
          brush = Brush.verticalGradient(listOf(igColors.magenta, igColors.violet)),
          topLeft = Offset(left, top),
          size = Size(barWidth, barH),
          cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f),
        )
      }
    }
    Spacer(modifier = Modifier.height(6.dp))
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
      bars.indices.forEach { idx ->
        Text(
          text = labels.getOrElse(idx) { "D${idx + 1}" },
          style = MaterialTheme.typography.labelSmall,
          color = igColors.textSecondary,
        )
      }
    }
  }
}

@Composable
fun HorizontalBreakdownList(
  items: List<LabelValue>,
  barBrush: Brush? = null,
  perItemColors: List<Color>? = null,
  modifier: Modifier = Modifier,
) {
  val igColors = LocalIgColors.current
  val total = items.sumOf { it.value.toDouble() }.toFloat().coerceAtLeast(1f)
  val defaultBrush = barBrush ?: Brush.horizontalGradient(listOf(igColors.magenta, igColors.magenta))
  val trackColor = if (igColors.isDark) igColors.surfaceElevated else Color(0xFFF0F1F4)

  Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
    items.forEachIndexed { idx, item ->
      val pct = (item.value / total * 100f).coerceIn(0f, 100f)
      val targetFraction = if (pct <= 0f) 0f else (pct / 100f).coerceIn(0.002f, 1f)
      val fraction by
        animateFloatAsState(
          targetValue = targetFraction,
          animationSpec = tween(550),
          label = "bar_${item.label}",
        )
      val itemColor = perItemColors?.getOrNull(idx)
      Column(modifier = Modifier.fillMaxWidth()) {
        Text(
          text = item.label,
          style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.5.sp),
          color = igColors.textPrimary,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Box(
            modifier =
              Modifier.weight(1f)
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(trackColor)
          ) {
            Box(
              modifier =
                Modifier.fillMaxWidth(fraction)
                  .fillMaxHeight()
                  .clip(RoundedCornerShape(4.dp))
                  .then(
                    if (itemColor != null) {
                      Modifier.background(itemColor)
                    } else {
                      Modifier.background(defaultBrush)
                    }
                  )
            )
          }
          Text(
            text = Formatters.formatPercent(pct),
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.5.sp),
            color = igColors.textPrimary,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.End,
            modifier = Modifier.widthIn(min = 52.dp),
          )
        }
      }
    }
  }
}

@Composable
fun InteractiveGraphBuilderCanvas(
  points: List<Float>,
  onPointsChanged: (List<Float>) -> Unit,
  lineColorStart: Color,
  lineColorEnd: Color,
  modifier: Modifier = Modifier,
  presets: List<Pair<String, List<Float>>> = emptyList(),
) {
  val igColors = LocalIgColors.current
  val safePoints = if (points.size >= 4) points else List(10) { 0.2f + it * 0.08f }

  Column(modifier = modifier.fillMaxWidth()) {
    Text(
      text = "Drag points directly on the graph to sculpt your curve",
      style = MaterialTheme.typography.bodySmall,
      color = igColors.textSecondary,
    )
    Spacer(modifier = Modifier.height(8.dp))

    Box(
      modifier =
        Modifier.fillMaxWidth()
          .height(170.dp)
          .clip(RoundedCornerShape(14.dp))
          .background(igColors.surfaceElevated)
          .padding(horizontal = 12.dp, vertical = 14.dp)
    ) {
      Canvas(
        modifier =
          Modifier.fillMaxSize().pointerInput(safePoints) {
            detectDragGestures { change, _ ->
              change.consume()
              val w = size.width.toFloat().coerceAtLeast(1f)
              val h = size.height.toFloat().coerceAtLeast(1f)
              val idx =
                ((change.position.x / w) * (safePoints.size - 1))
                  .roundToInt()
                  .coerceIn(0, safePoints.lastIndex)
              val newVal = (1f - (change.position.y / h)).coerceIn(0.0f, 1.0f)
              val updated = safePoints.toMutableList()
              updated[idx] = newVal
              onPointsChanged(updated)
            }
          }.pointerInput(safePoints) {
            detectTapGestures { offset ->
              val w = size.width.toFloat().coerceAtLeast(1f)
              val h = size.height.toFloat().coerceAtLeast(1f)
              val idx =
                ((offset.x / w) * (safePoints.size - 1))
                  .roundToInt()
                  .coerceIn(0, safePoints.lastIndex)
              val newVal = (1f - (offset.y / h)).coerceIn(0.0f, 1.0f)
              val updated = safePoints.toMutableList()
              updated[idx] = newVal
              onPointsChanged(updated)
            }
          }
      ) {
        val w = size.width
        val h = size.height
        val pad = 6.dp.toPx()
        val usableH = (h - pad * 2).coerceAtLeast(10f)

        // Grid lines
        for (i in 0..3) {
          val y = pad + usableH * (i / 3f)
          drawLine(
            color = igColors.divider.copy(alpha = 0.8f),
            start = Offset(0f, y),
            end = Offset(w, y),
            strokeWidth = 1.dp.toPx(),
          )
        }

        val path = buildSmoothPath(safePoints, w, pad, usableH)
        val fill =
          Path().apply {
            addPath(path)
            lineTo(w, pad + usableH)
            lineTo(0f, pad + usableH)
            close()
          }
        drawPath(
          path = fill,
          brush =
            Brush.verticalGradient(
              listOf(lineColorStart.copy(alpha = 0.25f), Color.Transparent),
              startY = pad,
              endY = pad + usableH,
            ),
        )
        drawPath(
          path = path,
          brush = Brush.horizontalGradient(listOf(lineColorStart, lineColorEnd)),
          style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
        )

        // Draggable handle nodes
        val stepX = w / (safePoints.size - 1).coerceAtLeast(1)
        safePoints.forEachIndexed { idx, value ->
          val x = idx * stepX
          val y = pad + usableH * (1f - value.coerceIn(0.0f, 1.0f))
          drawCircle(color = igColors.background, radius = 6.dp.toPx(), center = Offset(x, y))
          drawCircle(color = lineColorStart, radius = 4.dp.toPx(), center = Offset(x, y))
        }
      }
    }

    if (presets.isNotEmpty()) {
      Spacer(modifier = Modifier.height(10.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        presets.take(4).forEach { (label, presetPts) ->
          Box(
            modifier =
              Modifier.weight(1f)
                .clip(RoundedCornerShape(8.dp))
                .background(igColors.surfaceElevated)
                .clickable { onPointsChanged(presetPts) }
                .padding(vertical = 8.dp, horizontal = 4.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = label,
              style = MaterialTheme.typography.labelSmall,
              color = igColors.textPrimary,
              maxLines = 1,
              fontSize = 11.sp,
            )
          }
        }
      }
    }
  }
}

private fun buildLinearPath(points: List<Float>, width: Float, topPad: Float, usableH: Float): Path {
  val path = Path()
  if (points.isEmpty()) return path
  val stepX = width / (points.size - 1).coerceAtLeast(1)
  points.forEachIndexed { idx, v ->
    val x = idx * stepX
    val y = topPad + usableH * (1f - v.coerceIn(0f, 1f))
    if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
  }
  return path
}

private fun buildSmoothPath(points: List<Float>, width: Float, topPad: Float, usableH: Float): Path {
  val path = Path()
  if (points.isEmpty()) return path
  val stepX = width / (points.size - 1).coerceAtLeast(1)
  val coords =
    points.mapIndexed { idx, v ->
      Offset(x = idx * stepX, y = topPad + usableH * (1f - v.coerceIn(0f, 1f)))
    }
  path.moveTo(coords.first().x, coords.first().y)
  for (i in 0 until coords.lastIndex) {
    val p0 = coords[i]
    val p1 = coords[i + 1]
    val midX = (p0.x + p1.x) / 2f
    path.cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
  }
  return path
}
