package com.humanvoice.ai.engine

import com.humanvoice.ai.model.EmotionStyle
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.sin

/**
 * Pure-Kotlin PCM 16-bit mono post-processor.
 * Shapes emotional style (happy, sad, angry, crying, storytelling),
 * pitch offset, gain, tremolo/fragility modulation, and safe peak normalization.
 * Requires zero native libraries (100% 16 KB page-size safe).
 */
object AudioPostProcessor {

    fun processWav(
        inputWavBytes: ByteArray,
        emotion: EmotionStyle,
        pitchSemitones: Float
    ): ByteArray {
        val header = parseWavHeader(inputWavBytes) ?: return inputWavBytes
        val pcmStart = header.dataOffset
        val pcmLen = minOf(header.dataSize, inputWavBytes.size - pcmStart)
        if (pcmLen <= 2) return inputWavBytes

        val sampleCount = pcmLen / 2
        val raw = ShortArray(sampleCount)
        ByteBuffer.wrap(inputWavBytes, pcmStart, pcmLen)
            .order(ByteOrder.LITTLE_ENDIAN)
            .asShortBuffer()
            .get(raw)

        // 1. Pitch shift via linear resampling (keeps playback sample rate constant)
        val pitchFactor = 2.0.pow(pitchSemitones.toDouble() / 12.0).toFloat()
            .coerceIn(0.65f, 1.55f)
        val shifted = if (abs(pitchFactor - 1.0f) > 0.01f) {
            resampleLinear(raw, pitchFactor)
        } else {
            raw
        }

        // 2. Apply emotional gain + subtle crying/sad tremolo modulation
        val tremoloHz = if (emotion == EmotionStyle.CRYING) 5.8f else 4.2f
        val tremoloDepth = emotion.tremoloDepth
        val gain = emotion.gainMultiplier

        val processed = FloatArray(shifted.size)
        var maxPeak = 0.001f

        for (i in shifted.indices) {
            val t = i.toFloat() / header.sampleRate.toFloat()
            val mod = if (tremoloDepth > 0f) {
                1.0f - tremoloDepth * (0.5f + 0.5f * sin(2.0 * PI * tremoloHz * t).toFloat())
            } else {
                1.0f
            }
            val value = (shifted[i] / 32768f) * gain * mod
            processed[i] = value
            val a = abs(value)
            if (a > maxPeak) maxPeak = a
        }

        // 3. Soft limiter / normalize to avoid clipping
        val norm = if (maxPeak > 0.94f) 0.94f / maxPeak else 1.0f
        val outputPcm = ShortArray(processed.size)
        for (i in processed.indices) {
            val clamped = (processed[i] * norm).coerceIn(-1f, 1f)
            outputPcm[i] = (clamped * 32767f).toInt().toShort()
        }

        return encodeWav(outputPcm, header.sampleRate, header.channels)
    }

    private fun resampleLinear(input: ShortArray, speedOrPitchFactor: Float): ShortArray {
        val outLen = (input.size / speedOrPitchFactor).toInt().coerceAtLeast(1)
        val out = ShortArray(outLen)
        for (i in 0 until outLen) {
            val srcPos = i * speedOrPitchFactor
            val idx = srcPos.toInt()
            val frac = srcPos - idx
            val s0 = input[idx.coerceIn(0, input.lastIndex)].toFloat()
            val s1 = input[(idx + 1).coerceIn(0, input.lastIndex)].toFloat()
            out[i] = (s0 + (s1 - s0) * frac).toInt().coerceIn(-32768, 32767).toShort()
        }
        return out
    }

    fun encodeWav(samples: ShortArray, sampleRate: Int, channels: Int): ByteArray {
        val byteRate = sampleRate * channels * 2
        val dataSize = samples.size * 2
        val out = ByteArrayOutputStream(44 + dataSize)
        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN)

        header.put("RIFF".toByteArray())
        header.putInt(36 + dataSize)
        header.put("WAVE".toByteArray())
        header.put("fmt ".toByteArray())
        header.putInt(16) // PCM chunk size
        header.putShort(1) // PCM format
        header.putShort(channels.toShort())
        header.putInt(sampleRate)
        header.putInt(byteRate)
        header.putShort((channels * 2).toShort())
        header.putShort(16) // bits per sample
        header.put("data".toByteArray())
        header.putInt(dataSize)
        out.write(header.array())

        val pcmBuffer = ByteBuffer.allocate(dataSize).order(ByteOrder.LITTLE_ENDIAN)
        pcmBuffer.asShortBuffer().put(samples)
        out.write(pcmBuffer.array())
        return out.toByteArray()
    }

    data class WavHeader(
        val sampleRate: Int,
        val channels: Int,
        val dataOffset: Int,
        val dataSize: Int
    )

    fun parseWavHeader(bytes: ByteArray): WavHeader? {
        if (bytes.size < 44) return null
        val bb = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        if (String(bytes, 0, 4) != "RIFF" || String(bytes, 8, 4) != "WAVE") return null

        val channels = bb.getShort(22).toInt()
        val sampleRate = bb.getInt(24)

        var pos = 12
        while (pos + 8 <= bytes.size) {
            val chunkId = String(bytes, pos, 4)
            val chunkSize = bb.getInt(pos + 4)
            if (chunkId == "data") {
                return WavHeader(
                    sampleRate = sampleRate,
                    channels = channels.coerceAtLeast(1),
                    dataOffset = pos + 8,
                    dataSize = chunkSize.coerceAtLeast(0)
                )
            }
            pos += 8 + chunkSize + (chunkSize and 1)
        }
        return null
    }
}
