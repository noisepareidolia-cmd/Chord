package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.InkBlack
import com.example.ui.theme.PaperCard
import com.example.ui.theme.PaperCream
import com.example.ui.theme.PaperSurface
import com.example.ui.theme.PencilLight
import com.example.ui.theme.PencilMedium
import com.example.ui.theme.RuleLine

/**
 * Draws a notebook-paper background with warm cream base and subtle horizontal ruled lines,
 * matching the hand-drawn notebook aesthetic.
 */
@Composable
fun NotebookPaperBackground(
  modifier: Modifier = Modifier,
  content: @Composable BoxScope.() -> Unit,
) {
  Box(
    modifier = modifier
      .fillMaxSize()
      .drawBehind {
        drawRect(PaperCream)
        val lineSpacing = 28.dp.toPx()
        var y = lineSpacing
        val strokeWidth = 1.dp.toPx()
        while (y < size.height) {
          drawLine(
            color = RuleLine,
            start = Offset(0f, y),
            end = Offset(size.width, y),
            strokeWidth = strokeWidth,
          )
          y += lineSpacing
        }
      },
    content = content,
  )
}

/**
 * Modifier that renders a hand-drawn ink & pencil box border with subtle corner overshoots
 * and double-pass graphite stroke.
 */
fun Modifier.sketchBorder(
  fillColor: Color = PaperCard,
  strokeColor: Color = InkBlack,
  secondaryStrokeColor: Color = PencilMedium.copy(alpha = 0.45f),
  strokeWidth: Dp = 1.5.dp,
  overshoot: Dp = 2.5.dp,
  seed: Int = 1,
  hatched: Boolean = false,
): Modifier = this.drawBehind {
  drawSketchBox(
    fillColor = fillColor,
    strokeColor = strokeColor,
    secondaryStrokeColor = secondaryStrokeColor,
    strokeWidthPx = strokeWidth.toPx(),
    overshootPx = overshoot.toPx(),
    seed = seed,
    hatched = hatched,
  )
}

fun DrawScope.drawSketchBox(
  fillColor: Color,
  strokeColor: Color,
  secondaryStrokeColor: Color,
  strokeWidthPx: Float,
  overshootPx: Float,
  seed: Int,
  hatched: Boolean,
) {
  val w = size.width
  val h = size.height
  if (w <= 0f || h <= 0f) return

  // Fill rectangle
  drawRect(color = fillColor)

  // Optional diagonal pencil hatching texture (like sketched drum pads)
  if (hatched) {
    val step = 6.dp.toPx()
    var x = -h
    while (x < w + h) {
      val sx = x.coerceIn(0f, w)
      val sy = if (x < 0f) -x else 0f
      val ex = (x + h).coerceIn(0f, w)
      val ey = if (x + h > w) w - x else h
      if (ey > sy && ex >= sx) {
        drawLine(
          color = strokeColor.copy(alpha = 0.14f),
          start = Offset(sx, sy),
          end = Offset(ex, ey),
          strokeWidth = 0.9.dp.toPx(),
        )
      }
      x += step
    }
  }

  val j1 = ((seed * 13) % 5 - 2) * 0.45f
  val j2 = ((seed * 29) % 5 - 2) * 0.45f

  // Secondary faint pencil pass (gives authentic sketchy double-line feel)
  drawLine(
    color = secondaryStrokeColor,
    start = Offset(-overshootPx * 0.4f, 1.3f + j1),
    end = Offset(w + overshootPx * 0.5f, 0.9f - j2),
    strokeWidth = strokeWidthPx * 0.65f,
    cap = StrokeCap.Round,
  )
  drawLine(
    color = secondaryStrokeColor,
    start = Offset(w - 1.1f + j2, -overshootPx * 0.4f),
    end = Offset(w - 0.8f - j1, h + overshootPx * 0.4f),
    strokeWidth = strokeWidthPx * 0.65f,
    cap = StrokeCap.Round,
  )
  drawLine(
    color = secondaryStrokeColor,
    start = Offset(-overshootPx * 0.5f, h - 1.1f - j2),
    end = Offset(w + overshootPx * 0.4f, h - 0.8f + j1),
    strokeWidth = strokeWidthPx * 0.65f,
    cap = StrokeCap.Round,
  )
  drawLine(
    color = secondaryStrokeColor,
    start = Offset(1.0f - j1, -overshootPx * 0.4f),
    end = Offset(1.4f + j2, h + overshootPx * 0.5f),
    strokeWidth = strokeWidthPx * 0.65f,
    cap = StrokeCap.Round,
  )

  // Primary ink lines with tiny hand-drawn overshoots at corners
  // Top
  drawLine(
    color = strokeColor,
    start = Offset(-overshootPx, 0f),
    end = Offset(w + overshootPx * 0.85f, j1 * 0.35f),
    strokeWidth = strokeWidthPx,
    cap = StrokeCap.Round,
  )
  // Bottom
  drawLine(
    color = strokeColor,
    start = Offset(-overshootPx * 0.8f, h + j2 * 0.35f),
    end = Offset(w + overshootPx, h),
    strokeWidth = strokeWidthPx,
    cap = StrokeCap.Round,
  )
  // Left
  drawLine(
    color = strokeColor,
    start = Offset(0f, -overshootPx * 0.85f),
    end = Offset(j2 * 0.35f, h + overshootPx),
    strokeWidth = strokeWidthPx,
    cap = StrokeCap.Round,
  )
  // Right
  drawLine(
    color = strokeColor,
    start = Offset(w + j1 * 0.35f, -overshootPx),
    end = Offset(w, h + overshootPx * 0.85f),
    strokeWidth = strokeWidthPx,
    cap = StrokeCap.Round,
  )
}

@Composable
fun SketchBoxCard(
  modifier: Modifier = Modifier,
  fillColor: Color = PaperCard,
  seed: Int = 1,
  hatched: Boolean = false,
  contentPadding: PaddingValues = PaddingValues(12.dp),
  content: @Composable BoxScope.() -> Unit,
) {
  Box(
    modifier = modifier
      .sketchBorder(
        fillColor = fillColor,
        seed = seed,
        hatched = hatched,
      )
      .padding(contentPadding),
    content = content,
  )
}

@Composable
fun SketchActionButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  filled: Boolean = true,
  hatched: Boolean = false,
  seed: Int = 3,
  testTag: String? = null,
  leadingContent: (@Composable () -> Unit)? = null,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val bg = if (filled) InkBlack else PaperCard
  val fg = if (filled) PaperCream else InkBlack

  Box(
    modifier = modifier
      .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
      .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
      .sketchBorder(
        fillColor = bg,
        strokeColor = InkBlack,
        seed = seed,
        hatched = hatched && !filled,
      )
      .clickable(
        interactionSource = interactionSource,
        indication = ripple(color = if (filled) PaperCream else InkBlack),
        role = Role.Button,
        onClick = onClick,
      )
      .padding(horizontal = 10.dp, vertical = 10.dp),
    contentAlignment = Alignment.Center,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      leadingContent?.invoke()
      Text(
        text = text,
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = fg,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
fun SketchChip(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  subtitle: String? = null,
  seed: Int = 2,
  minHeight: Dp = 44.dp,
  testTag: String? = null,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val bg = if (selected) InkBlack else PaperCard
  val fg = if (selected) PaperCream else InkBlack
  val subFg = if (selected) PaperCream.copy(alpha = 0.78f) else PencilMedium

  Box(
    modifier = modifier
      .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
      .defaultMinSize(minWidth = 48.dp, minHeight = minHeight)
      .sketchBorder(
        fillColor = bg,
        strokeColor = InkBlack,
        secondaryStrokeColor = if (selected) InkBlack.copy(alpha = 0.45f) else PencilLight,
        strokeWidth = if (selected) 1.7.dp else 1.25.dp,
        overshoot = 2.dp,
        seed = seed,
      )
      .clickable(
        interactionSource = interactionSource,
        indication = ripple(color = if (selected) PaperCream else InkBlack),
        role = Role.Button,
        onClick = onClick,
      )
      .padding(horizontal = 8.dp, vertical = 7.dp),
    contentAlignment = Alignment.Center,
  ) {
    if (subtitle == null) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        color = fg,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    } else {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
      ) {
        Text(
          text = label,
          style = MaterialTheme.typography.labelLarge,
          color = fg,
          maxLines = 1,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.labelSmall,
          color = subFg,
          maxLines = 1,
        )
      }
    }
  }
}

/**
 * Hand-drawn pencil divider line with subtle organic double-stroke.
 */
@Composable
fun SketchDivider(
  modifier: Modifier = Modifier,
  color: Color = InkBlack.copy(alpha = 0.65f),
) {
  Canvas(
    modifier = modifier
      .clipToBounds()
  ) {
    val y = size.height / 2f
    val path = Path().apply {
      moveTo(0f, y)
      lineTo(size.width * 0.35f, y - 0.6f)
      lineTo(size.width * 0.7f, y + 0.5f)
      lineTo(size.width, y - 0.2f)
    }
    drawPath(
      path = path,
      color = color,
      style = Stroke(width = 1.1.dp.toPx(), cap = StrokeCap.Round),
    )
  }
}
