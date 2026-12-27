package com.jrozmus.scalehelper.music

/** Semitone offsets of the unaltered generic degrees 1..7, i.e. the major scale. */
private val MAJOR_REFERENCE = intArrayOf(0, 2, 4, 5, 7, 9, 11)

/**
 * A scale degree written the way musicians write it: a generic number 1..7 plus an alteration.
 * `♭3` is `Degree(3, -1)`, `♯4` is `Degree(4, +1)`, `♭♭7` is `Degree(7, -2)`.
 */
data class Degree(val generic: Int, val alteration: Int) {

    init {
        require(generic in 1..7) { "generic degree must be 1..7, was $generic" }
    }

    /** Distance above the root in semitones, 0..11. */
    val semitone: Int get() = Math.floorMod(MAJOR_REFERENCE[generic - 1] + alteration, 12)

    val label: String get() = "${accidentalSymbol(alteration)}$generic"

    /**
     * Which colour family this degree gets on the fretboard. Root, third, fifth and seventh
     * are the chord tones you navigate by; everything else is scenery.
     */
    val role: DegreeRole
        get() = when (generic) {
            1 -> DegreeRole.ROOT
            3 -> DegreeRole.THIRD
            5 -> DegreeRole.FIFTH
            7 -> DegreeRole.SEVENTH
            else -> DegreeRole.OTHER
        }

    override fun toString(): String = label

    companion object {
        /** Parses `1`, `b3`, `#4`, `bb7` and the ♭/♯ spellings of the same. */
        fun parse(token: String): Degree {
            var alteration = 0
            var i = 0
            loop@ while (i < token.length) {
                when (token[i]) {
                    'b', '♭' -> alteration--
                    '#', '♯' -> alteration++
                    else -> break@loop
                }
                i++
            }
            val generic = token.substring(i).toIntOrNull()
                ?: throw IllegalArgumentException("not a degree: '$token'")
            return Degree(generic, alteration)
        }

        /** Parses a whole formula such as `"1 2 b3 4 5 6 b7"`. */
        fun parseFormula(formula: String): List<Degree> =
            formula.trim().split(Regex("\\s+")).map(::parse)
    }
}

enum class DegreeRole { ROOT, THIRD, FIFTH, SEVENTH, OTHER }
