package com.myguitar.app

import kotlin.math.pow

/** The instrument and the touch rules. Plain Kotlin, tested without a phone. */
object Guitar {
    const val STRINGS = 6
    const val LAST_FRET = 22
    const val VISIBLE_FRETS = 7
    const val LAST_POSITION = LAST_FRET - VISIBLE_FRETS

    /** Standard tuning as MIDI notes; string 0 is the low E. */
    private val open = intArrayOf(40, 45, 50, 55, 59, 64)

    fun frequency(string: Int, fret: Int): Double =
        440.0 * 2.0.pow((open[string] + fret - 69) / 12.0)

    /** Frets with one dot; fret 12 has two. */
    val dots = setOf(3, 5, 7, 9, 12, 15, 17, 19, 21)
}

/** Where a finger is. [fret] is null in the strum area. */
data class Spot(val string: Int, val fret: Int?)

/**
 * Left to right: fret 0 (always there), seven frets, the strum area.
 * The high E string is on top, as in tablature.
 * [position] is the number of frets hidden behind fret 0.
 */
data class BoardLayout(val width: Float, val height: Float, val position: Int) {
    val openWidth = width * OPEN_PART
    val strumStart = width * (1 - STRUM_PART)
    val fretWidth = (strumStart - openWidth) / Guitar.VISIBLE_FRETS
    val rowHeight = height / Guitar.STRINGS

    fun spotAt(x: Float, y: Float): Spot {
        val row = (y / rowHeight).toInt().coerceIn(0, Guitar.STRINGS - 1)
        val string = Guitar.STRINGS - 1 - row
        return when {
            x < openWidth -> Spot(string, 0)
            x >= strumStart -> Spot(string, null)
            else -> {
                val column = ((x - openWidth) / fretWidth).toInt()
                    .coerceIn(0, Guitar.VISIBLE_FRETS - 1)
                Spot(string, position + 1 + column)
            }
        }
    }

    fun stringY(string: Int) = (Guitar.STRINGS - 1 - string + 0.5f) * rowHeight

    /** Middle of a fret, or null when it is not on the screen. */
    fun fretX(fret: Int): Float? = when (fret) {
        0 -> openWidth / 2
        in position + 1..position + Guitar.VISIBLE_FRETS ->
            openWidth + (fret - position - 0.5f) * fretWidth
        else -> null
    }

    private companion object {
        const val OPEN_PART = 0.09f
        const val STRUM_PART = 0.17f
    }
}

/**
 * Turns fingers into notes. Touching a fret plays it and holds it. Sliding
 * plays every fret or string the finger reaches. In the strum area each
 * crossed string sounds with the fret held on it, or open.
 */
class Hands(private val pluck: (string: Int, fret: Int, velocity: Float) -> Unit) {
    private val fingers = mutableMapOf<Long, Spot>()

    fun heldFret(string: Int): Int =
        fingers.values.filter { it.string == string }.maxOfOrNull { it.fret ?: 0 } ?: 0

    fun down(finger: Long, spot: Spot) {
        fingers[finger] = spot
        play(spot, TAP)
    }

    fun move(finger: Long, spot: Spot) {
        val before = fingers[finger] ?: return
        if (before == spot) return
        fingers[finger] = spot
        val sameArea = (before.fret == null) == (spot.fret == null)
        if (sameArea && before.string != spot.string) {
            // A fast finger skips strings between two touch events.
            val step = if (spot.string > before.string) 1 else -1
            var string = before.string + step
            while (true) {
                play(Spot(string, spot.fret), STRUM)
                if (string == spot.string) break
                string += step
            }
        } else {
            play(spot, if (spot.fret == null) STRUM else TAP)
        }
    }

    fun up(finger: Long) {
        fingers.remove(finger)
    }

    fun release() = fingers.clear()

    private fun play(spot: Spot, velocity: Float) =
        pluck(spot.string, spot.fret ?: heldFret(spot.string), velocity)

    companion object {
        const val TAP = 0.2f
        const val STRUM = 0.16f
    }
}
