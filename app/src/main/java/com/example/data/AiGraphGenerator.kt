package com.example.data

import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject

data class AiGraphRequest(
  val views: Long,
  val likes: Long,
  val comments: Long,
  val shares: Long,
  val saves: Long,
  val durationSeconds: Int,
  val postedDateLabel: String,
  val timelineNotes: String,
)

data class AiGeneratedGraphData(
  val viewsTrend: List<Float>,
  val typicalTrend: List<Float>,
  val retentionCurve: List<Float>,
  val likeTimingCurve: List<Float>,
  val xStartLabel: String,
  val xMidLabel: String,
  val xEndLabel: String,
  val viewsProgressFraction: Float,
  val viewsChartMaxOverride: Long,
  val accountsReached: Long,
  val profileVisits: Long,
  val followsFromReel: Long,
  val avgWatchTimeSeconds: Float,
  val nonFollowersPct: Float,
  val reelsTabPct: Float,
  val explorePct: Float,
  val profilePct: Float,
  val feedPct: Float,
  val summaryNote: String,
)

class AiGraphGenerator {
  private val graphSchema =
    Schema.obj(
      properties =
        mapOf(
          "viewsTrend" to
            Schema.array(
              items = Schema.double(),
              description =
                "10 normalized curve values between 0.0 and 1.0 for 'This reel' Views over time, starting at 0.0.",
            ),
          "typicalTrend" to
            Schema.array(
              items = Schema.double(),
              description =
                "10 normalized curve values between 0.0 and 1.0 for 'Your typical reel' dashed baseline, starting at 0.0 and flattening smoothly.",
            ),
          "retentionCurve" to
            Schema.array(
              items = Schema.double(),
              description =
                "10 normalized values between 0.0 and 1.0 for 'How long people watched your reel', starting at 1.0 and decreasing realistically.",
            ),
          "likeTimingCurve" to
            Schema.array(
              items = Schema.double(),
              description =
                "10 normalized values between 0.0 and 1.0 for 'When people liked your reel', starting high around 0.8-1.0 and dropping cleanly toward 0.0.",
            ),
          "xStartLabel" to
            Schema.string(description = "Short X-axis start label, e.g. '0' or 'Nov 29'"),
          "xMidLabel" to
            Schema.string(description = "Short X-axis middle label, e.g. '3h', 'Nov 30', or '15d'"),
          "xEndLabel" to
            Schema.string(description = "Short X-axis end label, e.g. '6h', 'Dec 1', or '30d'"),
          "viewsProgressFraction" to
            Schema.double(
              description =
                "Horizontal cutoff fraction from 0.20 to 1.0 for 'This reel' line (use ~0.35 to 0.48 when reel is ~24 hours old on a 3-day date chart, or 1.0 when complete)."
            ),
          "viewsChartMax" to
            Schema.integer(
              description =
                "Clean Y-axis top value (use 0 for auto = total views, or a realistic rate/window cap like 200 or 500 when the reel is new or views over time uses interval scale)."
            ),
          "accountsReached" to
            Schema.integer(description = "Estimated unique viewers / accounts reached (<= views)."),
          "profileVisits" to Schema.integer(description = "Estimated profile visits."),
          "followsFromReel" to Schema.integer(description = "Estimated new follows."),
          "avgWatchTimeSeconds" to
            Schema.double(description = "Realistic average watch time in seconds."),
          "nonFollowersPct" to
            Schema.double(description = "Percentage of views from non-followers (5.0 to 99.5)."),
          "reelsTabPct" to Schema.double(description = "Traffic source percentage for Reels tab."),
          "explorePct" to Schema.double(description = "Traffic source percentage for Explore."),
          "profilePct" to Schema.double(description = "Traffic source percentage for Profile."),
          "feedPct" to Schema.double(description = "Traffic source percentage for Feed."),
          "summaryNote" to
            Schema.string(description = "One short plain-language summary of the generated curves."),
        )
    )

  private val jsonGenerationConfig by lazy {
    generationConfig {
      responseMimeType = "application/json"
      responseSchema = graphSchema
    }
  }

  private val primaryModel by lazy {
    Firebase.ai.generativeModel(
      modelName = "gemini-3.8-flash",
      generationConfig = jsonGenerationConfig,
    )
  }

  private val fallbackModel by lazy {
    Firebase.ai.generativeModel(
      modelName = "gemini-3.5-flash-lite",
      generationConfig = jsonGenerationConfig,
    )
  }

  suspend fun generateGraphs(request: AiGraphRequest): AiGeneratedGraphData {
    val prompt =
      """
      You are an Instagram Reel analytics specialist. Generate authentic, realistic Instagram Insights curves and supporting metrics for a creator's Reel using these exact numbers:
      - Views: ${request.views}
      - Likes: ${request.likes}
      - Comments: ${request.comments}
      - Shares: ${request.shares}
      - Saves: ${request.saves}
      - Video duration: ${request.durationSeconds} seconds
      - Posted date label: ${request.postedDateLabel}
      - Timeline / context from user: ${request.timelineNotes.ifBlank { "Standard reel performance" }}

      Rules for authentic Instagram graphs:
      1. Return exact 10-element arrays for viewsTrend, typicalTrend, retentionCurve, and likeTimingCurve, each value strictly between 0.0 and 1.0.
      2. If timeline context mentions 24 hours / 1 day / recent dates (e.g. Nov 29 - Dec 1), set xStartLabel/xMidLabel/xEndLabel to realistic consecutive dates (like "Nov 29", "Nov 30", "Dec 1" or today's 3-day window), set viewsProgressFraction between 0.35 and 0.48 so "This reel" stops partway while "Your typical reel" spans the full chart, and choose a realistic viewsChartMax (e.g. 200 or scaled rate, or 0 for auto).
      3. If timeline context mentions 6h, 7d, 30d, or 90d, use matching X-axis labels ("0","3h","6h" / "0","3d","7d" / "0","15d","30d" / "0","45d","90d") and viewsProgressFraction = 1.0.
      4. Higher shares/saves relative to views should yield stronger retentionCurve tail and higher nonFollowersPct (75-99%).
      5. Traffic sources (reelsTabPct + explorePct + profilePct + feedPct) should sum to around 96-99%.
      6. Keep summaryNote concise (1 sentence).
      """.trimIndent()

    val jsonText =
      withTimeout(60_000L) {
        val candidates = listOf(primaryModel, fallbackModel, fallbackModel, primaryModel)
        var lastError: Exception? = null
        var resolvedText: String? = null
        for ((attempt, candidateModel) in candidates.withIndex()) {
          try {
            val response = candidateModel.generateContent(prompt)
            val text = response.text
            if (!text.isNullOrBlank()) {
              resolvedText = text
              break
            }
          } catch (e: CancellationException) {
            throw e
          } catch (e: Exception) {
            lastError = e
            val msg = e.message.orEmpty().lowercase()
            val isTransient =
              msg.contains("demand") ||
                msg.contains("overload") ||
                msg.contains("503") ||
                msg.contains("429") ||
                msg.contains("unavailable") ||
                msg.contains("temporarily") ||
                msg.contains("resource") ||
                msg.contains("quota")
            if (!isTransient && attempt >= 1) {
              throw e
            }
            if (attempt < candidates.lastIndex) {
              delay(if (attempt == 0) 600L else 1400L)
            }
          }
        }
        resolvedText
          ?: throw (lastError ?: IllegalStateException("AI model returned an empty response."))
      }
    val json = JSONObject(jsonText)

    val viewsTrend = parseNormalizedArray(json.getJSONArray("viewsTrend"))
    val typicalTrend = parseNormalizedArray(json.getJSONArray("typicalTrend"))
    val retentionCurve = parseNormalizedArray(json.getJSONArray("retentionCurve"))
    val likeTimingCurve = parseNormalizedArray(json.getJSONArray("likeTimingCurve"))

    return AiGeneratedGraphData(
      viewsTrend = viewsTrend,
      typicalTrend = typicalTrend,
      retentionCurve = retentionCurve,
      likeTimingCurve = likeTimingCurve,
      xStartLabel = json.optString("xStartLabel", "0").ifBlank { "0" },
      xMidLabel = json.optString("xMidLabel", "3h").ifBlank { "3h" },
      xEndLabel = json.optString("xEndLabel", "6h").ifBlank { "6h" },
      viewsProgressFraction =
        json.optDouble("viewsProgressFraction", 1.0).toFloat().coerceIn(0.15f, 1.0f),
      viewsChartMaxOverride = json.optLong("viewsChartMax", 0L).coerceAtLeast(0L),
      accountsReached =
        json.optLong("accountsReached", (request.views * 0.72).toLong())
          .coerceIn(1L, request.views.coerceAtLeast(1L)),
      profileVisits = json.optLong("profileVisits", 0L).coerceAtLeast(0L),
      followsFromReel = json.optLong("followsFromReel", 0L).coerceAtLeast(0L),
      avgWatchTimeSeconds =
        json.optDouble("avgWatchTimeSeconds", request.durationSeconds * 0.70)
          .toFloat()
          .coerceIn(1f, (request.durationSeconds * 1.5f).coerceAtLeast(5f)),
      nonFollowersPct = json.optDouble("nonFollowersPct", 85.0).toFloat().coerceIn(5f, 99.5f),
      reelsTabPct = json.optDouble("reelsTabPct", 55.0).toFloat().coerceIn(1f, 90f),
      explorePct = json.optDouble("explorePct", 20.0).toFloat().coerceIn(1f, 90f),
      profilePct = json.optDouble("profilePct", 12.0).toFloat().coerceIn(1f, 90f),
      feedPct = json.optDouble("feedPct", 9.0).toFloat().coerceIn(1f, 90f),
      summaryNote = json.optString("summaryNote", "Generated realistic Instagram curves."),
    )
  }

  private fun parseNormalizedArray(arr: JSONArray): List<Float> {
    val list =
      (0 until arr.length()).map { idx ->
        arr.optDouble(idx, 0.0).toFloat().coerceIn(0.0f, 1.0f)
      }
    return if (list.size >= 4) list else listOf(0.0f, 0.2f, 0.45f, 0.7f, 0.85f, 1.0f)
  }
}
