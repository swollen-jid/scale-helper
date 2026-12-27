package com.jrozmus.scalehelper.music

/**
 * One playable spot: string [stringIndex] (0 = lowest-pitched string of the tuning),
 * fret [fret] (0 = open), and what that spot is in the current scale.
 */
data class FretNote(
    val stringIndex: Int,
    val fret: Int,
    val note: NoteName,
    val degree: Degree,
) {
    val role: DegreeRole get() = degree.role
}

/**
 * Every position of [scale] rooted on [root] within the first [fretCount] frets of [tuning].
 *
 * Positions are matched by pitch class, then re-spelled from the scale's own degree, so a note
 * shown on the board always agrees with the note shown in the scale summary.
 */
fun layOutScale(
    root: NoteName,
    scale: ScaleType,
    tuning: Tuning,
    fretCount: Int,
): List<FretNote> {
    // Pitch class -> degree. Built once per layout rather than scanned per fret.
    // A scale with two spellings of the same pitch (the blues ♭5/5 pair does not collide, but
    // chromatic-style scales can) keeps the first, which is the lower-numbered degree.
    val degreeByPitchClass = HashMap<Int, Degree>(scale.noteCount * 2)
    for (degree in scale.degrees) {
        val pitchClass = Math.floorMod(root.pitchClass + degree.semitone, 12)
        degreeByPitchClass.putIfAbsent(pitchClass, degree)
    }

    val result = ArrayList<FretNote>(tuning.stringCount * scale.noteCount)
    for (stringIndex in tuning.strings.indices) {
        val openPitchClass = tuning.strings[stringIndex].pitchClass
        for (fret in 0..fretCount) {
            val pitchClass = Math.floorMod(openPitchClass + fret, 12)
            val degree = degreeByPitchClass[pitchClass] ?: continue
            result += FretNote(
                stringIndex = stringIndex,
                fret = fret,
                note = root.spell(degree),
                degree = degree,
            )
        }
    }
    return result
}

private val SINGLE_DOT_FRETS = setOf(3, 5, 7, 9)

/** How many inlay markers a standard guitar neck carries at [fret]: 0, 1, or 2 at the octave. */
fun inlayDotCount(fret: Int): Int = when {
    fret > 0 && fret % 12 == 0 -> 2
    fret % 12 in SINGLE_DOT_FRETS -> 1
    else -> 0
}
