package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chord.ChordEngine
import com.example.chord.ChordVoicing
import com.example.chord.NoteName
import com.example.ui.FretLabelMode
import com.example.ui.theme.InkBlack
import com.example.ui.theme.PaperCard
import com.example.ui.theme.PaperCream
import com.example.ui.theme.PencilFaint
import com.example.ui.theme.PencilLight
import com.example.ui.theme.PencilMedium
import com.example.ui.theme.RobotoMonoFontFamily
import kotlin.math.sin

/**
 * Interactive hand-drawn horizontal guitar fretboard diagram.
 * Top string = 1st string (high e), bottom string = 6th string (low E), matching player perspective.
 * Tapping any string line plucks that note via [onStringTap].
 */
@Composable
fun InteractiveFretboardCanvas(
  voicing: ChordVoicing,
  labelMode: FretLabelMode,
  showFullNeck: Boolean,
  activeStringIndex: Int?,
  onStringTap: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val textMeasurer = rememberTextMeasurer()

  val infiniteTransition = rememberInfiniteTransition(label = "string_vib")
  val vibPhase by infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = (2f * Math.PI).toFloat(),
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 110),
      repeatMode = RepeatMode.Restart,
    ),
    label = "vib_phase",
  )

  val startFret = if (showFullNeck) 1 else voicing.displayStartFret
  val fretCount = if (showFullNeck) 15 else {
    val maxFret = voicing.frets.filter { it > 0 }.maxOrNull() ?: 1
    maxOf(5, maxFret - startFret + 2)
  }

  val fretMarkers = setOf(3, 5, 7, 9, 12, 15)

  Canvas(
    modifier = modifier
      .fillMaxWidth()
      .height(if (showFullNeck) 220.dp else 235.dp)
      .pointerInput(voicing.id) {
        detectTapGestures { offset ->
          val topPad = 24.dp.toPx()
          val bottomPad = 26.dp.toPx()
          val neckHeight = (size.height - topPad - bottomPad).coerceAtLeast(1f)
          val stringSpacing = neckHeight / 5f
          // Visual row 0 is index 5 (high e), visual row 5 is index 0 (low E)
          val relY = offset.y - topPad
          val visualRow = ((relY + stringSpacing * 0.5f) / stringSpacing).toInt().coerceIn(0, 5)
          val stringIndex = 5 - visualRow
          onStringTap(stringIndex)
        }
      },
  ) {
    val leftMargin = 48.dp.toPx()
    val rightMargin = 16.dp.toPx()
    val topMargin = 24.dp.toPx()
    val bottomMargin = 28.dp.toPx()

    val neckWidth = (size.width - leftMargin - rightMargin).coerceAtLeast(10f)
    val neckHeight = (size.height - topMargin - bottomMargin).coerceAtLeast(10f)
    val fretWidth = neckWidth / fretCount.toFloat()
    val stringSpacing = neckHeight / 5f

    // Subtle paper grain / fretboard shading
    drawRect(
      color = PaperCard.copy(alpha = 0.7f),
      topLeft = Offset(leftMargin, topMargin),
      size = Size(neckWidth, neckHeight),
    )

    // Top and bottom hand-drawn neck edges
    drawLine(
      color = InkBlack,
      start = Offset(leftMargin - 3f, topMargin),
      end = Offset(leftMargin + neckWidth + 4f, topMargin),
      strokeWidth = 2.dp.toPx(),
      cap = StrokeCap.Round,
    )
    drawLine(
      color = InkBlack,
      start = Offset(leftMargin - 3f, topMargin + neckHeight),
      end = Offset(leftMargin + neckWidth + 4f, topMargin + neckHeight),
      strokeWidth = 2.dp.toPx(),
      cap = StrokeCap.Round,
    )

    // Fret wires + fret numbers + inlay dots
    for (f in 0..fretCount) {
      val x = leftMargin + f * fretWidth
      val isNut = (f == 0 && startFret == 1)

      if (isNut) {
        drawLine(
          color = InkBlack,
          start = Offset(x - 1.5.dp.toPx(), topMargin - 2f),
          end = Offset(x - 1.5.dp.toPx(), topMargin + neckHeight + 2f),
          strokeWidth = 3.2.dp.toPx(),
          cap = StrokeCap.Round,
        )
        drawLine(
          color = InkBlack,
          start = Offset(x + 2.dp.toPx(), topMargin - 1f),
          end = Offset(x + 2.dp.toPx(), topMargin + neckHeight + 1f),
          strokeWidth = 1.4.dp.toPx(),
          cap = StrokeCap.Round,
        )
      } else {
        drawLine(
          color = if (f == 0) InkBlack else PencilMedium.copy(alpha = 0.75f),
          start = Offset(x, topMargin - 2f),
          end = Offset(x + ((f % 3) - 1) * 0.4f, topMargin + neckHeight + 2f),
          strokeWidth = if (f == 0) 2.dp.toPx() else 1.25.dp.toPx(),
          cap = StrokeCap.Round,
        )
      }

      if (f < fretCount) {
        val fretNumber = startFret + f
        val centerX = x + fretWidth * 0.5f

        val numText = fretNumber.toString()
        val measured = textMeasurer.measure(
          text = numText,
          style = TextStyle(
            fontFamily = RobotoMonoFontFamily,
            fontWeight = if (fretNumber in fretMarkers) FontWeight.Bold else FontWeight.Normal,
            fontSize = if (showFullNeck) 10.sp else 12.sp,
            color = if (fretNumber in fretMarkers) InkBlack else PencilMedium,
          ),
        )
        drawText(
          textLayoutResult = measured,
          topLeft = Offset(centerX - measured.size.width / 2f, topMargin + neckHeight + 6.dp.toPx()),
        )

        if (fretNumber in fretMarkers) {
          val dotRadius = if (showFullNeck) 3.dp.toPx() else 4.dp.toPx()
          if (fretNumber == 12) {
            drawCircle(
              color = PencilLight,
              radius = dotRadius,
              center = Offset(centerX, topMargin + neckHeight * 0.3f),
            )
            drawCircle(
              color = PencilLight,
              radius = dotRadius,
              center = Offset(centerX, topMargin + neckHeight * 0.7f),
            )
          } else {
            drawCircle(
              color = PencilLight,
              radius = dotRadius,
              center = Offset(centerX, topMargin + neckHeight * 0.5f),
            )
          }
        }
      }
    }

    // Strings (visualRow 0 = stringIndex 5 (high e), visualRow 5 = stringIndex 0 (low E))
    for (visualRow in 0..5) {
      val stringIndex = 5 - visualRow
      val y = topMargin + visualRow * stringSpacing
      val isMuted = voicing.frets[stringIndex] < 0
      val isVibrating = activeStringIndex == stringIndex
      val baseThickness = (1.0f + (5 - stringIndex) * 0.32f).dp.toPx()

      val sLabel = ChordEngine.STRING_NAMES[stringIndex]
      val labelRes = textMeasurer.measure(
        text = sLabel,
        style = TextStyle(
          fontFamily = RobotoMonoFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 12.sp,
          color = if (isMuted) PencilLight else InkBlack,
        ),
      )
      drawText(
        textLayoutResult = labelRes,
        topLeft = Offset(4.dp.toPx(), y - labelRes.size.height / 2f),
      )

      val markerX = leftMargin - 16.dp.toPx()
      val fretVal = voicing.frets[stringIndex]
      if (fretVal < 0) {
        val r = 4.5.dp.toPx()
        drawLine(
          color = InkBlack,
          start = Offset(markerX - r, y - r),
          end = Offset(markerX + r, y + r),
          strokeWidth = 1.6.dp.toPx(),
          cap = StrokeCap.Round,
        )
        drawLine(
          color = InkBlack,
          start = Offset(markerX + r, y - r),
          end = Offset(markerX - r, y + r),
          strokeWidth = 1.6.dp.toPx(),
          cap = StrokeCap.Round,
        )
      } else if (fretVal == 0) {
        drawCircle(
          color = InkBlack,
          radius = 5.dp.toPx(),
          center = Offset(markerX, y),
          style = Stroke(width = 1.6.dp.toPx()),
        )
      }

      if (isVibrating && !isMuted) {
        val vibPath = Path()
        val steps = 36
        val amp = 3.2.dp.toPx()
        for (s in 0..steps) {
          val t = s / steps.toFloat()
          val px = leftMargin + t * neckWidth
          val wave = sin(t * Math.PI).toFloat() * sin(vibPhase) * amp
          if (s == 0) vibPath.moveTo(px, y + wave) else vibPath.lineTo(px, y + wave)
        }
        drawPath(
          path = vibPath,
          color = InkBlack,
          style = Stroke(width = baseThickness * 1.4f, cap = StrokeCap.Round),
        )
      } else {
        drawLine(
          color = if (isMuted) PencilLight.copy(alpha = 0.6f) else InkBlack.copy(alpha = 0.85f),
          start = Offset(leftMargin, y),
          end = Offset(leftMargin + neckWidth, y),
          strokeWidth = baseThickness,
        )
      }
    }

    // Draw Barre bars
    for (barre in voicing.barres) {
      val relFret = barre.fret - startFret
      if (relFret in 0 until fretCount) {
        val centerX = leftMargin + (relFret + 0.5f) * fretWidth
        val topRow = 5 - barre.toStringIndex
        val bottomRow = 5 - barre.fromStringIndex
        val yTop = topMargin + topRow * stringSpacing
        val yBottom = topMargin + bottomRow * stringSpacing
        val barWidth = if (showFullNeck) 14.dp.toPx() else 22.dp.toPx()

        drawRoundRect(
          color = InkBlack.copy(alpha = 0.16f),
          topLeft = Offset(centerX - barWidth / 2f, yTop - barWidth / 2f),
          size = Size(barWidth, (yBottom - yTop) + barWidth),
          cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f),
        )
        drawRoundRect(
          color = InkBlack,
          topLeft = Offset(centerX - barWidth / 2f, yTop - barWidth / 2f),
          size = Size(barWidth, (yBottom - yTop) + barWidth),
          cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f),
          style = Stroke(width = 1.6.dp.toPx()),
        )
      }
    }

    // Draw finger / note / interval dots on frets
    val dotRadius = if (showFullNeck) 8.5.dp.toPx() else 12.5.dp.toPx()
    for (stringIndex in 0..5) {
      val fret = voicing.frets[stringIndex]
      if (fret <= 0) continue
      val relFret = fret - startFret
      if (relFret !in 0 until fretCount) continue

      val visualRow = 5 - stringIndex
      val cx = leftMargin + (relFret + 0.5f) * fretWidth
      val cy = topMargin + visualRow * stringSpacing
      val isRoot = voicing.intervalTags[stringIndex] == "R"
      val isVibrating = activeStringIndex == stringIndex

      if (isVibrating) {
        drawCircle(
          color = InkBlack.copy(alpha = 0.35f),
          radius = dotRadius + 4.dp.toPx(),
          center = Offset(cx, cy),
          style = Stroke(width = 1.6.dp.toPx()),
        )
      }

      drawCircle(
        color = InkBlack,
        radius = dotRadius,
        center = Offset(cx, cy),
      )
      if (isRoot) {
        drawCircle(
          color = PaperCream,
          radius = dotRadius - 2.2.dp.toPx(),
          center = Offset(cx, cy),
          style = Stroke(width = 1.2.dp.toPx()),
        )
      }

      val labelText = when (labelMode) {
        FretLabelMode.FINGERS -> {
          val f = voicing.fingers[stringIndex]
          if (f > 0) f.toString() else ""
        }
        FretLabelMode.NOTES -> voicing.noteNames[stringIndex].orEmpty()
        FretLabelMode.INTERVALS -> voicing.intervalTags[stringIndex].orEmpty()
      }

      if (labelText.isNotEmpty()) {
        val measured = textMeasurer.measure(
          text = labelText,
          style = TextStyle(
            fontFamily = RobotoMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = when {
              showFullNeck -> 8.5.sp
              labelText.length >= 2 -> 10.sp
              else -> 11.5.sp
            },
            color = PaperCream,
          ),
        )
        drawText(
          textLayoutResult = measured,
          topLeft = Offset(cx - measured.size.width / 2f, cy - measured.size.height / 2f),
        )
      }
    }
  }
}

/**
 * Interactive dot-placement guitar fretboard for "Identify Chord" mode.
 * - Tap the left O/X zone of a string to toggle Open (0) / Muted (-1).
 * - Tap any fret cell to place a finger dot (or tap the same dot to remove it).
 */
@Composable
fun CustomFretboardInputCanvas(
  frets: List<Int>,
  startFret: Int,
  showFullNeck: Boolean,
  activeStringIndex: Int?,
  onFretCellTap: (stringIndex: Int, fret: Int) -> Unit,
  onOpenMuteTap: (stringIndex: Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val textMeasurer = rememberTextMeasurer()
  val fretCount = if (showFullNeck) 15 else 5
  val effectiveStart = if (showFullNeck) 1 else startFret
  val fretMarkers = setOf(3, 5, 7, 9, 12, 15)

  val infiniteTransition = rememberInfiniteTransition(label = "custom_string_vib")
  val vibPhase by infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = (2f * Math.PI).toFloat(),
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 110),
      repeatMode = RepeatMode.Restart,
    ),
    label = "custom_vib_phase",
  )

  Canvas(
    modifier = modifier
      .fillMaxWidth()
      .height(if (showFullNeck) 232.dp else 252.dp)
      .pointerInput(effectiveStart, fretCount, frets) {
        detectTapGestures { offset ->
          val leftMargin = 54.dp.toPx()
          val rightMargin = 14.dp.toPx()
          val topMargin = 24.dp.toPx()
          val bottomMargin = 28.dp.toPx()

          val neckWidth = (size.width - leftMargin - rightMargin).coerceAtLeast(10f)
          val neckHeight = (size.height - topMargin - bottomMargin).coerceAtLeast(10f)
          val stringSpacing = neckHeight / 5f
          val fretWidth = neckWidth / fretCount.toFloat()

          val relY = offset.y - topMargin
          val visualRow = ((relY + stringSpacing * 0.5f) / stringSpacing).toInt().coerceIn(0, 5)
          val stringIndex = 5 - visualRow

          if (offset.x < leftMargin) {
            onOpenMuteTap(stringIndex)
          } else {
            val fretOffset = ((offset.x - leftMargin) / fretWidth).toInt().coerceIn(0, fretCount - 1)
            val tappedFret = effectiveStart + fretOffset
            onFretCellTap(stringIndex, tappedFret)
          }
        }
      },
  ) {
    val leftMargin = 54.dp.toPx()
    val rightMargin = 14.dp.toPx()
    val topMargin = 24.dp.toPx()
    val bottomMargin = 28.dp.toPx()

    val neckWidth = (size.width - leftMargin - rightMargin).coerceAtLeast(10f)
    val neckHeight = (size.height - topMargin - bottomMargin).coerceAtLeast(10f)
    val fretWidth = neckWidth / fretCount.toFloat()
    val stringSpacing = neckHeight / 5f

    // Subtle paper fretboard shading
    drawRect(
      color = PaperCard.copy(alpha = 0.75f),
      topLeft = Offset(leftMargin, topMargin),
      size = Size(neckWidth, neckHeight),
    )

    // Faint dotted target hints inside cells so user immediately sees tappable fret grid
    if (!showFullNeck) {
      for (visualRow in 0..5) {
        val y = topMargin + visualRow * stringSpacing
        for (f in 0 until fretCount) {
          val cx = leftMargin + (f + 0.5f) * fretWidth
          drawCircle(
            color = PencilFaint,
            radius = 3.2.dp.toPx(),
            center = Offset(cx, y),
          )
        }
      }
    }

    // Neck top & bottom ink borders
    drawLine(
      color = InkBlack,
      start = Offset(leftMargin - 3f, topMargin),
      end = Offset(leftMargin + neckWidth + 4f, topMargin),
      strokeWidth = 2.dp.toPx(),
      cap = StrokeCap.Round,
    )
    drawLine(
      color = InkBlack,
      start = Offset(leftMargin - 3f, topMargin + neckHeight),
      end = Offset(leftMargin + neckWidth + 4f, topMargin + neckHeight),
      strokeWidth = 2.dp.toPx(),
      cap = StrokeCap.Round,
    )

    // Fret wires + numbers + inlay markers
    for (f in 0..fretCount) {
      val x = leftMargin + f * fretWidth
      val isNut = (f == 0 && effectiveStart == 1)

      if (isNut) {
        drawLine(
          color = InkBlack,
          start = Offset(x - 1.5.dp.toPx(), topMargin - 2f),
          end = Offset(x - 1.5.dp.toPx(), topMargin + neckHeight + 2f),
          strokeWidth = 3.2.dp.toPx(),
          cap = StrokeCap.Round,
        )
        drawLine(
          color = InkBlack,
          start = Offset(x + 2.dp.toPx(), topMargin - 1f),
          end = Offset(x + 2.dp.toPx(), topMargin + neckHeight + 1f),
          strokeWidth = 1.4.dp.toPx(),
          cap = StrokeCap.Round,
        )
      } else {
        drawLine(
          color = if (f == 0) InkBlack else PencilMedium.copy(alpha = 0.75f),
          start = Offset(x, topMargin - 2f),
          end = Offset(x + ((f % 3) - 1) * 0.4f, topMargin + neckHeight + 2f),
          strokeWidth = if (f == 0) 2.dp.toPx() else 1.25.dp.toPx(),
          cap = StrokeCap.Round,
        )
      }

      if (f < fretCount) {
        val fretNumber = effectiveStart + f
        val centerX = x + fretWidth * 0.5f

        val measured = textMeasurer.measure(
          text = fretNumber.toString(),
          style = TextStyle(
            fontFamily = RobotoMonoFontFamily,
            fontWeight = if (fretNumber in fretMarkers) FontWeight.Bold else FontWeight.Normal,
            fontSize = if (showFullNeck) 10.sp else 12.sp,
            color = if (fretNumber in fretMarkers) InkBlack else PencilMedium,
          ),
        )
        drawText(
          textLayoutResult = measured,
          topLeft = Offset(centerX - measured.size.width / 2f, topMargin + neckHeight + 6.dp.toPx()),
        )

        if (fretNumber in fretMarkers) {
          val dotRadius = if (showFullNeck) 2.5.dp.toPx() else 3.8.dp.toPx()
          if (fretNumber == 12) {
            drawCircle(PencilLight, dotRadius, Offset(centerX, topMargin + neckHeight * 0.3f))
            drawCircle(PencilLight, dotRadius, Offset(centerX, topMargin + neckHeight * 0.7f))
          } else {
            drawCircle(PencilLight, dotRadius, Offset(centerX, topMargin + neckHeight * 0.5f))
          }
        }
      }
    }

    // Strings + left O/X interactive buttons
    for (visualRow in 0..5) {
      val stringIndex = 5 - visualRow
      val y = topMargin + visualRow * stringSpacing
      val fretVal = frets[stringIndex]
      val isMuted = fretVal < 0
      val isVibrating = activeStringIndex == stringIndex
      val baseThickness = (1.0f + (5 - stringIndex) * 0.32f).dp.toPx()

      // String name on far left
      val sLabel = ChordEngine.STRING_NAMES[stringIndex]
      val labelRes = textMeasurer.measure(
        text = sLabel,
        style = TextStyle(
          fontFamily = RobotoMonoFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 12.sp,
          color = if (isMuted) PencilLight else InkBlack,
        ),
      )
      drawText(
        textLayoutResult = labelRes,
        topLeft = Offset(2.dp.toPx(), y - labelRes.size.height / 2f),
      )

      // Tappable O / X box on left of nut
      val markerX = leftMargin - 19.dp.toPx()
      drawRoundRect(
        color = if (fretVal == 0) InkBlack else PaperCream,
        topLeft = Offset(markerX - 10.dp.toPx(), y - 10.dp.toPx()),
        size = Size(20.dp.toPx(), 20.dp.toPx()),
        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
      )
      drawRoundRect(
        color = InkBlack,
        topLeft = Offset(markerX - 10.dp.toPx(), y - 10.dp.toPx()),
        size = Size(20.dp.toPx(), 20.dp.toPx()),
        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
        style = Stroke(width = 1.2.dp.toPx()),
      )

      if (fretVal < 0) {
        val r = 4.dp.toPx()
        drawLine(InkBlack, Offset(markerX - r, y - r), Offset(markerX + r, y + r), 1.5.dp.toPx(), StrokeCap.Round)
        drawLine(InkBlack, Offset(markerX + r, y - r), Offset(markerX - r, y + r), 1.5.dp.toPx(), StrokeCap.Round)
      } else if (fretVal == 0) {
        drawCircle(
          color = PaperCream,
          radius = 4.5.dp.toPx(),
          center = Offset(markerX, y),
          style = Stroke(width = 1.6.dp.toPx()),
        )
      } else {
        // Fretted indicator arrow / dot
        drawCircle(
          color = InkBlack,
          radius = 2.5.dp.toPx(),
          center = Offset(markerX, y),
        )
      }

      // Draw string wire
      if (isVibrating && !isMuted) {
        val vibPath = Path()
        val steps = 36
        val amp = 3.2.dp.toPx()
        for (s in 0..steps) {
          val t = s / steps.toFloat()
          val px = leftMargin + t * neckWidth
          val wave = sin(t * Math.PI).toFloat() * sin(vibPhase) * amp
          if (s == 0) vibPath.moveTo(px, y + wave) else vibPath.lineTo(px, y + wave)
        }
        drawPath(
          path = vibPath,
          color = InkBlack,
          style = Stroke(width = baseThickness * 1.4f, cap = StrokeCap.Round),
        )
      } else {
        drawLine(
          color = if (isMuted) PencilLight.copy(alpha = 0.6f) else InkBlack.copy(alpha = 0.85f),
          start = Offset(leftMargin, y),
          end = Offset(leftMargin + neckWidth, y),
          strokeWidth = baseThickness,
        )
      }
    }

    // Draw placed dots with exact note names inside!
    val dotRadius = if (showFullNeck) 8.5.dp.toPx() else 13.5.dp.toPx()
    for (stringIndex in 0..5) {
      val fret = frets[stringIndex]
      if (fret <= 0) continue
      val relFret = fret - effectiveStart
      if (relFret !in 0 until fretCount) continue

      val visualRow = 5 - stringIndex
      val cx = leftMargin + (relFret + 0.5f) * fretWidth
      val cy = topMargin + visualRow * stringSpacing
      val midi = ChordEngine.STANDARD_TUNING_MIDI[stringIndex] + fret
      val noteName = NoteName.fromPitchClass(midi % 12).preferredLabel
      val isVibrating = activeStringIndex == stringIndex

      if (isVibrating) {
        drawCircle(
          color = InkBlack.copy(alpha = 0.35f),
          radius = dotRadius + 4.dp.toPx(),
          center = Offset(cx, cy),
          style = Stroke(width = 1.6.dp.toPx()),
        )
      }

      drawCircle(
        color = InkBlack,
        radius = dotRadius,
        center = Offset(cx, cy),
      )

      val measured = textMeasurer.measure(
        text = noteName,
        style = TextStyle(
          fontFamily = RobotoMonoFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = if (showFullNeck) 8.sp else if (noteName.length >= 2) 10.sp else 11.5.sp,
          color = PaperCream,
        ),
      )
      drawText(
        textLayoutResult = measured,
        topLeft = Offset(cx - measured.size.width / 2f, cy - measured.size.height / 2f),
      )
    }
  }
}

/**
 * Compact hand-drawn vertical chord diagram thumbnail for each position card.
 */
@Composable
fun MiniChordDiagram(
  voicing: ChordVoicing,
  selected: Boolean,
  modifier: Modifier = Modifier,
  width: androidx.compose.ui.unit.Dp = 76.dp,
  height: androidx.compose.ui.unit.Dp = 84.dp,
) {
  val textMeasurer = rememberTextMeasurer()
  val startFret = voicing.displayStartFret
  val fretsToShow = 4
  val isCompact = width < 68.dp

  Canvas(
    modifier = modifier.size(width = width, height = height),
  ) {
    val left = if (isCompact) 13.dp.toPx() else 18.dp.toPx()
    val right = if (isCompact) 5.dp.toPx() else 6.dp.toPx()
    val top = if (isCompact) 13.dp.toPx() else 16.dp.toPx()
    val bottom = if (isCompact) 5.dp.toPx() else 8.dp.toPx()

    val gridW = (size.width - left - right).coerceAtLeast(10f)
    val gridH = (size.height - top - bottom).coerceAtLeast(10f)
    val stringStep = gridW / 5f
    val fretStep = gridH / fretsToShow
    val dotRadius = (minOf(stringStep, fretStep) * 0.34f).coerceIn(2.2.dp.toPx(), 3.5.dp.toPx())

    val ink = if (selected) PaperCream else InkBlack
    val mutedInk = if (selected) PaperCream.copy(alpha = 0.55f) else PencilMedium

    if (startFret > 1) {
      val frRes = textMeasurer.measure(
        text = "$startFret",
        style = TextStyle(
          fontFamily = RobotoMonoFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = if (isCompact) 8.5.sp else 9.5.sp,
          color = ink,
        ),
      )
      drawText(
        textLayoutResult = frRes,
        topLeft = Offset(1.5.dp.toPx(), top + fretStep * 0.5f - frRes.size.height / 2f),
      )
    }

    for (f in 0..fretsToShow) {
      val y = top + f * fretStep
      val isNut = f == 0 && startFret == 1
      drawLine(
        color = if (f == 0) ink else mutedInk,
        start = Offset(left, y),
        end = Offset(left + gridW, y),
        strokeWidth = if (isNut) 2.3.dp.toPx() else 0.9.dp.toPx(),
      )
    }

    for (s in 0..5) {
      val x = left + s * stringStep
      drawLine(
        color = mutedInk,
        start = Offset(x, top),
        end = Offset(x, top + gridH),
        strokeWidth = 0.9.dp.toPx(),
      )

      val fret = voicing.frets[s]
      val markerOffset = if (isCompact) 5.5.dp.toPx() else 7.dp.toPx()
      if (fret < 0) {
        val r = if (isCompact) 1.8.dp.toPx() else 2.2.dp.toPx()
        val cy = top - markerOffset
        drawLine(ink, Offset(x - r, cy - r), Offset(x + r, cy + r), strokeWidth = 1.1.dp.toPx())
        drawLine(ink, Offset(x + r, cy - r), Offset(x - r, cy + r), strokeWidth = 1.1.dp.toPx())
      } else if (fret == 0) {
        drawCircle(
          color = ink,
          radius = if (isCompact) 2.0.dp.toPx() else 2.5.dp.toPx(),
          center = Offset(x, top - markerOffset),
          style = Stroke(width = 1.1.dp.toPx()),
        )
      } else {
        val rel = fret - startFret
        if (rel in 0 until fretsToShow) {
          val cy = top + (rel + 0.5f) * fretStep
          drawCircle(
            color = ink,
            radius = dotRadius,
            center = Offset(x, cy),
          )
        }
      }
    }

    for (barre in voicing.barres) {
      val rel = barre.fret - startFret
      if (rel in 0 until fretsToShow) {
        val cy = top + (rel + 0.5f) * fretStep
        val x1 = left + barre.fromStringIndex * stringStep
        val x2 = left + barre.toStringIndex * stringStep
        drawLine(
          color = ink,
          start = Offset(x1, cy),
          end = Offset(x2, cy),
          strokeWidth = dotRadius * 1.75f,
          cap = StrokeCap.Round,
        )
      }
    }
  }
}
