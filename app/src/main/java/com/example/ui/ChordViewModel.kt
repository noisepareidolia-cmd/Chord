package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.GuitarAudioEngine
import com.example.chord.AppLanguage
import com.example.chord.ChordEngine
import com.example.chord.ChordIdentifier
import com.example.chord.ChordMatch
import com.example.chord.ChordQuality
import com.example.chord.ChordVoicing
import com.example.chord.NoteName
import com.example.chord.ProgressionChord
import com.example.chord.ProgressionEngine
import com.example.chord.ProgressionStyle
import com.example.chord.StrumMode
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class AppMode {
  ATLAS,
  IDENTIFY,
}

enum class FretLabelMode {
  FINGERS,
  NOTES,
  INTERVALS,
}

data class ChordUiState(
  val language: AppLanguage = AppLanguage.UA,
  val appMode: AppMode = AppMode.ATLAS,
  val selectedRoot: NoteName = NoteName.C,
  val selectedQuality: ChordQuality = ChordQuality.MAJOR,
  val voicings: List<ChordVoicing> = emptyList(),
  val selectedVoicingIndex: Int = 0,
  val strumMode: StrumMode = StrumMode.DOWN,
  val strumSpeedMs: Int = 34,
  val labelMode: FretLabelMode = FretLabelMode.FINGERS,
  val showFullNeck: Boolean = false,
  val showAllTypesExpanded: Boolean = false,
  val showPositionsExpanded: Boolean = false,
  // 8-Chord Progression Spoiler state
  val showProgressionExpanded: Boolean = false,
  val progressionStyle: ProgressionStyle = ProgressionStyle.ROCK,
  val progressionStartRoot: NoteName = NoteName.C,
  val progressionStartQuality: ChordQuality = ChordQuality.MAJOR,
  val progressionChords: List<ProgressionChord> = emptyList(),
  val lockedProgressionSteps: Set<Int> = emptySet(),
  val isPlayingProgression: Boolean = false,
  val activeProgressionIndex: Int? = null,
  val progressionBpm: Int = ProgressionStyle.ROCK.defaultBpm,
  // Identify / Custom Fretboard mode state
  val customFrets: List<Int> = listOf(-1, -1, -1, -1, -1, -1),
  val customStartFret: Int = 1,
  val customShowFullNeck: Boolean = false,
  val detectedChords: List<ChordMatch> = emptyList(),
) {
  val currentVoicing: ChordVoicing?
    get() = voicings.getOrNull(selectedVoicingIndex) ?: voicings.firstOrNull()

  val chordSymbol: String
    get() = "${selectedRoot.preferredLabel}${selectedQuality.suffix}"

  val chordNotes: List<NoteName>
    get() = ChordEngine.chordNotes(selectedRoot, selectedQuality)

  val customMidiNotes: List<Int?>
    get() = customFrets.mapIndexed { idx, fret ->
      if (fret < 0) null else ChordEngine.STANDARD_TUNING_MIDI[idx] + fret
    }

  val customNoteNames: List<String?>
    get() = customMidiNotes.map { midi ->
      midi?.let { NoteName.fromPitchClass(it % 12).preferredLabel }
    }
}

class ChordViewModel : ViewModel() {

  private val audioEngine = GuitarAudioEngine()
  private var progressionJob: Job? = null

  private val _uiState = MutableStateFlow(createInitialState())
  val uiState: StateFlow<ChordUiState> = _uiState.asStateFlow()

  val isPlaying: StateFlow<Boolean> = audioEngine.isPlaying
  val activeStringIndex: StateFlow<Int?> = audioEngine.activeStringIndex

  private fun createInitialState(): ChordUiState {
    val root = NoteName.C
    val quality = ChordQuality.MAJOR
    val defaultStyle = ProgressionStyle.ROCK
    return ChordUiState(
      selectedRoot = root,
      selectedQuality = quality,
      voicings = ChordEngine.getVoicings(root, quality),
      selectedVoicingIndex = 0,
      progressionStyle = defaultStyle,
      progressionStartRoot = root,
      progressionStartQuality = quality,
      progressionChords = ProgressionEngine.generate8Chords(root, quality, defaultStyle),
      progressionBpm = defaultStyle.defaultBpm,
    )
  }

  fun setLanguage(language: AppLanguage) {
    _uiState.update { it.copy(language = language) }
  }

  fun setAppMode(mode: AppMode) {
    stopProgression()
    audioEngine.stop()
    _uiState.update { it.copy(appMode = mode) }
  }

  fun selectRoot(root: NoteName) {
    _uiState.update { state ->
      val newVoicings = ChordEngine.getVoicings(root, state.selectedQuality)
      state.copy(
        selectedRoot = root,
        voicings = newVoicings,
        selectedVoicingIndex = 0,
      )
    }
  }

  fun selectQuality(quality: ChordQuality) {
    _uiState.update { state ->
      val newVoicings = ChordEngine.getVoicings(state.selectedRoot, quality)
      state.copy(
        selectedQuality = quality,
        voicings = newVoicings,
        selectedVoicingIndex = 0,
      )
    }
  }

  fun selectVoicing(index: Int) {
    _uiState.update { state ->
      if (index in state.voicings.indices) {
        state.copy(selectedVoicingIndex = index)
      } else {
        state
      }
    }
  }

  fun setStrumMode(mode: StrumMode) {
    _uiState.update { it.copy(strumMode = mode) }
  }

  fun setStrumSpeedMs(ms: Int) {
    _uiState.update { it.copy(strumSpeedMs = ms.coerceIn(18, 75)) }
  }

  fun setLabelMode(mode: FretLabelMode) {
    _uiState.update { it.copy(labelMode = mode) }
  }

  fun toggleFullNeck() {
    _uiState.update { it.copy(showFullNeck = !it.showFullNeck) }
  }

  fun toggleAllTypesExpanded() {
    _uiState.update { it.copy(showAllTypesExpanded = !it.showAllTypesExpanded) }
  }

  fun togglePositionsExpanded() {
    _uiState.update { it.copy(showPositionsExpanded = !it.showPositionsExpanded) }
  }

  // ---------------- 8-Chord Progression Spoiler ----------------

  fun toggleProgressionExpanded() {
    _uiState.update { it.copy(showProgressionExpanded = !it.showProgressionExpanded) }
  }

  fun selectProgressionStyle(style: ProgressionStyle) {
    stopProgression()
    _uiState.update { state ->
      state.copy(
        progressionStyle = style,
        progressionBpm = style.defaultBpm,
        progressionChords = ProgressionEngine.generate8Chords(
          firstRoot = state.progressionStartRoot,
          firstQuality = state.progressionStartQuality,
          style = style,
        ),
        lockedProgressionSteps = emptySet(),
        activeProgressionIndex = null,
      )
    }
  }

  fun setProgressionStartRoot(root: NoteName) {
    stopProgression()
    _uiState.update { state ->
      state.copy(
        progressionStartRoot = root,
        progressionChords = ProgressionEngine.generate8Chords(
          firstRoot = root,
          firstQuality = state.progressionStartQuality,
          style = state.progressionStyle,
        ),
        lockedProgressionSteps = emptySet(),
        activeProgressionIndex = null,
      )
    }
  }

  fun setProgressionStartQuality(quality: ChordQuality) {
    stopProgression()
    _uiState.update { state ->
      state.copy(
        progressionStartQuality = quality,
        progressionChords = ProgressionEngine.generate8Chords(
          firstRoot = state.progressionStartRoot,
          firstQuality = quality,
          style = state.progressionStyle,
        ),
        lockedProgressionSteps = emptySet(),
        activeProgressionIndex = null,
      )
    }
  }

  fun useCurrentAtlasAsProgressionStart() {
    stopProgression()
    _uiState.update { state ->
      state.copy(
        progressionStartRoot = state.selectedRoot,
        progressionStartQuality = state.selectedQuality,
        progressionChords = ProgressionEngine.generate8Chords(
          firstRoot = state.selectedRoot,
          firstQuality = state.selectedQuality,
          style = state.progressionStyle,
        ),
        lockedProgressionSteps = emptySet(),
        activeProgressionIndex = null,
      )
    }
  }

  fun toggleProgressionStepLock(index: Int) {
    if (index !in 0..7) return
    _uiState.update { state ->
      val updatedLocks = if (index in state.lockedProgressionSteps) {
        state.lockedProgressionSteps - index
      } else {
        state.lockedProgressionSteps + index
      }
      state.copy(lockedProgressionSteps = updatedLocks)
    }
  }

  fun clearProgressionLocks() {
    _uiState.update { it.copy(lockedProgressionSteps = emptySet()) }
  }

  fun swapSingleProgressionChord(index: Int) {
    stopProgression()
    val snapshot = _uiState.value
    if (index !in snapshot.progressionChords.indices) return
    val updatedChords = ProgressionEngine.replaceSingleChord(
      currentChords = snapshot.progressionChords,
      targetIndex = index,
      firstRoot = snapshot.progressionStartRoot,
      style = snapshot.progressionStyle,
    )
    val swapped = updatedChords.getOrNull(index) ?: return
    val newVoicings = ChordEngine.getVoicings(swapped.root, swapped.quality)
    _uiState.update { state ->
      state.copy(
        progressionChords = updatedChords,
        progressionStartRoot = if (index == 0) swapped.root else state.progressionStartRoot,
        progressionStartQuality = if (index == 0) swapped.quality else state.progressionStartQuality,
        selectedRoot = swapped.root,
        selectedQuality = swapped.quality,
        voicings = newVoicings,
        selectedVoicingIndex = 0,
        activeProgressionIndex = index,
      )
    }
    newVoicings.firstOrNull()?.let { playVoicing(it) }
  }

  fun generateRandomProgression() {
    stopProgression()
    _uiState.update { state ->
      val locks = state.lockedProgressionSteps
      val newChords = if (locks.isEmpty()) {
        ProgressionEngine.generate8Chords(
          firstRoot = state.progressionStartRoot,
          firstQuality = state.progressionStartQuality,
          style = state.progressionStyle,
          previousChords = state.progressionChords,
        )
      } else {
        ProgressionEngine.regenerateUnlockedChords(
          currentChords = state.progressionChords,
          lockedIndices = locks,
          firstRoot = state.progressionStartRoot,
          firstQuality = state.progressionStartQuality,
          style = state.progressionStyle,
        )
      }
      val newFirst = newChords.firstOrNull()
      state.copy(
        progressionChords = newChords,
        progressionStartRoot = if (locks.isNotEmpty() && 0 !in locks && newFirst != null) {
          newFirst.root
        } else {
          state.progressionStartRoot
        },
        progressionStartQuality = if (locks.isNotEmpty() && 0 !in locks && newFirst != null) {
          newFirst.quality
        } else {
          state.progressionStartQuality
        },
        activeProgressionIndex = null,
      )
    }
  }

  fun selectProgressionChord(index: Int) {
    stopProgression()
    val chord = _uiState.value.progressionChords.getOrNull(index) ?: return
    val newVoicings = ChordEngine.getVoicings(chord.root, chord.quality)
    _uiState.update { state ->
      state.copy(
        selectedRoot = chord.root,
        selectedQuality = chord.quality,
        voicings = newVoicings,
        selectedVoicingIndex = 0,
        activeProgressionIndex = index,
      )
    }
    newVoicings.firstOrNull()?.let { playVoicing(it) }
  }

  fun adjustProgressionBpm(delta: Int) {
    _uiState.update { state ->
      state.copy(progressionBpm = (state.progressionBpm + delta).coerceIn(60, 180))
    }
  }

  fun togglePlayProgression() {
    if (_uiState.value.isPlayingProgression) {
      stopProgression()
      audioEngine.stop()
      return
    }
    val chords = _uiState.value.progressionChords
    if (chords.isEmpty()) return

    progressionJob?.cancel()
    _uiState.update { it.copy(isPlayingProgression = true, activeProgressionIndex = 0) }

    progressionJob = viewModelScope.launch {
      try {
        for (idx in chords.indices) {
          if (!isActive) break
          val chord = chords[idx]
          val newVoicings = ChordEngine.getVoicings(chord.root, chord.quality)
          val firstVoicing = newVoicings.firstOrNull()
          val currentState = _uiState.value

          _uiState.update {
            it.copy(
              selectedRoot = chord.root,
              selectedQuality = chord.quality,
              voicings = newVoicings,
              selectedVoicingIndex = 0,
              activeProgressionIndex = idx,
            )
          }

          if (firstVoicing != null) {
            audioEngine.playChord(
              midiNotes = firstVoicing.midiNotes,
              strumMode = currentState.strumMode,
              strumSpeedMs = currentState.strumSpeedMs,
            )
          }

          val bpm = _uiState.value.progressionBpm.coerceIn(60, 180)
          val stepDurationMs = ((60_000L / bpm) * 2L).coerceIn(650L, 2200L)
          delay(stepDurationMs)
        }
      } finally {
        _uiState.update {
          it.copy(isPlayingProgression = false, activeProgressionIndex = null)
        }
      }
    }
  }

  private fun stopProgression() {
    progressionJob?.cancel()
    progressionJob = null
    if (_uiState.value.isPlayingProgression || _uiState.value.activeProgressionIndex != null) {
      _uiState.update {
        it.copy(isPlayingProgression = false, activeProgressionIndex = null)
      }
    }
  }

  fun playCurrentChord() {
    val state = _uiState.value
    val midiList = if (state.appMode == AppMode.IDENTIFY) {
      state.customMidiNotes
    } else {
      state.currentVoicing?.midiNotes ?: return
    }
    audioEngine.playChord(
      midiNotes = midiList,
      strumMode = state.strumMode,
      strumSpeedMs = state.strumSpeedMs,
    )
  }

  fun playVoicing(voicing: ChordVoicing) {
    val state = _uiState.value
    audioEngine.playChord(
      midiNotes = voicing.midiNotes,
      strumMode = state.strumMode,
      strumSpeedMs = state.strumSpeedMs,
    )
  }

  fun pluckString(stringIndex: Int) {
    val state = _uiState.value
    val midi = if (state.appMode == AppMode.IDENTIFY) {
      state.customMidiNotes.getOrNull(stringIndex)
    } else {
      state.currentVoicing?.midiNotes?.getOrNull(stringIndex)
    } ?: return
    audioEngine.playSingleString(stringIndex = stringIndex, midiNote = midi)
  }

  fun selectRandomChordAndPlay() {
    val roots = NoteName.entries
    val qualities = ChordQuality.entries
    val randomRoot = roots.random()
    val randomQuality = qualities.random()
    val voicings = ChordEngine.getVoicings(randomRoot, randomQuality)
    val randomIndex = if (voicings.isNotEmpty()) voicings.indices.random() else 0
    _uiState.update {
      it.copy(
        appMode = AppMode.ATLAS,
        selectedRoot = randomRoot,
        selectedQuality = randomQuality,
        voicings = voicings,
        selectedVoicingIndex = randomIndex,
      )
    }
    voicings.getOrNull(randomIndex)?.let { playVoicing(it) }
  }

  // ---------------- Custom Fretboard / Identify Mode ----------------

  fun onCustomFretTap(stringIndex: Int, fret: Int) {
    if (stringIndex !in 0..5 || fret !in 1..15) return
    val current = _uiState.value.customFrets[stringIndex]
    val nextFret = if (current == fret) -1 else fret
    updateCustomFrets { list ->
      list.toMutableList().apply { this[stringIndex] = nextFret }
    }
    if (nextFret >= 0) {
      val midi = ChordEngine.STANDARD_TUNING_MIDI[stringIndex] + nextFret
      audioEngine.playSingleString(stringIndex = stringIndex, midiNote = midi)
    }
  }

  fun toggleCustomOpenOrMute(stringIndex: Int) {
    if (stringIndex !in 0..5) return
    val current = _uiState.value.customFrets[stringIndex]
    val nextFret = if (current == 0) -1 else 0
    updateCustomFrets { list ->
      list.toMutableList().apply { this[stringIndex] = nextFret }
    }
    if (nextFret == 0) {
      val midi = ChordEngine.STANDARD_TUNING_MIDI[stringIndex]
      audioEngine.playSingleString(stringIndex = stringIndex, midiNote = midi)
    }
  }

  fun clearCustomFrets() {
    audioEngine.stop()
    updateCustomFrets { listOf(-1, -1, -1, -1, -1, -1) }
  }

  fun setAllCustomOpen() {
    updateCustomFrets { listOf(0, 0, 0, 0, 0, 0) }
    playCurrentChord()
  }

  fun copyCurrentAtlasToCustom() {
    val voicing = _uiState.value.currentVoicing ?: return
    val startFret = voicing.displayStartFret.coerceIn(1, 11)
    _uiState.update { state ->
      state.copy(
        customFrets = voicing.frets,
        customStartFret = startFret,
        detectedChords = ChordIdentifier.identify(voicing.frets),
      )
    }
  }

  fun shiftCustomFretWindow(delta: Int) {
    _uiState.update { state ->
      state.copy(customStartFret = (state.customStartFret + delta).coerceIn(1, 11))
    }
  }

  fun toggleCustomFullNeck() {
    _uiState.update { it.copy(customShowFullNeck = !it.customShowFullNeck) }
  }

  fun openMatchInAtlas(match: ChordMatch) {
    val quality = match.matchedQuality ?: ChordQuality.MAJOR
    val newVoicings = ChordEngine.getVoicings(match.root, quality)
    val customFrets = _uiState.value.customFrets
    val exactIdx = newVoicings.indexOfFirst { it.frets == customFrets }
    _uiState.update { state ->
      state.copy(
        appMode = AppMode.ATLAS,
        selectedRoot = match.root,
        selectedQuality = quality,
        voicings = newVoicings,
        selectedVoicingIndex = if (exactIdx >= 0) exactIdx else 0,
      )
    }
  }

  private fun updateCustomFrets(transform: (List<Int>) -> List<Int>) {
    _uiState.update { state ->
      val updated = transform(state.customFrets)
      state.copy(
        customFrets = updated,
        detectedChords = ChordIdentifier.identify(updated),
      )
    }
  }

  fun stopPlayback() {
    stopProgression()
    audioEngine.stop()
  }

  override fun onCleared() {
    super.onCleared()
    progressionJob?.cancel()
    audioEngine.release()
  }
}
