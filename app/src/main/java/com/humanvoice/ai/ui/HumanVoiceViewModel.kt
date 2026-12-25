package com.humanvoice.ai.ui

import android.app.Application
import android.media.MediaPlayer
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.humanvoice.ai.engine.AudioExporter
import com.humanvoice.ai.engine.HumanVoiceEngineManager
import com.humanvoice.ai.engine.SynthesisRequest
import com.humanvoice.ai.model.AppLanguage
import com.humanvoice.ai.model.EmotionStyle
import com.humanvoice.ai.model.GeneratedClip
import com.humanvoice.ai.model.VoiceCatalog
import com.humanvoice.ai.model.VoiceCharacter
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

data class HumanVoiceUiState(
    val inputText: String = "Welcome to HUMANVOICE AI. Type anything in English or বাংলা and bring your story to life.",
    val selectedLanguage: AppLanguage = AppLanguage.ENGLISH,
    val selectedVoice: VoiceCharacter = VoiceCatalog.characters.first { it.id == "en_f_adult_elena" },
    val selectedEmotion: EmotionStyle = EmotionStyle.STORYTELLING,
    val speed: Float = 1.0f,
    val pitchSemitones: Float = 0.0f,
    val isGenerating: Boolean = false,
    val isPlaying: Boolean = false,
    val playbackProgress: Float = 0f,
    val activeClip: GeneratedClip? = null,
    val history: List<GeneratedClip> = emptyList(),
    val statusMessage: String? = null,
    val sherpaInstalled: Boolean = false,
    val mp3EncoderReady: Boolean = false,
    val selectedTab: Int = 0
)

class HumanVoiceViewModel(application: Application) : AndroidViewModel(application) {

    private val engine = HumanVoiceEngineManager(application)
    private var mediaPlayer: MediaPlayer? = null
    private var progressJob: Job? = null

    private val _uiState = MutableStateFlow(
        HumanVoiceUiState(
            sherpaInstalled = engine.isSherpaOnnxAvailable(),
            mp3EncoderReady = AudioExporter.isMp3EncoderAvailable()
        )
    )
    val uiState: StateFlow<HumanVoiceUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch { engine.initialize() }
    }

    fun selectTab(index: Int) {
        _uiState.update { it.copy(selectedTab = index) }
    }

    fun updateText(text: String) {
        _uiState.update { it.copy(inputText = text.take(5000)) }
    }

    fun selectLanguage(language: AppLanguage) {
        val defaultVoice = VoiceCatalog.characters.first { it.language == language }
        val sampleText = if (language == AppLanguage.BENGALI) {
            "হ্যালো! আমি হিউম্যানভয়েস এআই। আপনার গল্প বা ভিডিওর জন্য যেকোনো বাংলা লেখা লিখুন এবং সুন্দর কণ্ঠে রূপান্তর করুন।"
        } else {
            "Welcome to HUMANVOICE AI. Type anything in English or বাংলা and bring your story to life."
        }
        _uiState.update {
            it.copy(
                selectedLanguage = language,
                selectedVoice = defaultVoice,
                inputText = sampleText
            )
        }
    }

    fun selectVoice(voice: VoiceCharacter) {
        _uiState.update { it.copy(selectedVoice = voice, selectedLanguage = voice.language) }
    }

    fun selectEmotion(emotion: EmotionStyle) {
        _uiState.update { it.copy(selectedEmotion = emotion) }
    }

    fun updateSpeed(value: Float) {
        _uiState.update { it.copy(speed = value.coerceIn(0.6f, 1.8f)) }
    }

    fun updatePitch(value: Float) {
        _uiState.update { it.copy(pitchSemitones = value.coerceIn(-6f, 6f)) }
    }

    fun clearStatus() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    fun generateSpeech() {
        val state = _uiState.value
        val text = state.inputText.trim()
        if (text.isEmpty()) {
            _uiState.update { it.copy(statusMessage = "Please enter some text first.") }
            return
        }

        _uiState.update { it.copy(isGenerating = true, statusMessage = null) }

        viewModelScope.launch {
            val result = engine.synthesize(
                SynthesisRequest(
                    text = text,
                    voice = state.selectedVoice,
                    emotion = state.selectedEmotion,
                    speed = state.speed,
                    pitchSemitones = state.pitchSemitones
                )
            )

            result.onSuccess { synth ->
                val clip = GeneratedClip(
                    text = text,
                    voiceName = state.selectedVoice.name,
                    language = state.selectedLanguage,
                    emotion = state.selectedEmotion,
                    filePath = synth.wavFile.absolutePath,
                    formatLabel = if (state.mp3EncoderReady) "MP3 Ready" else "WAV",
                    durationMs = synth.durationMs
                )
                _uiState.update {
                    it.copy(
                        isGenerating = false,
                        activeClip = clip,
                        history = listOf(clip) + it.history,
                        statusMessage = "Voice generated (${synth.engineUsed})"
                    )
                }
                playClip(clip)
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isGenerating = false,
                        statusMessage = err.message ?: "Generation failed."
                    )
                }
            }
        }
    }

    fun playClip(clip: GeneratedClip) {
        stopPlayback()
        val file = File(clip.filePath)
        if (!file.exists()) {
            _uiState.update { it.copy(statusMessage = "Audio file missing.") }
            return
        }

        try {
            mediaPlayer = MediaPlayer().apply {
                setDataSource(file.absolutePath)
                prepare()
                setOnCompletionListener {
                    stopPlayback()
                    _uiState.update { it.copy(playbackProgress = 1f) }
                }
                start()
            }
            _uiState.update { it.copy(activeClip = clip, isPlaying = true, playbackProgress = 0f) }

            progressJob = viewModelScope.launch {
                while (mediaPlayer?.isPlaying == true) {
                    val dur = mediaPlayer?.duration ?: 1
                    val pos = mediaPlayer?.currentPosition ?: 0
                    _uiState.update { it.copy(playbackProgress = (pos.toFloat() / dur.coerceAtLeast(1))) }
                    delay(80)
                }
            }
        } catch (e: Exception) {
            _uiState.update { it.copy(isPlaying = false, statusMessage = "Playback error: ${e.message}") }
        }
    }

    fun togglePlayPause() {
        val player = mediaPlayer
        if (player == null) {
            _uiState.value.activeClip?.let { playClip(it) }
            return
        }
        if (player.isPlaying) {
            player.pause()
            _uiState.update { it.copy(isPlaying = false) }
        } else {
            player.start()
            _uiState.update { it.copy(isPlaying = true) }
        }
    }

    fun stopPlayback() {
        progressJob?.cancel()
        mediaPlayer?.release()
        mediaPlayer = null
        _uiState.update { it.copy(isPlaying = false, playbackProgress = 0f) }
    }

    fun exportClip(clip: GeneratedClip, preferMp3: Boolean) {
        viewModelScope.launch {
            val res = AudioExporter.exportToMusicFolder(
                context = getApplication(),
                sourceWavFile = File(clip.filePath),
                preferMp3 = preferMp3
            )
            _uiState.update { it.copy(statusMessage = res.message) }
        }
    }

    fun deleteClip(clip: GeneratedClip) {
        if (_uiState.value.activeClip?.id == clip.id) {
            stopPlayback()
        }
        File(clip.filePath).delete()
        _uiState.update { state ->
            state.copy(
                history = state.history.filterNot { it.id == clip.id },
                activeClip = if (state.activeClip?.id == clip.id) null else state.activeClip,
                statusMessage = "Clip deleted."
            )
        }
    }

    override fun onCleared() {
        stopPlayback()
        engine.release()
        super.onCleared()
    }
}
