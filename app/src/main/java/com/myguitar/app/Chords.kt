package com.myguitar.app

/** [notes] are semitones above the root, voiced as on a guitar neck. */
enum class ChordType(val button: String, val suffix: String, vararg val notes: Int) {
    MINOR("m", "m", 0, 7, 12, 15, 19),
    MAJOR("maj", "", 0, 7, 12, 16, 19),
    SEVENTH("7", "7", 0, 7, 10, 16, 19),
    MINOR_SEVENTH("m7", "m7", 0, 7, 10, 15, 19),
    MAJOR_SEVENTH("maj7", "maj7", 0, 7, 11, 16, 19),
    DIMINISHED("dim", "°", 0, 6, 12, 15, 18),
    HALF_DIMINISHED("m7♭5", "m7♭5", 0, 6, 10, 15, 18),
    SUSPENDED("sus4", "sus4", 0, 7, 12, 17, 19),
    POWER("5", "5", 0, 7, 12),
    ;

    /** The same notes, close together: for high roots, where the wide form is shrill. */
    val close: List<Int> = (notes.map { it % 12 } + 12).distinct().sorted()
}

/** [tonic] counts semitones from C. */
data class Key(val tonic: Int, val minor: Boolean) {
    private val scale = if (minor) listOf(0, 2, 3, 5, 7, 8, 10) else listOf(0, 2, 4, 5, 7, 9, 11)
    private val flats = tonic in if (minor) listOf(0, 2, 3, 5, 7, 10) else listOf(1, 3, 5, 8, 10)

    fun nameOf(note: Int): String = (if (flats) FLATS else SHARPS)[note.mod(12)]

    /** The chord the key builds on [root], or null when the root is not in the key. */
    fun chordOn(root: Int, sevenths: Boolean): ChordType? {
        val degree = scale.indexOf((root - tonic).mod(12))
        if (degree < 0) return null
        fun above(steps: Int) = (scale[(degree + steps) % 7] - scale[degree]).mod(12)
        val triad = above(2) to above(4)
        return if (sevenths) {
            when (triad to above(6)) {
                (4 to 7) to 11 -> ChordType.MAJOR_SEVENTH
                (4 to 7) to 10 -> ChordType.SEVENTH
                (3 to 7) to 10 -> ChordType.MINOR_SEVENTH
                else -> ChordType.HALF_DIMINISHED
            }
        } else {
            when (triad) {
                4 to 7 -> ChordType.MAJOR
                3 to 7 -> ChordType.MINOR
                else -> ChordType.DIMINISHED
            }
        }
    }

    private companion object {
        val SHARPS = listOf("C", "C♯", "D", "D♯", "E", "F", "F♯", "G", "G♯", "A", "A♯", "B")
        val FLATS = listOf("C", "D♭", "D", "E♭", "E", "F", "G♭", "G", "A♭", "A", "B♭", "B")
    }
}

/** Where the type of a chord comes from while no chord button is held. */
enum class ChordSource { KEY, KEY_SEVENTHS, CHOSEN }

data class Chord(val root: Int, val type: ChordType, val inKey: Boolean) {
    /** MIDI notes, lowest first. */
    val notes: List<Int> =
        (if (root < CLOSE_FROM) type.notes.toList() else type.close).map { root + it }

    private companion object {
        const val CLOSE_FROM = 60
    }
}

/** How the thumb plays chords. */
data class ChordSettings(
    /** The lowest strings, counted from the low E, that play chords. */
    val strings: Int = 2,
    val source: ChordSource = ChordSource.KEY,
    val key: Key = Key(tonic = 9, minor = true),
    val chosen: ChordType = ChordType.MINOR,
    val names: Boolean = true,
) {
    /** [held] is the chord button the left hand holds; it wins over everything. */
    fun chordAt(string: Int, fret: Int, held: ChordType?): Chord {
        val root = Guitar.midi(string, fret)
        val fromKey = key.chordOn(root, sevenths = source == ChordSource.KEY_SEVENTHS)
        val type = held
            ?: if (source == ChordSource.CHOSEN) chosen else fromKey ?: OUTSIDE_KEY
        return Chord(root, type, inKey = fromKey != null)
    }

    fun nameOf(chord: Chord): String = key.nameOf(chord.root) + chord.type.suffix

    companion object {
        val STRING_CHOICES = listOf(0, 2, 3)

        /** Root and fifth: neither major nor minor, so it fits everywhere. */
        val OUTSIDE_KEY = ChordType.POWER
    }
}
