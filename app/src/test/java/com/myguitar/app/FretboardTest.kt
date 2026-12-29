package com.myguitar.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FretboardTest {
    private val played = mutableListOf<Pair<Int, Int>>()
    private val hands = Hands { string, fret, _ -> played += string to fret }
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

    @Test
    fun strumPlaysHeldChord() {
        hands.down(1, Spot(1, 2))
        hands.down(2, Spot(2, 2))
        played.clear()
        hands.down(3, Spot(0, 0))
        hands.move(3, Spot(5, 0)) // so fast that four strings were skipped
        assertEquals(listOf(0 to 0, 1 to 2, 2 to 2, 3 to 0, 4 to 0, 5 to 0), played)
    }

    @Test
    fun upstrumRunsTheOtherWay() {
        hands.down(3, Spot(5, 0))
        hands.move(3, Spot(3, 0))
        assertEquals(listOf(5 to 0, 4 to 0, 3 to 0), played)
    }

    @Test
    fun highestHeldFretSoundsAndLiftingOpensTheString() {
        hands.down(1, Spot(1, 2))
        hands.down(2, Spot(1, 5))
        assertEquals(5, hands.heldFret(1))
        hands.up(2)
        assertEquals(2, hands.heldFret(1))
        hands.up(1)
        assertEquals(0, hands.heldFret(1))
    }

    @Test
    fun slidingAlongAStringPlaysEachFretOnce() {
        hands.down(1, Spot(2, 5))
        hands.move(1, Spot(2, 5))
        hands.move(1, Spot(2, 7))
        assertEquals(listOf(2 to 5, 2 to 7), played)
    }

    @Test
    fun movingFromAFretToFretZeroPlaysOnlyThatString() {
        hands.down(1, Spot(5, 7))
        hands.move(1, Spot(2, 0))
        assertEquals(listOf(5 to 7, 2 to 0), played)
    }

    @Test
    fun touchingFretZeroPlaysTheHeldFret() {
        hands.down(1, Spot(3, 4))
        played.clear()
        hands.down(2, Spot(3, 0))
        hands.up(1)
        hands.up(2)
        hands.down(2, Spot(3, 0))
        assertEquals(listOf(3 to 4, 3 to 0), played)
    }
}
