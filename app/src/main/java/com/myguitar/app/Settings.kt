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

/** The sound and the place on the neck, kept between starts. */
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

    var position: Int
        get() = store.getInt("position", 0).coerceIn(0, Guitar.LAST_POSITION)
        set(value) = store.edit().putInt("position", value).apply()
}
