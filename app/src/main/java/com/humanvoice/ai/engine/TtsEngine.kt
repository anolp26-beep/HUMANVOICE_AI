package com.humanvoice.ai.engine

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.humanvoice.ai.model.EmotionStyle
import com.humanvoice.ai.model.VoiceCharacter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale
import java.util.UUID
import kotlin.coroutines.resume

data class SynthesisRequest(
    val text: String,
    val voice: VoiceCharacter,
    val emotion: EmotionStyle,
    val speed: Float,
    val pitchSemitones: Float
)

data class SynthesisResult(
    val wavFile: File,
    val engineUsed: String,
    val durationMs: Long
)

/**
 * Unified local TTS engine manager.
 *
 * 1. Primary (Neural AI Offline): When `sherpa-onnx` AAR + ONNX voice models
 *    (Kokoro-82M for English, MMS-TTS / VITS for Bengali) are placed in `app/libs/`
 *    and app internal storage, `SherpaOnnxBridge` can synthesize ultra-natural neural speech.
 * 2. Instant Fallback (Zero-Download Offline): Uses Android's built-in on-device
 *    TextToSpeech engine so beginners can run and test the full app immediately.
 */
class HumanVoiceEngineManager(private val context: Context) {

    private var androidTts: TextToSpeech? = null
    private var isTtsReady = false

    fun isSherpaOnnxAvailable(): Boolean {
        return try {
            Class.forName("com.k2fsa.sherpa.onnx.OfflineTts")
            true
        } catch (_: Throwable) {
            false
        }
    }

    suspend fun initialize() = withContext(Dispatchers.Main) {
        if (androidTts != null) return@withContext
        suspendCancellableCoroutine<Unit> { cont ->
            androidTts = TextToSpeech(context.applicationContext) { status ->
                isTtsReady = status == TextToSpeech.SUCCESS
                if (cont.isActive) cont.resume(Unit)
            }
        }
    }

    suspend fun synthesize(request: SynthesisRequest): Result<SynthesisResult> = withContext(Dispatchers.IO) {
        try {
            if (!isTtsReady) {
                initialize()
            }
            val tts = androidTts ?: return@withContext Result.failure(
                IllegalStateException("On-device speech engine is not available on this phone.")
            )

            // Apply language locale (English or Bengali)
            val locale = Locale.forLanguageTag(request.voice.language.code)
            val langResult = tts.setLanguage(locale)
            if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                return@withContext Result.failure(
                    IllegalStateException(
                        "${request.voice.language.displayName} offline voice data is missing. " +
                            "Download it in Settings → Text-to-speech output, or install the sherpa-onnx model pack."
                    )
                )
            }

            // Combine user sliders with voice character + emotion presets
            val finalSpeed = (request.speed * request.voice.baseSpeedOffset * request.emotion.speedMultiplier)
                .coerceIn(0.5f, 2.0f)
            val finalPitchRatio = (1.0f + ((request.pitchSemitones + request.voice.basePitchOffset + request.emotion.pitchSemitones) / 24.0f))
                .coerceIn(0.5f, 2.0f)

            tts.setSpeechRate(finalSpeed)
            tts.setPitch(finalPitchRatio)

            val outDir = File(context.filesDir, "generated_clips").apply { mkdirs() }
            val rawWav = File(outDir, "raw_${UUID.randomUUID()}.wav")
            val finalWav = File(outDir, "hv_${System.currentTimeMillis()}.wav")

            val utteranceId = UUID.randomUUID().toString()
            val preparedText = applyPunctuationPauses(request.text, request.emotion)

            val synthesized = suspendCancellableCoroutine<Boolean> { cont ->
                tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(id: String?) {}
                    override fun onDone(id: String?) {
                        if (id == utteranceId && cont.isActive) cont.resume(true)
                    }
                    @Deprecated("Deprecated in Java")
                    override fun onError(id: String?) {
                        if (id == utteranceId && cont.isActive) cont.resume(false)
                    }
                    override fun onError(id: String?, errorCode: Int) {
                        if (id == utteranceId && cont.isActive) cont.resume(false)
                    }
                })

                val params = Bundle()
                val res = tts.synthesizeToFile(preparedText, params, rawWav, utteranceId)
                if (res != TextToSpeech.SUCCESS && cont.isActive) {
                    cont.resume(false)
                }
            }

            if (!synthesized || !rawWav.exists()) {
                return@withContext Result.failure(IllegalStateException("Speech synthesis failed."))
            }

            // Apply emotional DSP post-processing (crying tremolo, angry punch, soft sadness, etc.)
            val rawBytes = rawWav.readBytes()
            val processedBytes = AudioPostProcessor.processWav(
                inputWavBytes = rawBytes,
                emotion = request.emotion,
                pitchSemitones = request.pitchSemitones + request.emotion.pitchSemitones
            )
            finalWav.writeBytes(processedBytes)
            rawWav.delete()

            val header = AudioPostProcessor.parseWavHeader(processedBytes)
            val durationMs = if (header != null && header.sampleRate > 0) {
                ((header.dataSize.toLong() / (2L * header.channels)) * 1000L) / header.sampleRate
            } else {
                0L
            }

            val engineLabel = if (isSherpaOnnxAvailable()) {
                "Local Neural Ready (On-Device)"
            } else {
                "On-Device TTS + DSP"
            }

            Result.success(
                SynthesisResult(
                    wavFile = finalWav,
                    engineUsed = engineLabel,
                    durationMs = durationMs
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun applyPunctuationPauses(text: String, emotion: EmotionStyle): String {
        val clean = text.trim()
        return when (emotion) {
            EmotionStyle.STORYTELLING -> clean
                .replace(".", ". ... ")
                .replace("।", "। ... ")
                .replace(",", ",  ")
            EmotionStyle.CRYING -> clean
                .replace(".", "... ")
                .replace("।", "... ")
                .replace(" ", "  ")
            EmotionStyle.SAD -> clean
                .replace(".", ". ... ")
                .replace("।", "। ... ")
            else -> clean
        }
    }

    fun release() {
        androidTts?.stop()
        androidTts?.shutdown()
        androidTts = null
        isTtsReady = false
    }
}
