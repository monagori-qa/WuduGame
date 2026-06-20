package com.example.ui

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.math.sin

/**
 * A self-contained real-time audio synthesizer for toddler-centric playroom sound effects.
 * Synthesizes Bubble Pops, Water Splashes, and Achievement Chimes dynamically in memory.
 */
object PlayroomSoundManager {

    private val playScope = CoroutineScope(Dispatchers.Default)
    var isMuted = false

    private const val SAMPLE_RATE = 22050

    /**
     * High-frequency fast sweep to simulate a tactile bubble popping
     */
    fun playBubblePop() {
        if (isMuted) return
        playScope.launch {
            val durationMs = 60
            val numSamples = (SAMPLE_RATE * (durationMs / 1000.0)).toInt()
            val sampleBuffer = ShortArray(numSamples)

            for (i in 0 until numSamples) {
                val t = i.toDouble() / SAMPLE_RATE
                // Sweep frequency quickly from 600Hz to 1800Hz
                val progress = i.toDouble() / numSamples
                val currentFreq = 600.0 + (1200.0 * progress)
                val angle = 2.0 * Math.PI * currentFreq * t
                
                // Exponential decay envelope
                val envelope = kotlin.math.exp(-4.0 * progress)
                sampleBuffer[i] = (sin(angle) * 32767.0 * envelope).toInt().toShort()
            }

            writeAndPlayAudio(sampleBuffer)
        }
    }

    /**
     * Modulated sizzling frequency fluctuations to simulate playful running water / splashing
     */
    fun playWaterSplash() {
        if (isMuted) return
        playScope.launch {
            val durationMs = 250
            val numSamples = (SAMPLE_RATE * (durationMs / 1000.0)).toInt()
            val sampleBuffer = ShortArray(numSamples)
            var phase = 0.0

            for (i in 0 until numSamples) {
                val progress = i.toDouble() / numSamples
                
                // Mix high-frequency carrier with erratic FM modulation for watery texture
                val modulator = sin(2.0 * Math.PI * 40.0 * (i.toDouble() / SAMPLE_RATE)) * 200.0
                val carrierFreq = 1200.0 + modulator + (Math.random() - 0.5) * 500.0
                
                phase += 2.0 * Math.PI * carrierFreq / SAMPLE_RATE
                
                // Complex watery bubble wash envelope: rises quickly then splatters down
                val envelope = if (progress < 0.1) {
                    progress / 0.1
                } else {
                    1.0 - ((progress - 0.1) / 0.9)
                }

                // Add random white noise element 30% ratio to simulate water fuzziness
                val noise = (Math.random() * 2.0 - 1.0) * 12000.0
                val synthSignal = sin(phase) * 20000.0
                
                sampleBuffer[i] = ((synthSignal + noise) * envelope).toInt().coerceIn(-32768, 32767).toShort()
            }

            writeAndPlayAudio(sampleBuffer)
        }
    }

    /**
     * An upbeat climbing arpeggio chord (C major triad C->E->G and a high bright pop!)
     */
    fun playSuccessChime() {
        if (isMuted) return
        playScope.launch {
            val durationMs = 450
            val numSamples = (SAMPLE_RATE * (durationMs / 1000.0)).toInt()
            val sampleBuffer = ShortArray(numSamples)

            val notes = doubleArrayOf(523.25, 659.25, 783.99, 1046.50) // C5 - E5 - G5 - C6
            val noteDurationSamples = numSamples / notes.size

            for (noteIndex in notes.indices) {
                val freq = notes[noteIndex]
                val offset = noteIndex * noteDurationSamples
                for (i in 0 until noteDurationSamples) {
                    val globalIndex = offset + i
                    if (globalIndex >= numSamples) break
                    
                    val t = i.toDouble() / SAMPLE_RATE
                    val angle = 2.0 * Math.PI * freq * t
                    
                    // Simple decay envelope per arpeggio note
                    val noteProgress = i.toDouble() / noteDurationSamples
                    val envelope = kotlin.math.exp(-2.5 * noteProgress)
                    
                    // Mix primary wave with soft second harmonic for warm physical clay toy tone
                    val fundamental = sin(angle) * 20000.0
                    val harmonic = sin(angle * 2.0) * 8000.0
                    
                    sampleBuffer[globalIndex] = ((fundamental + harmonic) * envelope).toInt().coerceIn(-32768, 32767).toShort()
                }
            }

            writeAndPlayAudio(sampleBuffer)
        }
    }

    /**
     * Short bouncy mechanical click feedback for buttons
     */
    fun playButtonPop() {
        if (isMuted) return
        playScope.launch {
            val durationMs = 35
            val numSamples = (SAMPLE_RATE * (durationMs / 1000.0)).toInt()
            val sampleBuffer = ShortArray(numSamples)

            for (i in 0 until numSamples) {
                val t = i.toDouble() / SAMPLE_RATE
                val progress = i.toDouble() / numSamples
                // Dropping frequency sweep
                val freq = 400.0 - (200.0 * progress)
                val angle = 2.0 * Math.PI * freq * t
                val envelope = sin(Math.PI * progress) // bell-shaped window envelope
                sampleBuffer[i] = (sin(angle) * 24000.0 * envelope).toInt().toShort()
            }

            writeAndPlayAudio(sampleBuffer)
        }
    }

    private fun writeAndPlayAudio(sampleBuffer: ShortArray) {
        try {
            val audioTrack = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setSampleRate(SAMPLE_RATE)
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(sampleBuffer.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            audioTrack.write(sampleBuffer, 0, sampleBuffer.size)
            audioTrack.play()
            
            // Release memory resources after sound has played
            playScope.launch {
                val durationMs = (sampleBuffer.size * 1000L) / SAMPLE_RATE
                kotlinx.coroutines.delay(durationMs + 200)
                try {
                    audioTrack.stop()
                    audioTrack.release()
                } catch (ignored: Exception) {}
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
