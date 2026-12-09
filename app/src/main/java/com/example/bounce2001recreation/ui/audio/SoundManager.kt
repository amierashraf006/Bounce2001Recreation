package com.example.bounce2001recreation.ui.audio

import android.media.AudioManager
import android.media.ToneGenerator
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue

object SoundManager {
    private var toneGenerator: ToneGenerator? = null
    private var currentGeneratorVolume: Int = -1

    // Defaults to maximum volume (100)
    var volume by mutableIntStateOf(100)
        private set

    fun updateVolume(newVolume: Int) {
        volume = newVolume.coerceIn(0, 100)
        if (volume == 0) {
            toneGenerator?.stopTone()
        }
    }

    private fun playSound(tone: Int, duration: Int) {
        if (volume <= 0) return

        // Recreate ToneGenerator if uninitialized or if the slider volume changed
        if (toneGenerator == null || currentGeneratorVolume != volume) {
            toneGenerator?.release()
            toneGenerator = ToneGenerator(
                AudioManager.STREAM_MUSIC,
                volume
            )
            currentGeneratorVolume = volume
        }

        toneGenerator?.startTone(tone, duration)
    }

    fun playJump() = playSound(ToneGenerator.TONE_DTMF_2, 80)
    fun playRing() = playSound(ToneGenerator.TONE_PROP_ACK, 150)
    fun playPop() = playSound(ToneGenerator.TONE_PROP_NACK, 200)
    fun playLevelComplete() = playSound(ToneGenerator.TONE_PROP_BEEP2, 300)

    fun release() {
        toneGenerator?.release()
        toneGenerator = null
        currentGeneratorVolume = -1
    }
}
