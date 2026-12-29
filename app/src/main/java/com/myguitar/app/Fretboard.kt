package com.myguitar.app

import kotlin.math.abs
import kotlin.math.pow

/** The instrument and the touch rules. Plain Kotlin, tested without a phone. */
object Guitar {
    const val STRINGS = 6
    const val LAST_FRET = 22
    const val VISIBLE_FRETS = 7
    const val LAST_POSITION = LAST_FRET - VISIBLE_FRETS

    /** Standard tuning as MIDI notes; string 0 is the low E. */
    private val open = intArrayOf(40, 45, 50, 55, 59, 64)

    fun midi(string: Int, fret: Int): Int = open[string] + fret

    fun frequency(midi: Int): Double = 440.0 * 2.0.pow((midi - 69) / 12.0)

    fun frequency(string: Int, fret: Int): Double = frequency(midi(string, fret))

    /** Frets with one dot; fret 12 has two. */
    val dots = setOf(3, 5, 7, 9, 12, 15, 17, 19, 21)
}

/** Where a finger is. */
data class Spot(val string: Int, val fret: Int)

/**
 * Left to right: fret 0 (always there), then seven frets.
 * The high E string is on top, as in tablature.
 * [position] is the number of frets hidden behind fret 0.
 */
data class BoardLayout(
    val width: Float,
    val height: Float,
    val position: Int,
    /** Pixels in one dp. */
    val density: Float = 1f,
) {
    val openWidth = width * OPEN_PART
    val fretWidth = (width - openWidth) / Guitar.VISIBLE_FRETS
    val rowHeight = height / Guitar.STRINGS

    fun spotAt(x: Float, y: Float): Spot {
        val row = (y / rowHeight).toInt().coerceIn(0, Guitar.STRINGS - 1)
        val string = Guitar.STRINGS - 1 - row
        return when {
            x < openWidth -> Spot(string, 0)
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
    }
}

/** What the fingers do to the strings. [bend] is in cents from the fretted note. */
interface Strings {
    fun pluck(string: Int, fret: Int, velocity: Float)
    fun bend(string: Int, fret: Int, cents: Float)
    fun release(string: Int)
}

/** One finger at one moment; [millis] is the time of the touch, not of its handling. */
data class Point(val x: Float, val y: Float, val millis: Long)

/**
 * Turns fingers into notes.
 *
 * A finger on a fret of a melody string plays it and holds it: the note rings
 * until the finger lifts. Rolling along the string is vibrato, dragging across
 * it bends the note up, a quick flick across it plucks it harder, and a finger
 * that leaves with a flick lets it ring. Lifting off while another finger holds
 * the same string sounds that finger's fret. Sliding plays each fret.
 *
 * Fret 0 is where you strum: a string touched or crossed there sounds with the
 * highest fret held on it, or open; an open string rings on. The lowest
 * [chordStrings] play chords, which a finger slides through without bending.
 */
class Hands(private val sounds: Strings, private val chordStrings: () -> Int = { 0 }) {

    private class Finger(var string: Int, var fret: Int, at: Point, board: BoardLayout) {
        val landed = at.millis

        /** Where the finger rests; vibrato and bends are measured from here. */
        var from = at
        var centre = board.fretX(fret) ?: at.x
        var position = board.position
        var cents = 0f
        var pulledAt: Long? = null

        /** Still on its way after a slide: it has no resting place yet. */
        var sliding = false

        private val path = ArrayDeque(listOf(at))
        val last get() = path.last()

        fun follow(at: Point) {
            path.addLast(at)
            while (path.size > 2 && at.millis - path[1].millis >= SPEED_MILLIS) path.removeFirst()
        }

        fun recentlyAlong(): Float = abs(path.last().x - path.first().x)

        /**
         * Pixels per millisecond of a quick move across the string that starts
         * where the finger rested, or null. Letting a bend back is not a flick.
         */
        fun flick(density: Float): Float? {
            val start = path.first()
            val way = abs(path.last().y - start.y)
            // A finger that rests reports nothing, so its last point may be old.
            val time = (path.last().millis - start.millis).coerceIn(1, SPEED_MILLIS)
            val speed = way / time
            return speed.takeIf {
                way >= FLICK_WAY * density && speed >= FLICK_SPEED * density &&
                    way > recentlyAlong() && abs(start.y - from.y) <= STILL_ACROSS * density
            }
        }
    }

    private var density = 1f
    private val fingers = mutableMapOf<Long, Finger>()

    /** The finger that ends the note on each string when it lifts; none for an open string. */
    private val owner = arrayOfNulls<Finger>(Guitar.STRINGS)

    private fun holding(string: Int): Finger? =
        fingers.values.filter { it.string == string && it.fret > 0 }.maxByOrNull { it.fret }

    fun down(id: Long, at: Point, board: BoardLayout) {
        density = board.density
        val spot = board.spotAt(at.x, at.y)
        val finger = Finger(spot.string, spot.fret, at, board)
        fingers[id] = finger
        touch(finger, TAP)
    }

    fun move(id: Long, at: Point, board: BoardLayout) {
        val finger = fingers[id] ?: return
        val before = finger.last
        finger.follow(at)
        if (finger.position != board.position) {
            // The other hand moved the neck; the finger keeps its note.
            finger.position = board.position
            finger.centre = at.x
        }
        when {
            finger.fret == 0 -> strum(finger, at, board)
            finger.string < chordStrings() -> slideChord(finger, at, board)
            else -> shape(finger, before, at, board)
        }
    }

    fun up(id: Long, at: Point) {
        val finger = fingers.remove(id) ?: return
        finger.follow(at)
        val string = finger.string
        if (finger.fret == 0 || string < chordStrings() || owner[string] !== finger) return
        val flick = finger.flick(density)
        val justPulled = finger.pulledAt?.let { at.millis - it <= RING_ON_MILLIS } ?: false
        val next = holding(string)
        owner[string] = next
        when {
            next != null -> {
                next.cents = 0f
                sounds.pluck(string, next.fret, if (flick != null) hardness(flick) else LEGATO)
            }
            justPulled -> Unit
            flick != null -> sounds.pluck(string, finger.fret, hardness(flick))
            else -> sounds.release(string)
        }
    }

    /** Android took the touches away. */
    fun cancel() {
        fingers.clear()
        for (string in owner.indices) {
            if (owner[string] != null) sounds.release(string)
            owner[string] = null
        }
    }

    private fun touch(finger: Finger, velocity: Float) {
        val holder = if (finger.fret > 0) finger else holding(finger.string)
        play(finger.string, holder, velocity)
    }

    private fun play(string: Int, holder: Finger?, velocity: Float) {
        holder?.cents = 0f
        owner[string] = holder.takeIf { string >= chordStrings() }
        sounds.pluck(string, holder?.fret ?: 0, velocity)
    }

    /** The string under the finger. The border between two strings gives way a little. */
    private fun stringAt(finger: Finger, at: Point, board: BoardLayout): Int =
        if (abs(at.y - board.stringY(finger.string)) <= GIVE_WAY * board.rowHeight) finger.string
        else board.spotAt(at.x, at.y).string

    /** The same for frets, so vibrato does not slide. */
    private fun fretAt(finger: Finger, at: Point, board: BoardLayout): Int {
        val half = (if (finger.fret == 0) board.openWidth else board.fretWidth) / 2
        val stays = half + (GIVE_WAY - 0.5f) * board.fretWidth
        return if (abs(at.x - finger.centre) <= stays) finger.fret else board.spotAt(at.x, at.y).fret
    }

    private fun strum(finger: Finger, at: Point, board: BoardLayout) {
        val string = stringAt(finger, at, board)
        val fret = fretAt(finger, at, board)
        if (fret > 0) {
            land(finger, Spot(string, fret), at, board)
            touch(finger, TAP)
            return
        }
        // A fast finger skips strings between two touch events.
        while (finger.string != string) {
            finger.string += if (string > finger.string) 1 else -1
            touch(finger, STRUM)
        }
    }

    private fun slideChord(finger: Finger, at: Point, board: BoardLayout) {
        val string = stringAt(finger, at, board).coerceAtMost(chordStrings() - 1)
        val fret = fretAt(finger, at, board)
        if (string == finger.string && fret == finger.fret) return
        land(finger, Spot(string, fret), at, board)
        touch(finger, TAP)
    }

    private fun shape(finger: Finger, before: Point, at: Point, board: BoardLayout) {
        val fret = fretAt(finger, at, board)
        if (fret != finger.fret) {
            land(finger, Spot(finger.string, fret), at, board)
            touch(finger, TAP)
            return
        }
        if (owner[finger.string] !== finger) return
        settle(finger, before, at)
        val pulledAt = finger.pulledAt
        if (pulledAt == null && at.millis - finger.landed <= FLICK_MILLIS) {
            finger.flick(density)?.let { speed ->
                finger.pulledAt = at.millis
                finger.from = finger.from.copy(y = at.y)
                finger.cents = 0f
                sounds.pluck(finger.string, finger.fret, hardness(speed))
                return
            }
        }
        // Where a pull ends is where the next bend starts.
        if (pulledAt != null && before.millis - pulledAt < RING_ON_MILLIS) {
            finger.from = finger.from.copy(y = if (at.millis - pulledAt < RING_ON_MILLIS) at.y else before.y)
        }
        val along = beyond((at.x - finger.from.x) / density, STILL_ALONG) * CENTS_ALONG
        val across = beyond(abs(at.y - finger.from.y) / density, STILL_ACROSS)
        val bend = across * WHOLE_TONE / (board.rowHeight / density - STILL_ACROSS)
        val cents = along.coerceIn(-MOST_VIBRATO, MOST_VIBRATO) + bend.coerceAtMost(MOST_BEND)
        if (abs(cents - finger.cents) >= 1f || (cents == 0f && finger.cents != 0f)) {
            finger.cents = cents
            sounds.bend(finger.string, finger.fret, cents)
        }
    }

    /** A sliding finger rests where it stops, slows down or turns back. */
    private fun settle(finger: Finger, before: Point, at: Point) {
        if (!finger.sliding) return
        val turned = (at.x - before.x) * (before.x - finger.from.x) < 0
        when {
            at.millis - before.millis >= REST_MILLIS -> {
                finger.from = before
                finger.sliding = false
            }
            turned || finger.recentlyAlong() < STILL_ALONG * density -> {
                finger.from = at
                finger.sliding = false
            }
            else -> finger.from = before
        }
    }

    private fun land(finger: Finger, spot: Spot, at: Point, board: BoardLayout) {
        // The note it leaves behind on this string is replaced by the next one.
        if (owner[finger.string] === finger) owner[finger.string] = null
        finger.string = spot.string
        finger.fret = spot.fret
        finger.from = at
        finger.centre = board.fretX(spot.fret) ?: at.x
        finger.cents = 0f
        finger.pulledAt = null
        finger.sliding = true
    }

    private fun beyond(way: Float, still: Float): Float =
        if (way > still) way - still else if (way < -still) way + still else 0f

    private fun hardness(speed: Float): Float =
        (PULL_SOFT + (speed / density - FLICK_SPEED) * 0.12f).coerceIn(PULL_SOFT, PULL_HARD)

    /** Ways are in dp (about 1/160 inch), speeds in dp per millisecond. */
    companion object {
        const val TAP = 0.2f
        const val STRUM = 0.16f
        const val LEGATO = 0.12f
        const val PULL_SOFT = 0.28f
        const val PULL_HARD = 0.38f

        const val FLICK_WAY = 10f
        const val FLICK_SPEED = 0.35f
        /** A flick counts so long after landing; later the same move is a bend. */
        const val FLICK_MILLIS = 200L
        const val RING_ON_MILLIS = 150L
        const val SPEED_MILLIS = 50L

        const val REST_MILLIS = 40L

        /** Part of a row or fret, from its middle, before the finger leaves it. */
        const val GIVE_WAY = 0.65f
        const val STILL_ALONG = 3f
        const val STILL_ACROSS = 4f
        const val CENTS_ALONG = 4f
        const val MOST_VIBRATO = 80f
        /** Cents for a drag across the distance between two strings. */
        const val WHOLE_TONE = 200f
        const val MOST_BEND = 300f
    }
}
