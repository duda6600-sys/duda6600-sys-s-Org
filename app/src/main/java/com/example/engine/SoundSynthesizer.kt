package com.example.engine

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.math.sin

class SoundSynthesizer {
    private val scope = CoroutineScope(Dispatchers.Default)
    var soundEnabled: Boolean = true

    fun playKatanaSwing() {
        if (!soundEnabled) return
        scope.launch {
            val sampleRate = 22050
            val durationMs = 120
            val numSamples = sampleRate * durationMs / 1000
            val buffer = ShortArray(numSamples)
            for (i in 0 until numSamples) {
                val t = i.toDouble() / sampleRate
                val freq = 800.0 - (t * 5000.0) // Pitch sweep down
                val noise = (Math.random() * 2.0 - 1.0) * 0.4
                val tone = sin(2.0 * Math.PI * freq * t) * 0.6
                val envelope = 1.0 - (t / (durationMs / 1000.0))
                val sample = ((tone + noise) * envelope * 12000).toInt().coerceIn(-32768, 32767)
                buffer[i] = sample.toShort()
            }
            playPcm(buffer, sampleRate)
        }
    }

    fun playHitImpact() {
        if (!soundEnabled) return
        scope.launch {
            val sampleRate = 22050
            val durationMs = 150
            val numSamples = sampleRate * durationMs / 1000
            val buffer = ShortArray(numSamples)
            for (i in 0 until numSamples) {
                val t = i.toDouble() / sampleRate
                val freq = 120.0 - (t * 400.0).coerceAtLeast(30.0)
                val noise = (Math.random() * 2.0 - 1.0) * 0.8
                val tone = sin(2.0 * Math.PI * freq * t) * 0.5
                val envelope = (1.0 - (t / (durationMs / 1000.0))).coerceAtLeast(0.0)
                val sample = ((tone + noise) * envelope * 18000).toInt().coerceIn(-32768, 32767)
                buffer[i] = sample.toShort()
            }
            playPcm(buffer, sampleRate)
        }
    }

    fun playBlockParry() {
        if (!soundEnabled) return
        scope.launch {
            val sampleRate = 22050
            val durationMs = 180
            val numSamples = sampleRate * durationMs / 1000
            val buffer = ShortArray(numSamples)
            for (i in 0 until numSamples) {
                val t = i.toDouble() / sampleRate
                val freq = 1400.0 + sin(t * 100) * 200
                val tone = sin(2.0 * Math.PI * freq * t)
                val envelope = Math.exp(-t * 25.0)
                val sample = (tone * envelope * 22000).toInt().coerceIn(-32768, 32767)
                buffer[i] = sample.toShort()
            }
            playPcm(buffer, sampleRate)
        }
    }

    fun playDash() {
        if (!soundEnabled) return
        scope.launch {
            val sampleRate = 22050
            val durationMs = 100
            val numSamples = sampleRate * durationMs / 1000
            val buffer = ShortArray(numSamples)
            for (i in 0 until numSamples) {
                val t = i.toDouble() / sampleRate
                val noise = (Math.random() * 2.0 - 1.0)
                val envelope = sin(Math.PI * (t / (durationMs / 1000.0)))
                val sample = (noise * envelope * 10000).toInt().coerceIn(-32768, 32767)
                buffer[i] = sample.toShort()
            }
            playPcm(buffer, sampleRate)
        }
    }

    fun playJump() {
        if (!soundEnabled) return
        scope.launch {
            val sampleRate = 22050
            val durationMs = 120
            val numSamples = sampleRate * durationMs / 1000
            val buffer = ShortArray(numSamples)
            for (i in 0 until numSamples) {
                val t = i.toDouble() / sampleRate
                val freq = 300.0 + (t * 2500.0) // Pitch sweep up
                val tone = sin(2.0 * Math.PI * freq * t)
                val envelope = 1.0 - (t / (durationMs / 1000.0))
                val sample = (tone * envelope * 14000).toInt().coerceIn(-32768, 32767)
                buffer[i] = sample.toShort()
            }
            playPcm(buffer, sampleRate)
        }
    }

    fun playLevelUp() {
        if (!soundEnabled) return
        scope.launch {
            val sampleRate = 22050
            val notes = listOf(523.25, 659.25, 783.99, 1046.50) // C5, E5, G5, C6
            val noteDurationMs = 90
            val numSamples = sampleRate * noteDurationMs * notes.size / 1000
            val buffer = ShortArray(numSamples)
            for (noteIdx in notes.indices) {
                val freq = notes[noteIdx]
                val offset = noteIdx * sampleRate * noteDurationMs / 1000
                val samplesPerNote = sampleRate * noteDurationMs / 1000
                for (i in 0 until samplesPerNote) {
                    val t = i.toDouble() / sampleRate
                    val tone = sin(2.0 * Math.PI * freq * t)
                    val envelope = 1.0 - (t / (noteDurationMs / 1000.0))
                    val sample = (tone * envelope * 18000).toInt().coerceIn(-32768, 32767)
                    if (offset + i < buffer.size) {
                        buffer[offset + i] = sample.toShort()
                    }
                }
            }
            playPcm(buffer, sampleRate)
        }
    }

    fun playSpecialSkill() {
        if (!soundEnabled) return
        scope.launch {
            val sampleRate = 22050
            val durationMs = 350
            val numSamples = sampleRate * durationMs / 1000
            val buffer = ShortArray(numSamples)
            for (i in 0 until numSamples) {
                val t = i.toDouble() / sampleRate
                val freq = 200.0 + sin(t * 80) * 300.0
                val noise = (Math.random() * 2.0 - 1.0) * 0.5
                val tone = sin(2.0 * Math.PI * freq * t) * 0.8
                val envelope = (1.0 - (t / (durationMs / 1000.0))).coerceAtLeast(0.0)
                val sample = ((tone + noise) * envelope * 22000).toInt().coerceIn(-32768, 32767)
                buffer[i] = sample.toShort()
            }
            playPcm(buffer, sampleRate)
        }
    }

    private fun playPcm(buffer: ShortArray, sampleRate: Int) {
        try {
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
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
                .setBufferSizeInBytes(buffer.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(buffer, 0, buffer.size)
            track.play()
            scope.launch {
                kotlinx.coroutines.delay(buffer.size * 1000L / sampleRate + 50)
                track.release()
            }
        } catch (_: Exception) {
        }
    }
}
