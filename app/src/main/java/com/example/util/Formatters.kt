package com.example.util

import com.example.data.LabelValue
import java.text.DecimalFormat
import java.util.Locale
import kotlin.math.roundToInt

object Formatters {
  private val intFormat = DecimalFormat("#,###")

  fun formatExact(value: Long): String = intFormat.format(value.coerceAtLeast(0L))

  fun formatCompact(value: Long): String {
    val v = value.coerceAtLeast(0L)
    return when {
      v >= 1_000_000L -> {
        val m = v / 1_000_000.0
        if (m >= 10.0) String.format(Locale.US, "%.0fM", m)
        else {
          val str = String.format(Locale.US, "%.1f", m)
          if (str.endsWith(".0")) "${str.dropLast(2)}M" else "${str}M"
        }
      }
      v >= 10_000L -> {
        val k = v / 1_000.0
        if (k >= 100.0) String.format(Locale.US, "%.0fK", k)
        else {
          val str = String.format(Locale.US, "%.1f", k)
          if (str.endsWith(".0")) "${str.dropLast(2)}K" else "${str}K"
        }
      }
      else -> intFormat.format(v)
    }
  }

  fun formatWithOneDecimalK(value: Long): String {
    val v = value.coerceAtLeast(0L)
    return when {
      v >= 1_000_000L -> String.format(Locale.US, "%.1fM", v / 1_000_000.0)
      v >= 1_000L -> String.format(Locale.US, "%.1fK", v / 1_000.0)
      else -> intFormat.format(v)
    }
  }

  fun formatShortCount(value: Long): String {
    val v = value.coerceAtLeast(0L)
    return when {
      v >= 1_000_000L -> {
        val str = String.format(Locale.US, "%.1f", v / 1_000_000.0)
        if (str.endsWith(".0")) "${str.dropLast(2)}M" else "${str}M"
      }
      v >= 1_000L -> {
        val str = String.format(Locale.US, "%.1f", v / 1_000.0)
        if (str.endsWith(".0")) "${str.dropLast(2)}K" else "${str}K"
      }
      else -> intFormat.format(v)
    }
  }

  fun formatDuration(seconds: Int): String {
    val s = seconds.coerceAtLeast(1)
    val mins = s / 60
    val rem = s % 60
    return String.format(Locale.US, "%d:%02d", mins, rem)
  }

  fun formatWatchTime(totalSeconds: Long): String {
    val sec = totalSeconds.coerceAtLeast(0L)
    val totalMinutes = sec / 60L
    val hours = totalMinutes / 60L
    val remMinutes = totalMinutes % 60L
    return when {
      hours >= 1L -> "${intFormat.format(hours)} hr $remMinutes min"
      totalMinutes >= 1L -> "$totalMinutes min ${sec % 60L} sec"
      else -> "$sec sec"
    }
  }

  fun formatAvgWatchTime(seconds: Float): String {
    val s = seconds.coerceAtLeast(0f).roundToInt()
    return if (s >= 60) {
      val m = s / 60
      val r = s % 60
      "$m min $r sec"
    } else {
      "$s sec"
    }
  }

  fun formatPercent(value: Float): String {
    val clamped = value.coerceIn(0f, 100f)
    return String.format(Locale.US, "%.1f%%", clamped)
  }

  fun parseFloatList(csv: String, fallbackSize: Int = 10): List<Float> {
    val parsed =
      csv.split(",").mapNotNull { it.trim().toFloatOrNull()?.coerceIn(0.02f, 1.0f) }
    if (parsed.size >= 4) return parsed
    return List(fallbackSize) { idx -> 0.15f + (idx.toFloat() / (fallbackSize - 1)) * 0.85f }
  }

  fun encodeFloatList(values: List<Float>): String =
    values.joinToString(",") { String.format(Locale.US, "%.3f", it.coerceIn(0.02f, 1.0f)) }

  fun parseLabelValues(csv: String): List<LabelValue> {
    return csv.split(",").mapNotNull { entry ->
      val parts = entry.split(":")
      if (parts.size == 2) {
        val label = parts[0].trim()
        val value = parts[1].trim().toFloatOrNull() ?: return@mapNotNull null
        if (label.isNotEmpty()) LabelValue(label, value.coerceAtLeast(0f)) else null
      } else null
    }
  }

  fun encodeLabelValues(items: List<LabelValue>): String =
    items.joinToString(",") { "${it.label}:${String.format(Locale.US, "%.1f", it.value)}" }
}
