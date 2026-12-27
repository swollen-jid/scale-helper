package com.jrozmus.scalehelper.music

/**
 * A scale as a formula of degrees above an unspecified root.
 *
 * Everything the app knows about scales lives in [ScaleLibrary] below as a formula string,
 * so adding one is a single line and no code elsewhere has to change.
 */
data class ScaleType(
    val id: String,
    val name: String,
    val category: ScaleCategory,
    val degrees: List<Degree>,
    val aka: String? = null,
) {
    /** Semitone offsets above the root, ascending. */
    val semitones: List<Int> = degrees.map { it.semitone }

    val formula: String get() = degrees.joinToString(" ") { it.label }

    val noteCount: Int get() = degrees.size

    /** The degrees spelled out from a concrete root, e.g. D dorian -> D E F G A B C. */
    fun notesFrom(root: NoteName): List<NoteName> = degrees.map { root.spell(it) }

    companion object {
        fun of(
            id: String,
            name: String,
            category: ScaleCategory,
            formula: String,
            aka: String? = null,
        ) = ScaleType(id, name, category, Degree.parseFormula(formula), aka)
    }
}

enum class ScaleCategory(val displayName: String) {
    MAJOR_MODES("Modes of the major scale"),
    MELODIC_MINOR_MODES("Modes of the melodic minor"),
    HARMONIC_MINOR_MODES("Modes of the harmonic minor"),
    PENTATONIC("Pentatonic & blues"),
    SYMMETRIC("Symmetric"),
    OTHER("Other"),
}

object ScaleLibrary {

    val all: List<ScaleType> = listOf(
        // --- Modes of the major scale: the seven you came here for. ---
        ScaleType.of("ionian", "Ionian", ScaleCategory.MAJOR_MODES, "1 2 3 4 5 6 7", aka = "Major"),
        ScaleType.of("dorian", "Dorian", ScaleCategory.MAJOR_MODES, "1 2 b3 4 5 6 b7"),
        ScaleType.of("phrygian", "Phrygian", ScaleCategory.MAJOR_MODES, "1 b2 b3 4 5 b6 b7"),
        ScaleType.of("lydian", "Lydian", ScaleCategory.MAJOR_MODES, "1 2 3 #4 5 6 7"),
        ScaleType.of("mixolydian", "Mixolydian", ScaleCategory.MAJOR_MODES, "1 2 3 4 5 6 b7"),
        ScaleType.of("aeolian", "Aeolian", ScaleCategory.MAJOR_MODES, "1 2 b3 4 5 b6 b7", aka = "Natural minor"),
        ScaleType.of("locrian", "Locrian", ScaleCategory.MAJOR_MODES, "1 b2 b3 4 b5 b6 b7"),

        // --- Modes of the melodic minor. ---
        ScaleType.of("melodic-minor", "Melodic minor", ScaleCategory.MELODIC_MINOR_MODES, "1 2 b3 4 5 6 7", aka = "Jazz minor"),
        ScaleType.of("dorian-b2", "Dorian ♭2", ScaleCategory.MELODIC_MINOR_MODES, "1 b2 b3 4 5 6 b7", aka = "Phrygian ♮6"),
        ScaleType.of("lydian-augmented", "Lydian augmented", ScaleCategory.MELODIC_MINOR_MODES, "1 2 3 #4 #5 6 7"),
        ScaleType.of("lydian-dominant", "Lydian dominant", ScaleCategory.MELODIC_MINOR_MODES, "1 2 3 #4 5 6 b7", aka = "Overtone / acoustic"),
        ScaleType.of("mixolydian-b6", "Mixolydian ♭6", ScaleCategory.MELODIC_MINOR_MODES, "1 2 3 4 5 b6 b7", aka = "Aeolian dominant"),
        ScaleType.of("locrian-natural-2", "Locrian ♮2", ScaleCategory.MELODIC_MINOR_MODES, "1 2 b3 4 b5 b6 b7", aka = "Half-diminished"),
        ScaleType.of("altered", "Altered", ScaleCategory.MELODIC_MINOR_MODES, "1 b2 b3 b4 b5 b6 b7", aka = "Super Locrian / diminished whole tone"),

        // --- Modes of the harmonic minor. ---
        ScaleType.of("harmonic-minor", "Harmonic minor", ScaleCategory.HARMONIC_MINOR_MODES, "1 2 b3 4 5 b6 7"),
        ScaleType.of("locrian-natural-6", "Locrian ♮6", ScaleCategory.HARMONIC_MINOR_MODES, "1 b2 b3 4 b5 6 b7"),
        ScaleType.of("ionian-sharp-5", "Ionian ♯5", ScaleCategory.HARMONIC_MINOR_MODES, "1 2 3 4 #5 6 7", aka = "Augmented major"),
        ScaleType.of("dorian-sharp-4", "Dorian ♯4", ScaleCategory.HARMONIC_MINOR_MODES, "1 2 b3 #4 5 6 b7", aka = "Ukrainian Dorian"),
        ScaleType.of("phrygian-dominant", "Phrygian dominant", ScaleCategory.HARMONIC_MINOR_MODES, "1 b2 3 4 5 b6 b7", aka = "Spanish / Freygish"),
        ScaleType.of("lydian-sharp-2", "Lydian ♯2", ScaleCategory.HARMONIC_MINOR_MODES, "1 #2 3 #4 5 6 7"),
        ScaleType.of("altered-diminished", "Altered diminished", ScaleCategory.HARMONIC_MINOR_MODES, "1 b2 b3 b4 b5 b6 bb7", aka = "Super Locrian ♭♭7"),

        // --- Pentatonics and blues. ---
        ScaleType.of("major-pentatonic", "Major pentatonic", ScaleCategory.PENTATONIC, "1 2 3 5 6"),
        ScaleType.of("minor-pentatonic", "Minor pentatonic", ScaleCategory.PENTATONIC, "1 b3 4 5 b7"),
        ScaleType.of("suspended-pentatonic", "Suspended pentatonic", ScaleCategory.PENTATONIC, "1 2 4 5 b7", aka = "Egyptian"),
        ScaleType.of("minor-blues", "Minor blues", ScaleCategory.PENTATONIC, "1 b3 4 b5 5 b7"),
        ScaleType.of("major-blues", "Major blues", ScaleCategory.PENTATONIC, "1 2 b3 3 5 6"),
        ScaleType.of("hirajoshi", "Hirajoshi", ScaleCategory.PENTATONIC, "1 2 b3 5 b6", aka = "Japanese"),

        // --- Symmetric scales. ---
        ScaleType.of("whole-tone", "Whole tone", ScaleCategory.SYMMETRIC, "1 2 3 #4 #5 b7"),
        ScaleType.of("diminished-wh", "Diminished (W-H)", ScaleCategory.SYMMETRIC, "1 2 b3 4 b5 b6 bb7 7", aka = "Octatonic"),
        ScaleType.of("diminished-hw", "Dominant diminished (H-W)", ScaleCategory.SYMMETRIC, "1 b2 #2 3 #4 5 6 b7"),
        ScaleType.of("augmented", "Augmented", ScaleCategory.SYMMETRIC, "1 #2 3 5 #5 7"),
        ScaleType.of("chromatic", "Chromatic", ScaleCategory.SYMMETRIC, "1 b2 2 b3 3 4 #4 5 b6 6 b7 7"),

        // --- Everything else. ---
        ScaleType.of("harmonic-major", "Harmonic major", ScaleCategory.OTHER, "1 2 3 4 5 b6 7"),
        ScaleType.of("hungarian-minor", "Hungarian minor", ScaleCategory.OTHER, "1 2 b3 #4 5 b6 7", aka = "Gypsy minor"),
        ScaleType.of("double-harmonic", "Double harmonic", ScaleCategory.OTHER, "1 b2 3 4 5 b6 7", aka = "Byzantine"),
        ScaleType.of("bebop-dominant", "Bebop dominant", ScaleCategory.OTHER, "1 2 3 4 5 6 b7 7"),
        ScaleType.of("bebop-major", "Bebop major", ScaleCategory.OTHER, "1 2 3 4 5 b6 6 7"),
    )

    private val byId = all.associateBy { it.id }

    val default: ScaleType = requireNotNull(byId["dorian"])

    fun byId(id: String?): ScaleType = byId[id] ?: default

    /** Grouped for the picker, in the declaration order of [ScaleCategory]. */
    val byCategory: List<Pair<ScaleCategory, List<ScaleType>>> =
        ScaleCategory.entries.map { category -> category to all.filter { it.category == category } }
            .filter { it.second.isNotEmpty() }
}
