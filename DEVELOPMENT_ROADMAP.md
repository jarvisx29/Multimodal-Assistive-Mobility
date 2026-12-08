# Development Roadmap

**Hard deadline: end of February 2027.**
**Team:** solo, with full scope from the master prompt (all modules A–H). Device: OnePlus 11R.

The Phase 0 estimate for this scope was 20–28 weeks; we have ~12. The plan only works if each phase is tested on the phone as soon as it lands. Phases are still completed in order, as the prompt requires.

| Week | Dates | Phase | Deliverable | Exit check (measured on the 11R) |
|---|---|---|---|---|
| 1 | Dec 8–14 | **1 Foundation** | Accessible app shell, onboarding, permissions, camera preview, TTS, voice commands, settings | TESTING.md §Phase 1 on-device checklist passes |
| 1–2 | Dec 8–21 | 0b Spike (parallel) | ARCore Depth availability on the 11R; detector FPS benchmark | Yes/no on depth; FPS numbers |
| 2–3 | Dec 15–28 | **2 Detection** | LiteRT YOLO, bounding-box overlay, confidence, tracking | FPS, latency; detections on test scenes |
| 4–5 | Dec 29–Jan 11 | **3 Depth & spatial** | ARCore depth / ground-plane fallback, L/C/R, corridor | Distance error vs tape measure at 0.5–4 m |
| 6–7 | Jan 12–25 | **4 Risk engine** | Risk levels, alert policy, audio + haptic, recorder/replay | Alert metrics on scripted scenarios |
| 8 | Jan 26–Feb 1 | **5 Voice assistant** | Intent routing, "what's ahead", Gemini scene description | Command accuracy on scripted set |
| 9 | Feb 2–8 | **6 Navigation** | GPS, nearby places, walking route, voice turn-by-turn | 20 known locations; route walked once |
| 10 | Feb 9–15 | **7 OCR** | Signs, labels, bus numbers | Accuracy on 30 photographed signs |
| 11–12 | Feb 16–28 | **8 Evaluation** | Controlled tests, write-up | Results in TESTING.md, limitations documented |

**In parallel (student):** contact a blindness organisation for interviews (D9); start the ethics application (D10).

**If we slip:** the schedule protects Phases 1–4 + 8 (the safety core and its evaluation). Phases 5–7 keep full functionality but get less polish. Nothing is silently dropped; any cut is agreed explicitly.
