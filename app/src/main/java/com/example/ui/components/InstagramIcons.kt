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
    val stroke = w * 0.085f
    val path =
      Path().apply {
        moveTo(w * 0.50f, h * 0.28f)
        cubicTo(w * 0.41f, h * 0.14f, w * 0.14f, h * 0.16f, w * 0.13f, h * 0.39f)
        cubicTo(w * 0.12f, h * 0.58f, w * 0.33f, h * 0.72f, w * 0.50f, h * 0.86f)
        cubicTo(w * 0.67f, h * 0.72f, w * 0.88f, h * 0.58f, w * 0.87f, h * 0.39f)
        cubicTo(w * 0.86f, h * 0.16f, w * 0.59f, h * 0.14f, w * 0.50f, h * 0.28f)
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
    val stroke = w * 0.082f
    val pad = w * 0.11f
    val boxSize = w - pad * 2
    val r = w * 0.29f

    val cx = w * 0.525f
    val cy = w * 0.50f
    val pr = boxSize * 0.185f
    val playPath =
      Path().apply {
        val xLeft = cx - pr * 0.66f
        val xRight = cx + pr * 0.88f
        val yTop = cy - pr * 0.84f
        val yBot = cy + pr * 0.84f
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
        style = Stroke(width = stroke * 0.90f, join = StrokeJoin.Round),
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
    val pad = w * 0.12f
    val box = w - pad * 2
    if (filled) {
      val gap = w * 0.068f
      val cell = (box - gap * 2f) / 3f
      val r = CornerRadius(w * 0.048f, w * 0.048f)
      for (row in 0..2) {
        for (col in 0..2) {
          drawRoundRect(
            color = color,
            topLeft = Offset(pad + col * (cell + gap), pad + row * (cell + gap)),
            size = Size(cell, cell),
            cornerRadius = r,
            style = Fill,
          )
        }
      }
    } else {
      val stroke = w * 0.082f
      drawRoundRect(
        color = color,
        topLeft = Offset(pad, pad),
        size = Size(box, box),
        cornerRadius = CornerRadius(w * 0.10f, w * 0.10f),
        style = Stroke(width = stroke),
      )
      for (i in 1..2) {
        val pos = pad + box * (i / 3f)
        drawLine(color, Offset(pos, pad), Offset(pos, pad + box), strokeWidth = stroke * 0.9f)
        drawLine(color, Offset(pad, pos), Offset(pad + box, pos), strokeWidth = stroke * 0.9f)
      }
    }
  }
}

@Composable
fun IgTaggedIcon(color: Color, size: Dp = 23.dp, modifier: Modifier = Modifier) {
  Canvas(modifier = modifier.size(size)) {
    val w = this.size.width
    val stroke = w * 0.080f
    val pad = w * 0.14f
    val boxTop = w * 0.25f
    val boxBottom = w * 0.87f
    val corner = w * 0.14f
    val path =
      Path().apply {
        moveTo(pad + corner, boxTop)
        lineTo(w * 0.40f, boxTop)
        lineTo(w * 0.50f, w * 0.14f)
        lineTo(w * 0.60f, boxTop)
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
      radius = w * 0.098f,
      center = Offset(w * 0.50f, w * 0.505f),
      style = Stroke(width = stroke),
    )
    // Shoulder arch connecting cleanly down to boxBottom
    val archRx = w * 0.205f
    val archRy = w * 0.15f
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
    val stroke = w * 0.084f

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
    val stroke = if (filled) w * 0.115f else w * 0.084f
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
    val stroke = w * 0.082f
    drawLine(
      color = color,
      start = Offset(w * 0.50f, w * 0.18f),
      end = Offset(w * 0.50f, w * 0.82f),
      strokeWidth = stroke,
      cap = StrokeCap.Round,
    )
    drawLine(
      color = color,
      start = Offset(w * 0.18f, w * 0.50f),
      end = Offset(w * 0.82f, w * 0.50f),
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
    val stroke = w * 0.085f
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
fun IgChevronDownIcon(color: Color, size: Dp = 16.dp, modifier: Modifier = Modifier) {
  Canvas(modifier = modifier.size(size)) {
    val w = this.size.width
    val h = this.size.height
    val stroke = w * 0.11f
    val path =
      Path().apply {
        moveTo(w * 0.22f, h * 0.36f)
        lineTo(w * 0.50f, h * 0.66f)
        lineTo(w * 0.78f, h * 0.36f)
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
    val stroke = w * 0.085f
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
fun IgMenuHamburgerIcon(color: Color, size: Dp = 24.dp, modifier: Modifier = Modifier) {
  Canvas(modifier = modifier.size(size)) {
    val w = this.size.width
    val stroke = w * 0.080f
    val left = w * 0.13f
    val right = w * 0.87f
    drawLine(color, Offset(left, w * 0.24f), Offset(right, w * 0.24f), strokeWidth = stroke, cap = StrokeCap.Round)
    drawLine(color, Offset(left, w * 0.50f), Offset(right, w * 0.50f), strokeWidth = stroke, cap = StrokeCap.Round)
    drawLine(color, Offset(left, w * 0.76f), Offset(right, w * 0.76f), strokeWidth = stroke, cap = StrokeCap.Round)
  }
}

@Composable
fun IgThreadsIcon(color: Color, size: Dp = 23.dp, modifier: Modifier = Modifier) {
  Canvas(modifier = modifier.size(size)) {
    val w = this.size.width
    val stroke = w * 0.086f
    drawArc(
      color = color,
      startAngle = 38f,
      sweepAngle = 290f,
      useCenter = false,
      topLeft = Offset(w * 0.14f, w * 0.12f),
      size = Size(w * 0.72f, w * 0.76f),
      style = Stroke(width = stroke, cap = StrokeCap.Round),
    )
    val swirl =
      Path().apply {
        moveTo(w * 0.62f, w * 0.44f)
        cubicTo(w * 0.62f, w * 0.30f, w * 0.36f, w * 0.31f, w * 0.36f, w * 0.50f)
        cubicTo(w * 0.36f, w * 0.68f, w * 0.63f, w * 0.68f, w * 0.63f, w * 0.50f)
        cubicTo(w * 0.63f, w * 0.41f, w * 0.48f, w * 0.40f, w * 0.48f, w * 0.52f)
        cubicTo(w * 0.48f, w * 0.63f, w * 0.80f, w * 0.66f, w * 0.84f, w * 0.42f)
      }
    drawPath(
      path = swirl,
      color = color,
      style = Stroke(width = stroke * 0.92f, cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
  }
}

@Composable
fun IgShareIcon(color: Color, size: Dp = 22.dp, modifier: Modifier = Modifier) {
  Canvas(modifier = modifier.size(size)) {
    val w = this.size.width
    val h = this.size.height
    val stroke = w * 0.086f
    // Authentic Instagram 2026 paper-plane with flat horizontal top edge
    val outer =
      Path().apply {
        moveTo(w * 0.12f, h * 0.22f)
        lineTo(w * 0.88f, h * 0.22f)
        lineTo(w * 0.51f, h * 0.85f)
        lineTo(w * 0.42f, h * 0.50f)
        close()
      }
    drawPath(
      outer,
      color = color,
      style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
    drawLine(
      color = color,
      start = Offset(w * 0.88f, h * 0.22f),
      end = Offset(w * 0.42f, h * 0.50f),
      strokeWidth = stroke,
      cap = StrokeCap.Round,
    )
  }
}

@Composable
fun IgCommentIcon(color: Color, size: Dp = 22.dp, modifier: Modifier = Modifier) {
  Canvas(modifier = modifier.size(size)) {
    val w = this.size.width
    val stroke = w * 0.086f
    val r = w * 0.365f
    val cx = w * 0.50f
    val cy = w * 0.49f
    val path =
      Path().apply {
        addArc(
          oval = Rect(cx - r, cy - r, cx + r, cy + r),
          startAngleDegrees = 56f,
          sweepAngleDegrees = 336f,
        )
        lineTo(w * 0.835f, w * 0.835f)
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
    val stroke = w * 0.086f
    // Left vertical stem pointing down with top curve right
    val leftPath =
      Path().apply {
        moveTo(w * 0.25f, w * 0.62f)
        lineTo(w * 0.25f, w * 0.31f)
        quadraticTo(w * 0.25f, w * 0.20f, w * 0.36f, w * 0.20f)
        lineTo(w * 0.69f, w * 0.20f)
      }
    drawPath(leftPath, color = color, style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
    val leftHead =
      Path().apply {
        moveTo(w * 0.14f, w * 0.51f)
        lineTo(w * 0.25f, w * 0.63f)
        lineTo(w * 0.36f, w * 0.51f)
      }
    drawPath(leftHead, color = color, style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))

    // Right vertical stem pointing up with bottom curve left
    val rightPath =
      Path().apply {
        moveTo(w * 0.75f, w * 0.38f)
        lineTo(w * 0.75f, w * 0.69f)
        quadraticTo(w * 0.75f, w * 0.80f, w * 0.64f, w * 0.80f)
        lineTo(w * 0.31f, w * 0.80f)
      }
    drawPath(rightPath, color = color, style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
    val rightHead =
      Path().apply {
        moveTo(w * 0.64f, w * 0.49f)
        lineTo(w * 0.75f, w * 0.37f)
        lineTo(w * 0.86f, w * 0.49f)
      }
    drawPath(rightHead, color = color, style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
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
    val stroke = w * 0.085f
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
    val stroke = w * 0.086f
    val left = w * 0.23f
    val right = w * 0.77f
    val top = h * 0.15f
    val bottom = h * 0.85f
    val r = w * 0.065f
    val path =
      Path().apply {
        moveTo(left + r, top)
        lineTo(right - r, top)
        quadraticTo(right, top, right, top + r)
        lineTo(right, bottom)
        lineTo(w * 0.50f, h * 0.635f)
        lineTo(left, bottom)
        lineTo(left, top + r)
        quadraticTo(left, top, left + r, top)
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
