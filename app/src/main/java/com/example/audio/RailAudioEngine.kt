package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Procedural real-time audio synthesizer for Indian locomotive soundscapes:
 * - Authentic dual-tone WAP-7 / WDP-4D air horn chord (hold to blow)
 * - Speed-synced rail joint "chuk-chuk / dhak-dhak" clack
 * - Air brake pipe venting / release hiss
 * - Guard's departure whistle trill
 */
class RailAudioEngine {
    private val sampleRate = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private var hornJob: Job? = null
    private var hornTrack: AudioTrack? = null
    private var clackLoopJob: Job? = null

    @Volatile
    private var currentSpeedKmh = 0f

    @Volatile
    private var volume = 0.85f

    @Volatile
    private var muted = false

    @Volatile
    private var hornActive = false

    fun updateSettings(sfxVolume: Float, isMuted: Boolean) {
        volume = sfxVolume.coerceIn(0f, 1f)
        muted = isMuted
        if (muted) {
            stopHorn()
        }
    }

    fun updateSpeed(speedKmh: Float) {
        currentSpeedKmh = speedKmh.coerceAtLeast(0f)
    }

    fun startRailClackLoop() {
        if (clackLoopJob?.isActive == true) return
        clackLoopJob = scope.launch {
            while (isActive) {
                val spd = currentSpeedKmh
                if (muted || volume <= 0.02f || spd < 4f) {
                    delay(180)
                    continue
                }
                // Classic broad-gauge 13m rail panel joint rhythm: "da-dum ... da-dum"
                val intervalMs = (24000f / spd.coerceIn(6f, 150f)).toLong().coerceIn(190L, 1600L)
                val gain = (volume * (0.28f + (spd / 140f) * 0.42f)).coerceIn(0f, 0.72f)
                playRailJointPair(gain)
                delay(intervalMs)
            }
        }
    }

    fun stopRailClackLoop() {
        clackLoopJob?.cancel()
        clackLoopJob = null
    }

    fun startHorn() {
        if (muted || volume <= 0.02f || hornActive) return
        hornActive = true
        hornJob?.cancel()
        hornJob = scope.launch {
            runCatching {
                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                ).coerceAtLeast(4096)
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setSampleRate(sampleRate)
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuf)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
                hornTrack = track
                track.play()

                val chunk = ShortArray(1024)
                var phase = 0.0
                var amp = 0.0
                val dt = 1.0 / sampleRate
                // Authentic Indian WAP-7 / WDP-4D dual-tone horn frequencies (warm minor-third brass chord)
                val f1 = 293.66 // D4
                val f2 = 369.99 // F#4
                val f3 = 440.00 // A4

                while (isActive && (hornActive || amp > 0.02)) {
                    val targetAmp = if (hornActive && !muted) volume * 0.65 else 0.0
                    for (i in chunk.indices) {
                        amp += (targetAmp - amp) * if (targetAmp > amp) 0.006 else 0.003
                        val s1 = sin(2.0 * PI * f1 * phase) + 0.35 * sin(4.0 * PI * f1 * phase) + 0.16 * sin(6.0 * PI * f1 * phase)
                        val s2 = sin(2.0 * PI * f2 * phase) + 0.32 * sin(4.0 * PI * f2 * phase) + 0.15 * sin(6.0 * PI * f2 * phase)
                        val s3 = 0.55 * sin(2.0 * PI * f3 * phase) + 0.18 * sin(4.0 * PI * f3 * phase)
                        val breath = (Random.nextDouble() - 0.5) * 0.03
                        val mixed = ((s1 * 0.42 + s2 * 0.38 + s3 * 0.20) + breath) * amp
                        // Soft brass saturation
                        val saturated = (mixed / (1.0 + kotlin.math.abs(mixed) * 0.45)).coerceIn(-0.95, 0.95)
                        chunk[i] = (saturated * Short.MAX_VALUE).toInt().toShort()
                        phase += dt
                    }
                    track.write(chunk, 0, chunk.size)
                }
                track.stop()
                track.release()
                hornTrack = null
            }
        }
    }

    fun stopHorn() {
        hornActive = false
    }

    fun playAirBrakeHiss(intensity: Float = 0.7f, isRelease: Boolean = false) {
        if (muted || volume <= 0.02f) return
        scope.launch {
            val durSec = if (isRelease) 0.65 else (0.35 + intensity.coerceIn(0f, 1.5f) * 0.45)
            val count = (sampleRate * durSec).toInt()
            val pcm = ShortArray(count)
            var prev = 0.0
            val gain = (volume * 0.45f * intensity.coerceIn(0.3f, 1.2f)).coerceAtMost(0.65f)
            for (i in 0 until count) {
                val t = i.toDouble() / sampleRate
                val env = (if (t < 0.02) t / 0.02 else 1.0) * exp(-t * (if (isRelease) 3.4 else 2.6))
                val white = Random.nextDouble() * 2.0 - 1.0
                val filtered = if (isRelease) white - prev * 0.65 else white * 0.7 + prev * 0.3
                prev = white
                pcm[i] = ((filtered * env * gain).coerceIn(-0.9, 0.9) * Short.MAX_VALUE).toInt().toShort()
            }
            playStatic(pcm)
        }
    }

    fun playGuardWhistle() {
        if (muted || volume <= 0.02f) return
        scope.launch {
            val durSec = 0.85
            val count = (sampleRate * durSec).toInt()
            val pcm = ShortArray(count)
            for (i in 0 until count) {
                val t = i.toDouble() / sampleRate
                val env = (if (t < 0.03) t / 0.03 else 1.0) * (if (t > 0.65) ((0.85 - t) / 0.2).coerceIn(0.0, 1.0) else 1.0)
                val trill = 0.7 + 0.3 * sin(2.0 * PI * 32.0 * t)
                val freq = 2650.0 + 90.0 * sin(2.0 * PI * 18.0 * t)
                val sample = sin(2.0 * PI * freq * t) * trill * env * volume * 0.30
                pcm[i] = (sample.coerceIn(-0.9, 0.9) * Short.MAX_VALUE).toInt().toShort()
            }
            playStatic(pcm)
        }
    }

    private fun playRailJointPair(gain: Float) {
        val durSec = 0.26
        val count = (sampleRate * durSec).toInt()
        val pcm = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            var s = 0.0
            // First axle clack
            if (t >= 0.0 && t < 0.09) {
                val env = exp(-t * 58.0)
                val thump = sin(2.0 * PI * 92.0 * t) * 0.8
                val metallic = (Random.nextDouble() * 2.0 - 1.0) * exp(-t * 140.0) * 0.45
                s += (thump + metallic) * env
            }
            // Second bogie axle clack (offset 110ms)
            val t2 = t - 0.11
            if (t2 >= 0.0 && t2 < 0.09) {
                val env = exp(-t2 * 64.0)
                val thump = sin(2.0 * PI * 108.0 * t2) * 0.75
                val metallic = (Random.nextDouble() * 2.0 - 1.0) * exp(-t2 * 160.0) * 0.4
                s += (thump + metallic) * env
            }
            pcm[i] = ((s * gain).coerceIn(-0.85, 0.85) * Short.MAX_VALUE).toInt().toShort()
        }
        playStatic(pcm)
    }

    private fun playStatic(pcm: ShortArray) {
        runCatching {
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setSampleRate(sampleRate)
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(pcm.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(pcm, 0, pcm.size)
            track.play()
            Thread.sleep(((pcm.size.toLong() * 1000L) / sampleRate) + 60L)
            track.stop()
            track.release()
        }
    }

    fun release() {
        stopHorn()
        stopRailClackLoop()
        runCatching {
            hornTrack?.stop()
            hornTrack?.release()
        }
        scope.cancel()
    }
}
