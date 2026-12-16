package com.example.util

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

object SoundEffectPlayer {

    private const val SAMPLE_RATE = 44100
    private val audioExecutor = Executors.newSingleThreadExecutor()

    private val checkOffSamples: ShortArray by lazy { synthesizeCheckOffChime() }
    private val uncheckSamples: ShortArray by lazy { synthesizeSoftUncheckTap() }

    fun playCheckOffChime(context: Context) {
        playSamplesAsync(context.applicationContext, checkOffSamples)
    }

    fun playUncheckTap(context: Context) {
        playSamplesAsync(context.applicationContext, uncheckSamples)
    }

    private fun playSamplesAsync(@Suppress("UNUSED_PARAMETER") context: Context, samples: ShortArray) {
        audioExecutor.execute {
            runCatching {
                val byteSize = samples.size * 2
                val audioAttributes = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
                val audioFormat = AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(SAMPLE_RATE)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()

                val track = AudioTrack.Builder()
                    .setAudioAttributes(audioAttributes)
                    .setAudioFormat(audioFormat)
                    .setBufferSizeInBytes(byteSize)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                if (track.state == AudioTrack.STATE_INITIALIZED) {
                    track.write(samples, 0, samples.size)
                    track.play()
                    val durationMs = ((samples.size * 1000L) / SAMPLE_RATE) + 40L
                    Thread.sleep(durationMs)
                }
                runCatching { track.stop() }
                track.release()
            }
        }
    }

    private fun synthesizeCheckOffChime(): ShortArray {
        // Subtle two-note glassy chime (~190ms) with soft pen-tick onset and warm decay
        val totalSamples = (SAMPLE_RATE * 0.21).toInt()
        val noteTwoStart = (SAMPLE_RATE * 0.055).toInt()
        return ShortArray(totalSamples) { i ->
            val t = i.toDouble() / SAMPLE_RATE
            // Note 1: soft C6 chime (1046.5 Hz) with delicate 2nd harmonic
            val env1 = if (i < 160) (i / 160.0) else exp(-(t - 0.0036) * 28.0)
            val tone1 = (sin(2.0 * PI * 1046.5 * t) * 0.78 + sin(2.0 * PI * 2093.0 * t) * 0.22) * env1

            // Note 2: airy G6 harmonic lock (1567.98 Hz) slightly staggered
            val tone2 = if (i >= noteTwoStart) {
                val dt = (i - noteTwoStart).toDouble() / SAMPLE_RATE
                val localIdx = i - noteTwoStart
                val env2 = if (localIdx < 160) (localIdx / 160.0) else exp(-(dt - 0.0036) * 22.0)
                (sin(2.0 * PI * 1567.98 * dt) * 0.85 + sin(2.0 * PI * 3135.96 * dt) * 0.15) * env2
            } else {
                0.0
            }

            val mixed = (tone1 * 0.52 + tone2 * 0.62) * 0.19
            (mixed * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
    }

    private fun synthesizeSoftUncheckTap(): ShortArray {
        // Ultra-gentle 55ms low-volume tactile click for unchecking
        val totalSamples = (SAMPLE_RATE * 0.055).toInt()
        return ShortArray(totalSamples) { i ->
            val t = i.toDouble() / SAMPLE_RATE
            val env = if (i < 80) (i / 80.0) else exp(-t * 68.0)
            val freq = 620.0 - (t * 2400.0)
            val sample = sin(2.0 * PI * freq * t) * env * 0.11
            (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
    }
}
