# Release readiness — Tarjomak 1.0.0 (stage 69)

## Evidence
- Tag: `v1.0.0` (commit tagged after stage 38, versionCode 2, versionName 1.0.0).
- Signed artifact: `tarjomak-offline-1.0.0-arm64.apk`, SHA-256 `e3a67da100d96499b3008f1b58e9aa57412e49f935197f0a0a37f613695133e1`, apksigner v2 verified, badging offline permission check passed.
- CI: docs/i18n/manifest/license/corpus/listing/post-release/research/a11y/bundle checks, Rust fmt/clippy/test (116 core tests), Android lint/unit + arm64 offline debug APK + merged-manifest audit + ≤45 MB size gate, Build (arm64 UniFFI native lib + bindings), Release RC workflow.
- Stages 00–69 implemented in order with pushed commits and green CI evidence recorded in `PROGRESS.md`.
- Docs: product/architecture/edge-cases/lessons; deepening docs 40–52; model manifests; privacy policies fa/ru/en; store listings fa/ru/en; support FAQ; corpus rubric; security/a11y/beta audits.

## Notes / known open gates (honest)
- Offline translation uses the deterministic phrase-table demo engine in UI flows; real MPL-2.0 Bergamot weights are NOT bundled/committed and remain a P0 v1.1 item. Model pack import/verify/sign/rollback plumbing is implemented and tested.
- Human adequacy review on the 126-case corpus (fa/ru native speakers) and physical-device macrobenchmark/weak-3GB/TalkBack passes are documented release gates not claimed executed in this environment.
- Russian/Cyrillic and Persian/Arabic image OCR and ru/fa MT directions remain gated/planned; text/clipboard paths work honestly labeled.
- No INTERNET permission, analytics, ads or trackers in the offline flavor; merged manifest audited in CI.

## Rollback plan
- Keep previous signed APK + SHA-256 checksums and previous pack version directories (`PackManager` retains previous versions; `rollback` restores).
- For a privacy/quality regression: disable affected direction/pack, keep original text prominent, publish hotfix per `docs/post-release-watch.md`, bump patch version, re-run CI + release workflow, publish new checksums; never rewrite old artifacts.

## Watch
- Monitor GitHub issues/store reviews with redacted diagnostics only; weekly checklist and hotfix protocol in `docs/post-release-watch.md`; v1.1 triage in `docs/roadmap-v1.1.md`.
