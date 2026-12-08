# Architecture

## Principles
1. **Two independent pipelines.** The safety pipeline (obstacle warnings) is on-device and never waits on the network or an LLM. The assistance pipeline (voice questions, maps, scene description, OCR) runs only on request.
2. **The camera never runs unseen.** It starts only on an explicit user action, is tied to the screen being visible, and every on/off change is announced.
3. **Deterministic safety logic.** The risk engine (Phase 4) is pure Kotlin, so recorded sessions can be replayed and unit-tested.
4. **No backend.** Cloud APIs (Gemini, Maps) are called directly with keys restricted to the app's package and signing certificate.

## Pipelines
```
PIPELINE 1 — SAFETY (on-device, offline)
Camera (CameraX / ARCore) → frame scheduler (latest frame only) → detector (LiteRT)
   → tracker → depth (ARCore ▸ ground-plane fallback) → spatial analysis (corridor, L/C/R)
   → risk engine → alert policy (priority, hysteresis, cooldown, dedup) → TTS + haptics

PIPELINE 2 — ASSISTANCE (on request)
Ask button → SpeechRecognizer (on-device preferred) → intent router (rules first)
   → { local scene state | ML Kit OCR | Places/Routes | Gemini vision } → announcer/TTS
Safety alerts always interrupt Pipeline 2 speech.
```

## Module map (current code: `app/src/main/java/com/visionaid/`)
| Package / file | Status | Purpose |
|---|---|---|
| `VisionAidApp`, `AppContainer` | ✅ Phase 1 | App start-up; manual dependency wiring (no DI framework needed at this size) |
| `MainActivity` | ✅ Phase 1 | Edge-to-edge host; routes onboarding → home ↔ settings |
| `settings/` | ✅ Phase 1 | `UserSettings` model + DataStore persistence (on-device only) |
| `speech/Speaker` | ✅ Phase 1 | Android TTS wrapper: queues until ready, URGENT interrupts, accessibility audio usage |
| `speech/VoiceInput` | ✅ Phase 1 | SpeechRecognizer wrapper; prefers on-device recognizer, falls back once if the language pack is missing |
| `speech/Earcons` | ✅ Phase 1 | Short tones ("now listening") |
| `voice/VoiceCommand` | ✅ Phase 1 | Rule-based command parser (start/stop/settings/help/repeat). Phase 5 extends it into intent routing |
| `accessibility/Announcer` | ✅ Phase 1 | Status messages: TalkBack live region when a screen reader is on, own TTS otherwise (avoids two voices) |
| `camera/CameraPreview` | ✅ Phase 1 | CameraX preview + analysis stream (KEEP_ONLY_LATEST); measures FPS; detector plugs in here in Phase 2 |
| `camera/FrameRateMeter` | ✅ Phase 1 | Sliding-window FPS |
| `ui/` | ✅ Phase 1 | Compose screens: onboarding, home, settings; high-contrast theme; large controls |
| `detection/` | Phase 2 | LiteRT detector, tracker |
| `depth/` | Phase 3 | ARCore depth, ground-plane geometry, corridor model |
| `risk/`, `alerts/` | Phase 4 | Risk engine, alert policy, haptic patterns, session recorder/replay |
| `assistant/` | Phase 5 | Intent router, Gemini client |
| `navigation/` | Phase 6 | Location, Places, walking routes, turn-by-turn voice guidance |
| `ocr/` | Phase 7 | ML Kit text recognition + cloud fallback |

## Accessibility design (Phase 1)
- High contrast (yellow/white on black, ≥15:1), text in `sp` so it follows the system font size.
- Primary buttons are 96–120 dp tall; every control is a single TalkBack item with a text label.
- Toggles use whole-row `toggleable(role = Switch)`; choices use `selectable(role = RadioButton)`.
- Headings are marked with `semantics { heading() }` for TalkBack heading navigation.
- Status changes go to a live region (TalkBack) **or** TTS, never both.
- Portrait locked: the camera geometry (and later IMU pitch maths) assumes an upright phone.

## Key versions (checked 2026-12-08)
AGP 9.5.3 (built-in Kotlin) · Kotlin 2.5.0 · Gradle 9.9.3 · compileSdk 37.2 · targetSdk 36 · minSdk 26 · Compose BOM 2026.12.00 · CameraX 1.7.0.
targetSdk stays at 36 until we can test Android 17 behaviour changes on a device.
