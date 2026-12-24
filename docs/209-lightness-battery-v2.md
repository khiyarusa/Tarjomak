# Lightness, battery and weak-phone performance (stage 76)

> Measured gate + deterministic policy model. Physical-device lab items remain explicit waivers
> listed at the bottom; nothing below claims a device measurement that CI cannot perform.

## CI-enforced budgets
| Metric | Stage-70 baseline | Stage-76 implementation | Gate |
|---|---|---|---|
| Offline debug APK (arm64) | 30.14 MB (31,599,933 bytes) | **30.34 MB** (`app-offline-arm64-v8a-debug.apk`, +0.68%, CI run 51535292704) | ≤45 MB and ≤+15% growth (`tools/perf_gate.py`) |
| Offline network | 0 bytes; no INTERNET permission | merged-manifest audit each CI run | fail on any forbidden permission |
| Rust + Kotlin tests | 116 Rust / 89 Kotlin | all previous tests + new performance/soak policy tests | no regression |
| Visual snapshots | 180 SVG | 252 SVG (21 screens × 3 locales × 2 themes × 2 font scales) | artifact uploaded each run |
| Watcher mechanism | MediaStore ContentObserver + 350 ms debounce + 20 s cap | unchanged + light-mode power budget in `WatcherPowerPolicy` | zero polling loops, zero wakelocks |
| Simulated hour (policy model) | — | 3,600 events → ≤180 suggestions, 0 polling loops, 0 wakelocks, modeled drain 0.05%/h vs 0.5%/h budget (not hardware) | `perf_gate.py` self-test |
| Soak simulation (policy model) | — | 120 cycles, bounded cache ≤64 entries, 0 retained full images, no leak | `perf_gate.py` self-test |

## Startup
- No model load at launch: `MlKitLatinEngine` keeps its recognizer behind a lazy delegate and closes it when Home leaves composition.
- Pack scanning, history decode and glossary load happen on their screens, not before first frame.
- `StartupPolicy` encodes cold-start budget (1.2 s normal / 2.5 s low-RAM) and lazy flags; tested in `PerformancePolicyTest`.
- Baseline profile expanded with core UI/suggestion classes; `androidx.profileinstaller` remains the only startup dependency.

## Memory and low-RAM / Android Go
- Bounds-first decode (`ImageImporter`, `ImageBoundsPolicy`): 12k edge / 64 MP caps, power-of-two sampling, 2560 normal / 2048 constrained long edge from `DevicePerformance`.
- `PerformanceProfile` now includes `lowRamDevice` (from `ActivityManager.isLowRamDevice`); low-RAM forces light mode (no ambient animation, 2048 OCR edge, 2 parallel jobs, single cache budget).
- `MainActivity.onTrimMemory` / `onLowMemory` call `RuntimeMemory.onTrim`: background/moderate/running-low/complete clear the bounded translation LRU cache; only caches, never user history/glossary/drafts.
- `RuntimeMemory` trim policy and counts are unit-tested; image lists use Compose decode bounds, export cache is capped to last two files.

## Battery and background discipline
- Screenshot watcher only registers a MediaStore ContentObserver (no polling loop), debounces 350 ms, ignores own exports/app foreground, enforces 20 s suggestion cap, quiet hours, pause-today and DND/focus suppression; no wakelocks.
- Foreground service exists only while suggestions are explicitly enabled and its notification explains why; service stops on Never/toggle off.
- Battery-saver/thermal/low-RAM enters light mode: Compose ambient motion disabled (`LocalLightMode`/`LocalReducedMotion`), bubble reduced-motion path used, suggestions still function.
- `BackgroundWorkPolicy` records WorkManager constraints for future network maintenance: pack download/repair require network + unmetered unless user consents to metered + battery-not-low; temp cleanup is charging-only and local. No background network job currently runs in the offline build.
- `OfflineNetworkPolicy` allows external provider calls only when not offline build, explicit user confirmation and provider configured. Offline manifest has INTERNET/ACCESS_NETWORK_STATE/WIFI/AD_ID removed and CI fails if any reappear.

## APK / AAB size
- Gradle: per-ABI split arm64-v8a (`splits.abi`, single ABI), AAB `bundle.abi.enableSplit = true`.
- Release enables R8 minify + resource shrinking; debug CI build remains measurable baseline artifact.
- `tools/check_apk_size.py` (≤45 MB) and `tools/perf_gate.py` (≤45 MB and ≤+15% vs stage-70 baseline) run in the Android CI job; report uploaded as `perf-stage76`.

## Rendering
- No blur/glass rendering paths; surfaces are solid tonal layers, lowering overdraw on weak GPUs.
- All ambient animation (shimmer) is conditional on reduced-motion; light mode disables it automatically.
- Reader images render with bounds-limited bitmaps; overlay cards use lightweight `Surface` + `Text`, no full-screen bitmap copies except explicit export.
- Visual snapshot job renders deterministic 240 SVG artifacts per run for fa/ru/en × light/dark × font scale.

## Thermal / long-session
- `perf_gate.py` deterministic soak model (120 cycles) enforces bounded cache and no retained full images; policy/test coverage blocks unbounded cache growth.
- Physical emulator/device frame-memory curves, cold-start p50/p95, GPU jank/overdraw and hardware battery drain are **explicit waivers**: CI has no physical 2–3 GB phone/battery hardware. They remain listed in `perf-stage76.json` and the release device-lab gate.

## Honest limits
- Performance numbers in this stage are CI artifact size + deterministic policy simulations, not claims of flagship or weak-phone real-world measurements.
- Release shrinkage is configured here; signed release generation and checksum/badging are verified in stage 79 (Release 2.0.0).
