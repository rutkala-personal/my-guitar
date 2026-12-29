package com.myguitar.app

import android.content.Context
import android.util.Log
import java.io.File
import java.io.IOException
import java.util.concurrent.Executors
import kotlin.math.pow

/** What the player sees about the sound. */
data class SoundStatus(
    val running: Boolean = false,
    val error: String = "",
    val missing: String = "",
    val latencyMs: Int = 0,
    val gaps: Int = 0,
)

/**
 * The C++ engine. Playing and switching return at once and may be called from
 * the UI. Loading, starting and stopping can take long and run on one own
 * thread, in order.
 */
object AudioEngine : Strings {
    private val control = Executors.newSingleThreadExecutor { Thread(it, "sound-control") }
    /** Of each note, against a melody note: five notes together are louder. */
    private const val CHORD_LEVEL = 0.55f

    private var loaded = false // only on the control thread

    init {
        System.loadLibrary("myguitar_audio")
    }

    fun start(context: Context) {
        val app = context.applicationContext
        control.execute {
            if (!loaded) {
                // Without them, for example on a full phone, the strings still
                // sound and the screen names what is missing.
                val folder = try {
                    PluginFiles.prepare(app).absolutePath
                } catch (e: IOException) {
                    Log.e("my-guitar", "plugin files", e)
                    ""
                }
                loaded = nativeLoadPlugins(folder)
            }
            nativeStart()
        }
    }

    fun stop() = control.execute { nativeStop() }

    /** Brings a lost output back and reports; [onStatus] runs off the UI thread. */
    fun refresh(onStatus: (SoundStatus) -> Unit) = control.execute {
        nativeRefresh()
        onStatus(
            SoundStatus(
                running = nativeIsRunning(),
                error = nativeError(),
                missing = nativeMissing(),
                latencyMs = nativeLatencyMs(),
                gaps = nativeXrunCount(),
            ),
        )
    }

    override fun pluck(string: Int, fret: Int, velocity: Float) =
        nativePluck(string, Guitar.frequency(string, fret), velocity)

    /** Moves the ringing note [cents] away from its fret. */
    override fun bend(string: Int, fret: Int, cents: Float) =
        nativeBend(string, Guitar.frequency(string, fret) * 2.0.pow(cents / 1200.0))

    override fun release(string: Int) = nativeRelease(string)

    fun strum(chord: Chord, velocity: Float) = nativeStrum(
        DoubleArray(chord.notes.size) { Guitar.frequency(chord.notes[it]) },
        velocity * CHORD_LEVEL,
    )

    fun apply(sound: Sound) {
        nativeSetElectric(sound.electric)
        nativeSetCabinet(sound.cabinet)
        nativeSetAmpParam("VOLUME", sound.volume)
        nativeSetAmpParam("TONE", sound.tone)
        nativeSetAmpParam("MASTER", sound.master)
    }

    private external fun nativeLoadPlugins(dir: String): Boolean
    private external fun nativeStart(): Boolean
    private external fun nativeStop()
    private external fun nativeRefresh()
    private external fun nativePluck(string: Int, frequencyHz: Double, velocity: Float)
    private external fun nativeBend(string: Int, frequencyHz: Double)
    private external fun nativeRelease(string: Int)
    private external fun nativeStrum(frequenciesHz: DoubleArray, velocity: Float)
    private external fun nativeSetElectric(on: Boolean)
    private external fun nativeSetCabinet(on: Boolean)
    private external fun nativeSetAmpParam(symbol: String, value: Float)
    private external fun nativeIsRunning(): Boolean
    private external fun nativeXrunCount(): Int
    private external fun nativeLatencyMs(): Int
    private external fun nativeError(): String
    private external fun nativeMissing(): String
}

/**
 * The plugin programs are installed with the app as read-only libraries. Their
 * descriptions (.ttl) are copied out, pointing at those libraries: Android 17
 * no longer loads programs from a folder the app can write to.
 */
object PluginFiles {
    private val binary = Regex("""<(gx_\w+)\.so>""")

    fun prepare(context: Context): File {
        val target = File(context.noBackupFilesDir, "plugins")
        target.deleteRecursively()
        val libraries = context.applicationInfo.nativeLibraryDir
        for (bundle in context.assets.list("plugins").orEmpty()) {
            val folder = File(target, bundle).apply { mkdirs() }
            for (name in context.assets.list("plugins/$bundle").orEmpty()) {
                val text = context.assets.open("plugins/$bundle/$name")
                    .bufferedReader().use { it.readText() }
                File(folder, name).writeText(pointTo(libraries, text))
            }
        }
        return target
    }

    fun pointTo(libraries: String, description: String): String =
        binary.replace(description) { "<file://$libraries/lib${it.groupValues[1]}.so>" }
}
