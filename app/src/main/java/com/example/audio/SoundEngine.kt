package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.data.GameSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

enum class SoundEffect {
    BUTTON_CLICK,
    BLOCK_PICKUP,
    BLOCK_DRAG,
    VALID_PLACE,
    INVALID_PLACE,
    SINGLE_CLEAR,
    DOUBLE_CLEAR,
    MULTI_CLEAR,
    COMBO_ACTIVATE,
    RAINBOW_POWER,
    BOMB_EXPLODE,
    STAR_COLLECT,
    COIN_COLLECT,
    LEVEL_COMPLETE,
    LEVEL_UNLOCK,
    ACHIEVEMENT,
    GAME_OVER,
    REWARD_CELEBRATION
}

enum class MusicTrack {
    PUZZLE_CHILL,
    ARCADE_ENERGY,
    CELEBRATION
}

/**
 * Pure Kotlin PCM audio synthesizer using Android AudioTrack — the native
 * equivalent of the Web Audio API. Generates all 18 SFX and 3 looping background
 * music themes with zero external audio files.
 */
class SoundEngine(private val context: Context) {
    private val sampleRate = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var settings: GameSettings = GameSettings()
    private var musicJob: Job? = null
    private var currentTrack: MusicTrack? = null
    private var musicPaused = false

    private val vibrator: Vibrator? by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    fun updateSettings(newSettings: GameSettings) {
        settings = newSettings
        if (settings.muted || settings.musicVolume <= 0.01f) {
            stopMusicInternal()
        } else if (!musicPaused && currentTrack != null && musicJob?.isActive != true) {
            startMusic(currentTrack!!)
        }
    }

    fun startMusic(track: MusicTrack) {
        if (currentTrack == track && musicJob?.isActive == true) return
        currentTrack = track
        musicPaused = false
        stopMusicInternal()
        if (settings.muted || settings.musicVolume <= 0.01f) return

        musicJob = scope.launch {
            runCatching {
                val loopSamples = buildMusicLoop(track)
                val bufBytes = loopSamples.size * 2
                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(4096)

                val audioTrack = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(maxOf(minBuf, 8192))
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()

                audioTrack.play()
                val chunk = ShortArray(2048)
                var pos = 0
                try {
                    while (isActive && !musicPaused && !settings.muted && settings.musicVolume > 0.01f) {
                        val vol = settings.musicVolume.coerceIn(0f, 1f) * 0.24f
                        for (i in chunk.indices) {
                            chunk[i] = (loopSamples[pos] * vol * Short.MAX_VALUE).toInt()
                                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                            pos = (pos + 1) % loopSamples.size
                        }
                        audioTrack.write(chunk, 0, chunk.size)
                    }
                } finally {
                    runCatching { audioTrack.stop() }
                    runCatching { audioTrack.release() }
                }
                @Suppress("UNUSED_VARIABLE")
                val ignored = bufBytes
            }
        }
    }

    fun pauseMusic() {
        musicPaused = true
        stopMusicInternal()
    }

    fun resumeMusic() {
        musicPaused = false
        currentTrack?.let { startMusic(it) }
    }

    private fun stopMusicInternal() {
        musicJob?.cancel()
        musicJob = null
    }

    fun play(effect: SoundEffect) {
        if (settings.muted || settings.sfxVolume <= 0.01f) return
        val volume = settings.sfxVolume.coerceIn(0f, 1f)
        scope.launch {
            runCatching {
                val pcm = synthesizeSfx(effect, volume)
                if (pcm.isEmpty()) return@launch
                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT
                )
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
                    .setBufferSizeInBytes(maxOf(minBuf, pcm.size * 2))
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(pcm, 0, pcm.size)
                track.play()
                val durationMs = (pcm.size * 1000L / sampleRate) + 45L
                kotlinx.coroutines.delay(durationMs)
                runCatching { track.stop() }
                runCatching { track.release() }
            }
        }
    }

    fun vibrate(durationMs: Long = 18L, amplitude: Int = 90) {
        if (!settings.vibrationEnabled || settings.muted) return
        runCatching {
            val v = vibrator ?: return
            if (!v.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v.vibrate(VibrationEffect.createOneShot(durationMs, amplitude.coerceIn(1, 255)))
            } else {
                @Suppress("DEPRECATION")
                v.vibrate(durationMs)
            }
        }
    }

    fun vibratePattern(timings: LongArray) {
        if (!settings.vibrationEnabled || settings.muted) return
        runCatching {
            val v = vibrator ?: return
            if (!v.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v.vibrate(VibrationEffect.createWaveform(timings, -1))
            } else {
                @Suppress("DEPRECATION")
                v.vibrate(timings, -1)
            }
        }
    }

    fun release() {
        stopMusicInternal()
    }

    private fun synthesizeSfx(effect: SoundEffect, volume: Float): ShortArray {
        val floats = when (effect) {
            SoundEffect.BUTTON_CLICK -> tone(740f, 920f, 0.055f, 0.35f)
            SoundEffect.BLOCK_PICKUP -> tone(360f, 580f, 0.08f, 0.42f)
            SoundEffect.BLOCK_DRAG -> tone(520f, 560f, 0.025f, 0.14f)
            SoundEffect.VALID_PLACE -> concat(tone(220f, 160f, 0.07f, 0.48f), tone(440f, 520f, 0.06f, 0.28f))
            SoundEffect.INVALID_PLACE -> concat(tone(190f, 140f, 0.09f, 0.4f), tone(140f, 110f, 0.11f, 0.38f))
            SoundEffect.SINGLE_CLEAR -> arpeggio(floatArrayOf(523f, 659f, 784f), 0.065f, 0.45f)
            SoundEffect.DOUBLE_CLEAR -> arpeggio(floatArrayOf(523f, 659f, 784f, 1046f), 0.065f, 0.5f)
            SoundEffect.MULTI_CLEAR -> arpeggio(floatArrayOf(523f, 659f, 784f, 987f, 1175f, 1568f), 0.055f, 0.55f)
            SoundEffect.COMBO_ACTIVATE -> arpeggio(floatArrayOf(659f, 880f, 1175f, 1318f), 0.055f, 0.5f)
            SoundEffect.RAINBOW_POWER -> sweep(360f, 1680f, 0.36f, 0.48f)
            SoundEffect.BOMB_EXPLODE -> explosion(0.32f, 0.62f)
            SoundEffect.STAR_COLLECT -> arpeggio(floatArrayOf(880f, 1175f, 1568f), 0.06f, 0.42f)
            SoundEffect.COIN_COLLECT -> arpeggio(floatArrayOf(987f, 1318f), 0.07f, 0.45f)
            SoundEffect.LEVEL_COMPLETE -> arpeggio(floatArrayOf(523f, 659f, 784f, 1046f, 784f, 1046f, 1318f), 0.085f, 0.5f)
            SoundEffect.LEVEL_UNLOCK -> arpeggio(floatArrayOf(587f, 784f, 987f, 1175f), 0.08f, 0.45f)
            SoundEffect.ACHIEVEMENT -> arpeggio(floatArrayOf(659f, 784f, 987f, 1318f, 1568f), 0.075f, 0.48f)
            SoundEffect.GAME_OVER -> arpeggio(floatArrayOf(440f, 392f, 349f, 293f), 0.14f, 0.46f)
            SoundEffect.REWARD_CELEBRATION -> arpeggio(floatArrayOf(523f, 659f, 784f, 1046f, 1318f, 1568f), 0.07f, 0.52f)
        }
        return ShortArray(floats.size) { i ->
            (floats[i] * volume * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
    }

    private fun tone(startHz: Float, endHz: Float, durationSec: Float, amp: Float): FloatArray {
        val count = (sampleRate * durationSec).toInt().coerceAtLeast(1)
        val out = FloatArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toFloat() / count
            val hz = startHz + (endHz - startHz) * t
            val env = exp(-t * 4.5f)
            phase += 2.0 * PI * hz / sampleRate
            out[i] = (sin(phase) * env * amp).toFloat()
        }
        return out
    }

    private fun sweep(startHz: Float, endHz: Float, durationSec: Float, amp: Float): FloatArray {
        val count = (sampleRate * durationSec).toInt().coerceAtLeast(1)
        val out = FloatArray(count)
        var phase = 0.0
        var phase2 = 0.0
        for (i in 0 until count) {
            val t = i.toFloat() / count
            val hz = startHz + (endHz - startHz) * t * t
            val env = sin(t * PI).toFloat()
            phase += 2.0 * PI * hz / sampleRate
            phase2 += 2.0 * PI * (hz * 1.5) / sampleRate
            out[i] = ((sin(phase) * 0.65 + sin(phase2) * 0.35) * env * amp).toFloat()
        }
        return out
    }

    private fun explosion(durationSec: Float, amp: Float): FloatArray {
        val count = (sampleRate * durationSec).toInt().coerceAtLeast(1)
        val out = FloatArray(count)
        var phase = 0.0
        val rng = Random(7)
        for (i in 0 until count) {
            val t = i.toFloat() / count
            val env = exp(-t * 5.2f)
            val hz = 140f * (1f - t * 0.7f)
            phase += 2.0 * PI * hz / sampleRate
            val noise = rng.nextFloat() * 2f - 1f
            out[i] = ((sin(phase) * 0.6 + noise * 0.4) * env * amp).toFloat()
        }
        return out
    }

    private fun arpeggio(freqs: FloatArray, stepSec: Float, amp: Float): FloatArray {
        val step = (sampleRate * stepSec).toInt().coerceAtLeast(1)
        val out = FloatArray(step * freqs.size + step)
        freqs.forEachIndexed { idx, hz ->
            val start = idx * step
            var phase = 0.0
            val len = (step * 2).coerceAtMost(out.size - start)
            for (i in 0 until len) {
                val t = i.toFloat() / len
                val env = (1f - t) * exp(-t * 2.2f)
                phase += 2.0 * PI * hz / sampleRate
                out[start + i] += ((sin(phase) * 0.75 + sin(phase * 2) * 0.25) * env * amp).toFloat()
            }
        }
        return out
    }

    private fun concat(a: FloatArray, b: FloatArray): FloatArray = a + b

    private fun buildMusicLoop(track: MusicTrack): FloatArray {
        val notes = when (track) {
            MusicTrack.PUZZLE_CHILL -> floatArrayOf(261.6f, 329.6f, 392.0f, 493.9f, 329.6f, 392.0f, 440.0f, 392.0f)
            MusicTrack.ARCADE_ENERGY -> floatArrayOf(293.7f, 349.2f, 440.0f, 587.3f, 440.0f, 523.3f, 587.3f, 659.3f)
            MusicTrack.CELEBRATION -> floatArrayOf(392.0f, 493.9f, 587.3f, 784.0f, 659.3f, 784.0f, 987.8f, 784.0f)
        }
        val bass = when (track) {
            MusicTrack.PUZZLE_CHILL -> floatArrayOf(130.8f, 130.8f, 146.8f, 146.8f, 164.8f, 164.8f, 130.8f, 130.8f)
            MusicTrack.ARCADE_ENERGY -> floatArrayOf(146.8f, 146.8f, 174.6f, 174.6f, 196.0f, 196.0f, 146.8f, 146.8f)
            MusicTrack.CELEBRATION -> floatArrayOf(196.0f, 196.0f, 246.9f, 246.9f, 261.6f, 261.6f, 196.0f, 196.0f)
        }
        val stepSec = when (track) {
            MusicTrack.PUZZLE_CHILL -> 0.42f
            MusicTrack.ARCADE_ENERGY -> 0.23f
            MusicTrack.CELEBRATION -> 0.26f
        }
        val step = (sampleRate * stepSec).toInt()
        val out = FloatArray(step * notes.size)
        for (idx in notes.indices) {
            val start = idx * step
            var pLead = 0.0
            var pBass = 0.0
            for (i in 0 until step) {
                val t = i.toFloat() / step
                val envLead = exp(-t * 3.2f)
                val envBass = exp(-t * 1.8f)
                pLead += 2.0 * PI * notes[idx] / sampleRate
                pBass += 2.0 * PI * bass[idx] / sampleRate
                out[start + i] = ((sin(pLead) * 0.52 * envLead) + (sin(pBass) * 0.36 * envBass)).toFloat()
            }
        }
        return out
    }
}
