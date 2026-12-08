package com.example.chord

enum class NoteName(
  val pitchClass: Int,
  val sharpLabel: String,
  val flatLabel: String,
  val preferredLabel: String,
  val ukName: String,
) {
  C(0, "C", "C", "C", "До"),
  C_SHARP(1, "C#", "Db", "C#", "До# / Ре♭"),
  D(2, "D", "D", "D", "Ре"),
  E_FLAT(3, "D#", "Eb", "Eb", "Мі♭ / Ре#"),
  E(4, "E", "E", "E", "Мі"),
  F(5, "F", "F", "F", "Фа"),
  F_SHARP(6, "F#", "Gb", "F#", "Фа# / Соль♭"),
  G(7, "G", "G", "G", "Соль"),
  A_FLAT(8, "G#", "Ab", "Ab", "Ля♭ / Соль#"),
  A(9, "A", "A", "A", "Ля"),
  B_FLAT(10, "A#", "Bb", "Bb", "Сі♭ / Ля#"),
  B(11, "B", "B", "B", "Сі");

  companion object {
    fun fromPitchClass(pc: Int): NoteName {
      val normalized = ((pc % 12) + 12) % 12
      return entries.first { it.pitchClass == normalized }
    }
  }
}

enum class ChordQuality(
  val id: String,
  val suffix: String,
  val nameUk: String,
  val nameEn: String,
  val shortTagUk: String,
  val shortTagEn: String,
  val intervals: List<Int>,
  val intervalLabels: List<String>,
) {
  MAJOR(
    id = "major",
    suffix = "",
    nameUk = "Мажор",
    nameEn = "Major",
    shortTagUk = "Мажор",
    shortTagEn = "Maj",
    intervals = listOf(0, 4, 7),
    intervalLabels = listOf("1", "3", "5"),
  ),
  MINOR(
    id = "minor",
    suffix = "m",
    nameUk = "Мінор",
    nameEn = "Minor",
    shortTagUk = "Мінор",
    shortTagEn = "Min",
    intervals = listOf(0, 3, 7),
    intervalLabels = listOf("1", "♭3", "5"),
  ),
  SEVENTH(
    id = "dom7",
    suffix = "7",
    nameUk = "Домінантсепт",
    nameEn = "Dominant 7th",
    shortTagUk = "Септ 7",
    shortTagEn = "7",
    intervals = listOf(0, 4, 7, 10),
    intervalLabels = listOf("1", "3", "5", "♭7"),
  ),
  MAJ7(
    id = "maj7",
    suffix = "maj7",
    nameUk = "Великий мажорний септ",
    nameEn = "Major 7th",
    shortTagUk = "Maj7",
    shortTagEn = "Maj7",
    intervals = listOf(0, 4, 7, 11),
    intervalLabels = listOf("1", "3", "5", "7"),
  ),
  MIN7(
    id = "min7",
    suffix = "m7",
    nameUk = "Мінорний септ",
    nameEn = "Minor 7th",
    shortTagUk = "m7",
    shortTagEn = "m7",
    intervals = listOf(0, 3, 7, 10),
    intervalLabels = listOf("1", "♭3", "5", "♭7"),
  ),
  MIN_MAJ7(
    id = "min_maj7",
    suffix = "m(maj7)",
    nameUk = "Мінорний великий септ",
    nameEn = "Minor Major 7th",
    shortTagUk = "mMaj7",
    shortTagEn = "mMaj7",
    intervals = listOf(0, 3, 7, 11),
    intervalLabels = listOf("1", "♭3", "5", "7"),
  ),
  SUS2(
    id = "sus2",
    suffix = "sus2",
    nameUk = "Затримання 2",
    nameEn = "Suspended 2nd",
    shortTagUk = "sus2",
    shortTagEn = "sus2",
    intervals = listOf(0, 2, 7),
    intervalLabels = listOf("1", "2", "5"),
  ),
  SUS4(
    id = "sus4",
    suffix = "sus4",
    nameUk = "Затримання 4",
    nameEn = "Suspended 4th",
    shortTagUk = "sus4",
    shortTagEn = "sus4",
    intervals = listOf(0, 5, 7),
    intervalLabels = listOf("1", "4", "5"),
  ),
  ADD9(
    id = "add9",
    suffix = "add9",
    nameUk = "З доданою 9",
    nameEn = "Add 9",
    shortTagUk = "add9",
    shortTagEn = "add9",
    intervals = listOf(0, 4, 7, 2),
    intervalLabels = listOf("1", "3", "5", "9"),
  ),
  SIXTH(
    id = "6",
    suffix = "6",
    nameUk = "Мажорний секст",
    nameEn = "Major 6th",
    shortTagUk = "6",
    shortTagEn = "6",
    intervals = listOf(0, 4, 7, 9),
    intervalLabels = listOf("1", "3", "5", "6"),
  ),
  MIN6(
    id = "m6",
    suffix = "m6",
    nameUk = "Мінорний секст",
    nameEn = "Minor 6th",
    shortTagUk = "m6",
    shortTagEn = "m6",
    intervals = listOf(0, 3, 7, 9),
    intervalLabels = listOf("1", "♭3", "5", "6"),
  ),
  NINTH(
    id = "9",
    suffix = "9",
    nameUk = "Нонакорд",
    nameEn = "Dominant 9th",
    shortTagUk = "9",
    shortTagEn = "9",
    intervals = listOf(0, 4, 7, 10, 2),
    intervalLabels = listOf("1", "3", "5", "♭7", "9"),
  ),
  DIM(
    id = "dim",
    suffix = "dim",
    nameUk = "Зменшений",
    nameEn = "Diminished",
    shortTagUk = "dim",
    shortTagEn = "dim",
    intervals = listOf(0, 3, 6),
    intervalLabels = listOf("1", "♭3", "♭5"),
  ),
  AUG(
    id = "aug",
    suffix = "aug",
    nameUk = "Збільшений",
    nameEn = "Augmented",
    shortTagUk = "aug",
    shortTagEn = "aug",
    intervals = listOf(0, 4, 8),
    intervalLabels = listOf("1", "3", "#5"),
  ),
  POWER(
    id = "5",
    suffix = "5",
    nameUk = "Квінтакорд",
    nameEn = "Power Chord",
    shortTagUk = "5",
    shortTagEn = "5",
    intervals = listOf(0, 7),
    intervalLabels = listOf("1", "5"),
  );
}

enum class VoicingDifficulty {
  OPEN,
  EASY,
  BARRE,
}

data class BarreSpec(
  val fret: Int,
  val fromStringIndex: Int, // 0 = Low E (6th string) .. 5 = High e (1st string)
  val toStringIndex: Int,
  val finger: Int = 1,
)

data class ChordVoicing(
  val id: String,
  val root: NoteName,
  val quality: ChordQuality,
  val positionLabelUk: String,
  val positionLabelEn: String,
  val cagedForm: String,
  val baseFret: Int,
  val frets: List<Int>, // 6 items: Low E (6) -> High e (1); -1 = muted, 0 = open, >=1 = fret
  val fingers: List<Int>, // 6 items: 0 = open/muted, 1..4 = finger
  val barres: List<BarreSpec>,
  val difficulty: VoicingDifficulty,
  val midiNotes: List<Int?>, // 6 items: null if muted
  val noteNames: List<String?>, // 6 items: null if muted
  val intervalTags: List<String?>, // 6 items: "R", "3", "5", etc.
) {
  val chordSymbol: String get() = "${root.preferredLabel}${quality.suffix}"

  val displayStartFret: Int
    get() {
      val nonZero = frets.filter { it > 0 }
      if (nonZero.isEmpty()) return 1
      val maxFret = nonZero.max()
      val minFret = nonZero.min()
      return if (maxFret <= 5) 1 else minFret
    }
}

enum class StrumMode {
  DOWN,
  UP,
  ARPEGGIO,
}

enum class AppLanguage {
  UA,
  EN,
}
