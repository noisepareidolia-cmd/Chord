package com.example

import com.example.chord.ChordEngine
import com.example.chord.ChordIdentifier
import com.example.chord.ChordQuality
import com.example.chord.NoteName
import com.example.chord.ProgressionEngine
import com.example.chord.ProgressionStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun allRootsAndQualitiesProduceValidPlayableVoicings() {
    for (root in NoteName.entries) {
      for (quality in ChordQuality.entries) {
        val voicings = ChordEngine.getVoicings(root, quality)
        assertTrue(
          "Expected >= 2 voicings for ${root.preferredLabel}${quality.suffix}, got ${voicings.size}",
          voicings.size >= 2,
        )

        val allowedPitchClasses = quality.intervals.map { (root.pitchClass + it) % 12 }.toSet()
        for (v in voicings) {
          assertEquals(6, v.frets.size)
          assertEquals(6, v.fingers.size)
          assertEquals(6, v.midiNotes.size)
          assertTrue(
            "Fret out of 0..15 range in ${v.id}: ${v.frets}",
            v.frets.all { it in -1..15 },
          )
          val playedPcs = v.midiNotes.filterNotNull().map { it % 12 }.toSet()
          assertTrue("Voicing ${v.id} must have sounded notes", playedPcs.isNotEmpty())
          assertTrue(
            "Voicing ${v.id} has non-chord tone: $playedPcs not subset of $allowedPitchClasses",
            allowedPitchClasses.containsAll(playedPcs),
          )
        }
      }
    }
  }

  @Test
  fun openCMajorMatchesStandardFingering() {
    val cMajor = ChordEngine.getVoicings(NoteName.C, ChordQuality.MAJOR)
    val openC = cMajor.first()
    assertEquals(listOf(-1, 3, 2, 0, 1, 0), openC.frets)
    assertEquals(listOf(0, 3, 2, 0, 1, 0), openC.fingers)
  }

  @Test
  fun identifiesStandardAndSlashChordsFromCustomFrets() {
    // Open C: x 3 2 0 1 0
    val cMatches = ChordIdentifier.identify(listOf(-1, 3, 2, 0, 1, 0))
    assertEquals("C", cMatches.first().symbol)

    // Open Am7: x 0 2 0 1 0
    val am7Matches = ChordIdentifier.identify(listOf(-1, 0, 2, 0, 1, 0))
    assertEquals("Am7", am7Matches.first().symbol)

    // C/E (Open C with low E string open): 0 3 2 0 1 0
    val cOverEMatches = ChordIdentifier.identify(listOf(0, 3, 2, 0, 1, 0))
    assertEquals("C/E", cOverEMatches.first().symbol)

    // Open Dsus4: x x 0 2 3 3
    val dsus4Matches = ChordIdentifier.identify(listOf(-1, -1, 0, 2, 3, 3))
    assertEquals("Dsus4", dsus4Matches.first().symbol)

    // Empty muted fretboard -> no matches
    val emptyMatches = ChordIdentifier.identify(listOf(-1, -1, -1, -1, -1, -1))
    assertTrue(emptyMatches.isEmpty())
  }

  @Test
  fun generates8ChordProgressionsAcrossAllStylesPreservingStartChord() {
    val startCases = listOf(
      NoteName.C to ChordQuality.MAJOR,
      NoteName.A to ChordQuality.MINOR,
      NoteName.D to ChordQuality.MIN7,
      NoteName.E to ChordQuality.SEVENTH,
      NoteName.G to ChordQuality.POWER,
    )
    for (style in ProgressionStyle.entries) {
      for ((startRoot, startQuality) in startCases) {
        repeat(5) {
          val chords = ProgressionEngine.generate8Chords(startRoot, startQuality, style)
          assertEquals(8, chords.size)
          assertEquals(1, chords.first().step)
          assertEquals(8, chords.last().step)
          assertEquals(startRoot, chords.first().root)
          assertEquals(startQuality, chords.first().quality)
          assertTrue(chords.all { ChordEngine.getVoicings(it.root, it.quality).isNotEmpty() })
        }
      }
    }
  }

  @Test
  fun progressionGeneratorCoversAllQualitiesAndManyVariations() {
    val seenQualities = mutableSetOf<ChordQuality>()
    val seenSequences = mutableSetOf<String>()
    var previous = emptyList<com.example.chord.ProgressionChord>()

    repeat(60) { i ->
      val style = ProgressionStyle.entries[i % ProgressionStyle.entries.size]
      val chords = ProgressionEngine.generate8Chords(
        firstRoot = NoteName.C,
        firstQuality = ChordQuality.MAJOR,
        style = style,
        previousChords = previous,
      )
      assertEquals(8, chords.size)
      chords.forEach { seenQualities += it.quality }
      seenSequences += chords.joinToString("-") { it.symbol }
      previous = chords
    }

    assertEquals(ChordQuality.entries.toSet(), seenQualities)
    assertTrue("Expected >= 45 distinct progressions out of 60, got ${seenSequences.size}", seenSequences.size >= 45)
  }

  @Test
  fun regenerateUnlockedChordsKeepsLockedChordsAndChangesUnlocked() {
    val initial = ProgressionEngine.generate8Chords(
      firstRoot = NoteName.C,
      firstQuality = ChordQuality.MAJOR,
      style = ProgressionStyle.ALL_TYPES,
    )
    val locked = setOf(1, 4, 7)
    val updated = ProgressionEngine.regenerateUnlockedChords(
      currentChords = initial,
      lockedIndices = locked,
      firstRoot = NoteName.C,
      firstQuality = ChordQuality.MAJOR,
      style = ProgressionStyle.ALL_TYPES,
    )

    assertEquals(8, updated.size)
    for (idx in locked) {
      assertEquals(initial[idx].root, updated[idx].root)
      assertEquals(initial[idx].quality, updated[idx].quality)
      assertEquals(idx + 1, updated[idx].step)
    }
    val unlockedChanged = (0..7).any { idx ->
      idx !in locked && (updated[idx].root != initial[idx].root || updated[idx].quality != initial[idx].quality)
    }
    assertTrue("Expected at least one unlocked chord to change", unlockedChanged)
  }

  @Test
  fun replaceSingleChordChangesOnlyTargetSlot() {
    val initial = ProgressionEngine.generate8Chords(
      firstRoot = NoteName.A,
      firstQuality = ChordQuality.MINOR,
      style = ProgressionStyle.ROCK,
    )
    val targetIdx = 3
    val updated = ProgressionEngine.replaceSingleChord(
      currentChords = initial,
      targetIndex = targetIdx,
      firstRoot = NoteName.A,
      style = ProgressionStyle.ROCK,
    )

    assertEquals(8, updated.size)
    for (i in 0..7) {
      if (i == targetIdx) {
        assertTrue(
          "Expected target chord at $targetIdx to change",
          updated[i].root != initial[i].root || updated[i].quality != initial[i].quality,
        )
      } else {
        assertEquals(initial[i], updated[i])
      }
    }
  }
}
