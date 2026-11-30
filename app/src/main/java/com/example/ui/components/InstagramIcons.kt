package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun IgHeartIcon(
  color: Color,
  filled: Boolean = false,
  size: Dp = 24.dp,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier.size(size)) {
    val w = this.size.width
    val h = this.size.height
    val stroke = w * 0.068f
    val path =
      Path().apply {
        moveTo(w * 0.50f, h * 0.295f)
        cubicTo(w * 0.405f, h * 0.145f, w * 0.115f, h * 0.165f, w * 0.11f, h * 0.395f)
        cubicTo(w * 0.105f, h * 0.585f, w * 0.325f, h * 0.725f, w * 0.50f, h * 0.855f)
        cubicTo(w * 0.675f, h * 0.725f, w * 0.895f, h * 0.585f, w * 0.89f, h * 0.395f)
        cubicTo(w * 0.885f, h * 0.165f, w * 0.595f, h * 0.145f, w * 0.50f, h * 0.295f)
        close()
      }
    if (filled) {
      drawPath(path, color = color, style = Fill)
    } else {
      drawPath(
        path,
        color = color,
        style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round),
      )
    }
  }
}

@Composable
fun IgReelsIcon(
  color: Color,
  filled: Boolean = false,
  size: Dp = 24.dp,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier.size(size)) {
    val w = this.size.width
    val stroke = w * 0.074f
    val pad = w * 0.135f
    val boxSize = w - pad * 2
    val r = w * 0.25f

    val cx = w * 0.515f
    val cy = w * 0.50f
    val pr = boxSize * 0.21f
    val playPath =
      Path().apply {
        val xLeft = cx - pr * 0.64f
        val xRight = cx + pr * 0.88f
        val yTop = cy - pr * 0.82f
        val yBot = cy + pr * 0.82f
        moveTo(xLeft, yTop + pr * 0.18f)
        quadraticTo(xLeft, yTop, xLeft + pr * 0.20f, yTop + pr * 0.10f)
        lineTo(xRight - pr * 0.14f, cy - pr * 0.08f)
        quadraticTo(xRight, cy, xRight - pr * 0.14f, cy + pr * 0.08f)
        lineTo(xLeft + pr * 0.20f, yBot - pr * 0.10f)
        quadraticTo(xLeft, yBot, xLeft, yBot - pr * 0.18f)
        close()
      }

    if (filled) {
      val badgePath =
        Path().apply {
          fillType = PathFillType.EvenOdd
          addRoundRect(
            RoundRect(
              left = pad,
              top = pad,
              right = pad + boxSize,
              bottom = pad + boxSize,
              cornerRadius = CornerRadius(r, r),
            )
          )
          addPath(playPath)
        }
      drawPath(badgePath, color = color, style = Fill)
    } else {
      drawRoundRect(
        color = color,
        topLeft = Offset(pad, pad),
        size = Size(boxSize, boxSize),
        cornerRadius = CornerRadius(r, r),
        style = Stroke(width = stroke, join = StrokeJoin.Round),
      )
      drawPath(
        playPath,
        color = color,
        style = Stroke(width = stroke * 0.92f, join = StrokeJoin.Round),
      )
    }
  }
}

@Composable
fun IgGridIcon(
  color: Color,
  filled: Boolean = false,
  size: Dp = 22.dp,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier.size(size)) {
    val w = this.size.width
    val pad = w * 0.15f
    val box = w - pad * 2
    val stroke = if (filled) w * 0.086f else w * 0.072f
    drawRoundRect(
      color = color,
      topLeft = Offset(pad, pad),
      size = Size(box, box),
      cornerRadius = CornerRadius(w * 0.11f, w * 0.11f),
      style = Stroke(width = stroke, join = StrokeJoin.Round),
    )
    for (i in 1..2) {
      val pos = pad + box * (i / 3f)
      drawLine(color, Offset(pos, pad), Offset(pos, pad + box), strokeWidth = stroke * 0.90f)
      drawLine(color, Offset(pad, pos), Offset(pad + box, pos), strokeWidth = stroke * 0.90f)
    }
  }
}

@Composable
fun IgTaggedIcon(color: Color, size: Dp = 23.dp, modifier: Modifier = Modifier) {
  Canvas(modifier = modifier.size(size)) {
    val w = this.size.width
    val stroke = w * 0.074f
    val pad = w * 0.15f
    val boxTop = w * 0.255f
    val boxBottom = w * 0.865f
    val corner = w * 0.135f
    val path =
      Path().apply {
        moveTo(pad + corner, boxTop)
        lineTo(w * 0.405f, boxTop)
        lineTo(w * 0.50f, w * 0.145f)
        lineTo(w * 0.595f, boxTop)
        lineTo(w - pad - corner, boxTop)
        quadraticTo(w - pad, boxTop, w - pad, boxTop + corner)
        lineTo(w - pad, boxBottom - corner)
        quadraticTo(w - pad, boxBottom, w - pad - corner, boxBottom)
        lineTo(pad + corner, boxBottom)
        quadraticTo(pad, boxBottom, pad, boxBottom - corner)
        lineTo(pad, boxTop + corner)
        quadraticTo(pad, boxTop, pad + corner, boxTop)
        close()
      }
    drawPath(path, color = color, style = Stroke(width = stroke, join = StrokeJoin.Round))
    drawCircle(
      color = color,
      radius = w * 0.095f,
      center = Offset(w * 0.50f, w * 0.505f),
      style = Stroke(width = stroke),
    )
    val archRx = w * 0.20f
    val archRy = w * 0.145f
    val arcRect = Rect(w * 0.50f - archRx, boxBottom - archRy, w * 0.50f + archRx, boxBottom + archRy)
    drawArc(
      color = color,
      startAngle = 180f,
      sweepAngle = 180f,
      useCenter = false,
      topLeft = arcRect.topLeft,
      size = arcRect.size,
      style = Stroke(width = stroke, cap = StrokeCap.Round),
    )
  }
}

@Composable
fun IgHomeIcon(
  color: Color,
  filled: Boolean = false,
  size: Dp = 24.dp,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier.size(size)) {
    val w = this.size.width
    val h = this.size.height
    val stroke = w * 0.076f

    if (filled) {
      val path =
        Path().apply {
          fillType = PathFillType.EvenOdd
          moveTo(w * 0.455f, h * 0.145f)
          quadraticTo(w * 0.50f, h * 0.11f, w * 0.545f, h * 0.145f)
          lineTo(w * 0.835f, h * 0.39f)
          quadraticTo(w * 0.87f, h * 0.42f, w * 0.87f, h * 0.47f)
          lineTo(w * 0.87f, h * 0.82f)
          quadraticTo(w * 0.87f, h * 0.885f, w * 0.805f, h * 0.885f)
          lineTo(w * 0.195f, h * 0.885f)
          quadraticTo(w * 0.13f, h * 0.885f, w * 0.13f, h * 0.82f)
          lineTo(w * 0.13f, h * 0.47f)
          quadraticTo(w * 0.13f, h * 0.42f, w * 0.165f, h * 0.39f)
          close()

          moveTo(w * 0.395f, h * 0.89f)
          lineTo(w * 0.395f, h * 0.645f)
          cubicTo(w * 0.395f, h * 0.555f, w * 0.605f, h * 0.555f, w * 0.605f, h * 0.645f)
          lineTo(w * 0.605f, h * 0.89f)
          close()
        }
      drawPath(path, color = color, style = Fill)
    } else {
      val path =
        Path().apply {
          moveTo(w * 0.455f, h * 0.155f)
          quadraticTo(w * 0.50f, h * 0.12f, w * 0.545f, h * 0.155f)
          lineTo(w * 0.83f, h * 0.39f)
          quadraticTo(w * 0.865f, h * 0.42f, w * 0.865f, h * 0.465f)
          lineTo(w * 0.865f, h * 0.82f)
          quadraticTo(w * 0.865f, h * 0.875f, w * 0.805f, h * 0.875f)
          lineTo(w * 0.605f, h * 0.875f)
          lineTo(w * 0.605f, h * 0.645f)
          cubicTo(w * 0.605f, h * 0.555f, w * 0.395f, h * 0.555f, w * 0.395f, h * 0.645f)
          lineTo(w * 0.395f, h * 0.875f)
          lineTo(w * 0.195f, h * 0.875f)
          quadraticTo(w * 0.135f, h * 0.875f, w * 0.135f, h * 0.82f)
          lineTo(w * 0.135f, h * 0.465f)
          quadraticTo(w * 0.135f, h * 0.42f, w * 0.17f, h * 0.39f)
          close()
        }
      drawPath(path, color = color, style = Stroke(width = stroke, join = StrokeJoin.Round))
    }
  }
}

@Composable
fun IgSearchIcon(
  color: Color,
  filled: Boolean = false,
  size: Dp = 24.dp,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier.size(size)) {
    val w = this.size.width
    val stroke = if (filled) w * 0.110f else w * 0.076f
    val radius = w * 0.31f
    val center = Offset(w * 0.45f, w * 0.45f)
    drawCircle(color = color, radius = radius, center = center, style = Stroke(width = stroke))
    drawLine(
      color = color,
      start = Offset(w * 0.675f, w * 0.675f),
      end = Offset(w * 0.86f, w * 0.86f),
      strokeWidth = stroke,
      cap = StrokeCap.Round,
    )
  }
}

@Composable
fun IgPlusIcon(color: Color, size: Dp = 24.dp, modifier: Modifier = Modifier) {
  Canvas(modifier = modifier.size(size)) {
    val w = this.size.width
    val stroke = w * 0.068f
    drawLine(
      color = color,
      start = Offset(w * 0.50f, w * 0.16f),
      end = Offset(w * 0.50f, w * 0.84f),
      strokeWidth = stroke,
      cap = StrokeCap.Round,
    )
    drawLine(
      color = color,
      start = Offset(w * 0.16f, w * 0.50f),
      end = Offset(w * 0.84f, w * 0.50f),
      strokeWidth = stroke,
      cap = StrokeCap.Round,
    )
  }
}

@Composable
fun IgBackArrowIcon(color: Color, size: Dp = 24.dp, modifier: Modifier = Modifier) {
  Canvas(modifier = modifier.size(size)) {
    val w = this.size.width
    val h = this.size.height
    val stroke = w * 0.082f
    drawLine(
      color = color,
      start = Offset(w * 0.18f, h * 0.50f),
      end = Offset(w * 0.85f, h * 0.50f),
      strokeWidth = stroke,
      cap = StrokeCap.Round,
    )
    val head =
      Path().apply {
        moveTo(w * 0.44f, h * 0.23f)
        lineTo(w * 0.17f, h * 0.50f)
        lineTo(w * 0.44f, h * 0.77f)
      }
    drawPath(head, color = color, style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
  }
}

@Composable
fun IgChevronDownIcon(color: Color, size: Dp = 14.dp, modifier: Modifier = Modifier) {
  Canvas(modifier = modifier.size(size)) {
    val w = this.size.width
    val h = this.size.height
    val stroke = w * 0.105f
    val path =
      Path().apply {
        moveTo(w * 0.22f, h * 0.37f)
        lineTo(w * 0.50f, h * 0.65f)
        lineTo(w * 0.78f, h * 0.37f)
      }
    drawPath(path, color = color, style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
  }
}

@Composable
fun IgCreateIcon(color: Color, size: Dp = 24.dp, modifier: Modifier = Modifier) {
  Canvas(modifier = modifier.size(size)) {
    val w = this.size.width
    val pad = w * 0.12f
    val box = w - pad * 2
    val stroke = w * 0.080f
    drawRoundRect(
      color = color,
      topLeft = Offset(pad, pad),
      size = Size(box, box),
      cornerRadius = CornerRadius(w * 0.22f, w * 0.22f),
      style = Stroke(width = stroke),
    )
    drawLine(
      color = color,
      start = Offset(w * 0.50f, w * 0.31f),
      end = Offset(w * 0.50f, w * 0.69f),
      strokeWidth = stroke,
      cap = StrokeCap.Round,
    )
    drawLine(
      color = color,
      start = Offset(w * 0.31f, w * 0.50f),
      end = Offset(w * 0.69f, w * 0.50f),
      strokeWidth = stroke,
      cap = StrokeCap.Round,
    )
  }
}

@Composable
fun IgMenuHamburgerIcon(color: Color, size: Dp = 23.dp, modifier: Modifier = Modifier) {
  Canvas(modifier = modifier.size(size)) {
    val w = this.size.width
    val stroke = w * 0.072f
    val left = w * 0.13f
    val right = w * 0.87f
    drawLine(color, Offset(left, w * 0.25f), Offset(right, w * 0.25f), strokeWidth = stroke, cap = StrokeCap.Round)
    drawLine(color, Offset(left, w * 0.50f), Offset(right, w * 0.50f), strokeWidth = stroke, cap = StrokeCap.Round)
    drawLine(color, Offset(left, w * 0.75f), Offset(right, w * 0.75f), strokeWidth = stroke, cap = StrokeCap.Round)
  }
}

@Composable
fun IgThreadsIcon(color: Color, size: Dp = 23.dp, modifier: Modifier = Modifier) {
  Canvas(modifier = modifier.size(size)) {
    val w = this.size.width
    val stroke = w * 0.074f
    val outerRect = Rect(w * 0.165f, w * 0.115f, w * 0.835f, w * 0.885f)
    val threadsPath =
      Path().apply {
        moveTo(w * 0.385f, w * 0.395f)
        cubicTo(w * 0.420f, w * 0.295f, w * 0.615f, w * 0.295f, w * 0.625f, w * 0.465f)
        cubicTo(w * 0.632f, w * 0.635f, w * 0.560f, w * 0.685f, w * 0.475f, w * 0.685f)
        cubicTo(w * 0.370f, w * 0.685f, w * 0.345f, w * 0.555f, w * 0.435f, w * 0.498f)
        cubicTo(w * 0.545f, w * 0.455f, w * 0.855f, w * 0.490f, w * 0.8186f, w * 0.6190f)
        arcTo(
          rect = outerRect,
          startAngleDegrees = 18f,
          sweepAngleDegrees = 306f,
          forceMoveTo = false,
        )
      }
    drawPath(
      path = threadsPath,
      color = color,
      style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
  }
}

@Composable
fun IgLinkIcon(color: Color, size: Dp = 15.dp, modifier: Modifier = Modifier) {
  Canvas(modifier = modifier.size(size)) {
    val w = this.size.width
    val stroke = w * 0.115f
    val pivot = Offset(w * 0.50f, w * 0.50f)
    rotate(degrees = -45f, pivot = pivot) {
      val leftArc =
        Path().apply {
          moveTo(w * 0.42f, w * 0.34f)
          lineTo(w * 0.24f, w * 0.34f)
          arcTo(
            rect = Rect(w * 0.08f, w * 0.34f, w * 0.40f, w * 0.66f),
            startAngleDegrees = 270f,
            sweepAngleDegrees = -180f,
            forceMoveTo = false,
          )
          lineTo(w * 0.42f, w * 0.66f)
        }
      val rightArc =
        Path().apply {
          moveTo(w * 0.58f, w * 0.34f)
          lineTo(w * 0.76f, w * 0.34f)
          arcTo(
            rect = Rect(w * 0.60f, w * 0.34f, w * 0.92f, w * 0.66f),
            startAngleDegrees = 270f,
            sweepAngleDegrees = 180f,
            forceMoveTo = false,
          )
          lineTo(w * 0.58f, w * 0.66f)
        }
      drawPath(leftArc, color = color, style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
      drawPath(rightArc, color = color, style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
      drawLine(
        color = color,
        start = Offset(w * 0.34f, w * 0.50f),
        end = Offset(w * 0.66f, w * 0.50f),
        strokeWidth = stroke,
        cap = StrokeCap.Round,
      )
    }
  }
}

@Composable
fun IgShareIcon(color: Color, size: Dp = 22.dp, modifier: Modifier = Modifier) {
  Canvas(modifier = modifier.size(size)) {
    val w = this.size.width
    val h = this.size.height
    val stroke = w * 0.068f
    // Pixel-matched Share icon: flat horizontal top bar, gentle bend on left wall, broad rounded U bottom, detached inner stub
    val outer =
      Path().apply {
        moveTo(w * 0.185f, h * 0.208f)
        lineTo(w * 0.815f, h * 0.208f)
        cubicTo(w * 0.875f, h * 0.208f, w * 0.895f, h * 0.235f, w * 0.855f, h * 0.295f)
        lineTo(w * 0.578f, h * 0.805f)
        cubicTo(w * 0.545f, h * 0.865f, w * 0.455f, h * 0.865f, w * 0.433f, h * 0.800f)
        lineTo(w * 0.344f, h * 0.509f)
        lineTo(w * 0.135f, h * 0.295f)
        cubicTo(w * 0.105f, h * 0.245f, w * 0.125f, h * 0.208f, w * 0.185f, h * 0.208f)
        close()
      }
    drawPath(
      outer,
      color = color,
      style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
    drawLine(
      color = color,
      start = Offset(w * 0.344f, h * 0.509f),
      end = Offset(w * 0.615f, h * 0.365f),
      strokeWidth = stroke,
      cap = StrokeCap.Round,
    )
  }
}

@Composable
fun IgCommentIcon(color: Color, size: Dp = 22.dp, modifier: Modifier = Modifier) {
  Canvas(modifier = modifier.size(size)) {
    val w = this.size.width
    val h = this.size.height
    val stroke = w * 0.068f
    val r = w * 0.355f
    val cx = w * 0.49f
    val cy = h * 0.49f
    val path =
      Path().apply {
        addArc(
          oval = Rect(cx - r, cy - r, cx + r, cy + r),
          startAngleDegrees = 56f,
          sweepAngleDegrees = 338f,
        )
        lineTo(w * 0.845f, h * 0.845f)
        close()
      }
    drawPath(
      path,
      color = color,
      style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
  }
}

@Composable
fun IgRepostIcon(color: Color, size: Dp = 22.dp, modifier: Modifier = Modifier) {
  Canvas(modifier = modifier.size(size)) {
    val w = this.size.width
    val h = this.size.height
    val stroke = w * 0.068f
    // Pixel-matched tall Repost icon (14dp x 18dp aspect inside 23dp box)
    val topPath =
      Path().apply {
        moveTo(w * 0.225f, h * 0.565f)
        lineTo(w * 0.225f, h * 0.365f)
        quadraticTo(w * 0.225f, h * 0.255f, w * 0.335f, h * 0.255f)
        lineTo(w * 0.675f, h * 0.255f)
      }
    drawPath(topPath, color = color, style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
    val topHead =
      Path().apply {
        moveTo(w * 0.530f, h * 0.135f)
        lineTo(w * 0.685f, h * 0.255f)
        lineTo(w * 0.530f, h * 0.375f)
      }
    drawPath(topHead, color = color, style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))

    val bottomPath =
      Path().apply {
        moveTo(w * 0.775f, h * 0.435f)
        lineTo(w * 0.775f, h * 0.635f)
        quadraticTo(w * 0.775f, h * 0.745f, w * 0.665f, h * 0.745f)
        lineTo(w * 0.325f, h * 0.745f)
      }
    drawPath(bottomPath, color = color, style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
    val bottomHead =
      Path().apply {
        moveTo(w * 0.470f, h * 0.625f)
        lineTo(w * 0.315f, h * 0.745f)
        lineTo(w * 0.470f, h * 0.865f)
      }
    drawPath(bottomHead, color = color, style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
  }
}

@Composable
fun IgBoostArrowIcon(color: Color, size: Dp = 22.dp, modifier: Modifier = Modifier) {
  Canvas(modifier = modifier.size(size)) {
    val w = this.size.width
    val stroke = w * 0.095f
    val linePath =
      Path().apply {
        moveTo(w * 0.14f, w * 0.70f)
        lineTo(w * 0.41f, w * 0.44f)
        lineTo(w * 0.56f, w * 0.57f)
        lineTo(w * 0.85f, w * 0.28f)
      }
    drawPath(linePath, color = color, style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
    val head =
      Path().apply {
        moveTo(w * 0.64f, w * 0.28f)
        lineTo(w * 0.85f, w * 0.28f)
        lineTo(w * 0.85f, w * 0.49f)
      }
    drawPath(head, color = color, style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
  }
}

@Composable
fun IgSkipClockIcon(color: Color, size: Dp = 22.dp, modifier: Modifier = Modifier) {
  Canvas(modifier = modifier.size(size)) {
    val w = this.size.width
    val stroke = w * 0.068f
    val rect = Rect(w * 0.16f, w * 0.16f, w * 0.84f, w * 0.84f)
    drawArc(
      color = color,
      startAngle = -90f,
      sweepAngle = 180f,
      useCenter = false,
      topLeft = rect.topLeft,
      size = rect.size,
      style = Stroke(width = stroke, cap = StrokeCap.Round),
    )
    for (angle in listOf(115f, 150f, 185f, 220f, 250f)) {
      drawArc(
        color = color,
        startAngle = angle,
        sweepAngle = 16f,
        useCenter = false,
        topLeft = rect.topLeft,
        size = rect.size,
        style = Stroke(width = stroke, cap = StrokeCap.Round),
      )
    }
    drawLine(color, Offset(w * 0.50f, w * 0.32f), Offset(w * 0.50f, w * 0.52f), strokeWidth = stroke, cap = StrokeCap.Round)
    drawLine(color, Offset(w * 0.50f, w * 0.52f), Offset(w * 0.64f, w * 0.60f), strokeWidth = stroke, cap = StrokeCap.Round)
  }
}

@Composable
fun IgBookmarkIcon(color: Color, size: Dp = 22.dp, modifier: Modifier = Modifier) {
  Canvas(modifier = modifier.size(size)) {
    val w = this.size.width
    val h = this.size.height
    val stroke = w * 0.068f
    val left = w * 0.232f
    val right = w * 0.768f
    val top = h * 0.208f
    val bottom = h * 0.839f
    val topR = w * 0.085f
    val path =
      Path().apply {
        moveTo(left + topR, top)
        lineTo(right - topR, top)
        quadraticTo(right, top, right, top + topR)
        lineTo(right, bottom - h * 0.055f)
        quadraticTo(right, bottom + h * 0.01f, right - w * 0.065f, bottom - h * 0.035f)
        lineTo(w * 0.545f, h * 0.665f)
        quadraticTo(w * 0.50f, h * 0.625f, w * 0.455f, h * 0.665f)
        lineTo(left + w * 0.065f, bottom - h * 0.035f)
        quadraticTo(left, bottom + h * 0.01f, left, bottom - h * 0.055f)
        lineTo(left, top + topR)
        quadraticTo(left, top, left + topR, top)
        close()
      }
    drawPath(
      path,
      color = color,
      style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
  }
}

@Composable
fun IgEyeViewIcon(color: Color, size: Dp = 16.dp, modifier: Modifier = Modifier) {
  Canvas(modifier = modifier.size(size)) {
    val w = this.size.width
    val h = this.size.height

    // Instagram Views icon: curved upper eyelid arc + round pupil with top-right glint cutout
    val lidStroke = w * 0.125f
    val lidPath =
      Path().apply {
        moveTo(w * 0.10f, h * 0.62f)
        cubicTo(w * 0.27f, h * 0.20f, w * 0.73f, h * 0.20f, w * 0.90f, h * 0.62f)
      }
    drawPath(
      path = lidPath,
      color = color,
      style = Stroke(width = lidStroke, cap = StrokeCap.Round, join = StrokeJoin.Round),
    )

    val pupilCircle =
      Path().apply {
        addOval(
          Rect(
            left = w * 0.50f - w * 0.205f,
            top = h * 0.66f - w * 0.205f,
            right = w * 0.50f + w * 0.205f,
            bottom = h * 0.66f + w * 0.205f,
          )
        )
      }
    val glintCutout =
      Path().apply {
        addOval(
          Rect(
            left = w * 0.58f - w * 0.068f,
            top = h * 0.57f - w * 0.068f,
            right = w * 0.58f + w * 0.068f,
            bottom = h * 0.57f + w * 0.068f,
          )
        )
      }
    val pupilWithGlint = Path.combine(androidx.compose.ui.graphics.PathOperation.Difference, pupilCircle, glintCutout)
    drawPath(path = pupilWithGlint, color = color, style = Fill)
  }
}

@Composable
fun IgInfoIcon(color: Color, size: Dp = 16.dp, modifier: Modifier = Modifier) {
  Canvas(modifier = modifier.size(size)) {
    val w = this.size.width
    val stroke = w * 0.092f
    drawCircle(
      color = color,
      radius = w * 0.41f,
      center = Offset(w * 0.50f, w * 0.50f),
      style = Stroke(width = stroke),
    )
    drawCircle(
      color = color,
      radius = w * 0.055f,
      center = Offset(w * 0.50f, w * 0.32f),
    )
    drawLine(
      color = color,
      start = Offset(w * 0.50f, w * 0.46f),
      end = Offset(w * 0.50f, w * 0.69f),
      strokeWidth = stroke,
      cap = StrokeCap.Round,
    )
  }
}

@Composable
fun IgMusicNoteIcon(color: Color, size: Dp = 12.dp, modifier: Modifier = Modifier) {
  Canvas(modifier = modifier.size(size)) {
    val w = this.size.width
    val h = this.size.height
    val stroke = w * 0.105f
    // Double beamed eighth-note matching Instagram "Original audio" icon
    drawLine(
      color = color,
      start = Offset(w * 0.36f, h * 0.22f),
      end = Offset(w * 0.84f, h * 0.14f),
      strokeWidth = stroke * 1.35f,
      cap = StrokeCap.Round,
    )
    drawLine(
      color = color,
      start = Offset(w * 0.36f, h * 0.22f),
      end = Offset(w * 0.36f, h * 0.74f),
      strokeWidth = stroke,
      cap = StrokeCap.Round,
    )
    drawLine(
      color = color,
      start = Offset(w * 0.84f, h * 0.14f),
      end = Offset(w * 0.84f, h * 0.66f),
      strokeWidth = stroke,
      cap = StrokeCap.Round,
    )
    drawCircle(
      color = color,
      radius = w * 0.135f,
      center = Offset(w * 0.255f, h * 0.76f),
    )
    drawCircle(
      color = color,
      radius = w * 0.135f,
      center = Offset(w * 0.735f, h * 0.68f),
    )
  }
}

@Composable
fun IgPlayOutlineIcon(color: Color = Color.White, size: Dp = 26.dp, modifier: Modifier = Modifier) {
  Canvas(modifier = modifier.size(size)) {
    val w = this.size.width
    val h = this.size.height
    val stroke = w * 0.105f
    val path =
      Path().apply {
        moveTo(w * 0.24f, h * 0.16f)
        lineTo(w * 0.82f, h * 0.50f)
        lineTo(w * 0.24f, h * 0.84f)
        close()
      }
    drawPath(
      path = path,
      color = color,
      style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
  }
}
