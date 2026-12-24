# Tarjomak v2 baseline report (stage 70)

> Frozen baseline for stages 71–79 on top of verified stages 00–69. Repo stats are deterministic; APK size is measured on GitHub Actions in the stage-70 CI run (`v2-baseline` artifact).

## Repo baseline (pre-v2)
- Kotlin: 66 files, ~8,911 LOC, 89 `@Test` annotations (unit/JVM).
- Rust core: 35 files, ~7,034 LOC, 116 tests (`cargo test` workspace).
- Strings: 290 keys × fa/ru/en (100% parity at v1 end).
- Gradle version catalog: 19 library entries.
- Offline merged manifest: no INTERNET/ACCESS_NETWORK_STATE/WIFI/AD_ID (explicit `tools:node="remove"` for ML Kit transitive permissions); active permissions: FGS/dataSync, POST_NOTIFICATIONS, READ_MEDIA_IMAGES, READ_MEDIA_VISUAL_USER_SELECTED, READ_EXTERNAL_STORAGE (≤32), SYSTEM_ALERT_WINDOW.
- Components: MainActivity, ScreenshotWatchService (dataSync FGS), SuggestionActionReceiver, TarjomakTileService, TarjomakWidgetProvider, FileProvider.
- v1 Release artifact: `tarjomak-offline-1.0.0-arm64.apk`, SHA-256 `e3a67da100d96499b3008f1b58e9aa57412e49f935197f0a0a37f613695133e1` (v1 release run 51487961724).
- Stage-70 CI-measured offline debug APK arm64: **30.14 MB** (31,599,933 bytes, SHA-256 `44fa08569f9efbc00261dd72c20152aa0b1aabed61c9da71403aae53cfb8e954`) — CI run 51523955395, artifact `v2-baseline`; visual snapshots artifact `visual-snapshots` (180 SVG snapshots).

## Inventory: keep / simplify / hide-behind-advanced / delete
| Surface | Decision | Reason |
|---|---|---|
| Home primary screenshot/import/text flow | keep | Core job-to-be-done, one primary action |
| Home paste text button | keep (secondary) | Explicit clipboard access; zero-permission path |
| Home batch button | hide-behind-advanced (move to Settings → Advanced) | Keeps Home uncluttered; feature stays reachable |
| Home snackbar/placeholder dead code | delete | Removed dead placeholder path in stage 70 |
| Onboarding 3 cards | keep | Offline promise / suggestion opt-in / sample |
| Result overlay/compare/text-list/edit/undo | keep | Core reader experience; rebuild on DS2 stage 71/75 |
| Crop/region flow | keep (appears after image ready) | Power feature without crowding Home |
| History opt-in/search/favorites/delete-all/lock | keep | Privacy-first defaults; deepen stage 75 |
| Glossary CRUD/import/export | keep | Quality lever; deepen stage 75 |
| Settings sections + privacy dashboard + language picker | keep, deepen | Progressive disclosure in stage 75 |
| QS tile, shortcuts, widget | keep | Low-cost entry points |
| Screenshot watcher service + bubble + notification fallback | keep | Core opt-in suggestion UX; tighten stage 72 |
| Pack import/verify/rollback + PackManager | keep | Offline-first pack management; v2 stage 74/60 |
| Phrase-table demo translation engine | keep honestly labeled until real packs | No fake quality claim; real Bergamot weights remain P0 v1.1 |
| `material-icons-extended` | keep with justification | Used across screens; revisit shrink in stage 76 size pass |
| `androidx.profileinstaller` | keep | Baseline profile support, low-overhead |
| `org.json` test-only | keep | Test JSON parsing only, not shipped |
| `v2 visual snapshots` | add (CI artifact) | Deterministic design-token/localization snapshots; device screenshots remain device-lab gate |

## Dependency audit
- AndroidX core/lifecycle/activity/compose/material3/animation/exifinterface: Apache-2.0, active and used.
- ML Kit text-recognition bundled: ML Kit terms; transitive network permissions removed in offline manifest.
- `material-icons-extended`: large but currently referenced by screens; stage 76 checks APK size gate ≤45 MB debug arm64 (current CI gate).
- Test-only: JUnit 4.13.2 (EPL-1.0), org.json (public domain).
- Rust: uniffi MPL-2.0, serde/serde_json MIT/Apache, regex MIT/Apache, sha2 MIT/Apache, unicode-normalization MIT/Apache, aho-corasick MIT/Apache, proptest MIT/Apache, ed25519-dalek BSD-3/Apache; audited by `tools/license_audit.py`.
- No analytics/ads/trackers; no model weights committed.

## Budgets frozen for stages 71–79 (measured/waived honestly)
| Metric | Baseline / budget |
|---|---|
| Offline debug APK arm64 | ≤45 MB gate (actual stage-70 CI number recorded in PROGRESS) |
| Cold start | ≤1.2 s p50 mid / ≤2.5 s weak (device-lab gate; CI cannot emulate real device) |
| Screenshot→suggestion | ≤1.5 s p50 (watcher debounce 350 ms + cap; device-lab gate) |
| OCR+translation typical chat | ≤8 s p95 weak (device-lab gate; core/pipeline tests run in CI) |
| Idle RAM / peak OCR | ≤450 MB peak weak (device-lab gate; policy/tests in CI) |
| Offline network bytes | 0 (manifest merged audit enforced each CI run) |
| Watcher/bubble simulated-hour battery | budget <0.5%/day lab; simulated policy test only in CI until device lab |
| Frame jank | 60fps target low-tier; Compose animation tests/screenshots in CI, device profile pending |

## Screenshot-suggestion end-to-end audit (friction points to fix in stage 72)
1. Service observer → classifier → OwnExportRegistry/dedupe → policy (20 s cap, quiet hours, own-app foreground, DND missing) → bubble/notification.
2. Bubble tap opens MainActivity with `ACTION_SEND` image URI; Home decodes, OCRs, translates progressively, exposes result overlay.
3. Friction: DND/focus not checked yet; no visible auto-dismiss progress ring; "never" only via global settings; cancel during OCR not exposed; suggest reducing Home secondary clutter (done batch move).
4. Privacy: watcher opt-in only, full-access explanation, no background clipboard polling, logs redacted.

## Stage-76 performance dashboard update
- CI-measured offline debug APK arm64: **30.34 MB** (`app-offline-arm64-v8a-debug.apk`, 31,813,705 bytes, SHA-256 `0a9f12eaa10c75bef56dce2cc2329e14ceccc5370ccd4978ff9f21fce4bcf0b3`) vs stage-70 baseline **30.14 MB** (+0.68%) — within 45 MB and +15% regression gates; artifact `perf-stage76`, CI run `51535292704`.
- Policy model: 3,600 watcher events/hour → ≤180 suggestions, 0 polling loops, 0 wakelocks; 120-cycle soak keeps cache ≤64 entries with no retained full images; low-RAM/Android Go enters light mode (no ambient animation, 2048 OCR edge, 2 parallel jobs); trim levels clear caches only.
- Visual snapshots: 252 SVG artifacts (21 screens) uploaded as `visual-snapshots`.
- Detailed checklist/waivers: `docs/209-lightness-battery-v2.md`.

## v2 target budgets
Later stages must meet or explicitly waive with numbers: APK ≤45 MB (gate enforced), no offline network, no regression in 116 Rust + 89 Kotlin tests, fa/ru/en 100% string parity, visual snapshot artifact generated for every stage.

## Final v2 dashboard (Release 2.0.0, stage 79)
| Metric | Stage-70 baseline | Final 2.0.0 | Gate / note |
|---|---|---|---|
| Offline debug arm64 APK (CI) | 30.14 MB (31,599,933 B) | **30.36 MB** (+0.74%) | ≤45 MB, ≤+15% growth (`perf_gate.py`) |
| Signed offline release arm64 APK (R8+shrink) | — (v1 release prior) | **14.21 MB** (14,898,473 B), SHA-256 `427db731...` | GitHub Release `v2.0.0`, run 51547595821 |
| Signed offline AAB | — | **21.96 MB** (23,027,150 B), SHA-256 `925aa5d5...` | attached to GitHub Release, jarsigner verified |
| Kotlin source / tests | 66 files / 8,911 LOC / 89 tests | **82 files / 11,490 LOC / 115 tests** | Android lint+unit+assemble green |
| Rust core / tests | 35 files / 7,034 LOC / 116 tests | **36 files / 7,234 LOC / 119 tests** | fmt/clippy/test + native arm64 build green |
| Strings fa/ru/en | 290 × 3 | **409 × 3** | parity + localized formatting/a11y |
| Visual golden snapshots | 180 SVG | **504 SVG** (21 screens × 3 locales × 2 themes × 4 font scales) | golden diff gate; artifact `visual-snapshots` |
| Device/API emulator matrix | none | API 26 low-RAM 2 GB en + API 35 en/fa/ru all green | run 51547593860, first-run screenshots + store-assets |
| Offline network permissions | none | none (INTERNET/ACCESS_NETWORK_STATE/WIFI/AD_ID removed) | merged-manifest audit + release badging |
| Contrast pairs | — | 48 palette pairs, 0 WCAG AA failures | `tools/contrast_audit.py` |
| Benchmark fixtures | — | OCR CER/WER 0, translation char-F1/token/numeric 1.0, 126 corpus cases | artifact `benchmark-report` |

Physical-device lab gates remain explicit waivers (weak-phone battery/frame curves, physical TalkBack pass, human adequacy corpus review, physical store screenshots, human beginner timing); see `docs/release-readiness.md` and `docs/212-beginner-acceptance-v2.md`.
