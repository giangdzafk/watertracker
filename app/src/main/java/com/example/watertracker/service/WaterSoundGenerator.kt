package com.example.watertracker.service

import android.content.Context
import java.io.File
import kotlin.math.*
import kotlin.random.Random

object WaterSoundGenerator {

    private const val SAMPLE_RATE = 22050

    const val PREFS_NAME  = "sound_prefs"
    const val KEY_ENABLED = "sound_enabled"
    const val KEY_NAME    = "sound_name"
    const val KEY_VOLUME  = "sound_volume"
    const val KEY_VIBRATE = "vibration_enabled"


    fun getCachedSound(context: Context, soundName: String): File {
        val fileName = soundName.replace(" ", "_").lowercase() + "_v3.wav"
        val file = File(context.filesDir, "sounds/$fileName")
        if (!file.exists()) {
            file.parentFile?.mkdirs()
            file.writeBytes(generateWav(soundName))
        }
        return file
    }

    private fun generateWav(soundName: String): ByteArray {
        val pcm: ShortArray = when (soundName) {
            "Water drop 1"   -> generatePour(durationMs = 1000, seed = 1)
            "Water drop 2"   -> generatePour(durationMs = 3000, seed = 2)
            "Water flowing 1"-> generateFlow(durationMs = 5000, harmonics = 3, seed = 3)
            "Water flowing 2"-> generateFlow(durationMs = 7000, harmonics = 5, seed = 4)
            "Water flowing 3"-> generateFlow(durationMs = 9000, harmonics = 7, seed = 5)
            else             -> generatePour(durationMs = 1000, seed = 1)
        }
        return pcmToWav(pcm)
    }

    private fun generatePour(
        durationMs: Int,
        seed: Long
    ): ShortArray {
        val n   = SAMPLE_RATE * durationMs / 1000
        val dur = durationMs / 1000.0
        val rnd = Random(seed)

        val raw = DoubleArray(n)
        var lpRumble = 0.0
        var lpHiss   = 0.0
        for (i in 0 until n) {
            val white = rnd.nextDouble(-1.0, 1.0)
            lpRumble += 0.05 * (white - lpRumble)
            lpHiss   += 0.35 * (white - lpHiss)
            raw[i] = lpRumble * 0.45 + lpHiss * 0.55
        }

        // Bright splash pops throughout the pour
        val bubbleCount = (durationMs / 70).coerceAtLeast(1)
        val bubbleLen = (SAMPLE_RATE * 0.04).toInt()
        repeat(bubbleCount) {
            val start = rnd.nextInt(n)
            val freq  = rnd.nextDouble(800.0, 2500.0)
            val bubbleDecay = rnd.nextDouble(60.0, 120.0)
            for (j in 0 until bubbleLen) {
                val idx = start + j
                if (idx >= n) break
                val t = j.toDouble() / SAMPLE_RATE
                raw[idx] += 0.25 * exp(-t * bubbleDecay) * sin(2 * PI * freq * t)
            }
        }

        val attackTime  = 0.06
        val releaseTime = 0.3
        return ShortArray(n) { i ->
            val t = i.toDouble() / SAMPLE_RATE
            val fadeIn  = (t / attackTime).coerceAtMost(1.0)
            val fadeOut = ((dur - t) / releaseTime).coerceAtMost(1.0)
            val env     = fadeIn * fadeOut
            (raw[i] * env * 26_000).toInt().coerceIn(-32768, 32767).toShort()
        }
    }

    private fun generateFlow(
        durationMs: Int,
        harmonics: Int,
        seed: Long
    ): ShortArray {
        val n    = SAMPLE_RATE * durationMs / 1000
        val dur  = durationMs / 1000.0
        val fadeTime = 0.4
        val rnd  = Random(seed)

        val raw = DoubleArray(n)
        var lpRumble = 0.0
        var lpHiss   = 0.0
        for (i in 0 until n) {
            val white = rnd.nextDouble(-1.0, 1.0)
            lpRumble += 0.04 * (white - lpRumble)
            lpHiss   += 0.25 * (white - lpHiss)
            raw[i] = lpRumble * 0.7 + lpHiss * 0.3
        }

        // Random bubble pops scattered through the stream
        val bubbleCount = harmonics * (durationMs / 250)
        val bubbleLen = (SAMPLE_RATE * 0.06).toInt()
        repeat(bubbleCount) {
            val start = rnd.nextInt(n)
            val freq  = rnd.nextDouble(500.0, 1500.0)
            val bubbleDecay = rnd.nextDouble(30.0, 70.0)
            for (j in 0 until bubbleLen) {
                val idx = start + j
                if (idx >= n) break
                val t = j.toDouble() / SAMPLE_RATE
                raw[idx] += 0.2 * exp(-t * bubbleDecay) * sin(2 * PI * freq * t)
            }
        }

        return ShortArray(n) { i ->
            val t = i.toDouble() / SAMPLE_RATE
            val fadeIn  = (t / fadeTime).coerceAtMost(1.0)
            val fadeOut = ((dur - t) / fadeTime).coerceAtMost(1.0)
            val env     = fadeIn * fadeOut
            val swell   = 0.85 + 0.15 * sin(2 * PI * 0.5 * t)
            (raw[i] * env * swell * 20_000).toInt().coerceIn(-32768, 32767).toShort()
        }
    }


    private fun pcmToWav(pcm: ShortArray): ByteArray {
        val dataBytes = pcm.size * 2
        val buf       = ByteArray(44 + dataBytes)

        // RIFF header
        buf.writeAscii  (0,  "RIFF")
        buf.writeInt32LE(4,  36 + dataBytes)
        buf.writeAscii  (8,  "WAVE")
        buf.writeAscii  (12, "fmt ")
        buf.writeInt32LE(16, 16)
        buf.writeInt16LE(20, 1)
        buf.writeInt16LE(22, 1)
        buf.writeInt32LE(24, SAMPLE_RATE)
        buf.writeInt32LE(28, SAMPLE_RATE * 2)
        buf.writeInt16LE(32, 2)
        buf.writeInt16LE(34, 16)
        buf.writeAscii  (36, "data")
        buf.writeInt32LE(40, dataBytes)
        // PCM samples  (little-endian)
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
