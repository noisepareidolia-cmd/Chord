package com.example.chord

enum class ProgressionStyle(
  val id: String,
  val nameUk: String,
  val nameEn: String,
  val defaultBpm: Int,
) {
  BLUES("blues", "Блюз", "Blues", 88),
  ROCK("rock", "Рок", "Rock", 116),
  JAZZ("jazz", "Джаз", "Jazz", 104),
  PUNK("punk", "Панк-рок", "Punk Rock", 148),
}

data class ProgressionChord(
  val step: Int, // 1..8
  val root: NoteName,
  val quality: ChordQuality,
  val roleTag: String, // e.g. "I", "IV7", "V7", "vi"
) {
  val symbol: String get() = "${root.preferredLabel}${quality.suffix}"
}

object ProgressionEngine {

  private data class StepBlueprint(
    val semitoneOffset: Int,
    val quality: ChordQuality,
    val role: String,
  )

  private fun isMinorFamily(q: ChordQuality): Boolean = q in setOf(
    ChordQuality.MINOR,
    ChordQuality.MIN7,
    ChordQuality.MIN_MAJ7,
    ChordQuality.MIN6,
    ChordQuality.DIM,
  )

  fun generate8Chords(
    firstRoot: NoteName,
    firstQuality: ChordQuality,
    style: ProgressionStyle,
  ): List<ProgressionChord> {
    val isMinor = isMinorFamily(firstQuality)
    val pattern = when (style) {
      ProgressionStyle.BLUES -> pickBluesPattern(firstQuality, isMinor)
      ProgressionStyle.ROCK -> pickRockPattern(firstQuality, isMinor)
      ProgressionStyle.JAZZ -> pickJazzPattern(firstQuality, isMinor)
      ProgressionStyle.PUNK -> pickPunkPattern(firstQuality, isMinor)
    }

    return pattern.mapIndexed { idx, step ->
      val root = NoteName.fromPitchClass(firstRoot.pitchClass + step.semitoneOffset)
      val quality = if (idx == 0) firstQuality else step.quality
      ProgressionChord(
        step = idx + 1,
        root = root,
        quality = quality,
        roleTag = step.role,
      )
    }
  }

  private fun pickBluesPattern(firstQ: ChordQuality, isMinor: Boolean): List<StepBlueprint> {
    if (isMinor) {
      val templates = listOf(
        listOf(
          StepBlueprint(0, firstQ, "i"),
          StepBlueprint(5, ChordQuality.MIN7, "iv7"),
          StepBlueprint(0, ChordQuality.MIN7, "i7"),
          StepBlueprint(0, ChordQuality.MIN7, "i7"),
          StepBlueprint(5, ChordQuality.MIN7, "iv7"),
          StepBlueprint(8, ChordQuality.SEVENTH, "♭VI7"),
          StepBlueprint(7, ChordQuality.SEVENTH, "V7"),
          StepBlueprint(0, ChordQuality.MIN7, "i7"),
        ),
        listOf(
          StepBlueprint(0, firstQ, "i"),
          StepBlueprint(0, ChordQuality.MIN6, "i6"),
          StepBlueprint(5, ChordQuality.MIN7, "iv7"),
          StepBlueprint(0, ChordQuality.MIN7, "i7"),
          StepBlueprint(8, ChordQuality.MAJ7, "♭VImaj7"),
          StepBlueprint(7, ChordQuality.SEVENTH, "V7"),
          StepBlueprint(5, ChordQuality.MIN7, "iv7"),
          StepBlueprint(7, ChordQuality.SEVENTH, "V7"),
        ),
      )
      return templates.random()
    }

    val templates = listOf(
      // Quick-change 8-bar blues
      listOf(
        StepBlueprint(0, firstQ, "I"),
        StepBlueprint(5, ChordQuality.SEVENTH, "IV7"),
        StepBlueprint(0, ChordQuality.SEVENTH, "I7"),
        StepBlueprint(0, ChordQuality.NINTH, "I9"),
        StepBlueprint(5, ChordQuality.SEVENTH, "IV7"),
        StepBlueprint(6, ChordQuality.DIM, "#IV°"),
        StepBlueprint(0, ChordQuality.SEVENTH, "I7"),
        StepBlueprint(7, ChordQuality.SEVENTH, "V7"),
      ),
      // Classic blues turnaround
      listOf(
        StepBlueprint(0, firstQ, "I"),
        StepBlueprint(0, ChordQuality.SEVENTH, "I7"),
        StepBlueprint(5, ChordQuality.NINTH, "IV9"),
        StepBlueprint(0, ChordQuality.SEVENTH, "I7"),
        StepBlueprint(7, ChordQuality.NINTH, "V9"),
        StepBlueprint(5, ChordQuality.SEVENTH, "IV7"),
        StepBlueprint(0, ChordQuality.SIXTH, "I6"),
        StepBlueprint(7, ChordQuality.SEVENTH, "V7"),
      ),
      // Texas shuffle with bII7 turnaround
      listOf(
        StepBlueprint(0, firstQ, "I"),
        StepBlueprint(5, ChordQuality.SEVENTH, "IV7"),
        StepBlueprint(0, ChordQuality.SEVENTH, "I7"),
        StepBlueprint(5, ChordQuality.SEVENTH, "IV7"),
        StepBlueprint(7, ChordQuality.SEVENTH, "V7"),
        StepBlueprint(5, ChordQuality.SEVENTH, "IV7"),
        StepBlueprint(0, ChordQuality.SEVENTH, "I7"),
        StepBlueprint(1, ChordQuality.SEVENTH, "♭II7"),
      ),
    )
    return templates.random()
  }

  private fun pickRockPattern(firstQ: ChordQuality, isMinor: Boolean): List<StepBlueprint> {
    if (isMinor) {
      val templates = listOf(
        listOf(
          StepBlueprint(0, firstQ, "i"),
          StepBlueprint(8, ChordQuality.MAJOR, "♭VI"),
          StepBlueprint(3, ChordQuality.MAJOR, "♭III"),
          StepBlueprint(10, ChordQuality.MAJOR, "♭VII"),
          StepBlueprint(0, ChordQuality.MINOR, "i"),
          StepBlueprint(5, ChordQuality.MINOR, "iv"),
          StepBlueprint(8, ChordQuality.MAJOR, "♭VI"),
          StepBlueprint(7, ChordQuality.SUS4, "Vsus4"),
        ),
        listOf(
          StepBlueprint(0, firstQ, "i"),
          StepBlueprint(10, ChordQuality.MAJOR, "♭VII"),
          StepBlueprint(8, ChordQuality.MAJOR, "♭VI"),
          StepBlueprint(7, ChordQuality.MAJOR, "V"),
          StepBlueprint(0, ChordQuality.MINOR, "i"),
          StepBlueprint(3, ChordQuality.ADD9, "♭IIIadd9"),
          StepBlueprint(5, ChordQuality.MINOR, "iv"),
          StepBlueprint(10, ChordQuality.MAJOR, "♭VII"),
        ),
      )
      return templates.random()
    }

    val templates = listOf(
      listOf(
        StepBlueprint(0, firstQ, "I"),
        StepBlueprint(7, ChordQuality.MAJOR, "V"),
        StepBlueprint(9, ChordQuality.MINOR, "vi"),
        StepBlueprint(5, ChordQuality.MAJOR, "IV"),
        StepBlueprint(0, ChordQuality.ADD9, "Iadd9"),
        StepBlueprint(10, ChordQuality.MAJOR, "♭VII"),
        StepBlueprint(5, ChordQuality.MAJOR, "IV"),
        StepBlueprint(7, ChordQuality.SUS4, "Vsus4"),
      ),
      listOf(
        StepBlueprint(0, firstQ, "I"),
        StepBlueprint(5, ChordQuality.MAJOR, "IV"),
        StepBlueprint(9, ChordQuality.MINOR, "vi"),
        StepBlueprint(7, ChordQuality.MAJOR, "V"),
        StepBlueprint(2, ChordQuality.MINOR, "ii"),
        StepBlueprint(5, ChordQuality.MAJOR, "IV"),
        StepBlueprint(0, ChordQuality.MAJOR, "I"),
        StepBlueprint(7, ChordQuality.SEVENTH, "V7"),
      ),
      listOf(
        StepBlueprint(0, firstQ, "I"),
        StepBlueprint(10, ChordQuality.MAJOR, "♭VII"),
        StepBlueprint(5, ChordQuality.MAJOR, "IV"),
        StepBlueprint(0, ChordQuality.SUS4, "Isus4"),
        StepBlueprint(9, ChordQuality.MINOR, "vi"),
        StepBlueprint(5, ChordQuality.MAJOR, "IV"),
        StepBlueprint(2, ChordQuality.MINOR, "ii"),
        StepBlueprint(7, ChordQuality.MAJOR, "V"),
      ),
    )
    return templates.random()
  }

  private fun pickJazzPattern(firstQ: ChordQuality, isMinor: Boolean): List<StepBlueprint> {
    if (isMinor) {
      val templates = listOf(
        listOf(
          StepBlueprint(0, firstQ, "im7"),
          StepBlueprint(5, ChordQuality.MIN7, "iv7"),
          StepBlueprint(10, ChordQuality.SEVENTH, "♭VII7"),
          StepBlueprint(3, ChordQuality.MAJ7, "♭IIImaj7"),
          StepBlueprint(8, ChordQuality.MAJ7, "♭VImaj7"),
          StepBlueprint(2, ChordQuality.DIM, "ii°"),
          StepBlueprint(7, ChordQuality.SEVENTH, "V7"),
          StepBlueprint(0, ChordQuality.MIN6, "im6"),
        ),
        listOf(
          StepBlueprint(0, firstQ, "im"),
          StepBlueprint(0, ChordQuality.MIN_MAJ7, "imMaj7"),
          StepBlueprint(0, ChordQuality.MIN7, "im7"),
          StepBlueprint(5, ChordQuality.NINTH, "IV9"),
          StepBlueprint(2, ChordQuality.MIN7, "ii7"),
          StepBlueprint(7, ChordQuality.SEVENTH, "V7"),
          StepBlueprint(1, ChordQuality.SEVENTH, "♭II7"),
          StepBlueprint(0, ChordQuality.MIN7, "im7"),
        ),
      )
      return templates.random()
    }

    val templates = listOf(
      // Rhythm changes / I-vi-ii-V + iii-VI-ii-V
      listOf(
        StepBlueprint(0, firstQ, "Imaj7"),
        StepBlueprint(9, ChordQuality.MIN7, "vi7"),
        StepBlueprint(2, ChordQuality.MIN7, "ii7"),
        StepBlueprint(7, ChordQuality.SEVENTH, "V7"),
        StepBlueprint(4, ChordQuality.MIN7, "iii7"),
        StepBlueprint(9, ChordQuality.SEVENTH, "VI7"),
        StepBlueprint(2, ChordQuality.MIN7, "ii7"),
        StepBlueprint(7, ChordQuality.NINTH, "V9"),
      ),
      // Autumnal / Bossa jazz cadence
      listOf(
        StepBlueprint(0, firstQ, "Imaj7"),
        StepBlueprint(2, ChordQuality.MIN7, "ii7"),
        StepBlueprint(4, ChordQuality.MIN7, "iii7"),
        StepBlueprint(3, ChordQuality.DIM, "♭iii°"),
        StepBlueprint(2, ChordQuality.MIN7, "ii7"),
        StepBlueprint(7, ChordQuality.NINTH, "V9"),
        StepBlueprint(0, ChordQuality.SIXTH, "I6"),
        StepBlueprint(1, ChordQuality.SEVENTH, "♭II7"),
      ),
      // Modal / Coltrane-inspired turnaround
      listOf(
        StepBlueprint(0, firstQ, "Imaj7"),
        StepBlueprint(5, ChordQuality.MAJ7, "IVmaj7"),
        StepBlueprint(4, ChordQuality.MIN7, "iii7"),
        StepBlueprint(9, ChordQuality.SEVENTH, "VI7"),
        StepBlueprint(2, ChordQuality.MIN7, "ii7"),
        StepBlueprint(7, ChordQuality.SEVENTH, "V7"),
        StepBlueprint(8, ChordQuality.MAJ7, "♭VImaj7"),
        StepBlueprint(7, ChordQuality.SEVENTH, "V7"),
      ),
    )
    return templates.random()
  }

  private fun pickPunkPattern(firstQ: ChordQuality, isMinor: Boolean): List<StepBlueprint> {
    if (isMinor) {
      val templates = listOf(
        listOf(
          StepBlueprint(0, firstQ, "i5"),
          StepBlueprint(8, ChordQuality.POWER, "♭VI5"),
          StepBlueprint(3, ChordQuality.POWER, "♭III5"),
          StepBlueprint(10, ChordQuality.POWER, "♭VII5"),
          StepBlueprint(0, ChordQuality.POWER, "i5"),
          StepBlueprint(5, ChordQuality.POWER, "iv5"),
          StepBlueprint(8, ChordQuality.POWER, "♭VI5"),
          StepBlueprint(7, ChordQuality.POWER, "V5"),
        ),
        listOf(
          StepBlueprint(0, firstQ, "i5"),
          StepBlueprint(10, ChordQuality.POWER, "♭VII5"),
          StepBlueprint(8, ChordQuality.POWER, "♭VI5"),
          StepBlueprint(10, ChordQuality.POWER, "♭VII5"),
          StepBlueprint(0, ChordQuality.POWER, "i5"),
          StepBlueprint(3, ChordQuality.POWER, "♭III5"),
          StepBlueprint(5, ChordQuality.POWER, "iv5"),
          StepBlueprint(7, ChordQuality.POWER, "V5"),
        ),
      )
      return templates.random()
    }

    val templates = listOf(
      // Pop-punk I-V-vi-IV double chorus
      listOf(
        StepBlueprint(0, firstQ, "I5"),
        StepBlueprint(7, ChordQuality.POWER, "V5"),
        StepBlueprint(9, ChordQuality.POWER, "vi5"),
        StepBlueprint(5, ChordQuality.POWER, "IV5"),
        StepBlueprint(0, ChordQuality.POWER, "I5"),
        StepBlueprint(7, ChordQuality.POWER, "V5"),
        StepBlueprint(5, ChordQuality.POWER, "IV5"),
        StepBlueprint(7, ChordQuality.POWER, "V5"),
      ),
      // Skate punk I-bVII-IV-V
      listOf(
        StepBlueprint(0, firstQ, "I5"),
        StepBlueprint(10, ChordQuality.POWER, "♭VII5"),
        StepBlueprint(5, ChordQuality.POWER, "IV5"),
        StepBlueprint(7, ChordQuality.POWER, "V5"),
        StepBlueprint(0, ChordQuality.POWER, "I5"),
        StepBlueprint(5, ChordQuality.POWER, "IV5"),
        StepBlueprint(9, ChordQuality.POWER, "vi5"),
        StepBlueprint(7, ChordQuality.POWER, "V5"),
      ),
      // Classic 77 punk I-IV-V-IV
      listOf(
        StepBlueprint(0, firstQ, "I5"),
        StepBlueprint(5, ChordQuality.POWER, "IV5"),
        StepBlueprint(7, ChordQuality.POWER, "V5"),
        StepBlueprint(5, ChordQuality.POWER, "IV5"),
        StepBlueprint(0, ChordQuality.POWER, "I5"),
        StepBlueprint(9, ChordQuality.POWER, "vi5"),
        StepBlueprint(5, ChordQuality.POWER, "IV5"),
        StepBlueprint(7, ChordQuality.POWER, "V5"),
      ),
    )
    return templates.random()
  }
}
