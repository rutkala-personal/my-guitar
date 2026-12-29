package com.myguitar.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** A board of 1000 x 300 dp: strings 50 apart, frets 130 wide. */
class HandsTest {
    private val board = BoardLayout(1000f, 300f, position = 0)
    private val log = mutableListOf<String>()
    private val hardness = mutableListOf<Float>()
    private val bends = mutableListOf<Float>()
    private var chordStrings = 0
    private var now = 1000L

    private val hands = Hands(
        object : Strings {
            override fun pluck(string: Int, fret: Int, velocity: Float) {
                log += "$string:$fret"
                hardness += velocity
            }

            override fun bend(string: Int, fret: Int, cents: Float) {
                bends += cents
            }

            override fun release(string: Int) {
                log += "$string off"
            }
        },
    ) { chordStrings }

    private fun at(string: Int, fret: Int, along: Float = 0f, across: Float = 0f) =
        Point(board.fretX(fret)!! + along, board.stringY(string) + across, now)

    private fun down(id: Long, string: Int, fret: Int) = hands.down(id, at(string, fret), board)

    private fun up(id: Long, string: Int, fret: Int, across: Float = 0f) =
        hands.up(id, at(string, fret, across = across))

    /** Moves evenly from the middle of the fret, one step in 10 ms. */
    private fun drag(id: Long, string: Int, fret: Int, along: Float = 0f, across: Float = 0f, millis: Int) {
        val steps = millis / 10
        for (i in 1..steps) {
            now += 10
            hands.move(id, at(string, fret, along * i / steps, across * i / steps), board)
        }
    }

    @Test
    fun aNoteLastsAsLongAsTheFinger() {
        down(1, 4, 5)
        now += 800
        up(1, 4, 5)
        assertEquals(listOf("4:5", "4 off"), log)
    }

    @Test
    fun aTouchThatShakesALittleStaysInTune() {
        down(1, 4, 5)
        drag(1, 4, 5, along = 2f, across = 3f, millis = 50)
        assertTrue(bends.isEmpty())
    }

    @Test
    fun rollingBothWaysIsVibrato() {
        down(1, 4, 5)
        for (way in listOf(12f, -12f, 12f)) {
            now += 90
            hands.move(1, at(4, 5, along = way), board)
        }
        assertEquals(listOf(36f, -36f, 36f), bends)
        assertEquals(listOf("4:5"), log)
    }

    @Test
    fun wideVibratoDoesNotSlideAtTheEdgeOfTheFret() {
        val edge = Point(board.fretX(5)!! + 60f, board.stringY(4), now)
        hands.down(1, edge, board)
        now += 90
        hands.move(1, edge.copy(x = edge.x + 15f, millis = now), board)
        assertEquals(listOf("4:5"), log)
        assertEquals(48f, bends.last(), 0.1f)
    }

    @Test
    fun slowDragToTheNextStringBendsAWholeToneUp() {
        for (way in listOf(54f, -54f)) {
            bends.clear()
            down(1, 3, 7)
            now += 300
            drag(1, 3, 7, across = way, millis = 400)
            assertEquals(200f, bends.last(), 1f)
            up(1, 3, 7, across = way)
        }
        assertEquals(listOf("3:7", "3 off", "3:7", "3 off"), log)
    }

    @Test
    fun lettingABendBackReturnsToTheFret() {
        down(1, 3, 7)
        now += 300
        drag(1, 3, 7, across = 40f, millis = 300)
        now += 100
        hands.move(1, at(3, 7), board)
        assertEquals(0f, bends.last(), 0f)
        assertEquals(listOf("3:7"), log)
    }

    @Test
    fun quickPullAfterTheTapIsLouderAndRingsOn() {
        down(1, 4, 5)
        now += 40
        drag(1, 4, 5, across = 24f, millis = 40)
        up(1, 4, 5, across = 24f)
        assertEquals(listOf("4:5", "4:5"), log)
        assertTrue(hardness[1] > hardness[0] * 1.3f)
        assertTrue(bends.all { it < 40f })
    }

    @Test
    fun pullingAndStayingHoldsTheLouderNote() {
        down(1, 4, 5)
        drag(1, 4, 5, across = 24f, millis = 40)
        now += 600
        up(1, 4, 5, across = 24f)
        assertEquals(listOf("4:5", "4:5", "4 off"), log)
    }

    @Test
    fun leavingAnotherFingerSoundsItsFret() {
        down(1, 4, 5)
        down(2, 4, 8)
        now += 300
        up(2, 4, 8)
        up(1, 4, 5)
        assertEquals(listOf("4:5", "4:8", "4:5", "4 off"), log)
        assertTrue(hardness[2] < hardness[1])
    }

    @Test
    fun anOldFingerThatLiftsLateDoesNotCutTheNewNote() {
        down(1, 4, 8)
        down(2, 4, 5)
        up(1, 4, 8)
        assertEquals(listOf("4:8", "4:5"), log)
    }

    @Test
    fun slidingPlaysEachFretOnce() {
        down(1, 2, 5)
        drag(1, 2, 5, along = 2 * board.fretWidth, millis = 500)
        assertEquals(listOf("2:5", "2:6", "2:7"), log)
    }

    @Test
    fun strumPlaysTheHeldChordAndLetsOpenStringsRing() {
        down(1, 1, 2)
        down(2, 2, 2)
        log.clear()
        down(3, 0, 0)
        hands.move(3, at(5, 0), board) // so fast that four strings were skipped
        assertEquals(listOf("0:0", "1:2", "2:2", "3:0", "4:0", "5:0"), log)
        log.clear()
        up(3, 5, 0)
        assertTrue(log.isEmpty())
        up(1, 1, 2)
        assertEquals(listOf("1 off"), log)
    }

    @Test
    fun strummingUpwards() {
        down(3, 5, 0)
        hands.move(3, at(3, 0), board)
        assertEquals(listOf("5:0", "4:0", "3:0"), log)
    }

    @Test
    fun chordStringsSlideButNeitherBendNorStop() {
        chordStrings = 2
        down(1, 0, 5)
        drag(1, 0, 5, across = -200f, millis = 300) // towards the melody strings
        up(1, 0, 5)
        assertEquals(listOf("0:5", "1:5"), log)
        assertTrue(bends.isEmpty())
    }

    @Test
    fun touchesTakenAwayEndTheirNotes() {
        down(1, 4, 5)
        down(2, 3, 5)
        hands.cancel()
        assertEquals(listOf("4:5", "3:5", "3 off", "4 off"), log)
    }

    @Test
    fun denseScreensNeedTheSameWayOfTheFinger() {
        val dense = BoardLayout(3000f, 900f, position = 0, density = 3f)
        val start = Point(dense.fretX(5)!!, dense.stringY(3), now)
        hands.down(1, start, dense)
        now += 400
        hands.move(1, start.copy(y = start.y + 54f * 3, millis = now), dense)
        assertEquals(200f, bends.last(), 1f)
    }
}
