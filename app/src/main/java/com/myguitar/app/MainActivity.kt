package com.myguitar.app

import android.media.AudioManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private var status by mutableStateOf<SoundStatus?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        volumeControlStream = AudioManager.STREAM_MUSIC
        // Playing near the edge must not open the system bars.
        WindowCompat.getInsetsController(window, window.decorView).apply {
            systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.systemBars())
        }

        val settings = Settings(this)
        setContent {
            var sound by remember { mutableStateOf(settings.sound) }
            var chords by remember { mutableStateOf(settings.chords) }
            var position by remember { mutableStateOf(settings.position) }
            PlayScreen(
                sound = sound,
                onSound = {
                    sound = it
                    settings.sound = it
                    AudioEngine.apply(it)
                },
                chords = chords,
                onChords = {
                    chords = it
                    settings.chords = it
                },
                position = position,
                onPosition = {
                    position = it
                    settings.position = it
                },
                status = status,
                onPluck = AudioEngine::pluck,
                onStrum = AudioEngine::strum,
            )
        }
        AudioEngine.apply(settings.sound)

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                while (true) {
                    AudioEngine.refresh { fresh -> runOnUiThread { status = fresh } }
                    delay(1000)
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        AudioEngine.start(this)
    }

    // No sound and no battery use while the app is not on the screen.
    override fun onStop() {
        AudioEngine.stop()
        super.onStop()
    }
}
