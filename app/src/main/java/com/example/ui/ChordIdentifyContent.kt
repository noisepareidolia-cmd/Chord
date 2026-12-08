package com.example.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Backspace
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chord.AppLanguage
import com.example.chord.ChordMatch
import com.example.chord.StrumMode
import com.example.ui.components.CustomFretboardInputCanvas
import com.example.ui.components.SketchActionButton
import com.example.ui.components.SketchBoxCard
import com.example.ui.components.SketchChip
import com.example.ui.components.SketchDivider
import com.example.ui.components.sketchBorder
import com.example.ui.theme.CaveatFontFamily
import com.example.ui.theme.InkBlack
import com.example.ui.theme.PaperCard
import com.example.ui.theme.PaperCream
import com.example.ui.theme.PaperSurface
import com.example.ui.theme.PencilLight
import com.example.ui.theme.PencilMedium
import kotlin.math.roundToInt

@Composable
fun DetectedChordResultCard(
  state: ChordUiState,
  isPlaying: Boolean,
  onPlayClick: () -> Unit,
  onStrumModeChange: (StrumMode) -> Unit,
  onStrumSpeedChange: (Int) -> Unit,
  onOpenInAtlas: (ChordMatch) -> Unit,
) {
  val isUk = state.language == AppLanguage.UA
  val topMatch = state.detectedChords.firstOrNull()
  val activeNotes = state.customNoteNames.filterNotNull().distinct()

  SketchBoxCard(
    fillColor = PaperCard,
    seed = 301,
    contentPadding = PaddingValues(12.dp),
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          if (topMatch != null) {
            Row(
              verticalAlignment = Alignment.Bottom,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text(
                text = topMatch.symbol,
                style = MaterialTheme.typography.displayLarge.copy(
                  fontFamily = CaveatFontFamily,
                  fontSize = 42.sp,
                  lineHeight = 42.sp,
                ),
                color = InkBlack,
                modifier = Modifier.testTag("detected_chord_symbol"),
              )
              Text(
                text = if (isUk) topMatch.nameUk else topMatch.nameEn,
                style = MaterialTheme.typography.titleMedium,
                color = PencilMedium,
                modifier = Modifier.padding(bottom = 5.dp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }

            val notesLine = activeNotes.joinToString(" • ")
            Text(
              text = if (isUk) {
                "Ноти: $notesLine  (${topMatch.formula})"
              } else {
                "Notes: $notesLine  (${topMatch.formula})"
              },
              style = MaterialTheme.typography.labelMedium,
              color = InkBlack.copy(alpha = 0.85f),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )

            if (topMatch.missingIntervals.isNotEmpty() || topMatch.extraNotes.isNotEmpty()) {
              val hintText = buildString {
                if (topMatch.missingIntervals.isNotEmpty()) {
                  append(if (isUk) "без ступеня: " else "missing: ")
                  append(topMatch.missingIntervals.joinToString(", "))
                }
                if (topMatch.extraNotes.isNotEmpty()) {
                  if (isNotEmpty()) append(" • ")
                  append(if (isUk) "додатково: " else "extra: ")
                  append(topMatch.extraNotes.joinToString(", ") { it.preferredLabel })
                }
              }
              Text(
                text = hintText,
                style = MaterialTheme.typography.labelSmall,
                color = PencilMedium,
              )
            }
          } else {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text(
                text = "?",
                style = MaterialTheme.typography.displayLarge.copy(
                  fontFamily = CaveatFontFamily,
                  fontSize = 40.sp,
                ),
                color = PencilMedium,
              )
              Column {
                Text(
                  text = if (isUk) "Постав точки на грифі" else "Place dots on the neck",
                  style = MaterialTheme.typography.titleMedium,
                  color = InkBlack,
                )
                Text(
                  text = if (isUk) {
                    "Натискай лади або відкривай струни (O)"
                  } else {
                    "Tap frets or open strings (O) to identify"
                  },
                  style = MaterialTheme.typography.bodyMedium,
                  color = PencilMedium,
                )
              }
            }
          }
        }

        Column(
          horizontalAlignment = Alignment.End,
          modifier = Modifier.width(122.dp),
        ) {
          Text(
            text = if (isUk) "Бій ${state.strumSpeedMs} мс" else "Strum ${state.strumSpeedMs}ms",
            style = MaterialTheme.typography.labelSmall,
            color = PencilMedium,
          )
          Slider(
            value = state.strumSpeedMs.toFloat(),
            onValueChange = { onStrumSpeedChange(it.roundToInt()) },
            valueRange = 18f..75f,
            modifier = Modifier
              .height(28.dp)
              .testTag("identify_strum_slider"),
            colors = SliderDefaults.colors(
              thumbColor = InkBlack,
              activeTrackColor = InkBlack,
              inactiveTrackColor = PencilLight,
            ),
          )
        }
      }

      // Play & Open in Atlas buttons
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        SketchActionButton(
          text = when {
            isPlaying && isUk -> "Стоп"
            isPlaying -> "Stop"
            isUk -> "Слухати"
            else -> "Play"
          },
          onClick = onPlayClick,
          filled = true,
          seed = 310,
          testTag = "identify_play_button",
          modifier = Modifier.weight(1.15f),
          leadingContent = {
            Icon(
              imageVector = if (isPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
              contentDescription = null,
              tint = PaperCream,
              modifier = Modifier.size(20.dp),
            )
          },
        )

        if (topMatch != null && topMatch.matchedQuality != null) {
          SketchActionButton(
            text = if (isUk) "В Атлас" else "In Atlas",
            onClick = { onOpenInAtlas(topMatch) },
            filled = false,
            hatched = true,
            seed = 312,
            testTag = "open_detected_in_atlas_button",
            modifier = Modifier.weight(1f),
            leadingContent = {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                tint = InkBlack,
                modifier = Modifier.size(18.dp),
              )
            },
          )
        }
      }

      // 3-way strum selector
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        SketchChip(
          label = if (isUk) "↓ Вниз" else "↓ Down",
          selected = state.strumMode == StrumMode.DOWN,
          onClick = { onStrumModeChange(StrumMode.DOWN) },
          modifier = Modifier.weight(1f),
          seed = 321,
        )
        SketchChip(
          label = if (isUk) "↑ Вгору" else "↑ Up",
          selected = state.strumMode == StrumMode.UP,
          onClick = { onStrumModeChange(StrumMode.UP) },
          modifier = Modifier.weight(1f),
          seed = 322,
        )
        SketchChip(
          label = if (isUk) "♪ Перебір" else "♪ Arpeggio",
          selected = state.strumMode == StrumMode.ARPEGGIO,
          onClick = { onStrumModeChange(StrumMode.ARPEGGIO) },
          modifier = Modifier.weight(1f),
          seed = 323,
        )
      }
    }
  }
}

@Composable
fun CustomFretboardBuilderCard(
  state: ChordUiState,
  activeStringIndex: Int?,
  onFretCellTap: (Int, Int) -> Unit,
  onOpenMuteTap: (Int) -> Unit,
  onShiftFretWindow: (Int) -> Unit,
  onToggleFullNeck: () -> Unit,
  onClearAll: () -> Unit,
  onAllOpen: () -> Unit,
  onCopyFromAtlas: () -> Unit,
) {
  val isUk = state.language == AppLanguage.UA
  val endFret = (state.customStartFret + 4).coerceAtMost(15)

  SketchBoxCard(
    fillColor = PaperCard,
    seed = 340,
    contentPadding = PaddingValues(12.dp),
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = if (isUk) "Конструктор на грифі" else "Fretboard Input",
            style = MaterialTheme.typography.titleMedium,
            color = InkBlack,
          )
          val tabLine = state.customFrets.joinToString(" ") { if (it < 0) "X" else it.toString() }
          Text(
            text = if (isUk) "Таб (6→1): $tabLine" else "Tab (6→1): $tabLine",
            style = MaterialTheme.typography.labelSmall,
            color = PencilMedium,
          )
        }

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          if (!state.customShowFullNeck) {
            Box(
              modifier = Modifier
                .testTag("fret_window_prev")
                .size(36.dp)
                .sketchBorder(fillColor = PaperSurface, strokeWidth = 1.2.dp, seed = 341)
                .clickable(enabled = state.customStartFret > 1) { onShiftFretWindow(-1) },
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.ChevronLeft,
                contentDescription = "Prev fret",
                tint = if (state.customStartFret > 1) InkBlack else PencilLight,
                modifier = Modifier.size(20.dp),
              )
            }

            Text(
              text = if (isUk) "${state.customStartFret}–$endFret" else "Fr ${state.customStartFret}–$endFret",
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
              color = InkBlack,
            )

            Box(
              modifier = Modifier
                .testTag("fret_window_next")
                .size(36.dp)
                .sketchBorder(fillColor = PaperSurface, strokeWidth = 1.2.dp, seed = 342)
                .clickable(enabled = state.customStartFret < 11) { onShiftFretWindow(1) },
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = "Next fret",
                tint = if (state.customStartFret < 11) InkBlack else PencilLight,
                modifier = Modifier.size(20.dp),
              )
            }
          }

          SketchChip(
            label = if (state.customShowFullNeck) {
              if (isUk) "5 ладів" else "Zoom 5"
            } else {
              if (isUk) "Усі 15" else "All 15"
            },
            selected = state.customShowFullNeck,
            onClick = onToggleFullNeck,
            minHeight = 36.dp,
            seed = 343,
            testTag = "custom_full_neck_toggle",
          )
        }
      }

      SketchDivider(
        modifier = Modifier
          .fillMaxWidth()
          .height(4.dp),
      )

      CustomFretboardInputCanvas(
        frets = state.customFrets,
        startFret = state.customStartFret,
        showFullNeck = state.customShowFullNeck,
        activeStringIndex = activeStringIndex,
        onFretCellTap = onFretCellTap,
        onOpenMuteTap = onOpenMuteTap,
        modifier = Modifier.testTag("custom_fretboard_canvas"),
      )

      Text(
        text = if (isUk) {
          "Торкнись ладу — поставити/зняти точку • Квадрат зліва: O (відкр.) / X (глуш.)"
        } else {
          "Tap any fret to toggle dot • Left square: O (open) / X (mute)"
        },
        style = MaterialTheme.typography.labelSmall,
        color = PencilMedium,
      )

      // Quick helper actions
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        QuickUtilityButton(
          label = if (isUk) "Очистити (X)" else "Clear (X)",
          onClick = onClearAll,
          icon = Icons.Rounded.Backspace,
          testTag = "custom_clear_button",
          modifier = Modifier.weight(1f),
          seed = 351,
        )
        QuickUtilityButton(
          label = if (isUk) "Відкриті (O)" else "Open (O)",
          onClick = onAllOpen,
          icon = Icons.Rounded.MusicNote,
          testTag = "custom_open_all_button",
          modifier = Modifier.weight(1f),
          seed = 352,
        )
        QuickUtilityButton(
          label = if (isUk) "З Атласу" else "From Atlas",
          onClick = onCopyFromAtlas,
          icon = Icons.Rounded.ContentCopy,
          testTag = "custom_copy_atlas_button",
          modifier = Modifier.weight(1f),
          seed = 353,
        )
      }
    }
  }
}

@Composable
private fun QuickUtilityButton(
  label: String,
  onClick: () -> Unit,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  testTag: String,
  modifier: Modifier = Modifier,
  seed: Int,
) {
  Row(
    modifier = modifier
      .testTag(testTag)
      .defaultMinSize(minHeight = 44.dp)
      .sketchBorder(fillColor = PaperSurface, strokeWidth = 1.25.dp, seed = seed)
      .clickable(role = Role.Button, onClick = onClick)
      .padding(horizontal = 8.dp, vertical = 6.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = InkBlack,
      modifier = Modifier.size(15.dp),
    )
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
      color = InkBlack,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
fun AlternativeMatchesCard(
  state: ChordUiState,
  onOpenInAtlas: (ChordMatch) -> Unit,
) {
  val isUk = state.language == AppLanguage.UA
  val matches = state.detectedChords
  if (matches.isEmpty()) return

  SketchBoxCard(
    fillColor = PaperCard,
    seed = 370,
    contentPadding = PaddingValues(12.dp),
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Text(
        text = if (isUk) {
          "Можливі варіанти назви (${matches.size})"
        } else {
          "Possible Chord Names (${matches.size})"
        },
        style = MaterialTheme.typography.titleMedium,
        color = InkBlack,
      )

      matches.forEachIndexed { idx, match ->
        val isPrimary = idx == 0
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .testTag("detected_match_$idx")
            .sketchBorder(
              fillColor = if (isPrimary) InkBlack else PaperCream,
              strokeWidth = if (isPrimary) 1.6.dp else 1.2.dp,
              seed = 380 + idx,
            )
            .clickable(enabled = match.matchedQuality != null) {
              onOpenInAtlas(match)
            }
            .padding(horizontal = 10.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text(
                text = match.symbol,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = if (isPrimary) PaperCream else InkBlack,
              )
              Text(
                text = if (isUk) match.nameUk else match.nameEn,
                style = MaterialTheme.typography.bodyMedium,
                color = if (isPrimary) PaperCream.copy(alpha = 0.85f) else PencilMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            Text(
              text = match.formula,
              style = MaterialTheme.typography.labelSmall,
              color = if (isPrimary) PaperCream.copy(alpha = 0.7f) else PencilMedium,
            )
          }

          if (match.matchedQuality != null) {
            Text(
              text = if (isUk) "Атлас →" else "Atlas →",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = if (isPrimary) PaperCream else InkBlack,
            )
          }
        }
      }
    }
  }
}
