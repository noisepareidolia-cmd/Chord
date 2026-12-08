package com.example.chord

object ChordEngine {

  // Standard tuning MIDI note numbers: Low E (6) -> High e (1)
  // E2=40, A2=45, D3=50, G3=55, B3=59, E4=64
  val STANDARD_TUNING_MIDI = listOf(40, 45, 50, 55, 59, 64)
  val STRING_NAMES = listOf("E", "A", "D", "G", "B", "e")

  private data class VoicingTemplate(
    val quality: ChordQuality,
    val formName: String,
    val labelUk: String,
    val labelEn: String,
    val offsets: List<Int>, // -1 = muted, >=0 = offset from baseFret
    val rootPitchAtBase0: Int, // pitch class (0..11) when baseFret == 0
    val openFingers: List<Int>?, // non-null if playable as open chord at baseFret == 0
    val movableFingers: List<Int>?, // non-null if playable as movable chord at baseFret >= 1
    val movableBarres: List<BarreTemplate> = emptyList(),
    val openOnly: Boolean = false,
  )

  private data class BarreTemplate(
    val offset: Int,
    val fromString: Int,
    val toString: Int,
    val finger: Int = 1,
  )

  private val templates: List<VoicingTemplate> = listOf(
    // ---------------- MAJOR ----------------
    VoicingTemplate(
      quality = ChordQuality.MAJOR,
      formName = "C",
      labelUk = "Відкрита (форма C)",
      labelEn = "Open (C shape)",
      offsets = listOf(-1, 3, 2, 0, 1, 0),
      rootPitchAtBase0 = 0, // C
      openFingers = listOf(0, 3, 2, 0, 1, 0),
      movableFingers = listOf(0, 4, 3, 1, 2, 1),
      movableBarres = listOf(BarreTemplate(0, 3, 5, 1)),
    ),
    VoicingTemplate(
      quality = ChordQuality.MAJOR,
      formName = "A",
      labelUk = "Форма A (баре від 5-ї)",
      labelEn = "A shape (5th str. barre)",
      offsets = listOf(-1, 0, 2, 2, 2, 0),
      rootPitchAtBase0 = 9, // A
      openFingers = listOf(0, 0, 1, 2, 3, 0),
      movableFingers = listOf(0, 1, 3, 3, 3, 1),
      movableBarres = listOf(BarreTemplate(0, 1, 5, 1), BarreTemplate(2, 2, 4, 3)),
    ),
    VoicingTemplate(
      quality = ChordQuality.MAJOR,
      formName = "G",
      labelUk = "Відкрита (форма G)",
      labelEn = "Open (G shape)",
      offsets = listOf(3, 2, 0, 0, 0, 3),
      rootPitchAtBase0 = 7, // G
      openFingers = listOf(2, 1, 0, 0, 0, 3),
      movableFingers = null,
      openOnly = true,
    ),
    VoicingTemplate(
      quality = ChordQuality.MAJOR,
      formName = "G",
      labelUk = "Форма G (верхні струни)",
      labelEn = "G shape (treble)",
      offsets = listOf(-1, -1, 0, 0, 0, 3),
      rootPitchAtBase0 = 7, // G
      openFingers = null,
      movableFingers = listOf(0, 0, 1, 1, 1, 4),
      movableBarres = listOf(BarreTemplate(0, 2, 4, 1)),
    ),
    VoicingTemplate(
      quality = ChordQuality.MAJOR,
      formName = "E",
      labelUk = "Форма E (баре від 6-ї)",
      labelEn = "E shape (6th str. barre)",
      offsets = listOf(0, 2, 2, 1, 0, 0),
      rootPitchAtBase0 = 4, // E
      openFingers = listOf(0, 2, 3, 1, 0, 0),
      movableFingers = listOf(1, 3, 4, 2, 1, 1),
      movableBarres = listOf(BarreTemplate(0, 0, 5, 1)),
    ),
    VoicingTemplate(
      quality = ChordQuality.MAJOR,
      formName = "D",
      labelUk = "Форма D (від 4-ї струни)",
      labelEn = "D shape (4th str. root)",
      offsets = listOf(-1, -1, 0, 2, 3, 2),
      rootPitchAtBase0 = 2, // D
      openFingers = listOf(0, 0, 0, 1, 3, 2),
      movableFingers = listOf(0, 0, 1, 2, 4, 3),
    ),

    // ---------------- MINOR ----------------
    VoicingTemplate(
      quality = ChordQuality.MINOR,
      formName = "Em",
      labelUk = "Форма Em (баре від 6-ї)",
      labelEn = "Em shape (6th str. barre)",
      offsets = listOf(0, 2, 2, 0, 0, 0),
      rootPitchAtBase0 = 4, // E
      openFingers = listOf(0, 2, 3, 0, 0, 0),
      movableFingers = listOf(1, 3, 4, 1, 1, 1),
      movableBarres = listOf(BarreTemplate(0, 0, 5, 1)),
    ),
    VoicingTemplate(
      quality = ChordQuality.MINOR,
      formName = "Am",
      labelUk = "Форма Am (баре від 5-й)",
      labelEn = "Am shape (5th str. barre)",
      offsets = listOf(-1, 0, 2, 2, 1, 0),
      rootPitchAtBase0 = 9, // A
      openFingers = listOf(0, 0, 2, 3, 1, 0),
      movableFingers = listOf(0, 1, 3, 4, 2, 1),
      movableBarres = listOf(BarreTemplate(0, 1, 5, 1)),
    ),
    VoicingTemplate(
      quality = ChordQuality.MINOR,
      formName = "Dm",
      labelUk = "Форма Dm (від 4-ї струни)",
      labelEn = "Dm shape (4th str. root)",
      offsets = listOf(-1, -1, 0, 2, 3, 1),
      rootPitchAtBase0 = 2, // D
      openFingers = listOf(0, 0, 0, 2, 3, 1),
      movableFingers = listOf(0, 0, 1, 3, 4, 2),
    ),
    VoicingTemplate(
      quality = ChordQuality.MINOR,
      formName = "Cm",
      labelUk = "Форма Cm (без баре)",
      labelEn = "Cm shape (compact)",
      offsets = listOf(-1, 3, 1, 0, 1, -1),
      rootPitchAtBase0 = 0, // C
      openFingers = listOf(0, 4, 2, 0, 1, 0),
      movableFingers = listOf(0, 4, 2, 1, 3, 0),
    ),
    VoicingTemplate(
      quality = ChordQuality.MINOR,
      formName = "Gm",
      labelUk = "Форма Gm (верхній гриф)",
      labelEn = "Gm shape (treble)",
      offsets = listOf(-1, -1, 0, 3, 3, 3),
      rootPitchAtBase0 = 7, // G
      openFingers = listOf(0, 0, 0, 1, 2, 3),
      movableFingers = listOf(0, 0, 1, 3, 3, 3),
      movableBarres = listOf(BarreTemplate(3, 3, 5, 3)),
    ),

    // ---------------- DOMINANT 7 ----------------
    VoicingTemplate(
      quality = ChordQuality.SEVENTH,
      formName = "E7",
      labelUk = "Форма E7 (від 6-ї струни)",
      labelEn = "E7 shape (6th str.)",
      offsets = listOf(0, 2, 0, 1, 0, 0),
      rootPitchAtBase0 = 4,
      openFingers = listOf(0, 2, 0, 1, 0, 0),
      movableFingers = listOf(1, 3, 1, 2, 1, 1),
      movableBarres = listOf(BarreTemplate(0, 0, 5, 1)),
    ),
    VoicingTemplate(
      quality = ChordQuality.SEVENTH,
      formName = "A7",
      labelUk = "Форма A7 (від 5-ї струни)",
      labelEn = "A7 shape (5th str.)",
      offsets = listOf(-1, 0, 2, 0, 2, 0),
      rootPitchAtBase0 = 9,
      openFingers = listOf(0, 0, 2, 0, 3, 0),
      movableFingers = listOf(0, 1, 3, 1, 4, 1),
      movableBarres = listOf(BarreTemplate(0, 1, 5, 1)),
    ),
    VoicingTemplate(
      quality = ChordQuality.SEVENTH,
      formName = "C7",
      labelUk = "Форма C7 (від 5-ї струни)",
      labelEn = "C7 shape (5th str.)",
      offsets = listOf(-1, 3, 2, 3, 1, 0),
      rootPitchAtBase0 = 0,
      openFingers = listOf(0, 3, 2, 4, 1, 0),
      movableFingers = null,
      openOnly = true,
    ),
    VoicingTemplate(
      quality = ChordQuality.SEVENTH,
      formName = "C7",
      labelUk = "Форма C7 (джаз-бокс)",
      labelEn = "C7 shape (movable)",
      offsets = listOf(-1, 2, 1, 2, 0, -1),
      rootPitchAtBase0 = 11, // B7 open/movable! (B, D#, A, B)
      openFingers = listOf(0, 2, 1, 3, 0, 0),
      movableFingers = listOf(0, 3, 2, 4, 1, 0),
    ),
    VoicingTemplate(
      quality = ChordQuality.SEVENTH,
      formName = "D7",
      labelUk = "Форма D7 (від 4-ї струни)",
      labelEn = "D7 shape (4th str.)",
      offsets = listOf(-1, -1, 0, 2, 1, 2),
      rootPitchAtBase0 = 2,
      openFingers = listOf(0, 0, 0, 2, 1, 3),
      movableFingers = listOf(0, 0, 1, 3, 2, 4),
    ),
    VoicingTemplate(
      quality = ChordQuality.SEVENTH,
      formName = "G7",
      labelUk = "Відкрита (форма G7)",
      labelEn = "Open (G7 shape)",
      offsets = listOf(3, 2, 0, 0, 0, 1),
      rootPitchAtBase0 = 7,
      openFingers = listOf(3, 2, 0, 0, 0, 1),
      movableFingers = null,
      openOnly = true,
    ),
    VoicingTemplate(
      quality = ChordQuality.SEVENTH,
      formName = "Shell 7",
      labelUk = "Джаз-шел (6-та струна)",
      labelEn = "Shell 7 (6th str.)",
      offsets = listOf(0, -1, 0, 1, 0, -1),
      rootPitchAtBase0 = 4, // E7 shell
      openFingers = listOf(0, 0, 0, 1, 0, 0),
      movableFingers = listOf(1, 0, 2, 4, 3, 0),
    ),

    // ---------------- MAJ7 ----------------
    VoicingTemplate(
      quality = ChordQuality.MAJ7,
      formName = "Cmaj7",
      labelUk = "Відкрита (форма Cmaj7)",
      labelEn = "Open (Cmaj7 shape)",
      offsets = listOf(-1, 3, 2, 0, 0, 0),
      rootPitchAtBase0 = 0,
      openFingers = listOf(0, 3, 2, 0, 0, 0),
      movableFingers = null,
      openOnly = true,
    ),
    VoicingTemplate(
      quality = ChordQuality.MAJ7,
      formName = "Amaj7",
      labelUk = "Форма Amaj7 (від 5-ї)",
      labelEn = "Amaj7 shape (5th str.)",
      offsets = listOf(-1, 0, 2, 1, 2, 0),
      rootPitchAtBase0 = 9,
      openFingers = listOf(0, 0, 2, 1, 3, 0),
      movableFingers = listOf(0, 1, 3, 2, 4, 1),
      movableBarres = listOf(BarreTemplate(0, 1, 5, 1)),
    ),
    VoicingTemplate(
      quality = ChordQuality.MAJ7,
      formName = "Dmaj7",
      labelUk = "Форма Dmaj7 (від 4-ї)",
      labelEn = "Dmaj7 shape (4th str.)",
      offsets = listOf(-1, -1, 0, 2, 2, 2),
      rootPitchAtBase0 = 2,
      openFingers = listOf(0, 0, 0, 1, 1, 1),
      movableFingers = listOf(0, 0, 1, 3, 3, 3),
      movableBarres = listOf(BarreTemplate(2, 3, 5, 3)),
    ),
    VoicingTemplate(
      quality = ChordQuality.MAJ7,
      formName = "Emaj7",
      labelUk = "Відкрита (форма Emaj7)",
      labelEn = "Open (Emaj7 shape)",
      offsets = listOf(0, 2, 1, 1, 0, 0),
      rootPitchAtBase0 = 4,
      openFingers = listOf(0, 3, 1, 2, 0, 0),
      movableFingers = null,
      openOnly = true,
    ),
    VoicingTemplate(
      quality = ChordQuality.MAJ7,
      formName = "Emaj7",
      labelUk = "Форма Emaj7 (від 6-ї)",
      labelEn = "Emaj7 shape (6th str.)",
      offsets = listOf(0, -1, 1, 1, 0, -1),
      rootPitchAtBase0 = 4,
      openFingers = null,
      movableFingers = listOf(1, 0, 3, 4, 2, 0),
    ),
    VoicingTemplate(
      quality = ChordQuality.MAJ7,
      formName = "Fmaj7",
      labelUk = "Форма Fmaj7 (4-3-2-1)",
      labelEn = "Fmaj7 shape (4th str.)",
      offsets = listOf(-1, -1, 3, 2, 1, 0),
      rootPitchAtBase0 = 5,
      openFingers = listOf(0, 0, 3, 2, 1, 0),
      movableFingers = listOf(0, 0, 4, 3, 2, 1),
    ),
    VoicingTemplate(
      quality = ChordQuality.MAJ7,
      formName = "Gmaj7",
      labelUk = "Відкрита (форма Gmaj7)",
      labelEn = "Open (Gmaj7 shape)",
      offsets = listOf(3, 2, 0, 0, 0, 2),
      rootPitchAtBase0 = 7,
      openFingers = listOf(3, 2, 0, 0, 0, 1),
      movableFingers = null,
      openOnly = true,
    ),

    // ---------------- MIN7 ----------------
    VoicingTemplate(
      quality = ChordQuality.MIN7,
      formName = "Em7",
      labelUk = "Форма Em7 (баре від 6-ї)",
      labelEn = "Em7 shape (6th str. barre)",
      offsets = listOf(0, 2, 0, 0, 0, 0),
      rootPitchAtBase0 = 4,
      openFingers = listOf(0, 2, 0, 0, 0, 0),
      movableFingers = listOf(1, 3, 1, 1, 1, 1),
      movableBarres = listOf(BarreTemplate(0, 0, 5, 1)),
    ),
    VoicingTemplate(
      quality = ChordQuality.MIN7,
      formName = "Em7*",
      labelUk = "Джаз-шел m7 (від 6-ї)",
      labelEn = "Jazz m7 shell (6th str.)",
      offsets = listOf(0, -1, 0, 0, 0, -1),
      rootPitchAtBase0 = 4,
      openFingers = null,
      movableFingers = listOf(1, 0, 2, 3, 4, 0),
    ),
    VoicingTemplate(
      quality = ChordQuality.MIN7,
      formName = "Am7",
      labelUk = "Форма Am7 (баре від 5-й)",
      labelEn = "Am7 shape (5th str. barre)",
      offsets = listOf(-1, 0, 2, 0, 1, 0),
      rootPitchAtBase0 = 9,
      openFingers = listOf(0, 0, 2, 0, 1, 0),
      movableFingers = listOf(0, 1, 3, 1, 2, 1),
      movableBarres = listOf(BarreTemplate(0, 1, 5, 1)),
    ),
    VoicingTemplate(
      quality = ChordQuality.MIN7,
      formName = "Dm7",
      labelUk = "Форма Dm7 (від 4-ї струни)",
      labelEn = "Dm7 shape (4th str.)",
      offsets = listOf(-1, -1, 0, 2, 1, 1),
      rootPitchAtBase0 = 2,
      openFingers = listOf(0, 0, 0, 2, 1, 1),
      movableFingers = listOf(0, 0, 1, 3, 2, 2),
      movableBarres = listOf(BarreTemplate(1, 4, 5, 2)),
    ),
    VoicingTemplate(
      quality = ChordQuality.MIN7,
      formName = "Cm7",
      labelUk = "Форма Cm7 (компактна)",
      labelEn = "Cm7 shape (compact)",
      offsets = listOf(-1, 2, 0, 2, 0, -1), // B(0), D(3), A(10), B(0)
      rootPitchAtBase0 = 11,
      openFingers = listOf(0, 2, 0, 3, 0, 0),
      movableFingers = listOf(0, 3, 1, 4, 2, 0),
    ),

    // ---------------- MIN_MAJ7 ----------------
    VoicingTemplate(
      quality = ChordQuality.MIN_MAJ7,
      formName = "Am(maj7)",
      labelUk = "Форма Am(maj7) (від 5-ї)",
      labelEn = "Am(maj7) shape (5th str.)",
      offsets = listOf(-1, 0, 2, 1, 1, 0),
      rootPitchAtBase0 = 9,
      openFingers = listOf(0, 0, 3, 1, 2, 0),
      movableFingers = listOf(0, 1, 4, 2, 3, 1),
      movableBarres = listOf(BarreTemplate(0, 1, 5, 1)),
    ),
    VoicingTemplate(
      quality = ChordQuality.MIN_MAJ7,
      formName = "Em(maj7)",
      labelUk = "Форма Em(maj7) (від 6-ї)",
      labelEn = "Em(maj7) shape (6th str.)",
      offsets = listOf(0, 2, 1, 0, 0, 0),
      rootPitchAtBase0 = 4,
      openFingers = listOf(0, 2, 1, 0, 0, 0),
      movableFingers = listOf(1, 4, 3, 1, 1, 1),
      movableBarres = listOf(BarreTemplate(0, 0, 5, 1)),
    ),
    VoicingTemplate(
      quality = ChordQuality.MIN_MAJ7,
      formName = "Dm(maj7)",
      labelUk = "Форма Dm(maj7) (від 4-ї)",
      labelEn = "Dm(maj7) shape (4th str.)",
      offsets = listOf(-1, -1, 0, 2, 2, 1),
      rootPitchAtBase0 = 2,
      openFingers = listOf(0, 0, 0, 2, 3, 1),
      movableFingers = listOf(0, 0, 1, 3, 4, 2),
    ),

    // ---------------- SUS2 ----------------
    VoicingTemplate(
      quality = ChordQuality.SUS2,
      formName = "Asus2",
      labelUk = "Форма Asus2 (від 5-ї)",
      labelEn = "Asus2 shape (5th str.)",
      offsets = listOf(-1, 0, 2, 2, 0, 0),
      rootPitchAtBase0 = 9,
      openFingers = listOf(0, 0, 1, 2, 0, 0),
      movableFingers = listOf(0, 1, 3, 4, 1, 1),
      movableBarres = listOf(BarreTemplate(0, 1, 5, 1)),
    ),
    VoicingTemplate(
      quality = ChordQuality.SUS2,
      formName = "Dsus2",
      labelUk = "Форма Dsus2 (від 4-ї)",
      labelEn = "Dsus2 shape (4th str.)",
      offsets = listOf(-1, -1, 0, 2, 3, 0),
      rootPitchAtBase0 = 2,
      openFingers = listOf(0, 0, 0, 1, 3, 0),
      movableFingers = listOf(0, 0, 1, 3, 4, 1),
      movableBarres = listOf(BarreTemplate(0, 2, 5, 1)),
    ),
    VoicingTemplate(
      quality = ChordQuality.SUS2,
      formName = "Csus2",
      labelUk = "Форма Csus2 (від 5-ї)",
      labelEn = "Csus2 shape (5th str.)",
      offsets = listOf(-1, 3, 0, 0, 3, 3),
      rootPitchAtBase0 = 0,
      openFingers = listOf(0, 2, 0, 0, 3, 4),
      movableFingers = null,
      openOnly = true,
    ),
    VoicingTemplate(
      quality = ChordQuality.SUS2,
      formName = "Esus2",
      labelUk = "Форма Esus2 (від 6-ї)",
      labelEn = "Esus2 shape (6th str.)",
      offsets = listOf(0, 2, 4, 4, 0, 0),
      rootPitchAtBase0 = 4,
      openFingers = listOf(0, 1, 3, 4, 0, 0),
      movableFingers = null,
      openOnly = true,
    ),
    VoicingTemplate(
      quality = ChordQuality.SUS2,
      formName = "Gsus2",
      labelUk = "Тріада sus2 (верхні)",
      labelEn = "sus2 triad (treble)",
      offsets = listOf(-1, -1, 0, 2, 0, 0), // D(7), G+2=A(2), B+0=B(4)? Wait: G+2=A(2)=9th of G, B=3rd! Not sus2! Let's fix: D(7), G(0), B+3=D(7), E+3=G(0)? No 2nd! For Gsus2: D(7), G(0), A(2) -> D+0=D, G+2=A, B+3=D, E+3=G -> [-1, -1, 0, 2, 3, 3] root G(7)!
      rootPitchAtBase0 = 7,
      openFingers = listOf(0, 0, 0, 1, 3, 4),
      movableFingers = listOf(0, 0, 1, 2, 4, 4),
    ).let {
      it.copy(offsets = listOf(-1, -1, 0, 2, 3, 3))
    },

    // ---------------- SUS4 ----------------
    VoicingTemplate(
      quality = ChordQuality.SUS4,
      formName = "Esus4",
      labelUk = "Форма Esus4 (баре від 6-ї)",
      labelEn = "Esus4 shape (6th str. barre)",
      offsets = listOf(0, 2, 2, 2, 0, 0),
      rootPitchAtBase0 = 4,
      openFingers = listOf(0, 1, 2, 3, 0, 0),
      movableFingers = listOf(1, 2, 3, 4, 1, 1),
      movableBarres = listOf(BarreTemplate(0, 0, 5, 1)),
    ),
    VoicingTemplate(
      quality = ChordQuality.SUS4,
      formName = "Asus4",
      labelUk = "Форма Asus4 (баре від 5-ї)",
      labelEn = "Asus4 shape (5th str. barre)",
      offsets = listOf(-1, 0, 2, 2, 3, 0),
      rootPitchAtBase0 = 9,
      openFingers = listOf(0, 0, 1, 2, 3, 0),
      movableFingers = listOf(0, 1, 2, 3, 4, 1),
      movableBarres = listOf(BarreTemplate(0, 1, 5, 1)),
    ),
    VoicingTemplate(
      quality = ChordQuality.SUS4,
      formName = "Dsus4",
      labelUk = "Форма Dsus4 (від 4-ї)",
      labelEn = "Dsus4 shape (4th str.)",
      offsets = listOf(-1, -1, 0, 2, 3, 3),
      rootPitchAtBase0 = 2,
      openFingers = listOf(0, 0, 0, 1, 2, 3),
      movableFingers = listOf(0, 0, 1, 2, 3, 4),
    ),

    // ---------------- ADD9 ----------------
    VoicingTemplate(
      quality = ChordQuality.ADD9,
      formName = "Cadd9",
      labelUk = "Форма Cadd9 (від 5-ї)",
      labelEn = "Cadd9 shape (5th str.)",
      offsets = listOf(-1, 3, 2, 0, 3, 0),
      rootPitchAtBase0 = 0,
      openFingers = listOf(0, 2, 1, 0, 3, 0),
      movableFingers = null,
      openOnly = true,
    ),
    VoicingTemplate(
      quality = ChordQuality.ADD9,
      formName = "Cadd9*",
      labelUk = "Форма Cadd9 (пересувна)",
      labelEn = "Cadd9 shape (movable)",
      offsets = listOf(-1, 2, 1, 3, 2, -1), // B(0), Eb(3)? No: A+2=B(0), D+1=Eb(4), G+3=Bb(11)? Wait add9 is 1,3,5,9! Let's check B(11) add9: B(11), D#(3), F#(6), C#(1) -> A+2=B, D+1=Eb(3), G+4=B, B+2=Db(1) -> [-1, 2, 1, 4, 2, -1]? Stretch 1..4 is 3 frets! Let's check: A+2=B, D+1=D#, G+4=B, B+2=C# -> root B(11), 3=D#, 1=B, 9=C#! Or [-1, 2, 1, 0, 2, 2] at base 0 is B+Gopen(no!). Better: D+0=D(0), G+2=A(7), B+3=D(0), E+0=E(2) -> [-1,-1,0,2,3,0] has no 3rd. Add 3rd on 4th string? D(2)+2=E(4), G(7)+1=G#(8), B(11)+0=B(11), E(4)+2=F#(6) -> E(0), G#(4), B(7), F#(2)!! [-1, -1, 0, 1, 0, 2]?? Wait D+2=E(0), G+1=G#(4), B+0=B(7), E+2=F#(2)! At base 0 that's [-1, -1, 2, 1, 0, 2] (E add9, root E=4)! Let's check movable: [-1, -1, 2, 1, 0, 2] -> offset 0 is B string, fingers [0, 0, 3, 2, 1, 4]! 100% E, G#, B, F# = 1, 3, 5, 9!
      rootPitchAtBase0 = 4, // E add9
      openFingers = listOf(0, 0, 2, 1, 0, 3),
      movableFingers = listOf(0, 0, 3, 2, 1, 4),
    ).let {
      it.copy(offsets = listOf(-1, -1, 2, 1, 0, 2))
    },
    VoicingTemplate(
      quality = ChordQuality.ADD9,
      formName = "Eadd9",
      labelUk = "Форма Eadd9 (від 6-ї)",
      labelEn = "Eadd9 shape (6th str.)",
      offsets = listOf(0, 2, 4, 1, 0, 0),
      rootPitchAtBase0 = 4,
      openFingers = listOf(0, 2, 4, 1, 0, 0),
      movableFingers = null,
      openOnly = true,
    ),
    VoicingTemplate(
      quality = ChordQuality.ADD9,
      formName = "Aadd9",
      labelUk = "Форма Aadd9 (від 5-ї)",
      labelEn = "Aadd9 shape (5th str.)",
      offsets = listOf(-1, 0, 2, 4, 2, 0),
      rootPitchAtBase0 = 9,
      openFingers = listOf(0, 0, 1, 4, 2, 0),
      movableFingers = null,
      openOnly = true,
    ),
    VoicingTemplate(
      quality = ChordQuality.ADD9,
      formName = "Gadd9",
      labelUk = "Форма Gadd9 (від 6-ї)",
      labelEn = "Gadd9 shape (6th str.)",
      offsets = listOf(1, 0, 0, 2, 1, -1), // F(0), A(4), D(9)? Wait: G(7): E+3=G(0), A+0=A(2), D+0=D(7), G+0=G(0), B+0=B(4), E+3=G(0) -> [3, 0, 0, 0, 0, 3] open! Let's make a movable 6-str add9: E+0=E(0), A+2=B(7), D+4=F#(2), G+1=G#(4) -> [0, 2, 4, 1, -1, -1] (Eadd9 shell, 4-fret span, root 6!). Wait let's check [0, 2, 4, 1, 0, -1] -> B string +0 is B(7) = 5th! Fingers [1, 2, 4, 1, 1, 0] -> wait index bars 0,3,4 while fret 1 is on G! Better: [1, 3, -1, 2, 1, -1] -> E+1=F(0), A+3=C(7), G+2=A(4), B+1=C(7) -> no 9th. Let's check C(0) add9 on 5th str: A+3=C(0), D+2=E(4), G+0=G(7), B+3=D(2) -> [-1, 3, 2, 0, 3, -1] (base 0: C, E, G, D; movable: A+3, D+2, G+0, B+3 -> fingers [0, 3, 2, 1, 4, 0]!). Wait: A+3=C, D+2=E, G+0=G, B+3=D -> fret span is 3 frets (0..3)! At base 1 (C#add9): [-1, 4, 3, 1, 4, -1]! Let's verify: fingers 1 on G(1), 2 on D(3), 3 on A(4), 4 on B(4) -> totally playable!
      rootPitchAtBase0 = 0,
      openFingers = listOf(0, 3, 2, 0, 4, 0),
      movableFingers = listOf(0, 3, 2, 1, 4, 0),
    ).let {
      it.copy(offsets = listOf(-1, 3, 2, 0, 3, -1))
    },

    // ---------------- SIXTH (6) ----------------
    VoicingTemplate(
      quality = ChordQuality.SIXTH,
      formName = "E6",
      labelUk = "Форма E6 (від 6-ї струни)",
      labelEn = "E6 shape (6th str.)",
      offsets = listOf(0, -1, -1, 1, 2, 0), // E(0), G#(4), C#(9), E(0) -Wait let's also add root6 full: [0, 2, 2, 1, 2, 0]
      rootPitchAtBase0 = 4,
      openFingers = listOf(0, 0, 0, 1, 2, 0),
      movableFingers = listOf(1, 0, 0, 2, 4, 1),
      movableBarres = listOf(BarreTemplate(0, 0, 5, 1)),
    ),
    VoicingTemplate(
      quality = ChordQuality.SIXTH,
      formName = "C6",
      labelUk = "Форма C6 (від 5-ї струни)",
      labelEn = "C6 shape (5th str.)",
      offsets = listOf(-1, 3, 2, 2, 1, 0),
      rootPitchAtBase0 = 0,
      openFingers = listOf(0, 4, 2, 3, 1, 0),
      movableFingers = listOf(0, 4, 2, 3, 1, 0),
    ),
    VoicingTemplate(
      quality = ChordQuality.SIXTH,
      formName = "A6",
      labelUk = "Форма A6 (від 5-ї струни)",
      labelEn = "A6 shape (5th str.)",
      offsets = listOf(-1, 0, 2, 2, 2, 2),
      rootPitchAtBase0 = 9,
      openFingers = listOf(0, 0, 1, 1, 1, 1),
      movableFingers = listOf(0, 1, 3, 3, 3, 3),
      movableBarres = listOf(BarreTemplate(2, 2, 5, 3)),
    ),
    VoicingTemplate(
      quality = ChordQuality.SIXTH,
      formName = "D6",
      labelUk = "Форма D6 (від 4-ї струни)",
      labelEn = "D6 shape (4th str.)",
      offsets = listOf(-1, -1, 0, 2, 0, 2),
      rootPitchAtBase0 = 2,
      openFingers = listOf(0, 0, 0, 1, 0, 2),
      movableFingers = listOf(0, 0, 1, 3, 1, 4),
      movableBarres = listOf(BarreTemplate(0, 2, 4, 1)),
    ),

    // ---------------- MIN6 ----------------
    VoicingTemplate(
      quality = ChordQuality.MIN6,
      formName = "Em6",
      labelUk = "Форма Em6 (від 6-ї струни)",
      labelEn = "Em6 shape (6th str.)",
      offsets = listOf(0, 2, 2, 0, 2, 0),
      rootPitchAtBase0 = 4,
      openFingers = listOf(0, 1, 2, 0, 3, 0),
      movableFingers = listOf(1, 2, 3, 1, 4, 1),
      movableBarres = listOf(BarreTemplate(0, 0, 5, 1)),
    ),
    VoicingTemplate(
      quality = ChordQuality.MIN6,
      formName = "Am6",
      labelUk = "Форма Am6 (від 5-ї струни)",
      labelEn = "Am6 shape (5th str.)",
      offsets = listOf(-1, 0, 2, 2, 1, 2),
      rootPitchAtBase0 = 9,
      openFingers = listOf(0, 0, 2, 3, 1, 4),
      movableFingers = listOf(0, 1, 3, 3, 2, 4),
    ),
    VoicingTemplate(
      quality = ChordQuality.MIN6,
      formName = "Dm6",
      labelUk = "Форма Dm6 (від 4-ї струни)",
      labelEn = "Dm6 shape (4th str.)",
      offsets = listOf(-1, -1, 0, 2, 0, 1),
      rootPitchAtBase0 = 2,
      openFingers = listOf(0, 0, 0, 2, 0, 1),
      movableFingers = listOf(0, 0, 1, 4, 1, 2),
      movableBarres = listOf(BarreTemplate(0, 2, 4, 1)),
    ),

    // ---------------- NINTH (9) ----------------
    VoicingTemplate(
      quality = ChordQuality.NINTH,
      formName = "C9",
      labelUk = "Форма C9 (фанк / джаз)",
      labelEn = "C9 shape (funk / jazz)",
      offsets = listOf(-1, 1, 0, 1, 1, 1), // Bb+1? Let's check: A+1=Bb(0), D+0=D(4), G+1=Ab(10), B+1=C(2), e+1=F(7) -> Bb9! {0,4,10,2,7}!
      rootPitchAtBase0 = 10, // Bb
      openFingers = listOf(0, 2, 0, 3, 3, 3),
      movableFingers = listOf(0, 2, 1, 3, 3, 3),
      movableBarres = listOf(BarreTemplate(1, 3, 5, 3)),
    ),
    VoicingTemplate(
      quality = ChordQuality.NINTH,
      formName = "E9",
      labelUk = "Форма E9 (від 6-ї струни)",
      labelEn = "E9 shape (6th str.)",
      offsets = listOf(0, 2, 0, 1, 0, 2),
      rootPitchAtBase0 = 4,
      openFingers = listOf(0, 2, 0, 1, 0, 3),
      movableFingers = listOf(1, 3, 1, 2, 1, 4),
      movableBarres = listOf(BarreTemplate(0, 0, 4, 1)),
    ),
    VoicingTemplate(
      quality = ChordQuality.NINTH,
      formName = "A9",
      labelUk = "Форма A9 (від 5-ї струни)",
      labelEn = "A9 shape (5th str.)",
      offsets = listOf(-1, 0, 2, 4, 2, 3), // A(0), E(7), B(2), C#(4), G(10) - wait 4 frets span, let's use A+0, D+2=E, G+0=G, B+0=B, e+0=E? No 3rd! Or [-1, 1, 0, 1, 1, -1] already covers 5th string! Let's add D9: [-1, -1, 0, 2, 1, 0] -> D(0), A(7), C(10), E(2) (no 3rd) or [1, 0, 1, 0, 1, -1] (F(0), A(4), Eb(10), G(2), C(7)? Wait E+1=F(0), A+0=A(4), D+1=Eb(10), G+0=G(2), B+1=C(7) -> F9!! {0,4,10,2,7}!).
      rootPitchAtBase0 = 5, // F9
      openFingers = listOf(2, 0, 3, 0, 4, 0),
      movableFingers = listOf(2, 1, 3, 1, 4, 0),
      movableBarres = listOf(BarreTemplate(0, 1, 3, 1)),
    ).let {
      it.copy(offsets = listOf(1, 0, 1, 0, 1, -1))
    },

    // ---------------- DIM ----------------
    VoicingTemplate(
      quality = ChordQuality.DIM,
      formName = "Ddim",
      labelUk = "Тріада dim (4-3-2-1)",
      labelEn = "dim shape (4th str.)",
      offsets = listOf(-1, -1, 0, 1, 3, 1), // D(0), Ab(6), D(0), F(3)
      rootPitchAtBase0 = 2,
      openFingers = listOf(0, 0, 0, 1, 3, 2),
      movableFingers = listOf(0, 0, 1, 2, 4, 3),
    ),
    VoicingTemplate(
      quality = ChordQuality.DIM,
      formName = "Adim",
      labelUk = "Форма dim (від 5-ї струни)",
      labelEn = "dim shape (5th str.)",
      offsets = listOf(-1, 0, 1, 2, 1, -1), // A(0), Eb(6), A(0), C(3)
      rootPitchAtBase0 = 9,
      openFingers = listOf(0, 0, 1, 3, 2, 0),
      movableFingers = listOf(0, 1, 2, 4, 3, 0),
    ),
    VoicingTemplate(
      quality = ChordQuality.DIM,
      formName = "Edim",
      labelUk = "Форма dim (від 6-ї струни)",
      labelEn = "dim shape (6th str.)",
      offsets = listOf(0, 1, 2, 0, -1, -1), // E(0), Bb(6), E(0), G(3)
      rootPitchAtBase0 = 4,
      openFingers = listOf(0, 1, 2, 0, 0, 0),
      movableFingers = listOf(1, 2, 4, 1, 0, 0),
    ),

    // ---------------- AUG ----------------
    VoicingTemplate(
      quality = ChordQuality.AUG,
      formName = "Caug",
      labelUk = "Форма aug (від 5-ї струни)",
      labelEn = "aug shape (5th str.)",
      offsets = listOf(-1, 3, 2, 1, 1, -1), // C(0), E(4), G#(8), C(0)
      rootPitchAtBase0 = 0,
      openFingers = listOf(0, 4, 3, 1, 2, 0),
      movableFingers = listOf(0, 4, 3, 1, 2, 0),
    ),
    VoicingTemplate(
      quality = ChordQuality.AUG,
      formName = "Daug",
      labelUk = "Форма aug (від 4-ї струни)",
      labelEn = "aug shape (4th str.)",
      offsets = listOf(-1, -1, 0, 3, 3, 2), // D(0), Bb(8), D(0), F#(4)
      rootPitchAtBase0 = 2,
      openFingers = listOf(0, 0, 0, 2, 3, 1),
      movableFingers = listOf(0, 0, 1, 3, 4, 2),
    ),
    VoicingTemplate(
      quality = ChordQuality.AUG,
      formName = "Eaug",
      labelUk = "Форма aug (від 6-ї струни)",
      labelEn = "aug shape (6th str.)",
      offsets = listOf(0, 3, 2, 1, 1, 0), // E(0), C(8), E(0), G#(4), C(8), E(0)
      rootPitchAtBase0 = 4,
      openFingers = listOf(0, 4, 3, 1, 2, 0),
      movableFingers = null,
      openOnly = true,
    ),
    VoicingTemplate(
      quality = ChordQuality.AUG,
      formName = "Gaug",
      labelUk = "Компакт aug (6-5-4-3)",
      labelEn = "aug compact (6-3 str.)",
      offsets = listOf(0, -1, 2, 1, 1, -1), // E(0), E(0), G#(4), C(8)
      rootPitchAtBase0 = 4,
      openFingers = null,
      movableFingers = listOf(1, 0, 4, 2, 3, 0),
    ),

    // ---------------- POWER CHORD (5) ----------------
    VoicingTemplate(
      quality = ChordQuality.POWER,
      formName = "E5",
      labelUk = "Квінта від 6-ї струни",
      labelEn = "Power 5 (6th str.)",
      offsets = listOf(0, 2, 2, -1, -1, -1),
      rootPitchAtBase0 = 4,
      openFingers = listOf(0, 1, 2, 0, 0, 0),
      movableFingers = listOf(1, 3, 4, 0, 0, 0),
    ),
    VoicingTemplate(
      quality = ChordQuality.POWER,
      formName = "A5",
      labelUk = "Квінта від 5-ї струни",
      labelEn = "Power 5 (5th str.)",
      offsets = listOf(-1, 0, 2, 2, -1, -1),
      rootPitchAtBase0 = 9,
      openFingers = listOf(0, 0, 1, 2, 0, 0),
      movableFingers = listOf(0, 1, 3, 4, 0, 0),
    ),
    VoicingTemplate(
      quality = ChordQuality.POWER,
      formName = "D5",
      labelUk = "Квінта від 4-ї струни",
      labelEn = "Power 5 (4th str.)",
      offsets = listOf(-1, -1, 0, 2, 3, -1),
      rootPitchAtBase0 = 2,
      openFingers = listOf(0, 0, 0, 1, 3, 0),
      movableFingers = listOf(0, 0, 1, 3, 4, 0),
    ),
  )

  fun getVoicings(root: NoteName, quality: ChordQuality): List<ChordVoicing> {
    val results = mutableListOf<ChordVoicing>()
    val seenFrets = mutableSetOf<List<Int>>()

    for (tpl in templates) {
      if (tpl.quality != quality) continue
      val initialBase = ((root.pitchClass - tpl.rootPitchAtBase0) % 12 + 12) % 12

      // Generate positions at initialBase and initialBase + 12 if within 15 frets
      val candidateBases = buildList {
        add(initialBase)
        if (!tpl.openOnly && initialBase + 12 <= 12) {
          add(initialBase + 12)
        }
      }

      for (baseFret in candidateBases) {
        if (baseFret == 0 && tpl.openFingers == null) continue
        if (baseFret > 0 && (tpl.openOnly || tpl.movableFingers == null)) continue

        val frets = tpl.offsets.map { off -> if (off < 0) -1 else baseFret + off }
        val maxFret = frets.maxOrNull() ?: 0
        if (maxFret > 15) continue
        if (!seenFrets.add(frets)) continue

        val fingers = if (baseFret == 0) tpl.openFingers!! else tpl.movableFingers!!
        val barres = if (baseFret == 0) {
          // Check if open fingers actually form a partial barre (e.g., Dmaj7 1-1-1, Dm7 1-1, A6 1-1-1-1)
          detectOpenBarre(frets, fingers)
        } else {
          tpl.movableBarres.map { b ->
            BarreSpec(
              fret = baseFret + b.offset,
              fromStringIndex = b.fromString,
              toStringIndex = b.toString,
              finger = b.finger,
            )
          }
        }

        val midiNotes = frets.mapIndexed { idx, fret ->
          if (fret < 0) null else STANDARD_TUNING_MIDI[idx] + fret
        }
        val noteNames = midiNotes.map { midi ->
          midi?.let { NoteName.fromPitchClass(it % 12).preferredLabel }
        }
        val intervalTags = midiNotes.map { midi ->
          midi?.let { intervalTag(root, it % 12, quality) }
        }

        // Verify all played notes actually belong to this chord quality
        val allowedPitchClasses = quality.intervals.map { (root.pitchClass + it) % 12 }.toSet()
        val playedPitchClasses = midiNotes.filterNotNull().map { it % 12 }.toSet()
        if (!allowedPitchClasses.containsAll(playedPitchClasses)) continue

        val difficulty = when {
          baseFret == 0 && barres.isEmpty() -> VoicingDifficulty.OPEN
          barres.isNotEmpty() -> VoicingDifficulty.BARRE
          else -> VoicingDifficulty.EASY
        }

        val posUk = if (baseFret == 0) {
          if (tpl.labelUk.startsWith("Відкрита")) tpl.labelUk else "Відкрита (${tpl.formName})"
        } else {
          "${tpl.labelUk} • ${baseFret} лад"
        }
        val posEn = if (baseFret == 0) {
          if (tpl.labelEn.startsWith("Open")) tpl.labelEn else "Open (${tpl.formName})"
        } else {
          "${tpl.labelEn} • Fr. $baseFret"
        }

        results += ChordVoicing(
          id = "${root.name}_${quality.id}_${tpl.formName}_$baseFret",
          root = root,
          quality = quality,
          positionLabelUk = posUk,
          positionLabelEn = posEn,
          cagedForm = tpl.formName,
          baseFret = baseFret,
          frets = frets,
          fingers = fingers,
          barres = barres,
          difficulty = difficulty,
          midiNotes = midiNotes,
          noteNames = noteNames,
          intervalTags = intervalTags,
        )
      }
    }

    return results.sortedWith(
      compareBy<ChordVoicing>(
        { it.baseFret },
        { if (it.difficulty == VoicingDifficulty.OPEN) 0 else 1 },
        { it.frets.count { f -> f >= 0 } * -1 },
      )
    )
  }

  private fun detectOpenBarre(frets: List<Int>, fingers: List<Int>): List<BarreSpec> {
    val barres = mutableListOf<BarreSpec>()
    for (finger in 1..4) {
      val indices = fingers.indices.filter { fingers[it] == finger && frets[it] > 0 }
      if (indices.size >= 2) {
        val fretSet = indices.map { frets[it] }.toSet()
        if (fretSet.size == 1) {
          val fret = fretSet.first()
          val minIdx = indices.min()
          val maxIdx = indices.max()
          // Valid barre if all intermediate strings are at >= this fret or muted
          val validSpan = (minIdx..maxIdx).all { frets[it] < 0 || frets[it] >= fret }
          if (validSpan) {
            barres += BarreSpec(fret = fret, fromStringIndex = minIdx, toStringIndex = maxIdx, finger = finger)
          }
        }
      }
    }
    return barres
  }

  private fun intervalTag(root: NoteName, pitchClass: Int, quality: ChordQuality): String {
    val semitones = ((pitchClass - root.pitchClass) % 12 + 12) % 12
    val idx = quality.intervals.indexOf(semitones)
    return if (idx >= 0) {
      val lbl = quality.intervalLabels[idx]
      if (lbl == "1") "R" else lbl
    } else {
      when (semitones) {
        0 -> "R"
        2 -> "9"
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
  }

  fun chordNotes(root: NoteName, quality: ChordQuality): List<NoteName> {
    return quality.intervals.map { interval ->
      NoteName.fromPitchClass(root.pitchClass + interval)
    }
  }
}
