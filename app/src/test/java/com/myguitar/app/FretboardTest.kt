package com.myguitar.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FretboardTest {
    private val board = BoardLayout(1000f, 600f, position = 0)

    @Test
    fun standardTuning() {
        assertEquals(82.41, Guitar.frequency(0, 0), 0.01)
        assertEquals(440.0, Guitar.frequency(5, 5), 0.001)
        assertEquals(1174.66, Guitar.frequency(5, 22), 0.01)
        assertEquals(Guitar.frequency(4, 0), Guitar.frequency(3, 4), 0.001)
    }

    @Test
    fun touchFindsStringAndFret() {
        assertEquals(Spot(5, 0), board.spotAt(5f, 5f))
        assertEquals(Spot(0, 0), board.spotAt(5f, 599f))
        assertEquals(Spot(5, 1), board.spotAt(board.openWidth + 1, 5f))
        assertEquals(Spot(5, 7), board.spotAt(board.width - 1, 5f))
        assertEquals(Spot(0, 7), board.spotAt(1200f, 700f))
    }

    @Test
    fun lastPositionEndsAtFret22AndFretZeroStays() {
        val high = board.copy(position = Guitar.LAST_POSITION)
        assertEquals(Spot(5, 22), high.spotAt(high.width - 1, 5f))
        assertEquals(Spot(5, 0), high.spotAt(5f, 5f))
        assertNull(high.fretX(15))
    }

    @Test
    fun everyDrawnFretIsTheTouchedFret() {
        for (position in 0..Guitar.LAST_POSITION) {
            val b = board.copy(position = position)
            for (string in 0 until Guitar.STRINGS) {
                for (fret in listOf(0) + (position + 1..position + Guitar.VISIBLE_FRETS)) {
                    assertEquals(Spot(string, fret), b.spotAt(b.fretX(fret)!!, b.stringY(string)))
                }
            }
        }
    }
}
