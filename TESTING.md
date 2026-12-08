# Testing

Rule: only **measured** results go here, each with the date, device, build and method. Unchecked items have not been verified.

## Automated (runs on the Mac)
| Date | Build | Command | Result |
|---|---|---|---|
| 2026-12-08 | 0.1.0-phase1 | `./gradlew testDebugUnitTest` | 11/11 pass: VoiceCommandParserTest 8, FrameRateMeterTest 3 |
| 2026-12-08 | 0.1.0-phase1 | `./gradlew lintDebug` | 0 errors, 3 accepted warnings (OldTargetApi: targetSdk 36 deliberate; DataExtractionRules: allowBackup=false covers <31; ObsoleteSdkInt: false positive, aapt2 needs `-v26`) |
| 2026-12-08 | 0.1.0-phase1 | `./gradlew assembleDebug` | APK built, 19 MB, all `com.visionaid` classes present (checked with dexdump) |

## Phase 1 on-device checklist (OnePlus 11R) — NOT YET RUN
Run each twice: once with TalkBack off, once with TalkBack on.

| # | Step | Expected | Result |
|---|---|---|---|
| 1 | Fresh install, open app | Step 1 of onboarding is read aloud automatically | ☐ |
| 2 | Continue through safety page | Safety text read; nothing skipped | ☐ |
| 3 | Camera page → Allow camera | System dialog; after choice, "Access allowed/not allowed" spoken; moves on | ☐ |
| 4 | Microphone page → Allow | Same as 3 | ☐ |
| 5 | Finish | Home screen; "VisionAid ready. Camera off." spoken | ☐ |
| 6 | Press Start assistance | Banner turns green, preview shows, "Assistance started. Camera on." | ☐ |
| 7 | Settings → developer info on, back, start | FPS overlay shows a plausible value (record it) | ☐ fps = |
| 8 | Press home button while active | Camera stops; on return the banner says Camera off | ☐ |
| 9 | Ask → say "start" | Beep, then assistance starts | ☐ |
| 10 | Ask → say "stop" | Assistance stops | ☐ |
| 11 | Ask → say "where is the metro" | "I heard: …" + list of supported commands | ☐ |
| 12 | Ask in airplane mode | Works offline (on-device recognizer) **or** network message (record which) | ☐ |
| 13 | Settings → speech Fast / Slow | Sample sentence at new speed; persists after app restart | ☐ |
| 14 | Deny camera permission | Explanation + "Open system settings" button appears | ☐ |
| 15 | TalkBack on: swipe through home | Every control has a clear label; no double speech on status changes | ☐ |
| 16 | 10 min with assistance on | Note battery % drop and whether the phone gets warm (baseline before ML) | ☐ |
