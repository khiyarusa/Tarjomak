# Zero-knowledge beginner acceptance (v2, stage 79)

## Method
- Scripted acceptance per locale **fa (primary), ru, en**: `tools/beginner_acceptance.py` verifies every localized string needed for each scenario exists, required automated flow/regression tests exist, and CI emulator captures show first-run onboarding UI in all three locales.
- Automated flows: `FirstSuccessFlowTest` (onboarding → pick image → OCR → translation → result → copy), `VerificationFlowsTest` (history/glossary CRUD/undo/export, image bounds, TalkBack flow), `PackManagerTest` (install/rollback/verify), `HistoryStoreTest`, `SuggestionPolicyTest` (accept/dismiss/pause/never/DND), `SettingsSearchTest`.
- Emulator CI matrix (`matrix.yml`) installs the offline debug APK, initializes each locale like the Settings picker (fa/ru) and captures the first-run onboarding screen, verifying MainActivity resumes and no FATAL exception occurs.

## Results per locale
| Scenario | fa (primary) | ru | en | Evidence |
|---|---|---|---|---|
| First screenshot translation (onboarding→pick→OCR→translate→copy/share) | PASS scripted | PASS scripted | PASS scripted | FirstSuccessFlowTest, VerificationFlowsTest, localized strings, matrix first-run onboarding screenshots |
| Installing a pack (Settings → Models & packs → import → verify/rollback) | PASS scripted | PASS scripted | PASS scripted | PackManagerTest + localized pack strings/help article; real signed packs not bundled (honest label) |
| Finding history (opt-in → search → favorites → export/prune/undo) | PASS scripted | PASS scripted | PASS scripted | HistoryStoreTest + localized strings; history off by default |
| Turning suggestions off (Settings/Enabled bubble → Never/Pause) | PASS scripted | PASS scripted | PASS scripted | SuggestionPolicyTest + bubble Never target 48dp + localized strings |

## Issues found and fixed during acceptance/hardening
- Android 15 edge-to-edge: onboarding primary button overlapped the system navigation bar in emulator screenshot → fixed globally with `safeDrawingPadding()` root background wrapper in `TarjomakApp`; re-run matrix screenshot verified the primary button clears the navigation bar.
- Emulator locale switch initially captured English for all locales → test harness now seeds the same `ui_language` preference the Settings picker writes (debug APK `run-as`) and `store_assets.py` rejects identical locale captures; fa/ru/en hashes distinct.
- History undo test initially captured favorite state before toggle → fixed test snapshot; favorite restoration now covered.
- Visual golden diff gate requires explicit approval reason for the 2.0.0 About version string; approved and recorded.

## Honest limits / explicitly accepted gates
- Human unaided usability timing sessions with real zero-knowledge beginners in fa/ru/en were **not executed** in this environment (no human participants/physical devices). The scripted acceptance and emulator captures above are automated evidence, not a claim of human study completion. This is explicitly accepted as a post-release research/devices gate (`docs/post-release-watch.md`).
- Real MPL-2.0 Bergamot model pack installation quality, physical weak-phone battery/frame curves, physical TalkBack pass and human corpus adequacy review remain documented release-lab gates and are not claimed executed here.
