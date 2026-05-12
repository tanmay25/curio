package com.curio.app.sound

import android.media.AudioManager
import android.media.ToneGenerator
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Plays lightweight sound effects using ToneGenerator — no extra audio files needed.
 *
 * To replace with custom sounds later:
 *   1. Place .ogg files in res/raw/ (e.g. sfx_star.ogg, sfx_chime.ogg, sfx_blocked.ogg)
 *   2. Swap ToneGenerator calls for SoundPool.load() + SoundPool.play()
 */
@Singleton
class SoundManager @Inject constructor() {

    fun playStarEarned() =
        playTone(ToneGenerator.TONE_PROP_ACK, 300)

    fun playSessionStart() =
        playTone(ToneGenerator.TONE_SUP_PIP, 200)

    fun playBlocked() =
        playTone(ToneGenerator.TONE_PROP_NACK, 200)

    private fun playTone(tone: Int, durationMs: Int) {
        runCatching {
            // Volume 60 out of 100 — audible but not startling for kids
            ToneGenerator(AudioManager.STREAM_MUSIC, 60).startTone(tone, durationMs)
        }
    }
}
