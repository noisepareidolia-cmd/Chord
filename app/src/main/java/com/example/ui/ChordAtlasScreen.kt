package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.chord.AppLanguage
import com.example.chord.ChordQuality
import com.example.chord.ChordVoicing
import com.example.chord.NoteName
import com.example.chord.StrumMode
import com.example.chord.VoicingDifficulty
import com.example.ui.components.InteractiveFretboardCanvas
import com.example.ui.components.MiniChordDiagram
import com.example.ui.components.NotebookPaperBackground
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
import com.example.ui.theme.RobotoMonoFontFamily
import kotlin.math.roundToInt

@Composable
fun ChordAtlasScreen(
  viewModel: ChordViewModel = viewModel(),
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val isPlaying by viewModel.isPlaying.collectAsStateWithLifecycle()
  val activeStringIndex by viewModel.activeStringIndex.collectAsStateWithLifecycle()

  NotebookPaperBackground {
    BoxWithConstraints(
      modifier = Modifier
        .fillMaxSize()
        .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
      val isWide = maxWidth >= 720.dp

      if (isWide) {
        Row(
          modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          Column(
            modifier = Modifier
              .weight(0.47f)
              .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            SketchTopHeader(
              state = state,
              onLanguageChange = viewModel::setLanguage,
            )
            AppModeSwitcher(
              state = state,
              onModeChange = viewModel::setAppMode,
            )
            if (state.appMode == AppMode.ATLAS) {
              TransportAudioCard(
                state = state,
                isPlaying = isPlaying,
                onPlayClick = {
                  if (isPlaying) viewModel.stopPlayback() else viewModel.playCurrentChord()
                },
                onRandomClick = viewModel::selectRandomChordAndPlay,
                onStrumModeChange = viewModel::setStrumMode,
                onStrumSpeedChange = viewModel::setStrumSpeedMs,
              )
              RootSelectorCard(
                state = state,
                onSelectRoot = viewModel::selectRoot,
              )
              ChordTypesCard(
                state = state,
                onSelectQuality = viewModel::selectQuality,
                onToggleExpand = viewModel::toggleAllTypesExpanded,
              )
            } else {
              DetectedChordResultCard(
                state = state,
                isPlaying = isPlaying,
                onPlayClick = {
                  if (isPlaying) viewModel.stopPlayback() else viewModel.playCurrentChord()
                },
                onStrumModeChange = viewModel::setStrumMode,
                onStrumSpeedChange = viewModel::setStrumSpeedMs,
                onOpenInAtlas = viewModel::openMatchInAtlas,
              )
              AlternativeMatchesCard(
                state = state,
                onOpenInAtlas = viewModel::openMatchInAtlas,
              )
            }
            Spacer(modifier = Modifier.height(12.dp))
          }

          Column(
            modifier = Modifier
              .weight(0.53f)
              .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            if (state.appMode == AppMode.ATLAS) {
              FretboardHeroCard(
                state = state,
                activeStringIndex = activeStringIndex,
                onLabelModeChange = viewModel::setLabelMode,
                onToggleFullNeck = viewModel::toggleFullNeck,
                onStringTap = viewModel::pluckString,
              )
              PositionsListSection(
                state = state,
                onToggleExpand = viewModel::togglePositionsExpanded,
                onSelectVoicing = viewModel::selectVoicing,
                onPlayVoicing = { idx, voicing ->
                  viewModel.selectVoicing(idx)
                  viewModel.playVoicing(voicing)
                },
              )
              ProgressionSpoilerSection(
                state = state,
                onToggleExpand = viewModel::toggleProgressionExpanded,
                onSelectStyle = viewModel::selectProgressionStyle,
                onSelectStartRoot = viewModel::setProgressionStartRoot,
                onSelectStartQuality = viewModel::setProgressionStartQuality,
                onUseCurrentChordAsStart = viewModel::useCurrentAtlasAsProgressionStart,
                onGenerateRandom = viewModel::generateRandomProgression,
                onTogglePlayProgression = viewModel::togglePlayProgression,
                onAdjustBpm = viewModel::adjustProgressionBpm,
                onSelectProgressionChord = viewModel::selectProgressionChord,
                onToggleProgressionStepLock = viewModel::toggleProgressionStepLock,
                onSwapSingleProgressionChord = viewModel::swapSingleProgressionChord,
                onClearProgressionLocks = viewModel::clearProgressionLocks,
              )
            } else {
              CustomFretboardBuilderCard(
                state = state,
                activeStringIndex = activeStringIndex,
                onFretCellTap = viewModel::onCustomFretTap,
                onOpenMuteTap = viewModel::toggleCustomOpenOrMute,
                onShiftFretWindow = viewModel::shiftCustomFretWindow,
                onToggleFullNeck = viewModel::toggleCustomFullNeck,
                onClearAll = viewModel::clearCustomFrets,
                onAllOpen = viewModel::setAllCustomOpen,
                onCopyFromAtlas = viewModel::copyCurrentAtlasToCustom,
              )
            }
            Spacer(modifier = Modifier.height(12.dp))
          }
        }
      } else {
        Column(
          modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 8.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Column(
            modifier = Modifier.widthIn(max = 620.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            SketchTopHeader(
              state = state,
              onLanguageChange = viewModel::setLanguage,
            )
            AppModeSwitcher(
              state = state,
              onModeChange = viewModel::setAppMode,
            )
            if (state.appMode == AppMode.ATLAS) {
              TransportAudioCard(
                state = state,
                isPlaying = isPlaying,
                onPlayClick = {
                  if (isPlaying) viewModel.stopPlayback() else viewModel.playCurrentChord()
                },
                onRandomClick = viewModel::selectRandomChordAndPlay,
                onStrumModeChange = viewModel::setStrumMode,
                onStrumSpeedChange = viewModel::setStrumSpeedMs,
              )
              FretboardHeroCard(
                state = state,
                activeStringIndex = activeStringIndex,
                onLabelModeChange = viewModel::setLabelMode,
                onToggleFullNeck = viewModel::toggleFullNeck,
                onStringTap = viewModel::pluckString,
              )
              RootSelectorCard(
                state = state,
                onSelectRoot = viewModel::selectRoot,
              )
              ChordTypesCard(
                state = state,
                onSelectQuality = viewModel::selectQuality,
                onToggleExpand = viewModel::toggleAllTypesExpanded,
              )
              PositionsListSection(
                state = state,
                onToggleExpand = viewModel::togglePositionsExpanded,
                onSelectVoicing = viewModel::selectVoicing,
                onPlayVoicing = { idx, voicing ->
                  viewModel.selectVoicing(idx)
                  viewModel.playVoicing(voicing)
                },
              )
              ProgressionSpoilerSection(
                state = state,
                onToggleExpand = viewModel::toggleProgressionExpanded,
                onSelectStyle = viewModel::selectProgressionStyle,
                onSelectStartRoot = viewModel::setProgressionStartRoot,
                onSelectStartQuality = viewModel::setProgressionStartQuality,
                onUseCurrentChordAsStart = viewModel::useCurrentAtlasAsProgressionStart,
                onGenerateRandom = viewModel::generateRandomProgression,
                onTogglePlayProgression = viewModel::togglePlayProgression,
                onAdjustBpm = viewModel::adjustProgressionBpm,
                onSelectProgressionChord = viewModel::selectProgressionChord,
                onToggleProgressionStepLock = viewModel::toggleProgressionStepLock,
                onSwapSingleProgressionChord = viewModel::swapSingleProgressionChord,
                onClearProgressionLocks = viewModel::clearProgressionLocks,
              )
            } else {
              DetectedChordResultCard(
                state = state,
                isPlaying = isPlaying,
                onPlayClick = {
                  if (isPlaying) viewModel.stopPlayback() else viewModel.playCurrentChord()
                },
                onStrumModeChange = viewModel::setStrumMode,
                onStrumSpeedChange = viewModel::setStrumSpeedMs,
                onOpenInAtlas = viewModel::openMatchInAtlas,
              )
              CustomFretboardBuilderCard(
                state = state,
                activeStringIndex = activeStringIndex,
                onFretCellTap = viewModel::onCustomFretTap,
                onOpenMuteTap = viewModel::toggleCustomOpenOrMute,
                onShiftFretWindow = viewModel::shiftCustomFretWindow,
                onToggleFullNeck = viewModel::toggleCustomFullNeck,
                onClearAll = viewModel::clearCustomFrets,
                onAllOpen = viewModel::setAllCustomOpen,
                onCopyFromAtlas = viewModel::copyCurrentAtlasToCustom,
              )
              AlternativeMatchesCard(
                state = state,
                onOpenInAtlas = viewModel::openMatchInAtlas,
              )
            }
            Spacer(modifier = Modifier.height(18.dp))
          }
        }
      }
    }
  }
}

@Composable
private fun AppModeSwitcher(
  state: ChordUiState,
  onModeChange: (AppMode) -> Unit,
) {
  val isUk = state.language == AppLanguage.UA
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    SketchChip(
      label = if (isUk) "Атлас акордів" else "Chord Atlas",
      selected = state.appMode == AppMode.ATLAS,
      onClick = { onModeChange(AppMode.ATLAS) },
      modifier = Modifier.weight(1f),
      seed = 4,
      testTag = "mode_atlas_tab",
    )
    SketchChip(
      label = if (isUk) "Визначити на грифі" else "Identify on Neck",
      selected = state.appMode == AppMode.IDENTIFY,
      onClick = { onModeChange(AppMode.IDENTIFY) },
      modifier = Modifier.weight(1f),
      seed = 5,
      testTag = "mode_identify_tab",
    )
  }
}

@Composable
private fun SketchTopHeader(
  state: ChordUiState,
  onLanguageChange: (AppLanguage) -> Unit,
) {
  val isUk = state.language == AppLanguage.UA
  val posIdx = (state.selectedVoicingIndex + 1).coerceAtLeast(1)
  val totalPos = state.voicings.size.coerceAtLeast(1)
  val startFret = if (state.appMode == AppMode.IDENTIFY) {
    state.customStartFret
  } else {
    state.currentVoicing?.displayStartFret ?: 1
  }

  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(top = 2.dp, bottom = 2.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
      modifier = Modifier
        .weight(1f)
        .padding(end = 6.dp),
    ) {
      // Notebook punch hole circle (from reference image)
      Canvas(modifier = Modifier.size(14.dp)) {
        drawCircle(
          color = PaperCard,
          radius = size.minDimension / 2f - 1.dp.toPx(),
        )
        drawCircle(
          color = InkBlack,
          radius = size.minDimension / 2f - 1.dp.toPx(),
          style = Stroke(width = 1.6.dp.toPx()),
        )
      }
      Column {
        Text(
          text = "ChordSketch",
          style = MaterialTheme.typography.headlineMedium.copy(
            fontFamily = CaveatFontFamily,
            fontSize = 26.sp,
            lineHeight = 28.sp,
          ),
          color = InkBlack,
          maxLines = 1,
          softWrap = false,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = if (isUk) {
            "Акорди • ${ChordQuality.entries.size} видів • $totalPos поз."
          } else {
            "Chords • ${ChordQuality.entries.size} types • $totalPos pos."
          },
          style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
          color = PencilMedium,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }

    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      // UA / EN toggle box
      Row(
        modifier = Modifier
          .sketchBorder(fillColor = PaperCard, strokeWidth = 1.3.dp, seed = 7),
      ) {
        LanguageTab(
          label = "UA",
          selected = state.language == AppLanguage.UA,
          onClick = { onLanguageChange(AppLanguage.UA) },
          testTag = "lang_ua_button",
        )
        LanguageTab(
          label = "EN",
          selected = state.language == AppLanguage.EN,
          onClick = { onLanguageChange(AppLanguage.EN) },
          testTag = "lang_en_button",
        )
      }

      // Compact single-line Position / Fret status rectangle
      Box(
        modifier = Modifier
          .defaultMinSize(minHeight = 30.dp)
          .sketchBorder(fillColor = PaperCard, strokeWidth = 1.3.dp, seed = 9)
          .padding(horizontal = 7.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = if (isUk) "ПОЗ $posIdx/$totalPos  ЛАД $startFret" else "POS $posIdx/$totalPos  FR $startFret",
          style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight.Bold,
            fontSize = 9.5.sp,
            letterSpacing = (-0.2).sp,
          ),
          color = InkBlack,
          maxLines = 1,
          softWrap = false,
        )
      }
    }
  }
}

@Composable
private fun LanguageTab(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  testTag: String,
) {
  Box(
    modifier = Modifier
      .testTag(testTag)
      .defaultMinSize(minWidth = 28.dp, minHeight = 30.dp)
      .sketchBorder(
        fillColor = if (selected) InkBlack else PaperCard,
        strokeColor = if (selected) InkBlack else PaperCard,
        secondaryStrokeColor = PaperCard.copy(alpha = 0f),
        strokeWidth = 0.dp,
        overshoot = 0.dp,
      )
      .clickable(role = Role.Tab, onClick = onClick)
      .padding(horizontal = 6.dp, vertical = 5.dp),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall.copy(
        fontWeight = FontWeight.Bold,
        fontSize = 10.sp,
      ),
      color = if (selected) PaperCream else InkBlack,
    )
  }
}

@Composable
private fun TransportAudioCard(
  state: ChordUiState,
  isPlaying: Boolean,
  onPlayClick: () -> Unit,
  onRandomClick: () -> Unit,
  onStrumModeChange: (StrumMode) -> Unit,
  onStrumSpeedChange: (Int) -> Unit,
) {
  val isUk = state.language == AppLanguage.UA
  val notesLine = state.chordNotes.joinToString(" • ") { it.preferredLabel }
  val intervalsLine = state.selectedQuality.intervalLabels.joinToString(" • ")

  SketchBoxCard(
    fillColor = PaperCard,
    seed = 11,
    contentPadding = PaddingValues(12.dp),
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
      // Chord hero row + strum slider
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = state.chordSymbol,
              style = MaterialTheme.typography.displayLarge.copy(
                fontFamily = CaveatFontFamily,
                fontSize = 42.sp,
                lineHeight = 42.sp,
              ),
              color = InkBlack,
              modifier = Modifier.testTag("selected_chord_title"),
            )
            Text(
              text = if (isUk) state.selectedQuality.nameUk else state.selectedQuality.nameEn,
              style = MaterialTheme.typography.titleMedium,
              color = PencilMedium,
              modifier = Modifier.padding(bottom = 5.dp),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          Text(
            text = if (isUk) {
              "Ноти: $notesLine  ($intervalsLine)"
            } else {
              "Notes: $notesLine  ($intervalsLine)"
            },
            style = MaterialTheme.typography.labelMedium,
            color = InkBlack.copy(alpha = 0.85f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        // Compact hand-drawn strum speed control
        Column(
          horizontalAlignment = Alignment.End,
          modifier = Modifier.width(126.dp),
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
              .testTag("strum_speed_slider"),
            colors = SliderDefaults.colors(
              thumbColor = InkBlack,
              activeTrackColor = InkBlack,
              inactiveTrackColor = PencilLight,
            ),
          )
        }
      }

      // Play + Random buttons (matching reference image primary black + hatched white buttons)
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        SketchActionButton(
          text = when {
            isPlaying && isUk -> "Стоп"
            isPlaying -> "Stop"
            isUk -> "Слухати"
            else -> "Play Chord"
          },
          onClick = onPlayClick,
          filled = true,
          seed = 14,
          testTag = "play_chord_button",
          modifier = Modifier.weight(1f),
          leadingContent = {
            Icon(
              imageVector = if (isPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
              contentDescription = if (isPlaying) "Stop" else "Play",
              tint = PaperCream,
              modifier = Modifier.size(20.dp),
            )
          },
        )

        SketchActionButton(
          text = if (isUk) "Випадковий" else "Random",
          onClick = onRandomClick,
          filled = false,
          hatched = true,
          seed = 18,
          testTag = "random_chord_button",
          modifier = Modifier.weight(1.1f),
          leadingContent = {
            Icon(
              imageVector = Icons.Rounded.Shuffle,
              contentDescription = "Random",
              tint = InkBlack,
              modifier = Modifier.size(18.dp),
            )
          },
        )
      }

      // 3-way Strum mode row (Down / Up / Arpeggio)
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        SketchChip(
          label = if (isUk) "↓ Вниз" else "↓ Down",
          selected = state.strumMode == StrumMode.DOWN,
          onClick = { onStrumModeChange(StrumMode.DOWN) },
          modifier = Modifier.weight(0.95f),
          seed = 21,
          testTag = "strum_down_chip",
        )
        SketchChip(
          label = if (isUk) "↑ Вгору" else "↑ Up",
          selected = state.strumMode == StrumMode.UP,
          onClick = { onStrumModeChange(StrumMode.UP) },
          modifier = Modifier.weight(0.95f),
          seed = 22,
          testTag = "strum_up_chip",
        )
        SketchChip(
          label = if (isUk) "♪ Перебір" else "♪ Arpeggio",
          selected = state.strumMode == StrumMode.ARPEGGIO,
          onClick = { onStrumModeChange(StrumMode.ARPEGGIO) },
          modifier = Modifier.weight(1.15f),
          seed = 23,
          testTag = "strum_arpeggio_chip",
        )
      }
    }
  }
}

@Composable
private fun FretboardHeroCard(
  state: ChordUiState,
  activeStringIndex: Int?,
  onLabelModeChange: (FretLabelMode) -> Unit,
  onToggleFullNeck: () -> Unit,
  onStringTap: (Int) -> Unit,
) {
  val isUk = state.language == AppLanguage.UA
  val voicing = state.currentVoicing

  SketchBoxCard(
    fillColor = PaperCard,
    seed = 31,
    contentPadding = PaddingValues(12.dp),
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
      // Position title + Full Neck toggle
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = if (voicing != null) {
              if (isUk) voicing.positionLabelUk else voicing.positionLabelEn
            } else {
              if (isUk) "Гриф гітари" else "Guitar Fretboard"
            },
            style = MaterialTheme.typography.titleMedium,
            color = InkBlack,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          if (voicing != null) {
            val fretsSummary = voicing.frets.joinToString(" ") { if (it < 0) "X" else it.toString() }
            Text(
              text = if (isUk) "Таб (6→1): $fretsSummary" else "Frets (6→1): $fretsSummary",
              style = MaterialTheme.typography.labelSmall,
              color = PencilMedium,
            )
          }
        }

        SketchChip(
          label = if (state.showFullNeck) {
            if (isUk) "5 ладів" else "Zoom 5"
          } else {
            if (isUk) "Весь гриф" else "Full 15"
          },
          selected = state.showFullNeck,
          onClick = onToggleFullNeck,
          minHeight = 36.dp,
          seed = 35,
          testTag = "toggle_full_neck_button",
        )
      }

      // Label mode switcher (Fingers / Notes / Intervals)
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        SketchChip(
          label = if (isUk) "Пальці" else "Fingers",
          selected = state.labelMode == FretLabelMode.FINGERS,
          onClick = { onLabelModeChange(FretLabelMode.FINGERS) },
          minHeight = 36.dp,
          modifier = Modifier.weight(1f),
          seed = 41,
          testTag = "label_fingers_chip",
        )
        SketchChip(
          label = if (isUk) "Ноти" else "Notes",
          selected = state.labelMode == FretLabelMode.NOTES,
          onClick = { onLabelModeChange(FretLabelMode.NOTES) },
          minHeight = 36.dp,
          modifier = Modifier.weight(1f),
          seed = 42,
          testTag = "label_notes_chip",
        )
        SketchChip(
          label = if (isUk) "Ступені" else "Intervals",
          selected = state.labelMode == FretLabelMode.INTERVALS,
          onClick = { onLabelModeChange(FretLabelMode.INTERVALS) },
          minHeight = 36.dp,
          modifier = Modifier.weight(1f),
          seed = 43,
          testTag = "label_intervals_chip",
        )
      }

      SketchDivider(
        modifier = Modifier
          .fillMaxWidth()
          .height(4.dp),
      )

      if (voicing != null) {
        InteractiveFretboardCanvas(
          voicing = voicing,
          labelMode = state.labelMode,
          showFullNeck = state.showFullNeck,
          activeStringIndex = activeStringIndex,
          onStringTap = onStringTap,
          modifier = Modifier.testTag("interactive_fretboard"),
        )
      }

      // Legend & tap-to-pluck hint
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = if (isUk) {
            "Натисни на струну — почуєш ноту"
          } else {
            "Tap any string to pluck its note"
          },
          style = MaterialTheme.typography.bodyMedium,
          color = PencilMedium,
        )
        Text(
          text = if (isUk) "◎ тоніка  X глуш." else "◎ root  X mute",
          style = MaterialTheme.typography.labelSmall,
          color = PencilMedium,
        )
      }
    }
  }
}

@Composable
private fun RootSelectorCard(
  state: ChordUiState,
  onSelectRoot: (NoteName) -> Unit,
) {
  val isUk = state.language == AppLanguage.UA
  val roots = NoteName.entries

  SketchBoxCard(
    fillColor = PaperCard,
    seed = 51,
    contentPadding = PaddingValues(12.dp),
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = if (isUk) "1. Обери тоніку (ноту)" else "1. Select Root Note",
          style = MaterialTheme.typography.titleMedium,
          color = InkBlack,
        )
        Text(
          text = if (isUk) {
            "${state.selectedRoot.preferredLabel} (${state.selectedRoot.ukName})"
          } else {
            state.selectedRoot.preferredLabel
          },
          style = MaterialTheme.typography.labelLarge,
          color = PencilMedium,
        )
      }

      // 6x2 grid of all 12 chromatic root notes
      val firstRow = roots.subList(0, 6)
      val secondRow = roots.subList(6, 12)

      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          firstRow.forEachIndexed { idx, note ->
            SketchChip(
              label = note.preferredLabel,
              selected = note == state.selectedRoot,
              onClick = { onSelectRoot(note) },
              modifier = Modifier.weight(1f),
              seed = 60 + idx,
              testTag = "root_${note.name.lowercase()}",
            )
          }
        }
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          secondRow.forEachIndexed { idx, note ->
            SketchChip(
              label = note.preferredLabel,
              selected = note == state.selectedRoot,
              onClick = { onSelectRoot(note) },
              modifier = Modifier.weight(1f),
              seed = 70 + idx,
              testTag = "root_${note.name.lowercase()}",
            )
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChordTypesCard(
  state: ChordUiState,
  onSelectQuality: (ChordQuality) -> Unit,
  onToggleExpand: () -> Unit,
) {
  val isUk = state.language == AppLanguage.UA
  val qualities = ChordQuality.entries

  SketchBoxCard(
    fillColor = PaperCard,
    seed = 81,
    contentPadding = PaddingValues(12.dp),
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = if (isUk) "2. Усі види акорду ${state.selectedRoot.preferredLabel}" else "2. All ${state.selectedRoot.preferredLabel} Chord Types",
          style = MaterialTheme.typography.titleMedium,
          color = InkBlack,
          modifier = Modifier.weight(1f),
        )

        Row(
          modifier = Modifier
            .testTag("toggle_all_types_button")
            .defaultMinSize(minHeight = 36.dp)
            .sketchBorder(fillColor = PaperSurface, strokeWidth = 1.2.dp, seed = 82)
            .clickable(role = Role.Button, onClick = onToggleExpand)
            .padding(horizontal = 10.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Text(
            text = if (state.showAllTypesExpanded) {
              if (isUk) "Згорнути" else "Compact"
            } else {
              if (isUk) "Сітка (15)" else "Grid (15)"
            },
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = InkBlack,
          )
          Icon(
            imageVector = if (state.showAllTypesExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
            contentDescription = null,
            tint = InkBlack,
            modifier = Modifier.size(16.dp),
          )
        }
      }

      if (!state.showAllTypesExpanded) {
        // Horizontal quick ribbon of all 15 chord types with full symbol
        LazyRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.testTag("chord_types_row"),
        ) {
          items(qualities, key = { it.id }) { quality ->
            val symbol = "${state.selectedRoot.preferredLabel}${quality.suffix}"
            val sub = if (isUk) quality.shortTagUk else quality.shortTagEn
            SketchChip(
              label = symbol,
              subtitle = if (quality == ChordQuality.MAJOR) sub else null,
              selected = quality == state.selectedQuality,
              onClick = { onSelectQuality(quality) },
              seed = 90 + quality.ordinal,
              testTag = "quality_${quality.id}",
            )
          }
        }
      }

      AnimatedVisibility(
        visible = state.showAllTypesExpanded,
        enter = expandVertically() + fadeIn(),
        exit = shrinkVertically() + fadeOut(),
      ) {
        FlowRow(
          modifier = Modifier
            .fillMaxWidth()
            .testTag("chord_types_grid"),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
          maxItemsInEachRow = 3,
        ) {
          qualities.forEach { quality ->
            val selected = quality == state.selectedQuality
            val symbol = "${state.selectedRoot.preferredLabel}${quality.suffix}"
            val desc = if (isUk) quality.nameUk else quality.nameEn
            val formula = quality.intervalLabels.joinToString(" ")

            Box(
              modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = 56.dp)
                .sketchBorder(
                  fillColor = if (selected) InkBlack else PaperCream,
                  strokeWidth = if (selected) 1.7.dp else 1.2.dp,
                  seed = 110 + quality.ordinal,
                )
                .clickable(role = Role.Button, onClick = { onSelectQuality(quality) })
                .padding(horizontal = 8.dp, vertical = 7.dp),
            ) {
              Column {
                Text(
                  text = symbol,
                  style = MaterialTheme.typography.labelLarge,
                  color = if (selected) PaperCream else InkBlack,
                  maxLines = 1,
                )
                Text(
                  text = desc,
                  style = MaterialTheme.typography.labelSmall,
                  color = if (selected) PaperCream.copy(alpha = 0.85f) else PencilMedium,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = formula,
                  style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                  color = if (selected) PaperCream.copy(alpha = 0.7f) else PencilMedium.copy(alpha = 0.8f),
                  maxLines = 1,
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun PositionsListSection(
  state: ChordUiState,
  onToggleExpand: () -> Unit,
  onSelectVoicing: (Int) -> Unit,
  onPlayVoicing: (Int, ChordVoicing) -> Unit,
) {
  val isUk = state.language == AppLanguage.UA
  val currentPos = state.currentVoicing
  val currentIdx = (state.selectedVoicingIndex + 1).coerceAtLeast(1)

  Column(
    verticalArrangement = Arrangement.spacedBy(10.dp),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .testTag("toggle_positions_spoiler")
        .defaultMinSize(minHeight = 52.dp)
        .sketchBorder(
          fillColor = PaperCard,
          strokeColor = InkBlack,
          strokeWidth = 1.4.dp,
          seed = 145,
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
          imageVector = Icons.Rounded.Straighten,
          contentDescription = null,
          tint = InkBlack,
          modifier = Modifier.size(18.dp),
        )
        Column {
          Text(
            text = if (isUk) {
              "3. Усі позиції на грифі (${state.voicings.size})"
            } else {
              "3. All Fretboard Positions (${state.voicings.size})"
            },
            style = MaterialTheme.typography.titleMedium,
            color = InkBlack,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          if (currentPos != null) {
            val posDesc = if (isUk) currentPos.positionLabelUk else currentPos.positionLabelEn
            Text(
              text = if (isUk) "Зараз: Поз. $currentIdx • $posDesc" else "Current: Pos. $currentIdx • $posDesc",
              style = MaterialTheme.typography.labelSmall,
              color = PencilMedium,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }

      Row(
        modifier = Modifier
          .sketchBorder(
            fillColor = if (state.showPositionsExpanded) InkBlack else PaperSurface,
            strokeWidth = 1.2.dp,
            seed = 146,
          )
          .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Text(
          text = if (state.showPositionsExpanded) {
            if (isUk) "Згорнути" else "Hide"
          } else {
            if (isUk) "Відкрити" else "Show"
          },
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
          color = if (state.showPositionsExpanded) PaperCream else InkBlack,
        )
        Icon(
          imageVector = if (state.showPositionsExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
          contentDescription = null,
          tint = if (state.showPositionsExpanded) PaperCream else InkBlack,
          modifier = Modifier.size(16.dp),
        )
      }
    }

    AnimatedVisibility(
      visible = state.showPositionsExpanded,
      enter = expandVertically() + fadeIn(),
      exit = shrinkVertically() + fadeOut(),
    ) {
      Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("positions_spoiler_content"),
      ) {
        state.voicings.forEachIndexed { index, voicing ->
          val selected = index == state.selectedVoicingIndex
          PositionSketchCard(
            index = index,
            voicing = voicing,
            selected = selected,
            isUk = isUk,
            onClick = { onSelectVoicing(index) },
            onPlayClick = { onPlayVoicing(index, voicing) },
          )
        }
      }
    }
  }
}

@Composable
private fun PositionSketchCard(
  index: Int,
  voicing: ChordVoicing,
  selected: Boolean,
  isUk: Boolean,
  onClick: () -> Unit,
  onPlayClick: () -> Unit,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val bg = if (selected) InkBlack else PaperCard
  val fg = if (selected) PaperCream else InkBlack
  val subFg = if (selected) PaperCream.copy(alpha = 0.78f) else PencilMedium

  val diffLabel = when (voicing.difficulty) {
    VoicingDifficulty.OPEN -> if (isUk) "Відкритий" else "Open"
    VoicingDifficulty.EASY -> if (isUk) "Без баре" else "No barre"
    VoicingDifficulty.BARRE -> if (isUk) "Баре" else "Barre"
  }

  val fretStrings = voicing.frets.joinToString(" ") { if (it < 0) "x" else it.toString() }
  val notesLine = voicing.noteNames.filterNotNull().distinct().joinToString(" ")

  Row(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("position_card_$index")
      .sketchBorder(
        fillColor = bg,
        strokeColor = InkBlack,
        strokeWidth = if (selected) 1.8.dp else 1.4.dp,
        seed = 150 + index,
        hatched = !selected && voicing.difficulty == VoicingDifficulty.BARRE,
      )
      .clickable(
        interactionSource = interactionSource,
        indication = ripple(color = if (selected) PaperCream else InkBlack),
        role = Role.Button,
        onClick = onClick,
      )
      .padding(horizontal = 10.dp, vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    // Mini vertical chord diagram thumbnail
    MiniChordDiagram(
      voicing = voicing,
      selected = selected,
    )

    Column(
      modifier = Modifier.weight(1f),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        // Position index pill
        Box(
          modifier = Modifier
            .sketchBorder(
              fillColor = if (selected) PaperCream else InkBlack,
              strokeColor = if (selected) PaperCream else InkBlack,
              strokeWidth = 1.dp,
              overshoot = 1.dp,
              seed = 200 + index,
            )
            .padding(horizontal = 6.dp, vertical = 2.dp),
        ) {
          Text(
            text = if (isUk) "Поз. ${index + 1}" else "Pos. ${index + 1}",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = if (selected) InkBlack else PaperCream,
          )
        }

        Text(
          text = diffLabel,
          style = MaterialTheme.typography.labelSmall,
          color = subFg,
        )
      }

      Text(
        text = if (isUk) voicing.positionLabelUk else voicing.positionLabelEn,
        style = MaterialTheme.typography.titleMedium,
        color = fg,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )

      Text(
        text = "$fretStrings  •  $notesLine",
        style = MaterialTheme.typography.labelSmall,
        color = subFg,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }

    // Quick play button for this position
    Box(
      modifier = Modifier
        .testTag("play_position_$index")
        .size(48.dp)
        .sketchBorder(
          fillColor = if (selected) PaperCream else PaperSurface,
          strokeColor = if (selected) PaperCream else InkBlack,
          strokeWidth = 1.25.dp,
          seed = 230 + index,
        )
        .clickable(role = Role.Button, onClick = onPlayClick),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
        contentDescription = if (isUk) "Програти позицію" else "Play voicing",
        tint = InkBlack,
        modifier = Modifier.size(22.dp),
      )
    }
  }
}
