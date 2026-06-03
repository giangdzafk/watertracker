package com.example.watertracker.service

import android.content.Context
import java.io.File
import kotlin.math.*

/**
 * Generates water-themed audio files programmatically and caches them to
 * internal storage. No binary assets are needed; each sound is computed from
 * a simple wave model and written as a valid 16-bit mono WAV file.
 *
 * Sounds
 * ──────
 * • Water drop 1/2 – exponentially-decaying sine burst, like a drip.
 * • Water flowing 1/2/3 – multi-harmonic sine blend with fade-in/out,
 *   simulating the hiss of running water.
 */
object WaterSoundGenerator {

    private const val SAMPLE_RATE = 22050   // Hz

    /** Stable key stored in SharedPreferences / AppSetting. */
    const val PREFS_NAME  = "sound_prefs"
    const val KEY_ENABLED = "sound_enabled"
    const val KEY_NAME    = "sound_name"
    const val KEY_VOLUME  = "sound_volume"
    const val KEY_VIBRATE = "vibration_enabled"

    /**
     * Returns a playable WAV file for [soundName].
     * Generates and caches it on first call; subsequent calls return the
     * cached file immediately.
     */
    fun getCachedSound(context: Context, soundName: String): File {
        val fileName = soundName.replace(" ", "_").lowercase() + ".wav"
        val file = File(context.filesDir, "sounds/$fileName")
        if (!file.exists()) {
            file.parentFile?.mkdirs()
            file.writeBytes(generateWav(soundName))
        }
        return file
    }

    // ── Audio generation ──────────────────────────────────────────────

    private fun generateWav(soundName: String): ByteArray {
        val pcm: ShortArray = when (soundName) {
            "Water drop 1"   -> generateDrop(880.0,  durationMs = 1000, decay = 18.0)
            "Water drop 2"   -> generateDrop(660.0,  durationMs = 3000, decay = 10.0)
            "Water flowing 1"-> generateFlow(durationMs = 5000, harmonics = 3)
            "Water flowing 2"-> generateFlow(durationMs = 7000, harmonics = 5)
            "Water flowing 3"-> generateFlow(durationMs = 9000, harmonics = 7)
            else             -> generateDrop(880.0,  durationMs = 1000, decay = 18.0)
        }
        return pcmToWav(pcm)
    }

    /**
     * A brief sine-wave "plunk" with pitch-bend and exponential decay —
     * reminiscent of a water drop hitting a surface.
     */
    private fun generateDrop(
        frequency: Double,
        durationMs: Int,
        decay: Double
    ): ShortArray {
        val n = SAMPLE_RATE * durationMs / 1000
        return ShortArray(n) { i ->
            val t = i.toDouble() / SAMPLE_RATE
            val env = 30_000 * exp(-t * decay)
            // Slight pitch-bend downwards for the "drip" feel
            val phase = 2 * PI * frequency * t * (1.0 - 0.25 * t)
            (env * sin(phase)).toInt().coerceIn(-32768, 32767).toShort()
        }
    }

    /**
     * A multi-harmonic, amplitude-modulated tone with soft fade-in and
     * fade-out — simulating the continuous hiss of flowing water.
     */
    private fun generateFlow(
        durationMs: Int,
        harmonics: Int
    ): ShortArray {
        val n    = SAMPLE_RATE * durationMs / 1000
        val dur  = durationMs / 1000.0
        val base = 280.0   // fundamental frequency (Hz)
        val fadeTime = 0.4 // seconds to fade in/out

        return ShortArray(n) { i ->
            val t = i.toDouble() / SAMPLE_RATE
            val fadeIn  = (t / fadeTime).coerceAtMost(1.0)
            val fadeOut = ((dur - t) / fadeTime).coerceAtMost(1.0)
            val env     = fadeIn * fadeOut

            // Sum N harmonics; slight vibrato per harmonic for naturalness
            var s = 0.0
            for (k in 1..harmonics) {
                val vibrato = 1.0 + 0.02 * sin(2 * PI * (1.5 * k) * t)
                s += sin(2 * PI * base * k * vibrato * t) / harmonics
            }
            (s * env * 28_000).toInt().coerceIn(-32768, 32767).toShort()
        }
    }

    // ── WAV container ─────────────────────────────────────────────────

    private fun pcmToWav(pcm: ShortArray): ByteArray {
        val dataBytes = pcm.size * 2
        val buf       = ByteArray(44 + dataBytes)

        // RIFF header
        buf.writeAscii(0, "RIFF")
        buf.writeInt32LE(4, 36 + dataBytes)
        buf.writeAscii(8, "WAVE")
        // fmt sub-chunk
        buf.writeAscii(12, "fmt ")
        buf.writeInt32LE(16, 16)          // subchunk size
        buf.writeInt16LE(20, 1)           // PCM
        buf.writeInt16LE(22, 1)           // mono
        buf.writeInt32LE(24, SAMPLE_RATE)
        buf.writeInt32LE(28, SAMPLE_RATE * 2)  // byte rate
        buf.writeInt16LE(32, 2)           // block align
        buf.writeInt16LE(34, 16)          // bits per sample
        // data sub-chunk
        buf.writeAscii(36, "data")
        buf.writeInt32LE(40, dataBytes)
        // PCM samples (little-endian)
        for (i in pcm.indices) {
            val s = pcm[i].toInt()
            buf[44 + i * 2]     = (s and 0xFF).toByte()
            buf[44 + i * 2 + 1] = ((s ushr 8) and 0xFF).toByte()
        }
        return buf
    }

    // ── ByteArray helpers ─────────────────────────────────────────────

    private fun ByteArray.writeAscii(offset: Int, s: String) {
        s.forEachIndexed { i, c -> this[offset + i] = c.code.toByte() }
    }

    private fun ByteArray.writeInt16LE(offset: Int, v: Int) {
        this[offset]     = (v and 0xFF).toByte()
        this[offset + 1] = ((v ushr 8) and 0xFF).toByte()
    }

    private fun ByteArray.writeInt32LE(offset: Int, v: Int) {
        this[offset]     = (v and 0xFF).toByte()
        this[offset + 1] = ((v ushr 8) and 0xFF).toByte()
        this[offset + 2] = ((v ushr 16) and 0xFF).toByte()
        this[offset + 3] = ((v ushr 24) and 0xFF).toByte()
    }
}
