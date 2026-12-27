package com.jrozmus.scalehelper.music

/**
 * Letter names in scale order, and the semitone each one sits on within an octave.
 * Keeping these parallel is what lets us spell notes by letter rather than by pitch class,
 * so that e.g. the fourth degree of B major prints as E and never as F-flat's enharmonic twin.
 */
private val LETTERS = charArrayOf('C', 'D', 'E', 'F', 'G', 'A', 'B')
private val LETTER_SEMITONES = intArrayOf(0, 2, 4, 5, 7, 9, 11)

/** Renders an accidental count as sharps or flats. 0 produces an empty string. */
fun accidentalSymbol(alteration: Int): String = when {
    alteration < 0 -> "♭".repeat(-alteration)
    alteration > 0 -> "♯".repeat(alteration)
    else -> ""
}

/**
 * A note identified by letter and accidental rather than by pitch class alone.
 * C-sharp and D-flat are the same [pitchClass] but different notes.
 */
data class NoteName(val letterIndex: Int, val alteration: Int) {

    val letter: Char get() = LETTERS[letterIndex]

    /** 0 = C, 1 = C-sharp/D-flat, ... 11 = B. */
    val pitchClass: Int get() = Math.floorMod(LETTER_SEMITONES[letterIndex] + alteration, 12)

    override fun toString(): String = "$letter${accidentalSymbol(alteration)}"

    /**
     * Spells the note sitting [degree] above this one, keeping the letter sequence intact.
     * The letter is decided by the degree's generic number and the accidental is then whatever
     * it takes to land on the right pitch, which is exactly how scales are spelled on paper.
     */
    fun spell(degree: Degree): NoteName {
        val targetLetter = Math.floorMod(letterIndex + degree.generic - 1, 7)
        val targetPitch = Math.floorMod(pitchClass + degree.semitone, 12)
        // Pick the accidental in -6..5 that reaches the target pitch from the chosen letter.
        val alteration = Math.floorMod(targetPitch - LETTER_SEMITONES[targetLetter] + 6, 12) - 6
        return NoteName(targetLetter, alteration)
    }

    companion object {
        /**
         * Parses names like `C`, `F#`, `Bb`, `E♭`. Returns null on anything else.
         */
        fun parse(text: String): NoteName? {
            if (text.isEmpty()) return null
            val letterIndex = LETTERS.indexOf(text[0].uppercaseChar())
            if (letterIndex < 0) return null
            var alteration = 0
            for (i in 1 until text.length) {
                when (text[i]) {
                    'b', '♭' -> alteration--
                    '#', 's', '♯' -> alteration++
                    else -> return null
                }
            }
            return NoteName(letterIndex, alteration)
        }

        /**
         * The roots offered in the picker: every pitch class, with both spellings for the
         * five black keys so you can work in F-sharp or G-flat as the music demands.
         */
        val SELECTABLE_ROOTS: List<NoteName> = listOf(
            "C", "C#", "Db", "D", "D#", "Eb", "E", "F",
            "F#", "Gb", "G", "G#", "Ab", "A", "A#", "Bb", "B",
        ).map { requireNotNull(parse(it)) }
    }
}
