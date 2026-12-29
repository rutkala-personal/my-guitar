package com.myguitar.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ChordsTest {
    private val aMinor = ChordSettings()

    private fun ChordSettings.name(string: Int, fret: Int, held: ChordType? = null) =
        nameOf(chordAt(string, fret, held))

    private fun ChordSettings.along(string: Int) =
        (0..12).filter { chordAt(string, it, null).inKey }.map { name(string, it) }

    @Test
    fun aMinorIsTheDefaultKey() {
        assertEquals(listOf("Am", "B°", "C", "Dm", "Em", "F", "G", "Am"), aMinor.along(1))
        assertEquals("Am", aMinor.name(0, 5))
    }

    @Test
    fun otherKeys() {
        val g = aMinor.copy(key = Key(7, minor = false))
        assertEquals(listOf("Am", "Bm", "C", "D", "Em", "F♯°", "G", "Am"), g.along(1))
        val dMinor = aMinor.copy(key = Key(2, minor = true))
        assertEquals("B♭", dMinor.name(1, 1))
    }

    @Test
    fun sevenths() {
        val s = aMinor.copy(source = ChordSource.KEY_SEVENTHS)
        assertEquals(
            listOf("Am7", "Bm7♭5", "Cmaj7", "Dm7", "Em7", "Fmaj7", "G7", "Am7"),
            s.along(1),
        )
    }

    @Test
    fun outsideTheKeyRootAndFifth() {
        val chord = aMinor.chordAt(1, 4, null) // C sharp
        assertFalse(chord.inKey)
        assertEquals(listOf(49, 56, 61), chord.notes)
        assertEquals("C♯5", aMinor.nameOf(chord))
    }

    @Test
    fun heldButtonWins() {
        assertEquals("E7", aMinor.name(0, 0, ChordType.SEVENTH))
        val chosen = aMinor.copy(source = ChordSource.CHOSEN, chosen = ChordType.MAJOR)
        assertEquals("A", chosen.name(1, 0))
        assertEquals("Am7", chosen.name(1, 0, ChordType.MINOR_SEVENTH))
    }

    @Test
    fun everyChordStartsOnTheTouchedNoteAndKeepsItsNotes() {
        for (type in ChordType.entries) {
            assertEquals(type.notes.map { it % 12 }.toSet(), type.close.map { it % 12 }.toSet())
            for (string in 0..2) for (fret in 0..Guitar.LAST_FRET) {
                val notes = aMinor.chordAt(string, fret, type).notes
                assertEquals(Guitar.midi(string, fret), notes.first())
                assertEquals(notes.sorted().distinct(), notes)
                assertTrue("$type $notes", notes.size <= 6 && notes.last() <= 86)
            }
        }
    }
}
