# VisionAid

An offline-first Android prototype that gives visually impaired pedestrians **supplementary** warnings about obstacles in their walking path, plus voice assistance (scene description, sign reading, nearby places, walking directions).

> **Safety:** VisionAid is an extra aid. It does **not** replace a white cane, guide dog or orientation & mobility training. It can miss obstacles and cannot guarantee collision prevention.

Status: **Phase 1 (app foundation)**. See [DEVELOPMENT_ROADMAP.md](DEVELOPMENT_ROADMAP.md).

## Documents
| File | Contents |
|---|---|
| [docs/PHASE0_PROJECT_ANALYSIS.md](docs/PHASE0_PROJECT_ANALYSIS.md) | Competitor analysis, architecture choices, risks, decisions |
| [ARCHITECTURE.md](ARCHITECTURE.md) | System design and module map |
| [DEVELOPMENT_ROADMAP.md](DEVELOPMENT_ROADMAP.md) | Phase plan and dates (deadline: end of Feb 2027) |
| [RESEARCH_NOTES.md](RESEARCH_NOTES.md) | Research question, related work, open questions |
| [TESTING.md](TESTING.md) | Test procedures and **measured** results only |

## Build
Requirements: JDK 17+ (tested with JDK 25), Android SDK with platform `android-37.2` and build-tools 37. The Gradle wrapper downloads Gradle 9.9.3 itself.

```bash
./gradlew assembleDebug          # APK → app/build/outputs/apk/debug/app-debug.apk
./gradlew testDebugUnitTest      # unit tests
./gradlew lintDebug              # Android Lint
```

## Install on a phone
1. On the phone, enable **Developer options** (Settings → About phone → tap *Build number* 7 times), then turn on **USB debugging**.
2. Connect by USB and accept the "Allow USB debugging" prompt.
3. `~/Library/Android/sdk/platform-tools/adb install -r app/build/outputs/apk/debug/app-debug.apk`

## Stack
Kotlin · Jetpack Compose · CameraX · Android TextToSpeech / SpeechRecognizer · DataStore. Detection (LiteRT + YOLO), ARCore depth, Gemini, Maps and ML Kit OCR arrive in later phases; see ARCHITECTURE.md.

## License
To be decided (D4/D12 in the Phase 0 analysis). If Ultralytics YOLO weights are used, the project must be AGPL-3.0 compatible.
