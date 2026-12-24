package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Lightweight procedural chime & bell synthesizer using AudioTrack.
 * Never autoplays — only triggered from explicit user taps when unmuted.
 */
class SoundEffects {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val sampleRate = 22050

    @Volatile
    var isMuted: Boolean = false

    fun playDoorbell() {
        if (isMuted) return
        // Warm classic two-tone "ding-dong" chime
        playNotes(
            notes = listOf(
                ToneSpec(freq = 659.25, startSec = 0.0, durSec = 0.55, amp = 0.28), // E5
                ToneSpec(freq = 1318.5, startSec = 0.0, durSec = 0.35, amp = 0.08),
                ToneSpec(freq = 523.25, startSec = 0.32, durSec = 0.78, amp = 0.30), // C5
                ToneSpec(freq = 1046.5, startSec = 0.32, durSec = 0.45, amp = 0.09),
            ),
            totalSec = 1.15,
        )
    }

    fun playButtonPop() {
        if (isMuted) return
        playNotes(
            notes = listOf(
                ToneSpec(freq = 587.33, startSec = 0.0, durSec = 0.14, amp = 0.20), // D5
                ToneSpec(freq = 880.00, startSec = 0.05, durSec = 0.18, amp = 0.14), // A5
            ),
            totalSec = 0.26,
        )
    }

    fun playUnwrapMagic() {
        if (isMuted) return
        // Rising sparkly music-box arpeggio
        val freqs = listOf(523.25, 659.25, 783.99, 1046.50, 1318.51, 1567.98)
        val specs = freqs.mapIndexed { idx, f ->
            ToneSpec(freq = f, startSec = idx * 0.085, durSec = 0.55, amp = 0.18)
        }
        playNotes(specs, totalSec = 1.15)
    }

    fun playGardenSparkle(pitchShift: Double = 1.0) {
        if (isMuted) return
        playNotes(
            notes = listOf(
                ToneSpec(freq = 783.99 * pitchShift, startSec = 0.0, durSec = 0.28, amp = 0.18),
                ToneSpec(freq = 1174.66 * pitchShift, startSec = 0.06, durSec = 0.38, amp = 0.16),
                ToneSpec(freq = 1567.98 * pitchShift, startSec = 0.12, durSec = 0.45, amp = 0.10),
            ),
            totalSec = 0.62,
        )
    }

    fun playHeartReveal() {
        if (isMuted) return
        // Soft warm major-7th music-box chord
        playNotes(
            notes = listOf(
                ToneSpec(freq = 392.00, startSec = 0.0, durSec = 1.2, amp = 0.16), // G4
                ToneSpec(freq = 493.88, startSec = 0.09, durSec = 1.1, amp = 0.15), // B4
                ToneSpec(freq = 587.33, startSec = 0.18, durSec = 1.05, amp = 0.15), // D5
                ToneSpec(freq = 739.99, startSec = 0.27, durSec = 1.1, amp = 0.14), // F#5
                ToneSpec(freq = 987.77, startSec = 0.36, durSec = 1.15, amp = 0.12), // B5
            ),
            totalSec = 1.55,
        )
    }

    fun playGoodbyeChime() {
        if (isMuted) return
        playNotes(
            notes = listOf(
                ToneSpec(freq = 783.99, startSec = 0.0, durSec = 0.45, amp = 0.18),
                ToneSpec(freq = 659.25, startSec = 0.16, durSec = 0.50, amp = 0.18),
                ToneSpec(freq = 523.25, startSec = 0.32, durSec = 0.70, amp = 0.20),
            ),
            totalSec = 1.05,
        )
    }

    private data class ToneSpec(
        val freq: Double,
        val startSec: Double,
        val durSec: Double,
        val amp: Double,
    )

    private fun playNotes(notes: List<ToneSpec>, totalSec: Double) {
        scope.launch {
            runCatching {
                val totalSamples = (sampleRate * totalSec).toInt()
                val pcm = ShortArray(totalSamples)
                for (note in notes) {
                    val startIdx = (note.startSec * sampleRate).toInt()
                    val count = (note.durSec * sampleRate).toInt()
                    val endIdx = minOf(totalSamples, startIdx + count)
                    for (i in startIdx until endIdx) {
                        val t = (i - startIdx).toDouble() / sampleRate
                        val attack = minOf(1.0, t / 0.015)
                        val decay = exp(-t * 4.2 / note.durSec.coerceAtLeast(0.15))
                        val env = attack * decay
                        val sample = sin(2.0 * PI * note.freq * t) * note.amp * env
                        val mixed = pcm[i] + (sample * Short.MAX_VALUE).toInt()
                        pcm[i] = mixed.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                    }
                }
                val bytesLen = pcm.size * 2
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(maxOf(bytesLen, AudioTrack.getMinBufferSize(
                        sampleRate,
                        AudioFormat.CHANNEL_OUT_MONO,
                        AudioFormat.ENCODING_PCM_16BIT,
                    )))
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(pcm, 0, pcm.size)
                track.play()
                Thread.sleep((totalSec * 1000).toLong() + 100L)
                track.stop()
                track.release()
            }
        }
    }
}
