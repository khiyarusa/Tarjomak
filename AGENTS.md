# AGENTS.md — Tarjomak build rules

You are the building agent. Muse supervises and writes docs; you implement.

## Read first
`README.md`, `docs/00-product-vision.md`, `docs/01-requirements.md`, current stage in `docs/stages/`, relevant `.opencode/skills/*/SKILL.md`.

## Non-negotiables
- Offline flavor: **no INTERNET permission**, no analytics/ads/trackers, no cloud translation.
- Rust core for deterministic logic; Kotlin/Compose for Android UI/service/overlay.
- Persian RTL + English LTR for every user-visible string; Vazirmatn for Persian.
- Lively but calm UI; weak-phone performance budgets are release gates.
- Privacy: history off by default, temp files auto-deleted, logs never contain image/OCR text.
- Model files are never committed; use `models/manifest.json` + fetch/build scripts. Keep MPL-2.0 attribution.
- Thinking level: High. Work in small steps; do not overthink in circles — implement, test, push.

## Stage protocol
- Stages are small (00–39). Do them in order; never merge/skip/rush stages.
- A stage is done **only** with: pushed commit + green CI + evidence in `PROGRESS.md` (commit hash, CI result, tests). Your own claim is not evidence.
- Commit and push after each stage. If CI is red, fix CI before starting the next stage.
- Stop only on real blockers (missing secret/account, irreversible choice, direction change) and document the blocker with evidence.

## Quality gates
`cargo fmt --check`, `cargo clippy -D warnings`, `cargo test`, Android lint + unit tests, docs check, manifest audit (no INTERNET in offline flavor), APK size gate.

## Owner additions
- Main UI language Persian, plus complete Russian and English.
- Animations everywhere, varied per element, modern lively menu; never dry/dead/crowded.
- Heavy work on GitHub Actions; super optimized; think through all edge cases (`docs/22-edge-cases-probabilities.md`).
- Lessons from past projects (`docs/19-lessons-from-past-projects.md`) are enforceable rules.

## Deepening additions (2026-12-24)
- All languages via docs/41; quality via docs/42; online BYOK via docs/43.
- Stages 00–69, skills 28. Re-verify research claims officially at integration.
- Creator corner is discreet: only at the very end of About, small text: Amin · Telegram @mozrd. Nothing else.
