package com.nadinee.christmasnativityscene.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.concurrent.thread
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

object CelestialChimePlayer {
    private const val SAMPLE_RATE = 44_100
    private val CHIME_FREQUENCIES = doubleArrayOf(587.33, 739.99, 880.0, 1174.66)

    fun play() {
        thread(isDaemon = true, name = "CelestialChimeThread") {
            try {
                val durationSeconds = 2.4
                val totalSamples = (SAMPLE_RATE * durationSeconds).toInt()
                val pcm = ShortArray(totalSamples)

                for (i in 0 until totalSamples) {
                    val t = i.toDouble() / SAMPLE_RATE
                    var sample = 0.0

                    for (idx in CHIME_FREQUENCIES.indices) {
                        val start = idx * 0.09
                        if (t >= start) {
                            val localT = t - start
                            val attack = (localT / 0.035).coerceAtMost(1.0)
                            val decay = exp(-localT * 2.2)
                            val amplitude = (0.14 / (1.0 + idx * 0.25)) * attack * decay
                            sample += sin(2.0 * PI * CHIME_FREQUENCIES[idx] * localT) * amplitude
                        }
                    }

                    pcm[i] = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
                }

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
                            .setSampleRate(SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(pcm.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(pcm, 0, pcm.size)
                track.play()

                Thread.sleep((durationSeconds * 1000).toLong() + 100L)
                track.stop()
                track.release()
            } catch (_: Throwable) {
                // Ignore audio playback errors if device audio is unavailable
            }
        }
    }
}
