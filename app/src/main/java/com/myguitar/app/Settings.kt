package com.myguitar.app

import android.content.Context
import android.content.SharedPreferences

data class Sound(
    val electric: Boolean = false,
    val cabinet: Boolean = true,
    val volume: Float = 0.5f,
    val tone: Float = 0.5f,
    val master: Float = 0.5f,
)

/** The sound, the chords and the place on the neck, kept between starts. */
class Settings(context: Context) {
    private val store: SharedPreferences =
        context.getSharedPreferences("my-guitar", Context.MODE_PRIVATE)

    var sound: Sound
        get() {
            val d = Sound()
            return Sound(
                electric = store.getBoolean("electric", d.electric),
                cabinet = store.getBoolean("cabinet", d.cabinet),
                volume = store.getFloat("volume", d.volume),
                tone = store.getFloat("tone", d.tone),
                master = store.getFloat("master", d.master),
            )
        }
        set(value) = store.edit()
            .putBoolean("electric", value.electric)
            .putBoolean("cabinet", value.cabinet)
            .putFloat("volume", value.volume)
            .putFloat("tone", value.tone)
            .putFloat("master", value.master)
            .apply()

    var chords: ChordSettings
        get() {
            val d = ChordSettings()
            return ChordSettings(
                strings = store.getInt("chordStrings", d.strings),
                source = named("chordSource", d.source),
                key = Key(store.getInt("tonic", d.key.tonic), store.getBoolean("minor", d.key.minor)),
                chosen = named("chosenChord", d.chosen),
                names = store.getBoolean("chordNames", d.names),
            )
        }
        set(value) = store.edit()
            .putInt("chordStrings", value.strings)
            .putString("chordSource", value.source.name)
            .putInt("tonic", value.key.tonic)
            .putBoolean("minor", value.key.minor)
            .putString("chosenChord", value.chosen.name)
            .putBoolean("chordNames", value.names)
            .apply()

    private inline fun <reified T : Enum<T>> named(field: String, default: T): T =
        enumValues<T>().find { it.name == store.getString(field, null) } ?: default

    var position: Int
        get() = store.getInt("position", 0).coerceIn(0, Guitar.LAST_POSITION)
        set(value) = store.edit().putInt("position", value).apply()
}
