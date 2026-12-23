# Heavy Work on GitHub Actions

> کار سنگین روی GitHub Actions؛ سرور ضعیف فقط هماهنگ می‌کند.

## Principle
The build server (2 GB RAM class) never compiles Bergamot, never builds all ABIs, never runs emulator suites. GitHub Actions does heavy work; the agent pushes and reads CI results.

## Workflows
| Workflow | Trigger | Jobs |
|---|---|---|
| `ci.yml` | push/PR | docs-check, i18n-check, rust fmt/clippy/test, android lint+unit, manifest audit |
| `build.yml` | push to main / manual | cargo-ndk all ABIs, Bergamot native build (cached), assemble offline APKs per ABI + AAB, size report, checksums |
| `corpus.yml` | nightly/manual | OCR/MT golden corpus regression, quality report artifact |
| `visual.yml` | PR touching UI | Compose screenshot tests fa/ru/en RTL/LTR, animation mid-frame captures |
| `release.yml` | tag | Signed release (owner secrets), packs manifest, fa/ru/en notes, artifacts |

## Caching & cost
Cache Gradle, cargo registry/target, NDK, Bergamot build keyed by pinned commit. Matrix only where needed (ABI). Concurrency cancel-in-progress for PRs. Artifacts retained 14 days (release: permanent).

## Agent rules
- Push early, let CI compile; do not run full native builds locally on weak server.
- Read failed logs (`gh run view --log-failed`) and fix root cause; never re-run blindly more than once.
- CI red = stop, fix, then continue stages.
