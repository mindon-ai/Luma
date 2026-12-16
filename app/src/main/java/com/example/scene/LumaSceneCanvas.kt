package com.example.scene

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.model.SceneMotionStyle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Pure artwork-only procedural motion renderer shared by Compose previews and [LumaWallpaperService].
 * No status bar, clock, or app icon chrome is ever drawn here.
 */
fun DrawScope.drawLumaWallpaperScene(
  style: SceneMotionStyle,
  colors: List<Color>,
  phase: Float,
  touchX: Float = 0f,
  touchY: Float = 0f,
  pulse: Float = 0f,
  brightness: Float = 1f,
) {
  val c0 = colors.getOrElse(0) { Color(0xFF100E14) }
  val c1 = colors.getOrElse(1) { Color(0xFF3A1F47) }
  val c2 = colors.getOrElse(2) { Color(0xFFE07A5F) }
  val c3 = colors.getOrElse(3) { Color(0xFFF2CC8F) }

  val angle = phase * 2f * PI.toFloat()
  val w = size.width
  val h = size.height
  val minDim = min(w, h)
  val parallaxX = touchX * w * 0.12f
  val parallaxY = touchY * h * 0.12f

  // Deep atmospheric base gradient
  drawRect(
    brush =
      Brush.linearGradient(
        colors = listOf(c0, c1.copy(alpha = 0.72f), c0),
        start = Offset(0f, 0f),
        end = Offset(w, h),
      )
  )

  when (style) {
    SceneMotionStyle.AURORA_DRIFT -> {
      drawGlowOrb(
        center = Offset(w * (0.28f + 0.18f * sin(angle)) + parallaxX, h * (0.34f + 0.08f * cos(angle)) + parallaxY),
        radius = minDim * (0.78f + pulse * 0.12f),
        color = c2.copy(alpha = 0.78f),
      )
      drawGlowOrb(
        center = Offset(w * (0.75f - 0.2f * cos(angle)) - parallaxX * 0.5f, h * (0.62f + 0.12f * sin(angle)) + parallaxY * 0.6f),
        radius = minDim * 0.72f,
        color = c3.copy(alpha = 0.68f),
      )
      drawFlowRibbon(w, h, angle, c3.copy(alpha = 0.34f), c2.copy(alpha = 0.18f), offsetY = 0.48f, amplitude = 0.14f)
      drawFlowRibbon(w, h, angle + 1.4f, c2.copy(alpha = 0.28f), c1.copy(alpha = 0.14f), offsetY = 0.64f, amplitude = 0.1f)
    }

    SceneMotionStyle.NEON_PRISM -> {
      drawGlowOrb(
        center = Offset(w * (0.5f + 0.22f * sin(angle)) + parallaxX, h * 0.38f + parallaxY),
        radius = minDim * 0.8f,
        color = c2.copy(alpha = 0.72f),
      )
      drawGlowOrb(
        center = Offset(w * (0.4f - 0.18f * cos(angle)) - parallaxX, h * 0.68f + parallaxY),
        radius = minDim * 0.7f,
        color = c3.copy(alpha = 0.65f),
      )
      for (i in 0..3) {
        val rot = (phase * 360f) + i * 32f + (touchX * 28f)
        rotate(degrees = rot, pivot = Offset(w * 0.5f + parallaxX * 0.6f, h * 0.48f + parallaxY * 0.6f)) {
          val side = minDim * (0.48f + i * 0.14f + pulse * 0.06f)
          drawRect(
            brush = Brush.linearGradient(listOf(c2.copy(alpha = 0.55f), c3.copy(alpha = 0.25f))),
            topLeft = Offset(w * 0.5f - side / 2f, h * 0.48f - side / 2f),
            size = Size(side, side),
            style = Stroke(width = minDim * 0.012f),
          )
        }
      }
    }

    SceneMotionStyle.BOTANICAL_GLOW -> {
      drawGlowOrb(
        center = Offset(w * (0.35f + 0.12f * sin(angle)) + parallaxX, h * 0.7f + parallaxY),
        radius = minDim * 0.85f,
        color = c2.copy(alpha = 0.66f),
      )
      drawGlowOrb(
        center = Offset(w * (0.72f + 0.1f * cos(angle)) - parallaxX * 0.5f, h * 0.3f + parallaxY),
        radius = minDim * 0.6f,
        color = c3.copy(alpha = 0.52f),
      )
      for (i in 0..14) {
        val t = (phase + i * 0.07f) % 1f
        val x = w * ((0.12f + (i * 0.17f) % 0.8f) + 0.05f * sin(angle + i)) + parallaxX * (0.4f + (i % 3) * 0.2f)
        val y = h * (1.05f - t * 1.15f)
        val r = minDim * (0.014f + (i % 4) * 0.008f)
        drawCircle(
          color = if (i % 2 == 0) c3.copy(alpha = 0.65f * sin(t * PI.toFloat())) else c2.copy(alpha = 0.5f),
          radius = r,
          center = Offset(x, y),
        )
      }
    }

    SceneMotionStyle.ORBITAL_COSMOS -> {
      val center = Offset(w * 0.5f + parallaxX * 0.7f, h * 0.45f + parallaxY * 0.7f)
      drawGlowOrb(center = center, radius = minDim * (0.68f + pulse * 0.08f), color = c2.copy(alpha = 0.72f))
      drawGlowOrb(
        center = Offset(center.x + minDim * 0.18f * cos(angle), center.y + minDim * 0.18f * sin(angle)),
        radius = minDim * 0.42f,
        color = c3.copy(alpha = 0.75f),
      )
      drawCircle(color = c0.copy(alpha = 0.94f), radius = minDim * 0.16f, center = center)
      for (ring in 1..3) {
        rotate(degrees = ring * 26f + phase * 360f * 0.2f, pivot = center) {
          drawOval(
            color = c3.copy(alpha = 0.42f / ring),
            topLeft = Offset(center.x - minDim * (0.28f * ring), center.y - minDim * (0.11f * ring)),
            size = Size(minDim * (0.56f * ring), minDim * (0.22f * ring)),
            style = Stroke(width = minDim * 0.009f),
          )
        }
      }
      drawStarField(w, h, angle, c3)
    }

    SceneMotionStyle.LIQUID_SILK -> {
      drawGlowOrb(
        center = Offset(w * (0.6f + 0.16f * cos(angle)) + parallaxX, h * 0.3f + parallaxY),
        radius = minDim * 0.82f,
        color = c2.copy(alpha = 0.75f),
      )
      for (layer in 0..4) {
        val offset = 0.22f + layer * 0.14f
        val colorTop = if (layer % 2 == 0) c2.copy(alpha = 0.36f) else c3.copy(alpha = 0.3f)
        drawFlowRibbon(
          w = w,
          h = h,
          angle = angle + layer * 0.9f + touchX * 1.5f,
          topColor = colorTop,
          bottomColor = c1.copy(alpha = 0.18f),
          offsetY = offset,
          amplitude = 0.11f + layer * 0.015f,
        )
      }
    }

    SceneMotionStyle.DEEP_CURRENT -> {
      drawGlowOrb(
        center = Offset(w * 0.5f + parallaxX, h * (0.28f + 0.1f * sin(angle)) + parallaxY),
        radius = minDim * 0.85f,
        color = c2.copy(alpha = 0.65f),
      )
      drawGlowOrb(
        center = Offset(w * (0.3f + 0.22f * cos(angle)) - parallaxX, h * 0.66f + parallaxY),
        radius = minDim * 0.7f,
        color = c3.copy(alpha = 0.5f),
      )
      for (i in 0..5) {
        val yBase = h * (0.25f + i * 0.12f)
        val path = Path().apply {
          moveTo(0f, yBase)
          cubicTo(
            w * 0.3f,
            yBase + sin(angle + i) * h * 0.08f,
            w * 0.7f,
            yBase - cos(angle + i) * h * 0.08f,
            w,
            yBase,
          )
        }
        drawPath(
          path = path,
          color = c3.copy(alpha = 0.24f),
          style = Stroke(width = minDim * 0.018f, cap = StrokeCap.Round),
        )
      }
    }

    SceneMotionStyle.GEOMETRIC_PULSE -> {
      drawGlowOrb(
        center = Offset(w * 0.5f + parallaxX, h * 0.5f + parallaxY),
        radius = minDim * (0.75f + 0.15f * sin(angle)),
        color = c2.copy(alpha = 0.55f),
      )
      val center = Offset(w * 0.5f + parallaxX * 0.5f, h * 0.5f + parallaxY * 0.5f)
      for (i in 1..6) {
        val t = ((phase + i / 6f) % 1f)
        val r = minDim * (0.08f + t * 0.68f + pulse * 0.08f)
        drawCircle(
          color = if (i % 2 == 0) c3.copy(alpha = (1f - t) * 0.65f) else c2.copy(alpha = (1f - t) * 0.55f),
          radius = r,
          center = center,
          style = Stroke(width = minDim * 0.014f),
        )
      }
    }

    SceneMotionStyle.ZEN_HORIZON -> {
      val sunY = h * (0.36f + 0.04f * sin(angle)) + parallaxY * 0.5f
      val sunCenter = Offset(w * 0.5f + parallaxX * 0.5f, sunY)
      drawGlowOrb(center = sunCenter, radius = minDim * 0.62f, color = c3.copy(alpha = 0.85f))
      drawCircle(color = c3.copy(alpha = 0.92f), radius = minDim * 0.18f, center = sunCenter)
      drawFlowRibbon(w, h, angle * 0.5f, c2.copy(alpha = 0.58f), c0.copy(alpha = 0.95f), offsetY = 0.58f, amplitude = 0.06f)
      drawFlowRibbon(w, h, angle * 0.5f + 1.8f, c1.copy(alpha = 0.72f), c0, offsetY = 0.74f, amplitude = 0.04f)
    }

    SceneMotionStyle.SOLAR_FLARE -> {
      val center = Offset(w * (0.5f + 0.12f * cos(angle)) + parallaxX, h * (0.44f + 0.12f * sin(angle)) + parallaxY)
      drawGlowOrb(center = center, radius = minDim * (0.86f + pulse * 0.1f), color = c2.copy(alpha = 0.82f))
      for (petal in 0..5) {
        val a = angle + petal * (PI.toFloat() / 3f)
        drawGlowOrb(
          center = Offset(center.x + cos(a) * minDim * 0.22f, center.y + sin(a) * minDim * 0.22f),
          radius = minDim * 0.38f,
          color = c3.copy(alpha = 0.42f),
        )
      }
    }

    SceneMotionStyle.STARLIGHT_NEBULA -> {
      drawGlowOrb(
        center = Offset(w * (0.35f + 0.15f * sin(angle)) + parallaxX, h * 0.38f + parallaxY),
        radius = minDim * 0.8f,
        color = c2.copy(alpha = 0.65f),
      )
      drawGlowOrb(
        center = Offset(w * (0.68f - 0.15f * cos(angle)) - parallaxX * 0.5f, h * 0.62f + parallaxY),
        radius = minDim * 0.74f,
        color = c3.copy(alpha = 0.52f),
      )
      drawStarField(w, h, angle, Color.White)
    }
  }

  // Interactive tap ripple highlight
  if (pulse > 0.01f) {
    drawCircle(
      color = c3.copy(alpha = (1f - pulse) * 0.42f),
      radius = minDim * (0.12f + pulse * 0.45f),
      center = Offset(w * 0.5f + parallaxX, h * 0.5f + parallaxY),
      style = Stroke(width = minDim * 0.015f),
    )
  }

  // Brightness dimmer overlay (used in phone preview customization)
  if (brightness < 0.99f) {
    val dimAlpha = (1f - brightness).coerceIn(0f, 0.72f)
    drawRect(color = Color.Black.copy(alpha = dimAlpha))
  }
}

private fun DrawScope.drawGlowOrb(center: Offset, radius: Float, color: Color) {
  drawCircle(
    brush =
      Brush.radialGradient(
        colors = listOf(color, color.copy(alpha = color.alpha * 0.35f), Color.Transparent),
        center = center,
        radius = radius.coerceAtLeast(1f),
      ),
    radius = radius.coerceAtLeast(1f),
    center = center,
  )
}

private fun DrawScope.drawFlowRibbon(
  w: Float,
  h: Float,
  angle: Float,
  topColor: Color,
  bottomColor: Color,
  offsetY: Float,
  amplitude: Float,
) {
  val y0 = h * offsetY
  val wave1 = sin(angle) * h * amplitude
  val wave2 = cos(angle * 0.8f) * h * amplitude
  val path =
    Path().apply {
      moveTo(0f, y0)
      cubicTo(w * 0.33f, y0 + wave1, w * 0.66f, y0 - wave2, w, y0 + wave1 * 0.4f)
      lineTo(w, h)
      lineTo(0f, h)
      close()
    }
  drawPath(
    path = path,
    brush = Brush.verticalGradient(colors = listOf(topColor, bottomColor), startY = y0 - h * amplitude, endY = h),
  )
}

private fun DrawScope.drawStarField(w: Float, h: Float, angle: Float, tint: Color) {
  for (i in 0..22) {
    val fx = ((i * 37 + 13) % 100) / 100f
    val fy = ((i * 53 + 7) % 100) / 100f
    val twinkle = 0.25f + 0.7f * ((sin(angle * 2f + i) + 1f) * 0.5f)
    val radius = (1.5f + (i % 3) * 1.3f) * (w / 400f).coerceAtLeast(0.8f)
    drawCircle(
      color = tint.copy(alpha = twinkle),
      radius = radius,
      center = Offset(w * fx, h * fy),
    )
  }
}
