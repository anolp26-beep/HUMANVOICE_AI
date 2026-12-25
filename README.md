# HUMANVOICE AI — Offline Android AI Text-to-Speech App

## Features Included
- Modern dark-studio **Jetpack Compose + Material 3** UI (`Studio`, `Voices`, `Library` tabs + waveform visualizer + mini player)
- **English & Bengali (`বাংলা`)** language support
- **12 Male & Female Voice Characters** across **Young, Adult, and Elderly** profiles
- **6 Emotion Styles**: Neutral, Happy, Sad, Angry, Crying, Storytelling (offline DSP prosody modulation + punctuation pauses)
- **Speed & Pitch sliders**
- **Local processing** — zero paid APIs, zero subscriptions
- **Scoped Storage audio export** (`Music/HUMANVOICE_AI/`) — Google Play Store compliant
- **16 KB page-size ready** (`useLegacyPackaging = false`, `targetSdk = 35`)
- **GitHub Actions workflow** (`.github/workflows/build-apk.yml`) to build your APK & Play Store AAB directly from an Android phone with zero PC required

## Adding Neural Offline Models (Optional Upgrade)
1. **English (Apache-2.0, Commercial-Safe):** Download `kokoro-en-v1` ONNX from `https://github.com/k2-fsa/sherpa-onnx/releases/tag/tts-models` and the `sherpa-onnx` Android `.aar` into `app/libs/`.
2. **Bengali:** Download Meta's `mms-tts-ben` ONNX export (`https://huggingface.co/facebook/mms-tts-ben`) or a Bangladeshi Bangla VITS model. *Important:* verify model weights' license (e.g., CC-BY-NC-4.0 vs Apache-2.0/MIT) before monetizing on Google Play.
3. **Pure-Java MP3 Encoding:** Bundle a 16 KB page-size safe pure-Java LAME/MP3 library inside `app/libs/` (or convert WAV → MP3 via `MediaCodec` + muxer). Note that Android does not ship `javax.sound.sampled.AudioFormat`, so use an Android-compatible pure-Java fork.

## Build From Your Android Phone (Free)
1. Create a free account at https://github.com
2. Create a new repository named `HUMANVOICE_AI`
3. Upload/extract all files from this project into the repository (preserving folder structure, including `.github/workflows/build-apk.yml`)
4. Open the **Actions** tab → select **Build HUMANVOICE AI (APK & Play Store AAB)** → tap **Run workflow**
5. After ~5 minutes, download **HUMANVOICE-AI-Debug-APK** to install on your phone (or **HUMANVOICE-AI-Release-AAB** for Google Play Console).
