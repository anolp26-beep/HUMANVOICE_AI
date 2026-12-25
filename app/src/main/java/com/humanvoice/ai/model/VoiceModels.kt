package com.humanvoice.ai.model

import java.util.UUID

enum class AppLanguage(val code: String, val displayName: String, val nativeLabel: String) {
    ENGLISH("en-US", "English", "English"),
    BENGALI("bn-BD", "Bengali", "বাংলা")
}

enum class VoiceGender(val label: String) {
    MALE("Male"),
    FEMALE("Female")
}

enum class AgeGroup(val label: String) {
    YOUNG("Young"),
    ADULT("Adult"),
    ELDERLY("Elderly")
}

/**
 * Emotional voice styles.
 * On-device DSP prosody modulation applies speed, pitch, gain, pause spacing,
 * and subtle tremolo/vibrato shaping so styles work offline on every device.
 * When a fine-tuned emotional ONNX model is installed, its style ID is passed too.
 */
enum class EmotionStyle(
    val label: String,
    val bengaliLabel: String,
    val speedMultiplier: Float,
    val pitchSemitones: Float,
    val gainMultiplier: Float,
    val pauseScale: Float,
    val tremoloDepth: Float,
    val description: String
) {
    NEUTRAL("Neutral", "স্বাভাবিক", 1.00f, 0.0f, 1.00f, 1.00f, 0.00f, "Balanced, natural delivery"),
    HAPPY("Happy", "খুশি", 1.09f, +1.8f, 1.08f, 0.85f, 0.00f, "Brighter, upbeat energy"),
    SAD("Sad", "দুঃখিত", 0.84f, -1.6f, 0.86f, 1.35f, 0.04f, "Slower, softer, reflective"),
    ANGRY("Angry", "রাগান্বিত", 1.15f, +0.9f, 1.24f, 0.72f, 0.02f, "Punchy, intense cadence"),
    CRYING("Crying", "কান্না", 0.78f, +0.6f, 0.82f, 1.55f, 0.14f, "Trembling, fragile pacing"),
    STORYTELLING("Storytelling", "গল্প বলা", 0.92f, -0.5f, 1.02f, 1.40f, 0.00f, "Warm, expressive pauses")
}

data class VoiceCharacter(
    val id: String,
    val name: String,
    val language: AppLanguage,
    val gender: VoiceGender,
    val ageGroup: AgeGroup,
    val tag: String,
    val description: String,
    val basePitchOffset: Float,
    val baseSpeedOffset: Float,
    val preferredModelId: String,
    val speakerId: Int = 0
)

data class GeneratedClip(
    val id: String = UUID.randomUUID().toString(),
    val text: String,
    val voiceName: String,
    val language: AppLanguage,
    val emotion: EmotionStyle,
    val filePath: String,
    val formatLabel: String,
    val durationMs: Long,
    val createdAtMs: Long = System.currentTimeMillis()
)

data class ExportResult(
    val success: Boolean,
    val displayPath: String,
    val format: String,
    val message: String
)

object VoiceCatalog {
    val characters: List<VoiceCharacter> = listOf(
        // English Male Voices
        VoiceCharacter(
            id = "en_m_young_arjun",
            name = "Ethan",
            language = AppLanguage.ENGLISH,
            gender = VoiceGender.MALE,
            ageGroup = AgeGroup.YOUNG,
            tag = "Crisp & Modern",
            description = "Youthful American narrator ideal for reels and YouTube explainers.",
            basePitchOffset = +1.0f,
            baseSpeedOffset = 1.05f,
            preferredModelId = "kokoro-en-v1",
            speakerId = 16
        ),
        VoiceCharacter(
            id = "en_m_adult_daniel",
            name = "Marcus",
            language = AppLanguage.ENGLISH,
            gender = VoiceGender.MALE,
            ageGroup = AgeGroup.ADULT,
            tag = "Studio Baritone",
            description = "Warm, confident adult voice suited for documentaries and podcasts.",
            basePitchOffset = -1.2f,
            baseSpeedOffset = 0.98f,
            preferredModelId = "kokoro-en-v1",
            speakerId = 15
        ),
        VoiceCharacter(
            id = "en_m_elderly_arthur",
            name = "Arthur",
            language = AppLanguage.ENGLISH,
            gender = VoiceGender.MALE,
            ageGroup = AgeGroup.ELDERLY,
            tag = "Wise Storyteller",
            description = "Deep, measured older voice built for audiobooks and calm narration.",
            basePitchOffset = -2.8f,
            baseSpeedOffset = 0.88f,
            preferredModelId = "kokoro-en-v1",
            speakerId = 18
        ),
        // English Female Voices
        VoiceCharacter(
            id = "en_f_young_maya",
            name = "Aria",
            language = AppLanguage.ENGLISH,
            gender = VoiceGender.FEMALE,
            ageGroup = AgeGroup.YOUNG,
            tag = "Bright & Expressive",
            description = "Clear, friendly young female voice for short-form social content.",
            basePitchOffset = +1.8f,
            baseSpeedOffset = 1.03f,
            preferredModelId = "kokoro-en-v1",
            speakerId = 3
        ),
        VoiceCharacter(
            id = "en_f_adult_elena",
            name = "Clara",
            language = AppLanguage.ENGLISH,
            gender = VoiceGender.FEMALE,
            ageGroup = AgeGroup.ADULT,
            tag = "Natural Warmth",
            description = "Polished studio voice great for courses, ads, and storytelling.",
            basePitchOffset = 0.0f,
            baseSpeedOffset = 0.99f,
            preferredModelId = "kokoro-en-v1",
            speakerId = 0
        ),
        VoiceCharacter(
            id = "en_f_elderly_margaret",
            name = "Eleanor",
            language = AppLanguage.ENGLISH,
            gender = VoiceGender.FEMALE,
            ageGroup = AgeGroup.ELDERLY,
            tag = "Gentle Classic",
            description = "Soft, comforting mature voice suited for bedtime tales and letters.",
            basePitchOffset = -1.6f,
            baseSpeedOffset = 0.87f,
            preferredModelId = "kokoro-en-v1",
            speakerId = 7
        ),
        // Bengali Male Voices
        VoiceCharacter(
            id = "bn_m_young_rafi",
            name = "Rafi (রাফি)",
            language = AppLanguage.BENGALI,
            gender = VoiceGender.MALE,
            ageGroup = AgeGroup.YOUNG,
            tag = "তরুণ ও প্রাণবন্ত",
            description = "Energetic young Bengali voice for videos, status clips, and tutorials.",
            basePitchOffset = +0.8f,
            baseSpeedOffset = 1.04f,
            preferredModelId = "mms-tts-bn",
            speakerId = 0
        ),
        VoiceCharacter(
            id = "bn_m_adult_tarek",
            name = "Tarek (তারেক)",
            language = AppLanguage.BENGALI,
            gender = VoiceGender.MALE,
            ageGroup = AgeGroup.ADULT,
            tag = "গভীর ও স্পষ্ট",
            description = "Calm adult Bengali narrator for news, explainers, and audiobooks.",
            basePitchOffset = -1.4f,
            baseSpeedOffset = 0.97f,
            preferredModelId = "mms-tts-bn",
            speakerId = 0
        ),
        VoiceCharacter(
            id = "bn_m_elderly_karim",
            name = "Karim (করিম)",
            language = AppLanguage.BENGALI,
            gender = VoiceGender.MALE,
            ageGroup = AgeGroup.ELDERLY,
            tag = "দাদু গল্পকার",
            description = "Measured elderly Bengali storyteller tone for folk tales and drama.",
            basePitchOffset = -2.7f,
            baseSpeedOffset = 0.86f,
            preferredModelId = "mms-tts-bn",
            speakerId = 0
        ),
        // Bengali Female Voices
        VoiceCharacter(
            id = "bn_f_young_farhana",
            name = "Farhana (ফারহানা)",
            language = AppLanguage.BENGALI,
            gender = VoiceGender.FEMALE,
            ageGroup = AgeGroup.YOUNG,
            tag = "মিষ্টি ও সতেজ",
            description = "Youthful Bengali female voice ideal for reels and educational apps.",
            basePitchOffset = +2.4f,
            baseSpeedOffset = 1.02f,
            preferredModelId = "mms-tts-bn",
            speakerId = 0
        ),
        VoiceCharacter(
            id = "bn_f_adult_nusrat",
            name = "Nusrat (নুসরাত)",
            language = AppLanguage.BENGALI,
            gender = VoiceGender.FEMALE,
            ageGroup = AgeGroup.ADULT,
            tag = "উপস্থাপিকা",
            description = "Composed adult Bengali presenter voice for narration and storytelling.",
            basePitchOffset = +1.3f,
            baseSpeedOffset = 0.98f,
            preferredModelId = "mms-tts-bn",
            speakerId = 0
        ),
        VoiceCharacter(
            id = "bn_f_elderly_salma",
            name = "Salma (সালমা)",
            language = AppLanguage.BENGALI,
            gender = VoiceGender.FEMALE,
            ageGroup = AgeGroup.ELDERLY,
            tag = "নানি গল্পকার",
            description = "Warm older Bengali voice for poetry, memories, and calm narration.",
            basePitchOffset = -0.3f,
            baseSpeedOffset = 0.85f,
            preferredModelId = "mms-tts-bn",
            speakerId = 0
        )
    )
}
