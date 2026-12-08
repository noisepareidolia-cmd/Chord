package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chord.AppLanguage
import com.example.chord.ChordEngine
import com.example.chord.ChordQuality
import com.example.chord.ChordVoicing
import com.example.chord.NoteName
import com.example.chord.ProgressionChord
import com.example.chord.ProgressionStyle
import com.example.ui.components.MiniChordDiagram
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
import com.example.ui.theme.PencilMedium

@Composable
fun ProgressionSpoilerSection(
  state: ChordUiState,
  onToggleExpand: () -> Unit,
  onSelectStyle: (ProgressionStyle) -> Unit,
  onSelectStartRoot: (NoteName) -> Unit,
  onSelectStartQuality: (ChordQuality) -> Unit,
  onUseCurrentChordAsStart: () -> Unit,
  onGenerateRandom: () -> Unit,
  onTogglePlayProgression: () -> Unit,
  onAdjustBpm: (Int) -> Unit,
  onSelectProgressionChord: (Int) -> Unit,
) {
  val isUk = state.language == AppLanguage.UA
  val styleLabel = if (isUk) state.progressionStyle.nameUk else state.progressionStyle.nameEn
  val startSymbol = "${state.progressionStartRoot.preferredLabel}${state.progressionStartQuality.suffix}"

  Column(
    verticalArrangement = Arrangement.spacedBy(10.dp),
    modifier = Modifier.fillMaxWidth(),
  ) {
    // Collapsible spoiler header card
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .testTag("toggle_progression_spoiler")
        .defaultMinSize(minHeight = 52.dp)
        .sketchBorder(
          fillColor = PaperCard,
          strokeColor = InkBlack,
          strokeWidth = 1.4.dp,
          seed = 245,
        )
        .clickable(role = Role.Button, onClick = onToggleExpand)
        .padding(horizontal = 12.dp, vertical = 10.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.weight(1f),
      ) {
        Icon(
          imageVector = Icons.Rounded.QueueMusic,
          contentDescription = null,
          tint = InkBlack,
          modifier = Modifier.size(18.dp),
        )
        Column {
          Text(
            text = if (isUk) "4. Прогресія на 8 акордів" else "4. 8-Chord Progression",
            style = MaterialTheme.typography.titleMedium,
            color = InkBlack,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = if (isUk) {
              "$styleLabel • 1-й: $startSymbol • ${state.progressionBpm} BPM"
            } else {
              "$styleLabel • 1st: $startSymbol • ${state.progressionBpm} BPM"
            },
            style = MaterialTheme.typography.labelSmall,
            color = PencilMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      Row(
        modifier = Modifier
          .sketchBorder(
            fillColor = if (state.showProgressionExpanded) InkBlack else PaperSurface,
            strokeWidth = 1.2.dp,
            seed = 246,
          )
          .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Text(
          text = if (state.showProgressionExpanded) {
            if (isUk) "Згорнути" else "Hide"
          } else {
            if (isUk) "Відкрити" else "Show"
          },
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
          color = if (state.showProgressionExpanded) PaperCream else InkBlack,
        )
        Icon(
          imageVector = if (state.showProgressionExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
          contentDescription = null,
          tint = if (state.showProgressionExpanded) PaperCream else InkBlack,
          modifier = Modifier.size(16.dp),
        )
      }
    }

    AnimatedVisibility(
      visible = state.showProgressionExpanded,
      enter = expandVertically() + fadeIn(),
      exit = shrinkVertically() + fadeOut(),
    ) {
      SketchBoxCard(
        fillColor = PaperCard,
        seed = 250,
        contentPadding = PaddingValues(12.dp),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("progression_spoiler_content"),
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          // 1st Chord selection header + "From Neck" quick button
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text(
                text = if (isUk) "Перший акорд:" else "First chord:",
                style = MaterialTheme.typography.labelLarge,
                color = InkBlack,
              )
              Box(
                modifier = Modifier
                  .sketchBorder(
                    fillColor = InkBlack,
                    strokeWidth = 1.2.dp,
                    overshoot = 1.5.dp,
                    seed = 251,
                  )
                  .padding(horizontal = 10.dp, vertical = 3.dp),
              ) {
                Text(
                  text = startSymbol,
                  style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = CaveatFontFamily,
                    fontSize = 22.sp,
                  ),
                  color = PaperCream,
                  modifier = Modifier.testTag("progression_first_chord_badge"),
                )
              }
            }

            Box(
              modifier = Modifier
                .testTag("progression_use_current_button")
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                .sketchBorder(fillColor = PaperSurface, strokeWidth = 1.2.dp, seed = 252)
                .clickable(role = Role.Button, onClick = onUseCurrentChordAsStart)
                .padding(horizontal = 10.dp, vertical = 6.dp),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = if (isUk) "Взяти з грифа (${state.chordSymbol})" else "From Neck (${state.chordSymbol})",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = InkBlack,
                maxLines = 1,
              )
            }
          }

          // Root note ribbon for 1st chord
          LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.testTag("progression_start_roots_row"),
          ) {
            items(NoteName.entries, key = { it.name }) { note ->
              SketchChip(
                label = note.preferredLabel,
                selected = note == state.progressionStartRoot,
                onClick = { onSelectStartRoot(note) },
                minHeight = 38.dp,
                seed = 260 + note.ordinal,
                testTag = "prog_root_${note.name.lowercase()}",
              )
            }
          }

          // Chord quality ribbon for 1st chord
          LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.testTag("progression_start_qualities_row"),
          ) {
            items(ChordQuality.entries, key = { it.id }) { quality ->
              val sym = "${state.progressionStartRoot.preferredLabel}${quality.suffix}"
              SketchChip(
                label = sym,
                selected = quality == state.progressionStartQuality,
                onClick = { onSelectStartQuality(quality) },
                minHeight = 38.dp,
                seed = 280 + quality.ordinal,
                testTag = "prog_quality_${quality.id}",
              )
            }
          }

          SketchDivider(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 2.dp),
          )

          // Style selector (Блюз, Рок, Джаз, Панк-рок, Усі види)
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
              text = if (isUk) "Стиль прогресії:" else "Progression style:",
              style = MaterialTheme.typography.labelLarge,
              color = InkBlack,
            )
            LazyRow(
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("progression_styles_row"),
            ) {
              items(ProgressionStyle.entries, key = { it.id }) { style ->
                SketchChip(
                  label = if (isUk) style.nameUk else style.nameEn,
                  selected = style == state.progressionStyle,
                  onClick = { onSelectStyle(style) },
                  minHeight = 42.dp,
                  seed = 300 + style.ordinal,
                  testTag = "prog_style_${style.id}",
                )
              }
            }
          }

          // BPM stepper + Play 8 + Randomize controls
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            // Compact BPM control (- 116 +)
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
              modifier = Modifier
                .sketchBorder(fillColor = PaperSurface, strokeWidth = 1.2.dp, seed = 310)
                .padding(horizontal = 4.dp, vertical = 4.dp),
            ) {
              Box(
                modifier = Modifier
                  .testTag("prog_bpm_minus")
                  .size(48.dp)
                  .clickable(role = Role.Button, onClick = { onAdjustBpm(-8) }),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Rounded.Remove,
                  contentDescription = if (isUk) "Повільніше" else "Slower",
                  tint = InkBlack,
                  modifier = Modifier.size(18.dp),
                )
              }
              Text(
                text = "${state.progressionBpm}",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = InkBlack,
              )
              Box(
                modifier = Modifier
                  .testTag("prog_bpm_plus")
                  .size(48.dp)
                  .clickable(role = Role.Button, onClick = { onAdjustBpm(8) }),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Rounded.Add,
                  contentDescription = if (isUk) "Швидше" else "Faster",
                  tint = InkBlack,
                  modifier = Modifier.size(18.dp),
                )
              }
            }

            SketchActionButton(
              text = when {
                state.isPlayingProgression && isUk -> "Стоп"
                state.isPlayingProgression -> "Stop"
                isUk -> "Грати 8"
                else -> "Play 8"
              },
              onClick = onTogglePlayProgression,
              filled = true,
              seed = 312,
              testTag = "prog_play_all_button",
              modifier = Modifier.weight(1.1f),
              leadingContent = {
                Icon(
                  imageVector = if (state.isPlayingProgression) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                  contentDescription = null,
                  tint = PaperCream,
                  modifier = Modifier.size(18.dp),
                )
              },
            )

            SketchActionButton(
              text = if (isUk) "Нові 8" else "New 8",
              onClick = onGenerateRandom,
              filled = false,
              hatched = true,
              seed = 314,
              testTag = "prog_randomize_button",
              modifier = Modifier.weight(1f),
              leadingContent = {
                Icon(
                  imageVector = Icons.Rounded.Casino,
                  contentDescription = null,
                  tint = InkBlack,
                  modifier = Modifier.size(18.dp),
                )
              },
            )
          }

          // 8-Chord Grid (2 rows of 4 cards) with mini chord diagrams
          val chords = state.progressionChords
          if (chords.isNotEmpty()) {
            Column(
              verticalArrangement = Arrangement.spacedBy(8.dp),
              modifier = Modifier.testTag("progression_chords_grid"),
            ) {
              chords.chunked(4).forEachIndexed { rowIdx, rowChords ->
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  rowChords.forEachIndexed { colIdx, chord ->
                    val globalIdx = rowIdx * 4 + colIdx
                    val stepVoicing = remember(chord.root, chord.quality) {
                      ChordEngine.getVoicings(chord.root, chord.quality).firstOrNull()
                    }
                    ProgressionChordTile(
                      chord = chord,
                      voicing = stepVoicing,
                      selected = state.activeProgressionIndex == globalIdx,
                      onClick = { onSelectProgressionChord(globalIdx) },
                      modifier = Modifier.weight(1f),
                      seed = 320 + globalIdx,
                    )
                  }
                }
              }
            }
          }

          Text(
            text = if (isUk) {
              "Натисни будь-який акорд із 8, щоб почути його та відкрити на верхньому грифі."
            } else {
              "Tap any of the 8 chords to hear it and load it on the main neck."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = PencilMedium,
          )
        }
      }
    }
  }
}

@Composable
private fun ProgressionChordTile(
  chord: ProgressionChord,
  voicing: ChordVoicing?,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  seed: Int,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val bg = if (selected) InkBlack else PaperSurface
  val fg = if (selected) PaperCream else InkBlack
  val subFg = if (selected) PaperCream.copy(alpha = 0.78f) else PencilMedium

  Box(
    modifier = modifier
      .testTag("prog_chord_step_${chord.step}")
      .defaultMinSize(minHeight = 112.dp)
      .sketchBorder(
        fillColor = bg,
        strokeColor = InkBlack,
        strokeWidth = if (selected) 1.8.dp else 1.3.dp,
        seed = seed,
      )
      .clickable(
        interactionSource = interactionSource,
        indication = ripple(color = if (selected) PaperCream else InkBlack),
        role = Role.Button,
        onClick = onClick,
      )
      .padding(horizontal = 4.dp, vertical = 6.dp),
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(2.dp),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "${chord.step}",
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
          color = subFg,
        )
        Text(
          text = chord.roleTag,
          style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
          color = subFg,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      val symbolSize = when {
        chord.symbol.length >= 8 -> 15.sp
        chord.symbol.length >= 6 -> 18.sp
        else -> 22.sp
      }
      Text(
        text = chord.symbol,
        style = MaterialTheme.typography.titleLarge.copy(
          fontFamily = CaveatFontFamily,
          fontSize = symbolSize,
          lineHeight = 24.sp,
        ),
        color = fg,
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Ellipsis,
      )
      if (voicing != null) {
        MiniChordDiagram(
          voicing = voicing,
          selected = selected,
          width = 56.dp,
          height = 60.dp,
        )
      }
    }
  }
}
