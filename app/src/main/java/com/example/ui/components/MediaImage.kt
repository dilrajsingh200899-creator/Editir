package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.ui.MainTab
import com.example.ui.theme.LocalIgColors
import java.io.File
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun MediaImage(
  path: String,
  contentDescription: String?,
  modifier: Modifier = Modifier,
  contentScale: ContentScale = ContentScale.Crop,
) {
  val context = LocalContext.current
  val igColors = LocalIgColors.current
  val bundledResId =
    when (path) {
      "res:avatar" -> R.drawable.img_creator_avatar
      "res:reel_1" -> R.drawable.img_reel_one
      "res:reel_2" -> R.drawable.img_reel_two
      "res:reel_3" -> R.drawable.img_reel_three
      "res:podvault_avatar" -> R.drawable.img_podvault_avatar
      "res:podvault_1" -> R.drawable.img_podvault_1
      "res:podvault_2" -> R.drawable.img_podvault_2
      "res:podvault_3" -> R.drawable.img_podvault_3
      "res:podvault_4" -> R.drawable.img_podvault_4
      "res:podvault_5" -> R.drawable.img_podvault_5
      "res:podvault_6" -> R.drawable.img_podvault_6
      else -> null
    }

  if (bundledResId != null) {
    Image(
      painter = painterResource(id = bundledResId),
      contentDescription = contentDescription,
      modifier = modifier,
      contentScale = contentScale,
    )
  } else if (path.isBlank()) {
    Box(modifier = modifier.background(igColors.surfaceElevated))
  } else {
    val file = if (path.startsWith("/")) File(path) else null
    if (file != null && !file.exists()) {
      Box(modifier = modifier.background(igColors.surfaceElevated))
    } else {
      val model: Any = file ?: path
      AsyncImage(
        model = ImageRequest.Builder(context).data(model).crossfade(true).build(),
        contentDescription = contentDescription,
        modifier = modifier,
        contentScale = contentScale,
      )
    }
  }
}

@Composable
fun VerifiedBadge(modifier: Modifier = Modifier, size: Dp = 16.dp) {
  val igColors = LocalIgColors.current
  Canvas(modifier = modifier.size(size)) {
    val cx = this.size.width / 2f
    val cy = this.size.height / 2f
    val outerR = this.size.minDimension * 0.48f
    val innerR = outerR * 0.80f
    val points = 16
    val path = Path()
    for (i in 0 until points) {
      val angle = (i * 2.0 * Math.PI / points) - Math.PI / 2.0
      val r = if (i % 2 == 0) outerR else innerR
      val x = cx + (r * cos(angle)).toFloat()
      val y = cy + (r * sin(angle)).toFloat()
      if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path = path, color = igColors.blue)

    val checkPath =
      Path().apply {
        moveTo(cx - outerR * 0.34f, cy + outerR * 0.02f)
        lineTo(cx - outerR * 0.08f, cy + outerR * 0.28f)
        lineTo(cx + outerR * 0.36f, cy - outerR * 0.24f)
      }
    drawPath(
      path = checkPath,
      color = Color.White,
      style = Stroke(width = this.size.minDimension * 0.13f, cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
  }
}

@Composable
fun StoryAvatarRing(
  avatarPath: String,
  hasStoryRing: Boolean,
  contentDescription: String,
  size: Dp = 84.dp,
  onClick: () -> Unit = {},
) {
  val igColors = LocalIgColors.current
  val ringBrush =
    Brush.sweepGradient(
      colors = listOf(igColors.amber, igColors.orange, Color(0xFFFF0169), igColors.magenta, igColors.amber)
    )
  Box(
    modifier =
      Modifier.size(size)
        .clip(CircleShape)
        .clickable(onClick = onClick)
        .then(
          if (hasStoryRing) {
            Modifier.border(width = 2.5.dp, brush = ringBrush, shape = CircleShape).padding(4.dp)
          } else {
            Modifier.border(width = 1.dp, color = igColors.divider, shape = CircleShape).padding(2.dp)
          }
        )
        .clip(CircleShape)
        .background(igColors.background),
    contentAlignment = Alignment.Center,
  ) {
    MediaImage(
      path = avatarPath,
      contentDescription = contentDescription,
      modifier = Modifier.fillMaxSize().clip(CircleShape),
    )
  }
}

@Composable
fun InstagramBottomBar(
  activeTab: MainTab,
  avatarPath: String,
  forceDark: Boolean = false,
  onSelectTab: (MainTab) -> Unit,
  onMessagesOrInsightsClick: () -> Unit,
) {
  val igColors = LocalIgColors.current
  val bg = if (forceDark) Color.Black else igColors.background
  val contentColor = if (forceDark) Color.White else igColors.textPrimary
  val dividerColor = if (forceDark) Color(0xFF262626) else Color(0xFFEDEDEF)

  val activePillColor =
    when {
      forceDark -> Color(0xFF1F1F23)
      igColors.isDark -> Color(0xFF1F1F23)
      else -> Color(0xFFF0F1F3)
    }

  Box(modifier = Modifier.fillMaxWidth().background(bg).windowInsetsPadding(WindowInsets.navigationBars)) {
    HorizontalDivider(thickness = 0.5.dp, color = dividerColor, modifier = Modifier.align(Alignment.TopCenter))
    Row(
      modifier = Modifier.fillMaxWidth().height(52.dp).padding(horizontal = 8.dp),
      horizontalArrangement = Arrangement.SpaceAround,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      BottomNavPillSlot(
        selected = activeTab == MainTab.HOME,
        pillColor = activePillColor,
        modifier = Modifier.testTag("nav_home"),
        onClick = { onSelectTab(MainTab.HOME) },
      ) {
        IgHomeIcon(color = contentColor, filled = activeTab == MainTab.HOME, size = 24.dp)
      }
      BottomNavPillSlot(
        selected = activeTab == MainTab.REELS,
        pillColor = activePillColor,
        modifier = Modifier.testTag("nav_reels"),
        onClick = { onSelectTab(MainTab.REELS) },
      ) {
        IgReelsIcon(color = contentColor, filled = activeTab == MainTab.REELS, size = 24.dp)
      }
      BottomNavPillSlot(
        selected = false,
        pillColor = activePillColor,
        modifier = Modifier.testTag("nav_share_insights"),
        onClick = onMessagesOrInsightsClick,
      ) {
        IgShareIcon(color = contentColor, size = 23.dp)
      }
      BottomNavPillSlot(
        selected = activeTab == MainTab.SEARCH,
        pillColor = activePillColor,
        modifier = Modifier.testTag("nav_search"),
        onClick = { onSelectTab(MainTab.SEARCH) },
      ) {
        IgSearchIcon(color = contentColor, filled = activeTab == MainTab.SEARCH, size = 24.dp)
      }
      BottomNavPillSlot(
        selected = activeTab == MainTab.PROFILE,
        pillColor = activePillColor,
        modifier = Modifier.testTag("nav_profile"),
        onClick = { onSelectTab(MainTab.PROFILE) },
      ) {
        Box(modifier = Modifier.size(28.dp)) {
          Box(
            modifier =
              Modifier.size(26.dp)
                .align(Alignment.Center)
                .clip(CircleShape)
                .then(
                  if (activeTab == MainTab.PROFILE) {
                    Modifier.border(1.6.dp, contentColor, CircleShape).padding(1.5.dp)
                  } else {
                    Modifier
                  }
                )
                .clip(CircleShape)
          ) {
            MediaImage(
              path = avatarPath,
              contentDescription = "Profile",
              modifier = Modifier.fillMaxSize().clip(CircleShape),
            )
          }
          Box(
            modifier =
              Modifier.align(Alignment.BottomEnd)
                .size(8.dp)
                .clip(CircleShape)
                .background(bg)
                .padding(1.dp)
                .clip(CircleShape)
                .background(igColors.heartRed)
          )
        }
      }
    }
  }
}

@Composable
private fun BottomNavPillSlot(
  selected: Boolean,
  pillColor: Color,
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
  content: @Composable () -> Unit,
) {
  Box(
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(50))
        .clickable(onClick = onClick)
        .padding(horizontal = 4.dp, vertical = 4.dp),
    contentAlignment = Alignment.Center,
  ) {
    Box(
      modifier =
        Modifier.width(56.dp)
          .height(34.dp)
          .clip(RoundedCornerShape(50))
          .background(if (selected) pillColor else Color.Transparent),
      contentAlignment = Alignment.Center,
    ) {
      content()
    }
  }
}
