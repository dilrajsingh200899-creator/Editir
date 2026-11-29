package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun IgReelsIcon(
  color: Color,
  filled: Boolean = false,
  size: Dp = 24.dp,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier.size(size)) {
    val w = this.size.width
    val h = this.size.height
    val stroke = w * 0.082f
    val pad = w * 0.10f
    val boxSize = w - pad * 2
    val r = w * 0.22f
    val topBarY = pad + boxSize * 0.30f

    if (filled) {
      drawRoundRect(
        color = color,
        topLeft = Offset(pad, pad),
        size = Size(boxSize, boxSize),
        cornerRadius = CornerRadius(r, r),
        style = Fill,
      )
      // Cutout lines & play triangle in contrast
      val cutout = if (color == Color.White) Color.Black else Color.White
      drawLine(cutout, Offset(pad, topBarY), Offset(pad + boxSize, topBarY), strokeWidth = stroke * 0.9f)
      drawLine(
        cutout,
        Offset(pad + boxSize * 0.34f, pad),
        Offset(pad + boxSize * 0.44f, topBarY),
        strokeWidth = stroke * 0.9f,
      )
      drawLine(
        cutout,
        Offset(pad + boxSize * 0.65f, pad),
        Offset(pad + boxSize * 0.75f, topBarY),
        strokeWidth = stroke * 0.9f,
      )
      val playPath =
        Path().apply {
          val cx = w * 0.52f
          val cy = topBarY + (pad + boxSize - topBarY) * 0.50f
          val pr = boxSize * 0.16f
          moveTo(cx - pr * 0.65f, cy - pr * 0.82f)
          lineTo(cx + pr * 0.95f, cy)
          lineTo(cx - pr * 0.65f, cy + pr * 0.82f)
          close()
        }
      drawPath(playPath, color = cutout)
    } else {
      drawRoundRect(
        color = color,
        topLeft = Offset(pad, pad),
        size = Size(boxSize, boxSize),
        cornerRadius = CornerRadius(r, r),
        style = Stroke(width = stroke, join = StrokeJoin.Round),
      )
      drawLine(color, Offset(pad, topBarY), Offset(pad + boxSize, topBarY), strokeWidth = stroke * 0.9f)
      drawLine(
        color,
        Offset(pad + boxSize * 0.34f, pad),
        Offset(pad + boxSize * 0.44f, topBarY),
        strokeWidth = stroke * 0.9f,
      )
      drawLine(
        color,
        Offset(pad + boxSize * 0.65f, pad),
        Offset(pad + boxSize * 0.75f, topBarY),
        strokeWidth = stroke * 0.9f,
      )
      val playPath =
        Path().apply {
          val cx = w * 0.52f
          val cy = topBarY + (pad + boxSize - topBarY) * 0.50f
          val pr = boxSize * 0.15f
          moveTo(cx - pr * 0.65f, cy - pr * 0.82f)
          lineTo(cx + pr * 0.95f, cy)
          lineTo(cx - pr * 0.65f, cy + pr * 0.82f)
          close()
        }
      drawPath(playPath, color = color)
    }
  }
}

@Composable
fun IgGridIcon(color: Color, size: Dp = 22.dp, modifier: Modifier = Modifier) {
  Canvas(modifier = modifier.size(size)) {
    val w = this.size.width
    val pad = w * 0.12f
    val box = w - pad * 2
    val stroke = w * 0.08f
    drawRect(
      color = color,
      topLeft = Offset(pad, pad),
      size = Size(box, box),
      style = Stroke(width = stroke),
    )
    for (i in 1..2) {
      val pos = pad + box * (i / 3f)
      drawLine(color, Offset(pos, pad), Offset(pos, pad + box), strokeWidth = stroke * 0.9f)
      drawLine(color, Offset(pad, pos), Offset(pad + box, pos), strokeWidth = stroke * 0.9f)
    }
  }
}

@Composable
fun IgTaggedIcon(color: Color, size: Dp = 23.dp, modifier: Modifier = Modifier) {
  Canvas(modifier = modifier.size(size)) {
    val w = this.size.width
    val stroke = w * 0.08f
    val pad = w * 0.12f
    val topTab = w * 0.20f
    val boxTop = pad + w * 0.06f
    val boxBottom = w - pad
    val path =
      Path().apply {
        moveTo(pad + w * 0.14f, boxTop)
        lineTo(w * 0.42f, boxTop)
        lineTo(w * 0.50f, pad)
        lineTo(w * 0.58f, boxTop)
        lineTo(w - pad - w * 0.14f, boxTop)
        quadraticTo(w - pad, boxTop, w - pad, boxTop + w * 0.14f)
        lineTo(w - pad, boxBottom - w * 0.14f)
        quadraticTo(w - pad, boxBottom, w - pad - w * 0.14f, boxBottom)
        lineTo(pad + w * 0.14f, boxBottom)
        quadraticTo(pad, boxBottom, pad, boxBottom - w * 0.14f)
        lineTo(pad, boxTop + w * 0.14f)
        quadraticTo(pad, boxTop, pad + w * 0.14f, boxTop)
        close()
      }
    drawPath(path, color = color, style = Stroke(width = stroke, join = StrokeJoin.Round))
    // Head circle
    drawCircle(
      color = color,
      radius = w * 0.12f,
      center = Offset(w * 0.50f, w * 0.48f),
      style = Stroke(width = stroke),
    )
    // Shoulders arc
    val arcRect = Rect(w * 0.28f, w * 0.65f, w * 0.72f, w * 0.95f)
    drawArc(
      color = color,
      startAngle = 195f,
      sweepAngle = 150f,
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
    val stroke = w * 0.085f
    val path =
      Path().apply {
        moveTo(w * 0.50f, w * 0.12f)
        lineTo(w * 0.88f, w * 0.42f)
        lineTo(w * 0.88f, w * 0.86f)
        quadraticTo(w * 0.88f, w * 0.90f, w * 0.83f, w * 0.90f)
        lineTo(w * 0.62f, w * 0.90f)
        lineTo(w * 0.62f, w * 0.60f)
        lineTo(w * 0.38f, w * 0.60f)
        lineTo(w * 0.38f, w * 0.90f)
        lineTo(w * 0.17f, w * 0.90f)
        quadraticTo(w * 0.12f, w * 0.90f, w * 0.12f, w * 0.86f)
        lineTo(w * 0.12f, w * 0.42f)
        close()
      }
    if (filled) {
      drawPath(path, color = color, style = Fill)
    } else {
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
    val stroke = if (filled) w * 0.115f else w * 0.085f
    val radius = w * 0.30f
    val center = Offset(w * 0.44f, w * 0.44f)
    drawCircle(color = color, radius = radius, center = center, style = Stroke(width = stroke))
    drawLine(
      color = color,
      start = Offset(w * 0.66f, w * 0.66f),
      end = Offset(w * 0.88f, w * 0.88f),
      strokeWidth = stroke,
      cap = StrokeCap.Round,
    )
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
    val stroke = w * 0.085f
    val left = w * 0.12f
    val right = w * 0.88f
    drawLine(color, Offset(left, w * 0.26f), Offset(right, w * 0.26f), strokeWidth = stroke, cap = StrokeCap.Round)
    drawLine(color, Offset(left, w * 0.50f), Offset(right, w * 0.50f), strokeWidth = stroke, cap = StrokeCap.Round)
    drawLine(color, Offset(left, w * 0.74f), Offset(right, w * 0.74f), strokeWidth = stroke, cap = StrokeCap.Round)
  }
}

@Composable
fun IgShareIcon(color: Color, size: Dp = 22.dp, modifier: Modifier = Modifier) {
  Canvas(modifier = modifier.size(size)) {
    val w = this.size.width
    val stroke = w * 0.082f
    val outer =
      Path().apply {
        moveTo(w * 0.90f, w * 0.14f)
        lineTo(w * 0.10f, w * 0.42f)
        lineTo(w * 0.45f, w * 0.56f)
        lineTo(w * 0.58f, w * 0.90f)
        close()
      }
    drawPath(outer, color = color, style = Stroke(width = stroke, join = StrokeJoin.Round))
    drawLine(
      color = color,
      start = Offset(w * 0.90f, w * 0.14f),
      end = Offset(w * 0.45f, w * 0.56f),
      strokeWidth = stroke,
      cap = StrokeCap.Round,
    )
  }
}

@Composable
fun IgCommentIcon(color: Color, size: Dp = 22.dp, modifier: Modifier = Modifier) {
  Canvas(modifier = modifier.size(size)) {
    val w = this.size.width
    val stroke = w * 0.082f
    val path =
      Path().apply {
        addOval(Rect(w * 0.12f, w * 0.12f, w * 0.88f, w * 0.86f))
      }
    drawPath(path, color = color, style = Stroke(width = stroke))
  }
}

@Composable
fun IgBookmarkIcon(color: Color, size: Dp = 22.dp, modifier: Modifier = Modifier) {
  Canvas(modifier = modifier.size(size)) {
    val w = this.size.width
    val stroke = w * 0.082f
    val path =
      Path().apply {
        moveTo(w * 0.22f, w * 0.12f)
        lineTo(w * 0.78f, w * 0.12f)
        lineTo(w * 0.78f, w * 0.88f)
        lineTo(w * 0.50f, w * 0.66f)
        lineTo(w * 0.22f, w * 0.88f)
        close()
      }
    drawPath(path, color = color, style = Stroke(width = stroke, join = StrokeJoin.Round))
  }
}

@Composable
fun IgEyeViewIcon(color: Color, size: Dp = 15.dp, modifier: Modifier = Modifier) {
  Canvas(modifier = modifier.size(size)) {
    val w = this.size.width
    val h = this.size.height
    val stroke = w * 0.11f
    val eyePath =
      Path().apply {
        moveTo(w * 0.08f, h * 0.50f)
        quadraticTo(w * 0.50f, h * 0.10f, w * 0.92f, h * 0.50f)
        quadraticTo(w * 0.50f, h * 0.90f, w * 0.08f, h * 0.50f)
        close()
      }
    drawPath(eyePath, color = color, style = Stroke(width = stroke, join = StrokeJoin.Round))
    drawCircle(color = color, radius = w * 0.14f, center = Offset(w * 0.50f, h * 0.50f))
  }
}
