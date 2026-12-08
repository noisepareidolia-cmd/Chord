package com.example.chord

import kotlin.random.Random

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
  ALL_TYPES("all", "Усі види", "All Types", 110),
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

  private val minorFamily = setOf(
    ChordQuality.MINOR,
    ChordQuality.MIN7,
    ChordQuality.MIN_MAJ7,
    ChordQuality.MIN6,
    ChordQuality.DIM,
  )

  private fun isMinorFamily(q: ChordQuality): Boolean = q in minorFamily

  fun generate8Chords(
    firstRoot: NoteName,
    firstQuality: ChordQuality,
    style: ProgressionStyle,
    previousChords: List<ProgressionChord> = emptyList(),
  ): List<ProgressionChord> {
    val isMinor = isMinorFamily(firstQuality)

    // Retry a few times if the generated sequence matches the previous one
    repeat(6) { attempt ->
      val pattern = when (style) {
        ProgressionStyle.BLUES -> buildBluesProgression(firstQuality, isMinor)
        ProgressionStyle.ROCK -> buildRockProgression(firstQuality, isMinor)
        ProgressionStyle.JAZZ -> buildJazzProgression(firstQuality, isMinor)
        ProgressionStyle.PUNK -> buildPunkProgression(firstQuality, isMinor)
        ProgressionStyle.ALL_TYPES -> buildAllTypesProgression(firstQuality, isMinor)
      }

      val candidate = pattern.mapIndexed { idx, step ->
        val normalizedOffset = ((step.semitoneOffset % 12) + 12) % 12
        val root = NoteName.fromPitchClass(firstRoot.pitchClass + normalizedOffset)
        val quality = if (idx == 0) firstQuality else step.quality
        val role = if (idx == 0) buildRoleTag(0, firstQuality) else step.role
        ProgressionChord(
          step = idx + 1,
          root = root,
          quality = quality,
          roleTag = role,
        )
      }

      val sameAsPrev = previousChords.size == 8 &&
        candidate.indices.all { i ->
          candidate[i].root == previousChords[i].root &&
            candidate[i].quality == previousChords[i].quality
        }

      if (!sameAsPrev || attempt == 5) {
        return candidate
      }
    }

    return emptyList()
  }

  fun regenerateUnlockedChords(
    currentChords: List<ProgressionChord>,
    lockedIndices: Set<Int>,
    firstRoot: NoteName,
    firstQuality: ChordQuality,
    style: ProgressionStyle,
  ): List<ProgressionChord> {
    if (currentChords.size != 8 || lockedIndices.isEmpty()) {
      return generate8Chords(
        firstRoot = firstRoot,
        firstQuality = firstQuality,
        style = style,
        previousChords = currentChords,
      )
    }

    val anchorRoot = currentChords[0].root
    val anchorQuality = currentChords[0].quality

    repeat(6) { attempt ->
      val fresh = generate8Chords(
        firstRoot = if (0 in lockedIndices) anchorRoot else firstRoot,
        firstQuality = if (0 in lockedIndices) anchorQuality else firstQuality,
        style = style,
      )

      val merged = currentChords.mapIndexed { idx, existing ->
        if (idx in lockedIndices) {
          existing
        } else {
          var replacement = fresh.getOrNull(idx) ?: existing
          if (replacement.root == existing.root && replacement.quality == existing.quality) {
            val backup = generate8Chords(anchorRoot, anchorQuality, style)
            val alt = backup.firstOrNull { cand ->
              cand.root != existing.root || cand.quality != existing.quality
            }
            if (alt != null) {
              replacement = alt.copy(step = idx + 1)
            }
          }
          // If step 0 is unlocked, allow its root/quality to also vary from previous step 0
          if (idx == 0 && replacement.root == existing.root && replacement.quality == existing.quality) {
            val randomStep = fresh.drop(1).firstOrNull {
              it.root != existing.root || it.quality != existing.quality
            }
            if (randomStep != null) {
              replacement = randomStep.copy(step = 1, roleTag = buildRoleTag(0, randomStep.quality))
            }
          }
          replacement.copy(step = idx + 1)
        }
      }

      val anyUnlockedChanged = currentChords.indices.any { idx ->
        idx !in lockedIndices &&
          (merged[idx].root != currentChords[idx].root || merged[idx].quality != currentChords[idx].quality)
      }
      if (anyUnlockedChanged || attempt == 5) {
        return merged
      }
    }

    return currentChords
  }

  fun replaceSingleChord(
    currentChords: List<ProgressionChord>,
    targetIndex: Int,
    firstRoot: NoteName,
    style: ProgressionStyle,
  ): List<ProgressionChord> {
    if (targetIndex !in currentChords.indices) return currentChords
    val existing = currentChords[targetIndex]
    val anchorRoot = if (targetIndex == 0) existing.root else currentChords.first().root
    val anchorQuality = if (targetIndex == 0) existing.quality else currentChords.first().quality

    repeat(10) {
      val fresh = generate8Chords(
        firstRoot = if (targetIndex == 0) firstRoot else anchorRoot,
        firstQuality = anchorQuality,
        style = style,
      )
      val candidatePool = if (targetIndex == 0) fresh.drop(1) else listOfNotNull(fresh.getOrNull(targetIndex)) + fresh
      val chosen = candidatePool.firstOrNull { cand ->
        cand.root != existing.root || cand.quality != existing.quality
      }
      if (chosen != null) {
        val role = if (targetIndex == 0) {
          buildRoleTag(0, chosen.quality)
        } else {
          chosen.roleTag
        }
        return currentChords.mapIndexed { idx, item ->
          if (idx == targetIndex) chosen.copy(step = idx + 1, roleTag = role) else item
        }
      }
    }

    // Guaranteed fallback across all roots/qualities if random draws collided
    val fallbackQuality = ChordQuality.entries.filter { it != existing.quality }.random()
    val fallbackRoot = NoteName.entries.filter { it != existing.root }.random()
    return currentChords.mapIndexed { idx, item ->
      if (idx == targetIndex) {
        val offset = ((fallbackRoot.pitchClass - anchorRoot.pitchClass) % 12 + 12) % 12
        ProgressionChord(
          step = idx + 1,
          root = fallbackRoot,
          quality = fallbackQuality,
          roleTag = buildRoleTag(if (idx == 0) 0 else offset, fallbackQuality),
        )
      } else {
        item
      }
    }
  }

  private fun step(offset: Int, quality: ChordQuality): StepBlueprint {
    val norm = ((offset % 12) + 12) % 12
    return StepBlueprint(norm, quality, buildRoleTag(norm, quality))
  }

  private fun buildRoleTag(offset: Int, quality: ChordQuality): String {
    val isMinor = quality in minorFamily
    val roman = when (((offset % 12) + 12) % 12) {
      0 -> if (isMinor) "i" else "I"
      1 -> if (isMinor) "♭ii" else "♭II"
      2 -> if (isMinor) "ii" else "II"
      3 -> if (isMinor) "♭iii" else "♭III"
      4 -> if (isMinor) "iii" else "III"
      5 -> if (isMinor) "iv" else "IV"
      6 -> if (isMinor) "#iv" else "#IV"
      7 -> if (isMinor) "v" else "V"
      8 -> if (isMinor) "♭vi" else "♭VI"
      9 -> if (isMinor) "vi" else "VI"
      10 -> if (isMinor) "♭vii" else "♭VII"
      11 -> if (isMinor) "vii" else "VII"
      else -> "I"
    }
    val suffix = when (quality) {
      ChordQuality.MAJOR -> ""
      ChordQuality.MINOR -> ""
      ChordQuality.SEVENTH -> "7"
      ChordQuality.MAJ7 -> "maj7"
      ChordQuality.MIN7 -> "7"
      ChordQuality.MIN_MAJ7 -> "mMaj7"
      ChordQuality.SUS2 -> "sus2"
      ChordQuality.SUS4 -> "sus4"
      ChordQuality.ADD9 -> "add9"
      ChordQuality.SIXTH -> "6"
      ChordQuality.MIN6 -> "6"
      ChordQuality.NINTH -> "9"
      ChordQuality.DIM -> "°"
      ChordQuality.AUG -> "+"
      ChordQuality.POWER -> "5"
    }
    return "$roman$suffix"
  }

  // ---------------- BLUES (Combinatorial 8-bar Blues & Extensions) ----------------

  private fun buildBluesProgression(firstQ: ChordQuality, isMinor: Boolean): List<StepBlueprint> {
    val result = mutableListOf(step(0, firstQ))

    val tonicQualities = if (isMinor) {
      listOf(ChordQuality.MINOR, ChordQuality.MIN7, ChordQuality.MIN6, ChordQuality.MIN_MAJ7, ChordQuality.SUS2, ChordQuality.SUS4, ChordQuality.POWER)
    } else {
      listOf(ChordQuality.SEVENTH, ChordQuality.NINTH, ChordQuality.SIXTH, ChordQuality.MAJOR, ChordQuality.ADD9, ChordQuality.SUS4, ChordQuality.SUS2, ChordQuality.POWER)
    }
    val subdominantQualities = if (isMinor) {
      listOf(ChordQuality.MIN7, ChordQuality.MINOR, ChordQuality.MIN6, ChordQuality.SUS4, ChordQuality.NINTH, ChordQuality.SEVENTH)
    } else {
      listOf(ChordQuality.SEVENTH, ChordQuality.NINTH, ChordQuality.SIXTH, ChordQuality.MAJOR, ChordQuality.SUS4, ChordQuality.ADD9)
    }
    val dominantQualities = listOf(
      ChordQuality.SEVENTH, ChordQuality.NINTH, ChordQuality.AUG, ChordQuality.SUS4, ChordQuality.MAJOR, ChordQuality.POWER,
    )
    val passingDimOrAlt = listOf(
      ChordQuality.DIM, ChordQuality.SEVENTH, ChordQuality.NINTH, ChordQuality.AUG, ChordQuality.MAJ7,
    )

    // Bar 2: quick-change IV, chromatic walk, or tonic variation
    val bar2Offset = listOf(5, 5, 0, 2, 10).random()
    val bar2Q = when (bar2Offset) {
      5 -> subdominantQualities.random()
      2 -> listOf(ChordQuality.MIN7, ChordQuality.SEVENTH, ChordQuality.DIM).random()
      10 -> listOf(ChordQuality.SEVENTH, ChordQuality.NINTH, ChordQuality.MAJOR).random()
      else -> tonicQualities.filter { it != firstQ || Random.nextBoolean() }.random()
    }
    result += step(bar2Offset, bar2Q)

    // Bar 3: back to tonic or mediant/line-cliché
    val bar3Offset = listOf(0, 0, 0, 3, 4).random()
    val bar3Q = when (bar3Offset) {
      0 -> tonicQualities.random()
      3 -> listOf(ChordQuality.MAJ7, ChordQuality.MAJOR, ChordQuality.ADD9, ChordQuality.DIM).random()
      else -> listOf(ChordQuality.MIN7, ChordQuality.DIM, ChordQuality.SEVENTH).random()
    }
    result += step(bar3Offset, bar3Q)

    // Bar 4: setup to IV (dominant/aug/sus/dim or chromatic I7 -> IV)
    val bar4Offset = listOf(0, 0, 5, 6, 7).random()
    val bar4Q = when (bar4Offset) {
      0 -> listOf(ChordQuality.SEVENTH, ChordQuality.NINTH, ChordQuality.AUG, ChordQuality.SUS4, ChordQuality.MIN_MAJ7).random()
      6 -> ChordQuality.DIM
      else -> dominantQualities.random()
    }
    result += step(bar4Offset, bar4Q)

    // Bar 5: IV chord (or ii7)
    val bar5Offset = listOf(5, 5, 5, 2).random()
    result += step(bar5Offset, if (bar5Offset == 5) subdominantQualities.random() else ChordQuality.MIN7)

    // Bar 6: #IVdim, bVI, iv, or chromatic walk
    val bar6Offset = if (isMinor) listOf(8, 6, 5, 2, 1).random() else listOf(6, 5, 8, 9, 10).random()
    val bar6Q = when (bar6Offset) {
      6 -> ChordQuality.DIM
      8 -> listOf(ChordQuality.SEVENTH, ChordQuality.MAJ7, ChordQuality.NINTH, ChordQuality.AUG).random()
      9 -> listOf(ChordQuality.MIN7, ChordQuality.SEVENTH, ChordQuality.MIN6).random()
      10 -> listOf(ChordQuality.SEVENTH, ChordQuality.NINTH, ChordQuality.MAJOR).random()
      else -> passingDimOrAlt.random()
    }
    result += step(bar6Offset, bar6Q)

    // Bar 7: Tonic / vi / ii turnaround prep
    val bar7Offset = listOf(0, 0, 2, 9, 7).random()
    val bar7Q = when (bar7Offset) {
      0 -> tonicQualities.random()
      2 -> listOf(ChordQuality.MIN7, ChordQuality.SEVENTH, ChordQuality.NINTH, ChordQuality.MIN6).random()
      9 -> listOf(ChordQuality.MIN7, ChordQuality.SEVENTH, ChordQuality.AUG).random()
      else -> dominantQualities.random()
    }
    result += step(bar7Offset, bar7Q)

    // Bar 8: Turnaround (V7, V9, Vaug, bII7, IV7, dim)
    val bar8Offset = listOf(7, 7, 7, 1, 5, 11).random()
    val bar8Q = when (bar8Offset) {
      1 -> listOf(ChordQuality.SEVENTH, ChordQuality.NINTH, ChordQuality.MAJ7).random()
      11 -> ChordQuality.DIM
      5 -> subdominantQualities.random()
      else -> dominantQualities.random()
    }
    result += step(bar8Offset, bar8Q)

    return result
  }

  // ---------------- ROCK (Harmonic State Machine + All Extensions) ----------------

  private fun buildRockProgression(firstQ: ChordQuality, isMinor: Boolean): List<StepBlueprint> {
    val result = mutableListOf(step(0, firstQ))

    val transitions: Map<Int, List<Int>> = if (isMinor) {
      mapOf(
        0 to listOf(8, 10, 3, 5, 7, 2, 6),
        8 to listOf(10, 3, 5, 7, 0, 1),
        10 to listOf(0, 8, 3, 5, 7),
        3 to listOf(8, 10, 5, 0, 7, 2),
        5 to listOf(7, 8, 10, 0, 3, 6),
        7 to listOf(0, 8, 5, 10, 3),
        2 to listOf(7, 5, 0, 8),
        6 to listOf(7, 5, 0),
        1 to listOf(0, 7, 8),
      )
    } else {
      mapOf(
        0 to listOf(7, 5, 9, 10, 2, 4, 8, 3, 6),
        7 to listOf(0, 9, 5, 10, 2, 8),
        5 to listOf(7, 0, 9, 2, 10, 6, 8),
        9 to listOf(5, 7, 2, 4, 0, 8, 10),
        10 to listOf(5, 0, 7, 3, 8, 2),
        2 to listOf(7, 5, 0, 9, 4),
        4 to listOf(9, 5, 2, 7, 0),
        8 to listOf(10, 5, 7, 0, 3),
        3 to listOf(10, 8, 5, 0, 7),
        6 to listOf(7, 5, 0),
      )
    }

    var currentOffset = 0
    for (bar in 2..8) {
      val nextOptions = transitions[currentOffset] ?: listOf(0, 5, 7, 9, 10)
      var nextOffset = if (bar == 8) {
        // Strong turnaround ending
        if (isMinor) listOf(7, 10, 8, 5, 1).random() else listOf(7, 5, 10, 2, 9).random()
      } else {
        // Avoid repeating same root 3 times in a row
        val filtered = nextOptions.filter { it != currentOffset }
        (if (filtered.isNotEmpty()) filtered else nextOptions).random()
      }
      if (bar == 7 && nextOffset == 7) nextOffset = if (isMinor) 5 else 2

      val quality = pickRockQualityForOffset(nextOffset, isMinor, bar)
      result += step(nextOffset, quality)
      currentOffset = nextOffset
    }
    return result
  }

  private fun pickRockQualityForOffset(offset: Int, isMinor: Boolean, bar: Int): ChordQuality {
    val majorPool = listOf(
      ChordQuality.MAJOR, ChordQuality.MAJOR, ChordQuality.SUS2, ChordQuality.SUS4,
      ChordQuality.ADD9, ChordQuality.MAJ7, ChordQuality.SIXTH, ChordQuality.POWER,
    )
    val minorPool = listOf(
      ChordQuality.MINOR, ChordQuality.MINOR, ChordQuality.MIN7, ChordQuality.MIN6,
      ChordQuality.SUS2, ChordQuality.SUS4, ChordQuality.ADD9, ChordQuality.MIN_MAJ7,
    )
    val domPool = listOf(
      ChordQuality.MAJOR, ChordQuality.SEVENTH, ChordQuality.SUS4, ChordQuality.NINTH,
      ChordQuality.AUG, ChordQuality.POWER, ChordQuality.SUS2,
    )
    val colorAccent = Random.nextInt(100) < 18

    return when (offset) {
      0 -> if (isMinor) minorPool.random() else majorPool.random()
      5 -> if (isMinor) minorPool.random() else majorPool.random()
      7 -> if (bar == 8) listOf(ChordQuality.SUS4, ChordQuality.SEVENTH, ChordQuality.MAJOR, ChordQuality.AUG, ChordQuality.NINTH).random() else domPool.random()
      9 -> if (isMinor) majorPool.random() else minorPool.random()
      2 -> if (colorAccent) listOf(ChordQuality.DIM, ChordQuality.NINTH, ChordQuality.SUS2).random() else minorPool.random()
      4 -> if (colorAccent) listOf(ChordQuality.SEVENTH, ChordQuality.AUG, ChordQuality.MAJ7).random() else minorPool.random()
      6 -> listOf(ChordQuality.DIM, ChordQuality.MIN7, ChordQuality.SEVENTH).random()
      11 -> listOf(ChordQuality.DIM, ChordQuality.MINOR, ChordQuality.SEVENTH).random()
      1 -> listOf(ChordQuality.MAJ7, ChordQuality.SEVENTH, ChordQuality.MAJOR, ChordQuality.POWER).random()
      else -> if (isMinor && offset in setOf(3, 8, 10)) majorPool.random() else listOf(ChordQuality.MAJOR, ChordQuality.ADD9, ChordQuality.MAJ7, ChordQuality.SUS2, ChordQuality.POWER).random()
    }
  }

  // ---------------- JAZZ (ii-V-I, Tritone Subs, Diminished Passing, Altered, Modal) ----------------

  private fun buildJazzProgression(firstQ: ChordQuality, isMinor: Boolean): List<StepBlueprint> {
    val result = mutableListOf(step(0, firstQ))

    val jazzTransitions: Map<Int, List<Int>> = if (isMinor) {
      mapOf(
        0 to listOf(2, 5, 10, 8, 3, 6, 11),
        2 to listOf(7, 1, 5, 10),
        5 to listOf(10, 7, 2, 8, 6),
        10 to listOf(3, 0, 8, 7),
        3 to listOf(8, 2, 6, 5),
        8 to listOf(2, 7, 1, 5, 0),
        7 to listOf(0, 8, 3, 5),
        1 to listOf(0, 7, 8),
        6 to listOf(7, 5, 2),
        11 to listOf(0, 3, 7),
      )
    } else {
      mapOf(
        0 to listOf(9, 2, 5, 4, 1, 8, 3, 6, 10),
        4 to listOf(9, 3, 2, 8, 5),
        9 to listOf(2, 5, 8, 7, 1),
        2 to listOf(7, 1, 5, 10, 8),
        7 to listOf(0, 4, 9, 8, 3, 5),
        5 to listOf(10, 6, 2, 4, 7, 0),
        10 to listOf(0, 9, 2, 7),
        8 to listOf(7, 1, 2, 3, 0),
        3 to listOf(2, 8, 10, 0),
        1 to listOf(0, 7, 2),
        6 to listOf(5, 7, 4, 2),
      )
    }

    var currentOffset = 0
    for (bar in 2..8) {
      val options = jazzTransitions[currentOffset] ?: listOf(2, 7, 0, 9, 5)
      val nextOffset = when (bar) {
        7 -> listOf(2, 5, 6, 9, 4).random()
        8 -> listOf(7, 1, 10, 11, 7).random()
        else -> options.random()
      }
      val quality = pickJazzQuality(nextOffset, isMinor)
      result += step(nextOffset, quality)
      currentOffset = nextOffset
    }
    return result
  }

  private fun pickJazzQuality(offset: Int, isMinor: Boolean): ChordQuality {
    return when (offset) {
      0 -> if (isMinor) {
        listOf(ChordQuality.MIN7, ChordQuality.MIN6, ChordQuality.MIN_MAJ7, ChordQuality.MINOR, ChordQuality.SUS4).random()
      } else {
        listOf(ChordQuality.MAJ7, ChordQuality.SIXTH, ChordQuality.ADD9, ChordQuality.SUS2, ChordQuality.SEVENTH, ChordQuality.AUG).random()
      }
      2 -> listOf(ChordQuality.MIN7, ChordQuality.MIN6, ChordQuality.DIM, ChordQuality.SEVENTH, ChordQuality.NINTH, ChordQuality.MIN_MAJ7).random()
      4 -> listOf(ChordQuality.MIN7, ChordQuality.SEVENTH, ChordQuality.MAJ7, ChordQuality.AUG, ChordQuality.MIN6).random()
      5 -> if (isMinor) {
        listOf(ChordQuality.MIN7, ChordQuality.MIN6, ChordQuality.NINTH, ChordQuality.SEVENTH, ChordQuality.MIN_MAJ7).random()
      } else {
        listOf(ChordQuality.MAJ7, ChordQuality.SEVENTH, ChordQuality.NINTH, ChordQuality.SIXTH, ChordQuality.SUS4).random()
      }
      7 -> listOf(ChordQuality.SEVENTH, ChordQuality.NINTH, ChordQuality.AUG, ChordQuality.SUS4, ChordQuality.POWER).random()
      9 -> listOf(ChordQuality.MIN7, ChordQuality.SEVENTH, ChordQuality.NINTH, ChordQuality.MIN6, ChordQuality.ADD9).random()
      1 -> listOf(ChordQuality.SEVENTH, ChordQuality.NINTH, ChordQuality.MAJ7, ChordQuality.DIM).random()
      3 -> listOf(ChordQuality.DIM, ChordQuality.MAJ7, ChordQuality.NINTH, ChordQuality.ADD9).random()
      6 -> listOf(ChordQuality.DIM, ChordQuality.MIN7, ChordQuality.SEVENTH).random()
      8 -> listOf(ChordQuality.MAJ7, ChordQuality.SEVENTH, ChordQuality.NINTH, ChordQuality.AUG, ChordQuality.SIXTH).random()
      10 -> listOf(ChordQuality.SEVENTH, ChordQuality.NINTH, ChordQuality.MAJ7, ChordQuality.SUS2).random()
      11 -> listOf(ChordQuality.DIM, ChordQuality.MIN7, ChordQuality.SEVENTH).random()
      else -> ChordQuality.entries.random()
    }
  }

  // ---------------- PUNK ROCK (Fast Riffs, Power, Sus, Modal & Post-Punk Colors) ----------------

  private fun buildPunkProgression(firstQ: ChordQuality, isMinor: Boolean): List<StepBlueprint> {
    val result = mutableListOf(step(0, firstQ))

    val punkOffsets = if (isMinor) {
      listOf(0, 3, 5, 7, 8, 10, 1, 6)
    } else {
      listOf(0, 2, 4, 5, 7, 9, 10, 8, 3)
    }

    var prev = 0
    for (bar in 2..8) {
      val nextOffset = when {
        bar == 8 -> if (isMinor) listOf(7, 10, 8, 5).random() else listOf(7, 5, 10, 9).random()
        bar == 5 -> listOf(0, 5, 8, 9).random()
        else -> {
          val pool = punkOffsets.filter { it != prev }
          pool.random()
        }
      }

      // Mostly punchy power/major/minor/sus, with occasional post-punk / melodic-punk chord colors
      val quality = when {
        Random.nextInt(100) < 55 -> ChordQuality.POWER
        Random.nextInt(100) < 78 -> when (nextOffset) {
          0, 5 -> if (isMinor) listOf(ChordQuality.MINOR, ChordQuality.SUS2, ChordQuality.SUS4, ChordQuality.ADD9).random()
          else listOf(ChordQuality.MAJOR, ChordQuality.SUS2, ChordQuality.SUS4, ChordQuality.ADD9).random()
          7 -> listOf(ChordQuality.MAJOR, ChordQuality.SUS4, ChordQuality.SEVENTH, ChordQuality.POWER).random()
          2, 4, 9 -> listOf(ChordQuality.MINOR, ChordQuality.MIN7, ChordQuality.POWER, ChordQuality.SUS2).random()
          6 -> listOf(ChordQuality.DIM, ChordQuality.POWER).random()
          else -> listOf(ChordQuality.MAJOR, ChordQuality.POWER, ChordQuality.ADD9).random()
        }
        else -> ChordQuality.entries.random()
      }

      result += step(nextOffset, quality)
      prev = nextOffset
    }
    return result
  }

  // ---------------- ALL TYPES (Maximum Harmonic Diversity Across All 15 Chord Qualities) ----------------

  private fun buildAllTypesProgression(firstQ: ChordQuality, isMinor: Boolean): List<StepBlueprint> {
    val result = mutableListOf(step(0, firstQ))

    // Shuffle all 15 chord qualities so every 8-bar progression samples broadly without duplicates
    val shuffledQualities = ChordQuality.entries.shuffled().toMutableList()
    // Ensure rare/colorful qualities appear often
    val richOffsets = if (isMinor) {
      listOf(0, 2, 3, 5, 6, 7, 8, 10, 1, 11, 4, 9)
    } else {
      listOf(0, 2, 4, 5, 7, 9, 10, 8, 3, 1, 6, 11)
    }

    var currentOffset = 0
    for (bar in 2..8) {
      // Smooth musical movement bias (fourths/fifths, steps, thirds, or chromatic passing)
      val preferredSteps = listOf(5, 7, 2, 10, 3, 4, 8, 9, 1, 11, 6)
      val candidates = preferredSteps.map { (currentOffset + it) % 12 }.filter { it in richOffsets }
      val nextOffset = if (bar == 8) {
        listOf(7, 1, 5, 10, 11, 6).random()
      } else {
        (if (candidates.isNotEmpty()) candidates else richOffsets).random()
      }

      // Pick a quality that hasn't been used yet in this progression when possible
      val usedSoFar = result.map { it.quality }.toSet()
      val available = shuffledQualities.filter { it !in usedSoFar }
      val nextQuality = when {
        available.isNotEmpty() -> available.random()
        else -> ChordQuality.entries.random()
      }

      result += step(nextOffset, nextQuality)
      currentOffset = nextOffset
    }
    return result
  }
}
