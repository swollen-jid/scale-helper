package com.jrozmus.scalehelper.music

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NoteNameTest {

    @Test
    fun `pitch classes of the natural notes`() {
        assertEquals(0, note("C").pitchClass)
        assertEquals(4, note("E").pitchClass)
        assertEquals(11, note("B").pitchClass)
    }

    @Test
    fun `enharmonic notes share a pitch class but are not equal`() {
        assertEquals(note("C#").pitchClass, note("Db").pitchClass)
        assertTrue(note("C#") != note("Db"))
    }

    @Test
    fun `parsing round-trips through the printed form`() {
        for (root in NoteName.SELECTABLE_ROOTS) {
            val printed = "${root.letter}${if (root.alteration < 0) "b".repeat(-root.alteration) else "#".repeat(root.alteration)}"
            assertEquals(root, NoteName.parse(printed))
        }
    }

    @Test
    fun `rejects nonsense`() {
        assertEquals(null, NoteName.parse("H"))
        assertEquals(null, NoteName.parse(""))
        assertEquals(null, NoteName.parse("C%"))
    }
}

class DegreeTest {

    @Test
    fun `semitones of the major scale`() {
        assertEquals(listOf(0, 2, 4, 5, 7, 9, 11), Degree.parseFormula("1 2 3 4 5 6 7").map { it.semitone })
    }

    @Test
    fun `alterations shift the semitone`() {
        assertEquals(3, Degree.parse("b3").semitone)
        assertEquals(6, Degree.parse("#4").semitone)
        assertEquals(9, Degree.parse("bb7").semitone)
    }

    @Test
    fun `labels use proper accidental glyphs`() {
        assertEquals("♭3", Degree.parse("b3").label)
        assertEquals("♯5", Degree.parse("#5").label)
        assertEquals("♭♭7", Degree.parse("bb7").label)
        assertEquals("1", Degree.parse("1").label)
    }

    @Test
    fun `roles follow the generic degree, not the alteration`() {
        assertEquals(DegreeRole.ROOT, Degree.parse("1").role)
        assertEquals(DegreeRole.THIRD, Degree.parse("b3").role)
        assertEquals(DegreeRole.FIFTH, Degree.parse("b5").role)
        assertEquals(DegreeRole.SEVENTH, Degree.parse("bb7").role)
        assertEquals(DegreeRole.OTHER, Degree.parse("#4").role)
    }
}

class ScaleSpellingTest {

    @Test
    fun `C major is all naturals`() {
        assertEquals("C D E F G A B", spell("C", "ionian"))
    }

    @Test
    fun `D dorian borrows no accidentals`() {
        assertEquals("D E F G A B C", spell("D", "dorian"))
    }

    @Test
    fun `F sharp lydian keeps one letter per degree`() {
        assertEquals("F♯ G♯ A♯ B♯ C♯ D♯ E♯", spell("F#", "lydian"))
    }

    @Test
    fun `E flat aeolian prefers flats`() {
        assertEquals("E♭ F G♭ A♭ B♭ C♭ D♭", spell("Eb", "aeolian"))
    }

    @Test
    fun `altered scale uses a flat fourth, not a major third`() {
        assertEquals("C D♭ E♭ F♭ G♭ A♭ B♭", spell("C", "altered"))
    }

    @Test
    fun `diminished scale uses a double flat seventh`() {
        assertEquals("C D E♭ F G♭ A♭ B♭♭ B", spell("C", "diminished-wh"))
    }

    @Test
    fun `A minor pentatonic`() {
        assertEquals("A C D E G", spell("A", "minor-pentatonic"))
    }

    @Test
    fun `every scale on every selectable root spells one letter per generic degree`() {
        for (scale in ScaleLibrary.all) {
            for (root in NoteName.SELECTABLE_ROOTS) {
                for (degree in scale.degrees) {
                    val spelled = root.spell(degree)
                    val expectedLetter = Math.floorMod(root.letterIndex + degree.generic - 1, 7)
                    assertEquals(
                        "${scale.id} on $root degree ${degree.label}",
                        expectedLetter,
                        spelled.letterIndex,
                    )
                    assertEquals(
                        "${scale.id} on $root degree ${degree.label} lands on the wrong pitch",
                        Math.floorMod(root.pitchClass + degree.semitone, 12),
                        spelled.pitchClass,
                    )
                }
            }
        }
    }

    @Test
    fun `no scale in the library repeats a pitch class`() {
        for (scale in ScaleLibrary.all) {
            val semitones = scale.semitones
            assertEquals(
                "${scale.id} has duplicate pitches: $semitones",
                semitones.size,
                semitones.toSet().size,
            )
        }
    }

    @Test
    fun `degrees of every scale ascend`() {
        for (scale in ScaleLibrary.all) {
            assertEquals(
                "${scale.id} is not written in ascending order",
                scale.semitones.sorted(),
                scale.semitones,
            )
        }
    }

    @Test
    fun `scale ids are unique`() {
        val ids = ScaleLibrary.all.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
    }

    private fun spell(root: String, scaleId: String): String =
        ScaleLibrary.byId(scaleId).notesFrom(note(root)).joinToString(" ")
}

class ModeRelationshipTest {

    /** The seven major modes are rotations of one another; D dorian must equal C major's notes. */
    @Test
    fun `major modes are rotations of the same seven pitch classes`() {
        val cMajor = pitchClasses("C", "ionian")
        val rotations = mapOf(
            "D" to "dorian",
            "E" to "phrygian",
            "F" to "lydian",
            "G" to "mixolydian",
            "A" to "aeolian",
            "B" to "locrian",
        )
        for ((root, mode) in rotations) {
            assertEquals("$root $mode", cMajor, pitchClasses(root, mode))
        }
    }

    @Test
    fun `melodic minor modes are rotations of C melodic minor`() {
        val source = pitchClasses("C", "melodic-minor")
        val rotations = mapOf(
            "D" to "dorian-b2",
            "Eb" to "lydian-augmented",
            "F" to "lydian-dominant",
            "G" to "mixolydian-b6",
            "A" to "locrian-natural-2",
            "B" to "altered",
        )
        for ((root, mode) in rotations) {
            assertEquals("$root $mode", source, pitchClasses(root, mode))
        }
    }

    @Test
    fun `harmonic minor modes are rotations of C harmonic minor`() {
        val source = pitchClasses("C", "harmonic-minor")
        val rotations = mapOf(
            "D" to "locrian-natural-6",
            "Eb" to "ionian-sharp-5",
            "F" to "dorian-sharp-4",
            "G" to "phrygian-dominant",
            "Ab" to "lydian-sharp-2",
            "B" to "altered-diminished",
        )
        for ((root, mode) in rotations) {
            assertEquals("$root $mode", source, pitchClasses(root, mode))
        }
    }

    @Test
    fun `whole tone and diminished scales are symmetric`() {
        assertEquals(pitchClasses("C", "whole-tone"), pitchClasses("D", "whole-tone"))
        assertEquals(pitchClasses("C", "diminished-wh"), pitchClasses("Eb", "diminished-wh"))
        assertEquals(pitchClasses("C", "diminished-hw"), pitchClasses("Eb", "diminished-hw"))
    }

    private fun pitchClasses(root: String, scaleId: String): Set<Int> =
        ScaleLibrary.byId(scaleId).notesFrom(note(root)).map { it.pitchClass }.toSet()
}

class FretboardTest {

    @Test
    fun `every open string belongs to E minor pentatonic`() {
        val notes = layOutScale(note("E"), ScaleLibrary.byId("minor-pentatonic"), Tunings.default, 12)
        val openFrets = notes.filter { it.fret == 0 }
        // E A D G B E against E G A B D: all six open strings land in the scale, which is
        // exactly why this shape is the first one every guitarist learns.
        assertEquals(listOf(0, 1, 2, 3, 4, 5), openFrets.map { it.stringIndex })
        assertEquals("E A D G B E", openFrets.joinToString(" ") { it.note.toString() })
    }

    @Test
    fun `A major pentatonic leaves the open D and G strings out`() {
        val notes = layOutScale(note("A"), ScaleLibrary.byId("major-pentatonic"), Tunings.default, 12)
        val open = notes.filter { it.fret == 0 }.associate { it.stringIndex to it.note.toString() }
        // A B C♯ E F♯ against E A D G B E: D and G are not in the scale, the rest are.
        assertEquals(mapOf(0 to "E", 1 to "A", 4 to "B", 5 to "E"), open)
    }

    @Test
    fun `the twelfth fret repeats the open string`() {
        val notes = layOutScale(note("A"), ScaleLibrary.byId("dorian"), Tunings.default, 12)
        val atOpen = notes.filter { it.fret == 0 }.map { it.stringIndex to it.note }
        val atOctave = notes.filter { it.fret == 12 }.map { it.stringIndex to it.note }
        assertEquals(atOpen, atOctave)
    }

    @Test
    fun `a seven note scale yields roughly one note per two frets per string`() {
        val fretCount = 12
        val notes = layOutScale(note("C"), ScaleLibrary.byId("ionian"), Tunings.default, fretCount)
        for (stringIndex in Tunings.default.strings.indices) {
            val onString = notes.count { it.stringIndex == stringIndex }
            // 13 chromatic positions, 7 of 12 pitch classes in the scale, so 7 or 8 land.
            assertTrue("string $stringIndex had $onString", onString in 7..8)
        }
    }

    @Test
    fun `every laid out note really is the pitch under that finger`() {
        for (tuning in Tunings.all) {
            for (scale in ScaleLibrary.all) {
                val notes = layOutScale(note("G"), scale, tuning, 15)
                for (fretNote in notes) {
                    val expected = Math.floorMod(
                        tuning.strings[fretNote.stringIndex].pitchClass + fretNote.fret,
                        12,
                    )
                    assertEquals(
                        "${tuning.id}/${scale.id} string ${fretNote.stringIndex} fret ${fretNote.fret}",
                        expected,
                        fretNote.note.pitchClass,
                    )
                }
            }
        }
    }

    @Test
    fun `inlays sit where a guitarist expects them`() {
        assertEquals(0, inlayDotCount(0))
        assertEquals(0, inlayDotCount(1))
        assertEquals(1, inlayDotCount(3))
        assertEquals(1, inlayDotCount(9))
        assertEquals(2, inlayDotCount(12))
        assertEquals(1, inlayDotCount(15))
        assertEquals(2, inlayDotCount(24))
    }
}

class TuningTest {

    @Test
    fun `standard tuning runs low to high`() {
        assertEquals("E A D G B E", Tunings.default.description)
    }

    @Test
    fun `tuning ids are unique and all parse`() {
        val ids = Tunings.all.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
        for (tuning in Tunings.all) {
            assertTrue(tuning.id, tuning.stringCount >= 4)
        }
    }

    @Test
    fun `unknown ids fall back to the defaults`() {
        assertEquals(Tunings.default, Tunings.byId("nope"))
        assertEquals(ScaleLibrary.default, ScaleLibrary.byId(null))
    }
}

private fun note(text: String): NoteName = requireNotNull(NoteName.parse(text))
