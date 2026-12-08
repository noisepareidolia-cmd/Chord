package com.example.chord

data class ChordMatch(
  val symbol: String,
  val baseSymbol: String,
  val root: NoteName,
  val matchedQuality: ChordQuality?,
  val bassNote: NoteName,
  val isInversion: Boolean,
  val nameUk: String,
  val nameEn: String,
  val formula: String,
  val missingIntervals: List<String>,
  val extraNotes: List<NoteName>,
  val score: Int,
)

object ChordIdentifier {

  private data class FormulaSpec(
    val suffix: String,
    val linkedQuality: ChordQuality?,
    val nameUk: String,
    val nameEn: String,
    val requiredIntervals: Set<Int>,
    val optionalIntervals: Set<Int> = emptySet(),
    val intervalNames: Map<Int, String>,
    val priorityBonus: Int = 0,
  )

  private val formulas: List<FormulaSpec> = listOf(
    FormulaSpec(
      suffix = "",
      linkedQuality = ChordQuality.MAJOR,
      nameUk = "Мажор",
      nameEn = "Major",
      requiredIntervals = setOf(0, 4, 7),
      intervalNames = mapOf(0 to "1", 4 to "3", 7 to "5"),
      priorityBonus = 20,
    ),
    FormulaSpec(
      suffix = "m",
      linkedQuality = ChordQuality.MINOR,
      nameUk = "Мінор",
      nameEn = "Minor",
      requiredIntervals = setOf(0, 3, 7),
      intervalNames = mapOf(0 to "1", 3 to "♭3", 7 to "5"),
      priorityBonus = 20,
    ),
    FormulaSpec(
      suffix = "5",
      linkedQuality = ChordQuality.POWER,
      nameUk = "Квінтакорд",
      nameEn = "Power Chord",
      requiredIntervals = setOf(0, 7),
      intervalNames = mapOf(0 to "1", 7 to "5"),
      priorityBonus = 10,
    ),
    FormulaSpec(
      suffix = "7",
      linkedQuality = ChordQuality.SEVENTH,
      nameUk = "Домінантсепт",
      nameEn = "Dominant 7th",
      requiredIntervals = setOf(0, 4, 10),
      optionalIntervals = setOf(7),
      intervalNames = mapOf(0 to "1", 4 to "3", 7 to "5", 10 to "♭7"),
      priorityBonus = 16,
    ),
    FormulaSpec(
      suffix = "maj7",
      linkedQuality = ChordQuality.MAJ7,
      nameUk = "Великий мажорний септ",
      nameEn = "Major 7th",
      requiredIntervals = setOf(0, 4, 11),
      optionalIntervals = setOf(7),
      intervalNames = mapOf(0 to "1", 4 to "3", 7 to "5", 11 to "7"),
      priorityBonus = 15,
    ),
    FormulaSpec(
      suffix = "m7",
      linkedQuality = ChordQuality.MIN7,
      nameUk = "Мінорний септ",
      nameEn = "Minor 7th",
      requiredIntervals = setOf(0, 3, 10),
      optionalIntervals = setOf(7),
      intervalNames = mapOf(0 to "1", 3 to "♭3", 7 to "5", 10 to "♭7"),
      priorityBonus = 16,
    ),
    FormulaSpec(
      suffix = "m(maj7)",
      linkedQuality = ChordQuality.MIN_MAJ7,
      nameUk = "Мінорний великий септ",
      nameEn = "Minor Major 7th",
      requiredIntervals = setOf(0, 3, 11),
      optionalIntervals = setOf(7),
      intervalNames = mapOf(0 to "1", 3 to "♭3", 7 to "5", 11 to "7"),
      priorityBonus = 10,
    ),
    FormulaSpec(
      suffix = "sus2",
      linkedQuality = ChordQuality.SUS2,
      nameUk = "Затримання 2",
      nameEn = "Suspended 2nd",
      requiredIntervals = setOf(0, 2, 7),
      intervalNames = mapOf(0 to "1", 2 to "2", 7 to "5"),
      priorityBonus = 12,
    ),
    FormulaSpec(
      suffix = "sus4",
      linkedQuality = ChordQuality.SUS4,
      nameUk = "Затримання 4",
      nameEn = "Suspended 4th",
      requiredIntervals = setOf(0, 5, 7),
      intervalNames = mapOf(0 to "1", 5 to "4", 7 to "5"),
      priorityBonus = 12,
    ),
    FormulaSpec(
      suffix = "7sus4",
      linkedQuality = ChordQuality.SUS4,
      nameUk = "Септ із затриманням 4",
      nameEn = "7th Suspended 4th",
      requiredIntervals = setOf(0, 5, 10),
      optionalIntervals = setOf(7),
      intervalNames = mapOf(0 to "1", 5 to "4", 7 to "5", 10 to "♭7"),
      priorityBonus = 9,
    ),
    FormulaSpec(
      suffix = "add9",
      linkedQuality = ChordQuality.ADD9,
      nameUk = "Мажор з доданою 9",
      nameEn = "Major Add 9",
      requiredIntervals = setOf(0, 4, 2),
      optionalIntervals = setOf(7),
      intervalNames = mapOf(0 to "1", 4 to "3", 7 to "5", 2 to "9"),
      priorityBonus = 11,
    ),
    FormulaSpec(
      suffix = "m(add9)",
      linkedQuality = ChordQuality.MINOR,
      nameUk = "Мінор з доданою 9",
      nameEn = "Minor Add 9",
      requiredIntervals = setOf(0, 3, 2),
      optionalIntervals = setOf(7),
      intervalNames = mapOf(0 to "1", 3 to "♭3", 7 to "5", 2 to "9"),
      priorityBonus = 10,
    ),
    FormulaSpec(
      suffix = "6",
      linkedQuality = ChordQuality.SIXTH,
      nameUk = "Мажорний секст",
      nameEn = "Major 6th",
      requiredIntervals = setOf(0, 4, 9),
      optionalIntervals = setOf(7),
      intervalNames = mapOf(0 to "1", 4 to "3", 7 to "5", 9 to "6"),
      priorityBonus = 11,
    ),
    FormulaSpec(
      suffix = "m6",
      linkedQuality = ChordQuality.MIN6,
      nameUk = "Мінорний секст",
      nameEn = "Minor 6th",
      requiredIntervals = setOf(0, 3, 9),
      optionalIntervals = setOf(7),
      intervalNames = mapOf(0 to "1", 3 to "♭3", 7 to "5", 9 to "6"),
      priorityBonus = 11,
    ),
    FormulaSpec(
      suffix = "9",
      linkedQuality = ChordQuality.NINTH,
      nameUk = "Нонакорд",
      nameEn = "Dominant 9th",
      requiredIntervals = setOf(0, 4, 10, 2),
      optionalIntervals = setOf(7),
      intervalNames = mapOf(0 to "1", 4 to "3", 7 to "5", 10 to "♭7", 2 to "9"),
      priorityBonus = 12,
    ),
    FormulaSpec(
      suffix = "m9",
      linkedQuality = ChordQuality.MIN7,
      nameUk = "Мінорний нонакорд",
      nameEn = "Minor 9th",
      requiredIntervals = setOf(0, 3, 10, 2),
      optionalIntervals = setOf(7),
      intervalNames = mapOf(0 to "1", 3 to "♭3", 7 to "5", 10 to "♭7", 2 to "9"),
      priorityBonus = 11,
    ),
    FormulaSpec(
      suffix = "maj9",
      linkedQuality = ChordQuality.MAJ7,
      nameUk = "Великий мажорний нонакорд",
      nameEn = "Major 9th",
      requiredIntervals = setOf(0, 4, 11, 2),
      optionalIntervals = setOf(7),
      intervalNames = mapOf(0 to "1", 4 to "3", 7 to "5", 11 to "7", 2 to "9"),
      priorityBonus = 11,
    ),
    FormulaSpec(
      suffix = "dim",
      linkedQuality = ChordQuality.DIM,
      nameUk = "Зменшений",
      nameEn = "Diminished",
      requiredIntervals = setOf(0, 3, 6),
      intervalNames = mapOf(0 to "1", 3 to "♭3", 6 to "♭5"),
      priorityBonus = 13,
    ),
    FormulaSpec(
      suffix = "dim7",
      linkedQuality = ChordQuality.DIM,
      nameUk = "Зменшений септ",
      nameEn = "Diminished 7th",
      requiredIntervals = setOf(0, 3, 6, 9),
      intervalNames = mapOf(0 to "1", 3 to "♭3", 6 to "♭5", 9 to "𝄫7"),
      priorityBonus = 13,
    ),
    FormulaSpec(
      suffix = "m7♭5",
      linkedQuality = ChordQuality.MIN7,
      nameUk = "Напівзменшений",
      nameEn = "Half-Diminished",
      requiredIntervals = setOf(0, 3, 6, 10),
      intervalNames = mapOf(0 to "1", 3 to "♭3", 6 to "♭5", 10 to "♭7"),
      priorityBonus = 13,
    ),
    FormulaSpec(
      suffix = "aug",
      linkedQuality = ChordQuality.AUG,
      nameUk = "Збільшений",
      nameEn = "Augmented",
      requiredIntervals = setOf(0, 4, 8),
      intervalNames = mapOf(0 to "1", 4 to "3", 8 to "#5"),
      priorityBonus = 13,
    ),
  )

  fun identify(frets: List<Int>): List<ChordMatch> {
    val midiNotes = frets.mapIndexedNotNull { idx, fret ->
      if (fret < 0) null else ChordEngine.STANDARD_TUNING_MIDI[idx] + fret
    }
    if (midiNotes.isEmpty()) return emptyList()

    val bassMidi = midiNotes.min()
    val bassPc = bassMidi % 12
    val bassNote = NoteName.fromPitchClass(bassPc)
    val playedPcs = midiNotes.map { it % 12 }.toSet()

    // Single unique note (e.g., octave or unison)
    if (playedPcs.size == 1) {
      val root = NoteName.fromPitchClass(playedPcs.first())
      return listOf(
        ChordMatch(
          symbol = root.preferredLabel,
          baseSymbol = root.preferredLabel,
          root = root,
          matchedQuality = ChordQuality.MAJOR,
          bassNote = bassNote,
          isInversion = false,
          nameUk = "Окрема нота (${root.ukName})",
          nameEn = "Single note (${root.preferredLabel})",
          formula = "1",
          missingIntervals = emptyList(),
          extraNotes = emptyList(),
          score = 100,
        )
      )
    }

    val candidates = mutableListOf<ChordMatch>()

    // Only consider roots that are actually present in the played notes
    for (rootPc in playedPcs) {
      val root = NoteName.fromPitchClass(rootPc)
      val relIntervals = playedPcs.map { ((it - rootPc) % 12 + 12) % 12 }.toSet()
      val isRootBass = (rootPc == bassPc)

      for (spec in formulas) {
        val allChordIntervals = spec.requiredIntervals + spec.optionalIntervals
        val missingRequired = spec.requiredIntervals - relIntervals
        val extraIntervals = relIntervals - allChordIntervals

        // Allow at most 1 missing required note ONLY if >=3 notes played or it's a close match;
        // disallow if both 3rd/7th are gone or >1 extra note
        if (missingRequired.size > 1) continue
        if (extraIntervals.size > 1) continue
        if (playedPcs.size >= 3 && missingRequired.isNotEmpty() && extraIntervals.isNotEmpty()) continue
        // Don't match a 2-note interval as a 3-4 note chord unless it's a power chord (0, 7)
        if (playedPcs.size == 2 && spec.suffix != "5" && missingRequired.isNotEmpty()) continue

        // Score calculation
        var score = 100 + spec.priorityBonus
        if (isRootBass) score += 45 else score -= 12
        score -= missingRequired.size * 38
        score -= extraIntervals.size * 42

        // Reward exact coverage of optional 5th too
        val hasOptional = spec.optionalIntervals.all { it in relIntervals }
        if (spec.optionalIntervals.isNotEmpty() && hasOptional) {
          score += 6
        }
        // Prefer richer chord formulas when all intervals match cleanly
        if (missingRequired.isEmpty() && extraIntervals.isEmpty()) {
          score += allChordIntervals.size * 8
        }

        val baseSymbol = "${root.preferredLabel}${spec.suffix}"
        val symbol = if (isRootBass) baseSymbol else "$baseSymbol/${bassNote.preferredLabel}"

        val formulaStr = relIntervals.sortedBy {
          when (it) {
            0 -> 0
            2 -> 5
            else -> it
          }
        }.mapNotNull { iv ->
          spec.intervalNames[iv] ?: defaultIntervalLabel(iv)
        }.joinToString(" • ")

        val missingLabels = missingRequired.map { iv ->
          spec.intervalNames[iv] ?: defaultIntervalLabel(iv)
        }
        val extraNotes = extraIntervals.map { iv ->
          NoteName.fromPitchClass(rootPc + iv)
        }

        val ukDesc = buildString {
          append(spec.nameUk)
          if (!isRootBass) append(" (бас ${bassNote.preferredLabel})")
        }
        val enDesc = buildString {
          append(spec.nameEn)
          if (!isRootBass) append(" (${bassNote.preferredLabel} bass)")
        }

        candidates += ChordMatch(
          symbol = symbol,
          baseSymbol = baseSymbol,
          root = root,
          matchedQuality = spec.linkedQuality,
          bassNote = bassNote,
          isInversion = !isRootBass,
          nameUk = ukDesc,
          nameEn = enDesc,
          formula = formulaStr,
          missingIntervals = missingLabels,
          extraNotes = extraNotes,
          score = score,
        )
      }
    }

    // Also handle simple 2-note dyads (e.g., 1+3, 1+b3, 1+b7) if no standard chord matched cleanly
    if (candidates.isEmpty() && playedPcs.size == 2) {
      val root = bassNote
      val other = playedPcs.first { it != bassPc }
      val iv = ((other - bassPc) % 12 + 12) % 12
      val (uk, en, suf) = when (iv) {
        3 -> Triple("Мала терція (без 5)", "Minor 3rd dyad (no 5th)", "m(no5)")
        4 -> Triple("Велика терція (без 5)", "Major 3rd dyad (no 5th)", "(no5)")
        5 -> Triple("Кварта", "Fourth dyad", "sus4(no5)")
        7 -> Triple("Квінта", "Power 5th", "5")
        10 -> Triple("Мала септима", "Minor 7th shell", "7(no3,5)")
        11 -> Triple("Велика септима", "Major 7th shell", "maj7(no3,5)")
        else -> Triple("Інтервал (${defaultIntervalLabel(iv)})", "Interval (${defaultIntervalLabel(iv)})", "")
      }
      candidates += ChordMatch(
        symbol = "${root.preferredLabel}$suf",
        baseSymbol = "${root.preferredLabel}$suf",
        root = root,
        matchedQuality = if (iv == 3) ChordQuality.MINOR else ChordQuality.MAJOR,
        bassNote = bassNote,
        isInversion = false,
        nameUk = uk,
        nameEn = en,
        formula = "1 • ${defaultIntervalLabel(iv)}",
        missingIntervals = emptyList(),
        extraNotes = emptyList(),
        score = 60,
      )
    }

    return candidates
      .distinctBy { it.symbol }
      .sortedByDescending { it.score }
      .take(6)
  }

  private fun defaultIntervalLabel(semitones: Int): String = when (semitones) {
    0 -> "1"
    1 -> "♭2"
    2 -> "2"
    3 -> "♭3"
    4 -> "3"
    5 -> "4"
    6 -> "♭5"
    7 -> "5"
    8 -> "#5"
    9 -> "6"
    10 -> "♭7"
    11 -> "7"
    else -> ""
  }
}
