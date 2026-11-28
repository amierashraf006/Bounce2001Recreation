package com.example.bounce2001recreation.ui.audio

import android.media.AudioManager
import android.media.ToneGenerator

object SoundManager {

    private var toneGenerator: ToneGenerator? = null

    var isMuted = false
        private set

    private fun playSound(tone: Int, duration: Int) {
        if (isMuted) return

        if (toneGenerator == null) {
            toneGenerator = ToneGenerator(
                AudioManager.STREAM_MUSIC,
                60
            )
        }

        toneGenerator?.startTone(tone, duration)
    }

    fun playJump() {
        playSound(ToneGenerator.TONE_DTMF_2, 80)
    }

    fun playRing() {
        playSound(ToneGenerator.TONE_PROP_ACK, 150)
    }

    fun playPop() {
        playSound(ToneGenerator.TONE_PROP_NACK, 200)
    }

    fun playLevelComplete() {
        playSound(ToneGenerator.TONE_PROP_BEEP2, 300)
    }

    fun toggleMute() {
        isMuted = !isMuted

        if (isMuted) {
            toneGenerator?.stopTone()
        }
    }

    fun release() {
        toneGenerator?.release()
        toneGenerator = null
    }
}