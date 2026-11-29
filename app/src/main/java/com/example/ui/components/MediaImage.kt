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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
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
      colors = listOf(igColors.amber, igColors.orange, igColors.magenta, igColors.purple, igColors.amber)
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
  onAddClick: () -> Unit,
) {
  val igColors = LocalIgColors.current
  val bg = if (forceDark) Color.Black else igColors.background
  val contentColor = if (forceDark) Color.White else igColors.textPrimary
  val dividerColor = if (forceDark) Color(0xFF262626) else igColors.divider

  Box(modifier = Modifier.fillMaxWidth().background(bg).windowInsetsPadding(WindowInsets.navigationBars)) {
    HorizontalDivider(thickness = 0.5.dp, color = dividerColor, modifier = Modifier.align(Alignment.TopCenter))
    Row(
      modifier = Modifier.fillMaxWidth().height(50.dp).padding(horizontal = 6.dp),
      horizontalArrangement = Arrangement.SpaceAround,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier =
          Modifier.minimumInteractiveComponentSize()
            .testTag("nav_home")
            .clickable { onSelectTab(MainTab.HOME) }
            .padding(10.dp),
        contentAlignment = Alignment.Center,
      ) {
        IgHomeIcon(color = contentColor, filled = activeTab == MainTab.HOME, size = 24.dp)
      }
      Box(
        modifier =
          Modifier.minimumInteractiveComponentSize()
            .testTag("nav_search")
            .clickable { onSelectTab(MainTab.SEARCH) }
            .padding(10.dp),
        contentAlignment = Alignment.Center,
      ) {
        IgSearchIcon(color = contentColor, filled = activeTab == MainTab.SEARCH, size = 24.dp)
      }
      Box(
        modifier =
          Modifier.minimumInteractiveComponentSize()
            .testTag("nav_add")
            .clickable(onClick = onAddClick)
            .padding(10.dp),
        contentAlignment = Alignment.Center,
      ) {
        IgCreateIcon(color = contentColor, size = 24.dp)
      }
      Box(
        modifier =
          Modifier.minimumInteractiveComponentSize()
            .testTag("nav_reels")
            .clickable { onSelectTab(MainTab.REELS) }
            .padding(10.dp),
        contentAlignment = Alignment.Center,
      ) {
        IgReelsIcon(color = contentColor, filled = activeTab == MainTab.REELS, size = 24.dp)
      }
      Box(
        modifier =
          Modifier.minimumInteractiveComponentSize()
            .testTag("nav_profile")
            .clickable { onSelectTab(MainTab.PROFILE) }
            .padding(8.dp),
        contentAlignment = Alignment.Center,
      ) {
        Box(
          modifier =
            Modifier.size(26.dp)
              .clip(CircleShape)
              .then(
                if (activeTab == MainTab.PROFILE) {
                  Modifier.border(1.8.dp, contentColor, CircleShape).padding(2.dp)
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
      }
    }
  }
}
