package com.humanvoice.ai.engine

import com.humanvoice.ai.model.AppLanguage

data class LocalModelInfo(
    val id: String,
    val name: String,
    val language: AppLanguage,
    val approxSizeMb: Int,
    val license: String,
    val commercialSafeNote: String,
    val sourceUrl: String
)

object ModelCatalog {
    val openSourceModels: List<LocalModelInfo> = listOf(
        LocalModelInfo(
            id = "kokoro-en-v1",
            name = "Kokoro-82M (ONNX via sherpa-onnx)",
            language = AppLanguage.ENGLISH,
            approxSizeMb = 92,
            license = "Apache-2.0",
            commercialSafeNote = "Commercial use permitted for code and weights.",
            sourceUrl = "https://github.com/k2-fsa/sherpa-onnx/releases/tag/tts-models"
        ),
        LocalModelInfo(
            id = "mms-tts-bn",
            name = "MMS-TTS Bengali (ONNX VITS)",
            language = AppLanguage.BENGALI,
            approxSizeMb = 114,
            license = "CC-BY-NC-4.0 (Check before monetization)",
            commercialSafeNote = "Verify training-data and output license before Play Store ads/paid tiers.",
            sourceUrl = "https://huggingface.co/facebook/mms-tts-ben"
        )
    )
}
