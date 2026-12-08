# VisionAid — Phase 0 Project Analysis

**Status:** Draft for review by the student and HOD. No application code has been written.
**Date:** 2026-12-08
**Scope:** Fifteen-part analysis asked for in the master project prompt, §14.

> **How to read this:** Each recommendation includes the reasoning behind it. Any performance figure written as a *target* or *hypothesis* has **not been measured**. Real numbers come from the Phase 0 benchmark spike (§11). Every claim about a competitor carries a source link; claims I could not verify are marked.

---

## 0. Three findings that shape everything else

1. **Google now covers "describe my surroundings" with live voice.** Gemini Live *Guided Vision* launched on Android on 1 Oct 2026 and reached iOS on 25 Nov 2026. It was trained with Aira, and it gives live audio descriptions and spoken framing cues to blind users ([Google blog](https://blog.google/innovation-and-ai/products/gemini-app/guided-vision-gemini-live/), [Android Authority](https://androidauthority.com/gemini-live-guided-vision-launch-3718122)). **We cannot beat this on scene description, and we should not try.** Google itself says it is **not a mobility aid** and should not replace a white cane or be used for navigation ([mixed-news](https://mixed-news.com/en/gemini-live-guided-vision-android-launch-aira)).
2. **The closest commercial obstacle feature needs an expensive iPhone.** Apple Magnifier's Detection Mode reports the distance to people and doors with sound, speech or haptics. It needs a **LiDAR scanner** (iPhone 12 Pro and later Pro models), and Apple also says it should not be used for navigation or in high-risk situations ([Apple Support](https://support.apple.com/en-mn/guide/iphone/iph32deb9296/ios), [Macworld](https://www.macworld.com/article/234975/how-to-use-people-detection-in-ios-14s-magnifier-app.html)).
3. **Academics are already building our exact idea.** A Nov 2026 arXiv paper describes an Android app that uses a retrained YOLOv8 on 18 urban obstacle classes, takes distances from ARCore or from focal length, and warns users by speech or vibration ([arXiv 2611.00040](https://arxiv.org/pdf/2611.00040)). Earlier work includes [arXiv 2504.20976](https://arxiv.org/html/2504.20976v2), which uses monocular depth to find free paths, ran a study with 15 blind and low-vision participants, and works offline. The [AAAI 2025 road-crossing system](https://ojs.aaai.org/index.php/AAAI-SS/article/view/36057) uses YOLOv11 with MiDaS.

**Consequence:** "Phone + YOLO + depth + voice + Gemini" is **not novel**, as a product or as research. A defensible contribution has to be **narrower and measurable**. That means *how alerts get decided and evaluated*, not the fact that we detect objects. Section 13 proposes one.

---

## 1. Refined project definition

**VisionAid** is an offline-first Android prototype that gives supplementary warnings about **obstacles in the walking path** to visually impaired pedestrians. It is designed to work alongside a white cane or guide dog. Its core is an **alert-decision engine**. The engine fuses object detection, metric depth, phone motion, and tracking over time to decide *whether*, *when* and *how* to warn the user. The goal is to keep hazard recall high while keeping false and repeated alerts low.

Secondary features include voice queries, sign reading and nearby-place lookup. They are **thin integrations** of existing services. They exist so the app is usable as a whole, and they are not part of the research claim.

**What it is not:** It is not a navigation system. It does not replace mobility aids. It does not guarantee collision prevention. It does not compete with Gemini Live, Lookout or Seeing AI on scene description.

---

## 2. Competitor breakdown

| System | Platform / cost | What it does well | Continuous path-hazard warning? | Offline? | Notes |
|---|---|---|---|---|---|
| **Gemini Live – Guided Vision** (Google, Oct 2026) | Android + iOS, free | Live conversation about what the camera sees; framing cues; built with Aira | **No.** Google explicitly says it is not a mobility aid | No (cloud) | The strongest "describe my world" product available. Cloud round trips make it unsuitable for warnings that need to arrive within a fraction of a second. |
| **Google Lookout** | Android, free | Text, documents, food labels, currency, Image Q&A; *Find* mode for seating, doors, bathrooms (2024) | Partial. Early versions spoke cues like "chair 3 o'clock," but there is no evaluated collision-warning mode | Many modes on-device | No 2026 obstacle feature found ([Lookout help](https://support.google.com/accessibility/android/answer/9031274), [9to5Google](https://9to5google.com/?p=372331)). |
| **Microsoft Seeing AI** | iOS + Android, free | Short and long text, documents, products, people, currency, scene description, GPT-based rich descriptions | No | Partly | No 2026 update found in my search. This entry is based on known features and has not been re-verified. |
| **Be My Eyes / Be My AI** | iOS + Android, free | Human volunteers plus an OpenAI-based image description assistant; Meta Ray-Ban integration | No | No | Strong for one-off questions. Not designed for continuous use. |
| **Apple Magnifier Detection Mode** | iPhone Pro (LiDAR) only | People and door distance using **measured LiDAR depth**; audio, speech and haptic feedback that grows more frequent as objects get closer | Partial (people and doors only) | Yes | The closest feature to ours. It has a hardware barrier and Apple's own "not for navigation" warning. |
| **Aira** | Paid human agents | Professional visual interpreters | Human-dependent | No | Expensive. Now partnered with Google. |
| **Smart canes / wearables** (e.g. WeWALK, Biped NOA, .lumen) | Dedicated hardware, expensive | Ultrasonic or camera obstacle sensing worn on the body | Yes | Yes | Shows the need is real. Cost and availability limit access, especially in India. *Product details are from memory and not re-verified in this pass.* |
| **Research systems** (arXiv 2611.00040, 2504.20976, AAAI 2025) | Android prototypes | YOLO plus depth or ARCore distance, speech and vibration alerts | Yes | Mostly | **The prior work we must cite and compare against.** |

---

## 3. Gaps that can justify the project (honestly assessed)

| Gap | Is it real? | Can we realistically fill it? |
|---|---|---|
| G1. No **free, commodity Android** feature gives *evaluated* continuous path-hazard warnings. Apple's needs LiDAR, and Google's products disclaim mobility use. | **Yes.** Confirmed by the sources in §0 and §2. | Partly. We can build a prototype. We cannot build a certified safety product. |
| G2. Prior research reports *detection accuracy* (mAP) and *depth error* but rarely **alert-level metrics**: alerts per minute, false alerts, missed hazards, warning lead time. | **Likely**, based on the papers surveyed so far. Phase 0 needs a proper literature review to confirm it. | **Yes.** This is our best research angle (§13). |
| G3. Generic obstacles such as **walls, glass, poles and parked bikes** are poorly handled by class-based detectors. COCO has no "wall," "stairs," "pole" or "pothole" class. | **Yes.** | Yes. Use a **class-agnostic depth check of the walking corridor**, with labels added by the detector where available. |
| G4. Indian street conditions (two-wheelers, street vendors, uneven pavements, open drains) are under-represented in datasets. | **Plausible.** Not verified yet. | Partly. We can record a small local test set. We cannot build a large dataset. |
| G5. "Gemini for blind people" | **Not a gap.** Already solved by Guided Vision, Be My AI and Lookout. | Not worth pursuing as a contribution. |

---

## 4. MVP vs. future features

**MVP (the part that is assessed and researched):**
1. Accessible Android app: start assistance in one action, TalkBack-compatible, clear spoken status for camera on/off.
2. On-device detection of a **small, mobility-relevant class set**: person, bicycle, motorcycle, car/bus/auto-rickshaw, chair/table, pole/post, door, stairs. The last few need fine-tuning (see §7).
3. **Walking-corridor depth check** that runs regardless of class. It answers "something is close in front of you" even when the detector has no label.
4. Metric distance from **ARCore Depth** on supported phones, with a ground-plane geometry fallback.
5. **Alert-decision engine:** risk levels, hysteresis, cooldowns, deduplication, conservative behaviour when uncertain.
6. Audio (short phrases + earcons, stereo-panned) and haptic patterns (rhythm-coded, see §12).
7. **Record-and-replay harness:** logs camera, IMU and depth sessions so the engine can be re-run and evaluated offline.
8. Fully offline operation for items 1–7.

**Full scope — all modules A–H from the master prompt are IN (decided 2026-12-08).** They are built in phase order, after the safety core. They are not part of the research claim, but each one is fully implemented and tested:
- **Module D – Voice assistant:** speech-to-text, intent routing, local "what's in front of me / on my left," conversational Gemini follow-ups.
- **Module F – Navigation:** GPS, nearby places (metro, bus stop, hospital, railway station), distances, **walking directions with voice turn-by-turn instructions**. Safety guardrails from the prompt apply: never instruct the user to cross a road, always state GPS uncertainty, never call a route "accessible."
- **Module G – Scene understanding:** Gemini vision descriptions on request.
- **Module H – OCR:** signs, notices, documents, menus, bus numbers, product labels (ML Kit on-device + Gemini fallback for unsupported scripts).

**Future (beyond this project):** crosswalk/traffic-signal guidance, a dedicated pothole/drain dataset, external haptic wearables, smart glasses, iOS.

> *Superseded 2026-12-08:* an earlier draft listed turn-by-turn navigation as out of scope and trimmed Modules D/F/H for a solo developer. The student chose to keep the full scope from the master prompt.

---

## 5. Proposed technical architecture

```
┌──────────────────────── PIPELINE 1: SAFETY (on-device, offline) ─────────────────────────┐
│                                                                                          │
│ Camera (CameraX or ARCore session) ──► Frame scheduler (drops stale frames)              │
│        │                                   │                                             │
│        │                         ┌─────────┴─────────┐                                   │
│        │                         ▼                   ▼                                   │
│        │                Object detector       Depth source                               │
│        │                (LiteRT, ~10-15 Hz)   ARCore Depth ▸ geometry fallback           │
│        │                         │                   │                                   │
│ IMU (pitch, walking speed) ──────┼───────┐           │                                   │
│                                  ▼       ▼           ▼                                   │
│                     Tracker (IDs, per-object history over time)                          │
│                                  │                                                       │
│                                  ▼                                                       │
│      Spatial analysis: walking corridor, left/centre/right, distance ± uncertainty       │
│                                  │                                                       │
│                                  ▼                                                       │
│      RISK ENGINE (deterministic rules, unit-testable)                                    │
│        risk = f(class, distance, in-corridor, closing speed, confidence, persistence)    │
│                                  │                                                       │
│                                  ▼                                                       │
│      ALERT POLICY: priority queue, hysteresis, cooldown, dedup, interrupt-on-critical    │
│                                  │                                                       │
│                       ┌──────────┴──────────┐                                            │
│                       ▼                     ▼                                            │
│             Audio (earcon/TTS, panned)   Haptics (rhythm-coded)                          │
│                                                                                          │
│ Session recorder (opt-in, local only) ──► replay harness for evaluation                  │
└──────────────────────────────────────────────────────────────────────────────────────────┘

┌──────────────────────── PIPELINE 2: ASSISTANCE (on request) ─────────────────────────────┐
│ Wake gesture/button ─► On-device speech recognition ─► Intent router (rules first)       │
│     ├─ "what's ahead/left?"   ─► reads Pipeline 1's current state   (offline)            │
│     ├─ "read this"            ─► ML Kit OCR ─► TTS                  (offline)            │
│     ├─ "nearest metro/bus"    ─► GPS + Places API ─► TTS            (online)             │
│     └─ "describe this scene"  ─► single still frame ─► Gemini API   (online, opt-in)     │
│ Safety alerts from Pipeline 1 ALWAYS interrupt Pipeline 2 speech.                        │
└──────────────────────────────────────────────────────────────────────────────────────────┘
```

**Key design choices:**
- **Depth decides that an obstacle exists; the detector decides what it is.** A wall with no label still triggers a "close obstacle ahead" warning.
- **The risk engine is pure and deterministic.** Given the same recorded inputs, it gives the same outputs. That makes it unit-testable and replayable, which our evaluation depends on.
- **No backend for the MVP.** Cloud calls go directly to the APIs. API keys are restricted to the app's package and signing certificate. A small proxy can be added later if key exposure becomes a concern.
- **Intent routing uses keyword rules first**, with an LLM fallback only when online. A small, predictable command set is better for this user group than open-ended understanding.

---

## 6. Flutter vs. Native Android (Kotlin)

| Criterion | Native Android (Kotlin + Jetpack Compose) | Flutter |
|---|---|---|
| Camera frame streaming to ML | CameraX `ImageAnalysis` delivers frames directly to the ML code | Camera plugin image stream has to cross the platform channel, adding per-frame copy overhead |
| ARCore Depth | First-class SDK | Community plugins only, often lagging or unmaintained, so in practice you write native code anyway |
| LiteRT / GPU delegate / NPU | First-class | Through plugins or native bridging |
| Haptics (`VibrationEffect`, compositions) | Full API | Basic patterns only, unless you go native |
| Background operation (foreground service) | Native | Needs native code |
| TalkBack / accessibility | Full control (`semantics`, live regions, custom actions) | Good `Semantics` support, but less fine-grained |
| iOS later | Rewrite | Shared UI |
| Learning curve | Kotlin | Dart, plus Kotlin for every hard part |

**Recommendation: Native Android, Kotlin, Jetpack Compose.** Almost everything that matters (camera, ARCore, ML acceleration, haptics, background service) is platform-specific. With Flutter you would build a thin UI on top of a mostly native core and pay for the bridge on every frame. iOS has little value here, because Apple already ships LiDAR-based detection on Pro iPhones. Android serves the much larger Indian user base.

---

## 7. Object detection: models and deployment

| Option | License | Strengths | Weaknesses for us |
|---|---|---|---|
| **Ultralytics YOLO26-n / YOLO11-n** | **AGPL-3.0** or paid Enterprise ([Ultralytics](https://www.ultralytics.com/blog/ultralytics-yolo26-the-new-standard-for-edge-first-vision-ai)) | YOLO26 has no NMS step and is edge-focused; easy training and export to TFLite/LiteRT; huge community | AGPL: our app's source must be AGPL-compatible if distributed. Fine for open academic work, a problem if commercialised later. Speed claims come from Ultralytics; no independent benchmark found. |
| **YOLOX-Nano / Tiny** | Apache-2.0 | Permissive license; small | Older; less tooling |
| **RTMDet-tiny** (OpenMMLab) | Apache-2.0 | Good accuracy for its size | Heavier export workflow |
| **MediaPipe Object Detector (EfficientDet-Lite0/2)** | Apache-2.0 | Easiest Android integration; Model Maker fine-tuning | Lower accuracy per millisecond than modern YOLOs |
| **SSD-MobileNet v2/v3** | Apache-2.0 | Runs anywhere | Clearly outdated accuracy |
| **RT-DETR / D-FINE (small)** | Apache-2.0 | No NMS; strong accuracy | Transformer ops are less friendly to mobile delegates; heavier |

**Recommendation:** Prototype with **YOLO11n or YOLO26n at 320–416 px input, exported to LiteRT (FP16 on the GPU delegate, then try INT8)**. Release the project source under AGPL-3.0, which suits an academic project. Keep **YOLOX-Nano** as the permissive-license fallback. The detector sits behind an interface, so swapping it is cheap.

**Deployment runtime:** **LiteRT** (formerly TensorFlow Lite) with the GPU delegate as the default. ONNX Runtime Mobile is the alternative. *Note: Android's NNAPI is deprecated (Android 15), so NNAPI-based acceleration should not be the plan. To confirm against current docs during the spike.*

**Classes:** COCO already covers person, bicycle, motorcycle, car, bus, truck, chair, bench, dining table and traffic light. **Not in COCO:** door, stairs, pole, auto-rickshaw, pothole, wall. Plan: fine-tune on public datasets (to be identified in the literature review) plus a small set of locally captured images. Walls and unlabeled obstacles are handled by the depth corridor, not by the detector.

**Tracking:** ByteTrack-style matching by box overlap with a constant-velocity Kalman filter. It is cheap, needs no extra model, and gives the per-object history that closing-speed estimates require.

---

## 8. Depth estimation approaches

| Approach | Metric? | Device support | Expected quality | Cost |
|---|---|---|---|---|
| **ARCore Depth API** (depth from motion; uses ToF sensor if present) | **Yes, metric** | Subset of ARCore-certified Android phones (check the official list) | Good at walking distances; needs the phone to move a little, which walking provides | Runs inside ARCore; moderate |
| **Ground-plane geometry** (box bottom edge + camera height + IMU pitch + focal length) | Metric, *if* the object stands on flat ground | Every phone | Reasonable for people and chairs on flat floors; **wrong** for walls, overhanging objects, slopes and stairs | Nearly free |
| **Known-size heuristic** (e.g. person ≈ 1.6 m tall) | Rough metric | Every phone | Coarse; only works for some classes | Free |
| **Monocular depth network** — Depth Anything V2/V3-Small, MiDaS-small | **Relative only** for the small models. The DA3 *metric* checkpoint is Large-sized and not suitable for mobile ([DA3-small card](https://huggingface.co/depth-anything/da3-small), [DA3 paper](https://arxiv.org/pdf/2511.10647)) | Every phone (LiteRT ports exist, e.g. [Qualcomm AI Hub](https://aihub.qualcomm.com/mobile/models/depth_anything_v3), [LiteRT community](https://huggingface.co/litert-community/Depth-Anything-3-Small)) | Good *ordering* of near and far; needs scale from ARCore or geometry to give metres | Heavy (tens of millions of params); runs alongside the detector |
| **Dual-camera stereo** | Metric | Rarely exposed to apps by Android OEMs | — | Not practical |
| **External sensor** (ultrasonic or ToF module over USB/BLE) | Metric | Extra hardware | Excellent for 0.2–4 m | Hardware cost; out of MVP scope |

**Recommendation:** Use **ARCore Depth as the primary source** on supported phones, with **ground-plane geometry as the fallback**. Run a monocular network (DA3-Small or DA2-Small) **only as a research comparison arm**, scaled by ARCore or geometry, not as a production dependency in the MVP. Every distance carries an uncertainty value. Spoken distances are rounded to coarse bins ("about one metre," "two to three metres"), never "1.47 m."

**Important constraint to verify in the spike:** When ARCore runs, it owns the camera. We would read CPU images from ARCore frames for the detector, typically at lower resolution. That needs to be confirmed on the actual target phone before the architecture is locked in.

---

## 9. Hardware and computational requirements

**Measured numbers: none yet.** The following are *working assumptions* to test:

- **Development device (decided 2026-12-08): OnePlus 11R.** It has a Snapdragon 8+ Gen 1 (4 nm), Adreno 730 GPU, Hexagon NPU, and 8–16 GB RAM depending on variant. It shipped with Android 13; the latest OS version is unconfirmed (GSMArena lists Android 15, and one source claims OxygenOS 16), so we will read it off the phone. **This is flagship-class silicon from 2022, not mid-range.** Any results must state the device, and must not be generalised to budget phones. If time allows, re-run the latency benchmark on one cheaper phone.
- **Extra acceleration option on this chip:** LiteRT's Qualcomm NPU path (QNN delegate) in addition to the GPU delegate. *Availability for this SoC is to be confirmed in the spike.*
- **ARCore on the 11R: certified (confirmed 2026-12-08, Play Services for AR installed and updated). Depth API: still unconfirmed.** Original check procedure: install "Google Play Services for AR" from the Play Store (if it installs, the phone is ARCore-certified), then call `Session.isDepthModeSupported(AUTOMATIC)` in a test app. If depth is unsupported, the fallback is ground-plane geometry plus a scaled monocular network, and §8 gets revised.
- **Compute budget per second (hypothesis):** detector at 10–15 Hz + ARCore depth (~its native rate) + tracker + engine. The depth network comparison arm runs at a lower rate or only in offline replay.
- **Latency target (hypothesis to validate):** from capture to the start of haptic feedback **≤ 300 ms at the 95th percentile**. At about 1.2 m/s walking speed, 300 ms is about 36 cm of travel.
- **Thermal and battery:** continuous camera + GPU inference + ARCore will heat the phone and drain the battery fast. Expect throttling within tens of minutes. *Must be measured.* Mitigations: adaptive frame rate (lower when nothing is near), lower input resolution, pausing when the phone is stationary or pocketed.
- **Mounting (decided 2026-12-08): handheld for now; a chest mount will be bought later.** Development and early testing use the phone held at chest height. The app uses the IMU to detect when the phone is aimed badly (pointing at the floor or sky) and says "point the camera forward." Recordings for the formal evaluation (§13) should use the mount once it exists, so that sessions are comparable.
- **Audio output (decided 2026-12-08): no bone-conduction headphones.** Alerts play through the phone speaker or the user's own earphones. Because a phone speaker can be drowned out by traffic, **haptics are the guaranteed channel for HIGH and CRITICAL alerts**, and audio supplements them.

---

## 10. Offline vs. online breakdown

| Feature | Offline | Online required | If connectivity drops |
|---|---|---|---|
| Obstacle detection, tracking, corridor depth, risk engine | ✅ | — | Unaffected |
| Audio alerts (Android TTS with downloaded voices + earcons) and haptics | ✅ | — | Unaffected |
| "What's in front of me?" (from local detections) | ✅ | — | Unaffected |
| Speech commands (on-device recognizer, Android 12+/13+ where supported) | ✅ (device-dependent) | Fallback to cloud recognizer | Falls back to a fixed set of touch gestures |
| OCR: Latin and Devanagari scripts (ML Kit v2) | ✅ | — | Unaffected |
| OCR: **Tamil and other Indic scripts** | ❌ (not in ML Kit on-device, *to verify*) | Gemini/Cloud Vision | Spoken: "This script needs internet" |
| Nearby places, distances, walking routes | ❌ | Places / OSM | Spoken: "No connection" plus last known result if cached |
| Detailed scene description (VLM) | ❌ | Gemini API | Falls back to local detection summary |

---

## 11. Development roadmap

| Phase | Weeks (estimate) | Deliverable | Exit criteria (measured, not assumed) |
|---|---|---|---|
| **0a. Research + user interviews** | 2–3 | Literature review (15–25 papers), competitor matrix, **interviews with 5–8 visually impaired people** and 1–2 orientation & mobility (O&M) instructors, ethics approval plan | Ranked user problems documented; MVP class list confirmed by users |
| **0b. Feasibility spike** | 1–2 | Throwaway Android app: CameraX/ARCore + detector + ARCore depth logging on **your phone** | Measured FPS, latency, temperature after 20 min, battery % per 20 min |
| **1. Foundation** | 2 | Accessible app shell, onboarding, permissions, TTS, speech input, settings, foreground service | TalkBack walkthrough with a blind tester; every screen operable without sight |
| **2. Detection + tracking** | 2–3 | LiteRT detector, tracker, debug overlay, session recorder | mAP on held-out local images; on-device FPS |
| **3. Depth + spatial** | 2–3 | ARCore depth, geometry fallback, corridor model, left/centre/right | Distance error vs. **tape-measured** ground truth at 0.5/1/2/3/4 m |
| **4. Risk engine + alerts** | 3–4 | Engine, alert policy, audio/haptic design, replay harness | Alert metrics on the recorded scenario set (§13) |
| **5. Voice assistant** | 1–2 | Intent router, local "what's ahead", Gemini scene description | Command recognition accuracy on a scripted test set |
| **6. Nearby places** | 1 | Nearest-X query + distance (no turn-by-turn) | Correct for 20 known local locations |
| **7. OCR** | 1 | ML Kit OCR + Gemini fallback for unsupported scripts | Character accuracy on 30 photographed signs |
| **8. Evaluation + paper** | 3–4 | Controlled-environment study, write-up | Results reported, including failures |

Total: roughly 20–28 weeks of effort. **Solo, full scope (decided 2026-12-08):** all phases 0–8 are built as listed, in order. Phase 6 includes voice turn-by-turn walking directions. Expect the calendar time to run toward the upper end of the range or beyond, since one person does all of it. Week estimates will be revised once the submission deadline is known.

---

## 12. Major technical risks and safety limitations

| # | Risk | Severity | Mitigation |
|---|---|---|---|
| R1 | **Missed hazards** (false negatives): glass doors, thin poles, overhangs at head height, drop-offs and downward stairs, which are the most dangerous and the hardest to detect | **Critical** | Never claim coverage; onboarding states clearly what the app cannot detect; report miss rate per hazard type |
| R2 | **Alert fatigue** from false positives, leading users to ignore or uninstall the app | High | This is the research focus: hysteresis, persistence, corridor gating, cooldowns |
| R3 | **"Directional haptics" on a phone is not possible.** A phone has a single vibration motor, so it cannot vibrate "on the left" | Medium | Encode direction in **rhythm** (e.g. one pulse = left, two = right, continuous = centre) and in **stereo audio panning**; external wristbands are a future option |
| R4 | Camera direction: hand-held aiming is unreliable | High | Chest mount; detect bad pitch with the IMU and speak "point the camera forward" |
| R5 | Low light, rain, motion blur, lens smudges | High | Brightness and blur checks lower confidence and trigger a "vision degraded" announcement instead of silence |
| R6 | ARCore tracking loss (featureless walls, fast motion) — and a featureless wall is exactly the case we care about | High | Detect tracking state; fall back to geometry; announce reduced reliability |
| R7 | Thermal throttling stretches latency over a session | Medium | Adaptive frame rate; measure 95th-percentile latency over 30 min sessions, not 30 s |
| R8 | Alerts inaudible on a noisy street (phone speaker) or ambient sound blocked (earphones) | High | Haptics always fire for HIGH/CRITICAL; keep alerts short; onboarding advises one earbud |
| R9 | Navigation errors: GPS error of 5–15 m in cities, map data says nothing about accessibility | High | Turn-by-turn **is in scope** (decided 2026-12-08), with guardrails: distances spoken as approximate; no road-crossing instructions; "arriving near" rather than "you have arrived"; obstacle alerts always interrupt navigation speech |
| R10 | Privacy: continuous camera in public, cloud uploads | Medium | No frames leave the device unless the user asks for a cloud description; recordings are opt-in, local, and deleted by default |
| R11 | Ethics: human-participant testing with a vulnerable group | **Critical procedurally** | Institutional ethics approval **before** any user testing; sighted spotter during every mobility trial; controlled environments first |
| R12 | Wrong user population: the HOD's current work is with children with intellectual disabilities, which is a different population with different needs | Medium | Recruit through a blindness organisation or a school for the blind; confirm the target population with the HOD |

---

## 13. Proposed research contribution (realistic and measurable)

**Working title:** *"Reducing alert burden in smartphone-based obstacle warning for visually impaired pedestrians: a corridor-aware, temporally filtered alert policy evaluated with a record-and-replay benchmark."*

**Research question:** Compared with announcing every detection within N metres (the approach common in prior work), how much can a corridor-aware, temporally filtered policy reduce **false and redundant alerts per minute** while keeping **recall on hazards in the walking path** unchanged?

**Method:**
1. Record 30–50 short walking sessions (camera + IMU + ARCore depth) in **controlled, scripted scenarios**: wall approach, person crossing, chair in corridor, object beside the path (should not alert), doorway, stairs, low light. Recorded by sighted team members wearing a chest mount.
2. Annotate the ground truth: the moment each hazard enters the true walking path, and its tape-measured distance.
3. Replay every session offline through several policies:
   - **B0:** announce any detection ≤ 3 m (naive baseline, similar to prior work)
   - **B1:** B0 + cooldown/deduplication
   - **Ours:** corridor gating + persistence + closing-speed estimate + hysteresis + priority
   - **Ablations:** remove one component at a time
4. Report per policy: hazard recall, **false alerts per minute**, **median warning lead time** (seconds before contact), and latency from capture to haptic onset on-device. Give confidence intervals and report failures openly.
5. **Secondary study (after ethics approval):** a small supervised usability session with 5–10 visually impaired participants on an indoor course, using SUS and NASA-TLX questionnaires plus qualitative feedback, *with a sighted spotter and the participant's own mobility aid*.

**Why this is defensible:**
- It does not depend on beating Google at anything.
- It produces numbers whether the result is positive or negative.
- The replay harness and the annotated scenario set are themselves a reusable contribution.
- It tests safety logic **without putting blind participants at risk** during development.

**Optional secondary contribution:** distance accuracy of ARCore Depth vs. ground-plane geometry vs. scaled monocular depth (DA3-Small) on mid-range Android, measured against tape-measured ground truth at walking distances.

---

## 14. SDG alignment

- **SDG 10 – Reduced Inequalities, Target 10.2:** promote the social, economic and political inclusion of all, irrespective of disability. *Fit:* free, commodity-hardware mobility support lowers the cost barrier that dedicated devices (smart canes, LiDAR iPhones, paid interpreter services) create. Be precise about the claim: the project *contributes toward* independent mobility. It does not deliver it.
- **SDG 11 – Sustainable Cities and Communities, Target 11.2:** safe, accessible transport for all, with attention to persons with disabilities. *Fit:* the hardest part of using public transport for blind travellers is the walking segment (station entrances, platforms, crowded pavements). The obstacle module and the nearest-stop query address that segment.
- **Honest limit to state in any report:** a prototype tested in controlled environments shows feasibility. It does not show impact on an SDG target, and claims of SDG impact need deployment data we will not have.

---

## 15. Decisions that need your approval before development begins

| # | Decision | My recommendation | Why it matters |
|---|---|---|---|
| D1 | **Project focus:** alert engine as the research core, with scene description, maps and OCR as thin secondary features | ✅ Approve | Avoids competing head-on with Gemini Live |
| D2 | **Platform:** Native Android (Kotlin + Compose), no iOS | ✅ | See §6 |
| D3 | **Target phone(s):** ✅ **Decided 2026-12-08: OnePlus 11R** (Snapdragon 8+ Gen 1, Adreno 730 GPU, Hexagon NPU). **ARCore: confirmed certified 2026-12-08** (student reports "Google Play Services for AR" installed and fully updated). **Depth API support still unconfirmed**: needs `Session.isDepthModeSupported` on the device | Confirm ARCore on device first (step 1 of spike) | Decides ARCore Depth support, compute budget, feasibility |
| D4 | **Detector + license:** YOLO11n/26n under AGPL (project open-sourced) vs. YOLOX/MediaPipe (Apache) | YOLO + AGPL for academic work | Licensing is hard to change later |
| D5 | **Depth strategy:** ARCore primary + geometry fallback; monocular net as research comparison only | ✅ | See §8 |
| D6 | **Navigation scope:** ✅ **Decided 2026-12-08: full walking directions with voice turn-by-turn are in scope**, with the guardrails in R9. *(Superseded: an earlier recommendation of "nearest X + distance only")* | — | Safety and scope (R9) |
| D7 | **Cloud AI provider and billing:** ✅ **Payer decided 2026-12-08: the student pays and holds all keys.** Provider choice still pending | Gemini API + Google Places on the student's own Google Cloud account, with budget alerts and per-API daily quota caps. Use the Gemini *free* tier only for development with non-sensitive images: free-tier content may be used to improve Google's products. Switch to the paid tier before any participant testing. Places has per-SKU free monthly thresholds (since Mar 2025) that should cover a prototype | Cost and privacy of participant images |
| D8 | **Languages:** English only for the MVP, or English + Tamil/Hindi? | English first; one Indian language in Phase 5 | Affects TTS, STT and OCR choices |
| D9 | **Access to visually impaired participants** and an O&M instructor; who arranges this? Is the HOD's network the right population? | Must be resolved before Phase 1 | Requirements must come from real users (R12) |
| D10 | **Ethics committee approval** for user studies | Start the application in Phase 0 | Approval usually takes weeks |
| D11 | **Mounting and audio hardware:** ✅ **Decided 2026-12-08:** no bone-conduction headphones; handheld for now, chest mount bought later | Use the mount for the formal evaluation recordings | Consistent camera direction for comparable results |
| D12 | **Repo and documentation:** git + GitHub (public under AGPL?), project name kept as "VisionAid"? | Private until first release | Public/private and naming |
| D13 | **Team size and timeline:** ✅ **Solo (decided 2026-12-08).** Submission deadline still unknown | **Full scope kept (decided 2026-12-08)**: all phases 0–8, nothing cut. *(Superseded: an earlier recommendation to trim Phases 5–7)* | Timeline |

---

## Sources

- Google — Guided Vision in Gemini Live: https://blog.google/innovation-and-ai/products/gemini-app/guided-vision-gemini-live/
- Android Authority — Guided Vision launch: https://androidauthority.com/gemini-live-guided-vision-launch-3718122
- mixed-news — "not a white cane replacement": https://mixed-news.com/en/gemini-live-guided-vision-android-launch-aira
- Apple Support — Magnifier live descriptions / Detection Mode: https://support.apple.com/en-mn/guide/iphone/iph32deb9296/ios
- Macworld — People Detection: https://www.macworld.com/article/234975/how-to-use-people-detection-in-ios-14s-magnifier-app.html
- Google Lookout help: https://support.google.com/accessibility/android/answer/9031274
- 9to5Google — Lookout Find mode: https://9to5google.com/?p=372331
- arXiv 2611.00040 — Real-Time Obstacle Detection and Distance Estimation on Smartphones: https://arxiv.org/pdf/2611.00040
- arXiv 2504.20976 — Real-Time Assistive Navigation for the Visually Impaired: https://arxiv.org/html/2504.20976v2
- AAAI-SS 2025 — Smartphone CV for road crossing: https://ojs.aaai.org/index.php/AAAI-SS/article/view/36057
- Ultralytics — YOLO26: https://www.ultralytics.com/blog/ultralytics-yolo26-the-new-standard-for-edge-first-vision-ai
- YOLO26 benchmarking paper: https://arxiv.org/abs/2509.25164v1
- Depth Anything 3 paper: https://arxiv.org/pdf/2511.10647
- DA3-Small model card: https://huggingface.co/depth-anything/da3-small
- Qualcomm AI Hub — DA3: https://aihub.qualcomm.com/mobile/models/depth_anything_v3
- LiteRT community — DA3-Small: https://huggingface.co/litert-community/Depth-Anything-3-Small
