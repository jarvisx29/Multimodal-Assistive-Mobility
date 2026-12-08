# Research Notes

Full Phase 0 analysis (competitors, sources, risks): [docs/PHASE0_PROJECT_ANALYSIS.md](docs/PHASE0_PROJECT_ANALYSIS.md).

## Positioning (summary)
- Scene description is solved by others (Gemini Live Guided Vision, Oct 2026; Be My AI; Lookout). Not our contribution.
- Close prior work: arXiv 2611.00040 (Android, YOLOv8 + ARCore distance, speech/vibration), arXiv 2504.20976 (monocular depth, 15 BLV participants), AAAI-SS 2025 (YOLOv11 + MiDaS road crossing).
- Apple Magnifier Detection Mode gives people/door distance but needs LiDAR; Google and Apple both disclaim mobility use.

## Research question
Compared with announcing every detection within N metres, how much can a corridor-aware, temporally filtered alert policy reduce **false and redundant alerts per minute** while keeping **hazard recall** unchanged? Evaluated on recorded walking sessions replayed through each policy (§13 of the analysis).

## Open questions (to resolve with evidence)
- [x] ARCore certified on the OnePlus 11R (2026-12-08: Play Services for AR installed and updated, reported by student)
- [ ] ARCore **Depth API** support on the 11R: `Session.isDepthModeSupported(AUTOMATIC)` test (spike)
- [ ] ARCore camera sharing: can the detector read ARCore CPU frames at a usable rate?
- [ ] NNAPI deprecation status and the best LiteRT accelerator for Snapdragon 8+ Gen 1 (GPU vs QNN)
- [ ] ML Kit on-device OCR script coverage (Tamil?)
- [ ] Public datasets for doors, stairs, poles, auto-rickshaws
- [ ] Do prior papers report alert-level metrics? (confirms or kills the gap claim)

## Literature log
| Ref | Year | What they did | Metrics reported | Relevance |
|---|---|---|---|---|
| arXiv 2611.00040 | 2026 | Android YOLOv8 (18 classes) + ARCore/focal-length distance | to read | Closest baseline |
| arXiv 2504.20976 | 2025 | Monocular depth free-path finding, 15 BLV users | usability % | Depth + user study design |
| AAAI-SS 2025 (36057) | 2025 | YOLOv11 + MiDaS road crossing | detection, depth | Pipeline comparison |
