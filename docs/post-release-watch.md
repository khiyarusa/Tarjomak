# Post-release watch and hotfix protocol (v2.0.0)

## Monitoring (privacy-preserving)
- No analytics/crash upload by design. Monitor GitHub issues, store reviews (fa/ru/en), and user reports with redacted diagnostics only (Privacy center → copy redacted diagnostics).
- Never ask users for original screenshots containing private data; ask for redacted diagnostics or a synthetic reproduction.
- Triage labels: `bug`, `privacy`, `quality`, `device-oem`, `accessibility`, `feature-request`, `docs`.
- Weekly watch checklist (first 4 weeks after 2.0.0): open issues, red CI on `main`, `v2.0.x` tags/GitHub Releases, emulator matrix failures, visual golden drift, APK size/perf gate regressions, pack attribution/license changes, store policy/permission changes, Play data-safety/privacy URL consistency.
- Existing v1.0.0 and v2.0.0 signed artifacts + SHA-256 sums stay archived; never rewrite release artifacts silently.

## Hotfix protocol
1. Create `hotfix/v2.0.x` from tag `v2.0.0` and keep the fix minimal with a regression test (bug fix fails before/passes after) and trilingual strings if UI changes.
2. Bump patch `versionName` (2.0.1) / `versionCode` (4), update `tools/verify_rc.py` expectations and add fa/ru/en entry to `CHANGELOG.md`.
3. Run full CI (docs/manifest/i18n/license/corpus/static-quality/a11y/contrast/benchmarks/visual golden, Rust fmt/clippy/test, Android lint/unit/APK size, Device/API Matrix for UI/runtime changes).
4. Run `release.yml` by pushing tag `v2.0.1`; verify APK/AAB signatures, badging versionCode/versionName, offline permissions, R8 mapping, checksums and GitHub Release assets; record evidence in `PROGRESS.md`.
5. Publish direct APK checksums and store update; never rewrite existing release artifacts.

## Rollback
- Previous signed APK/AAB and model pack versions remain available for rollback; packs retain previous version directories.
- If a bad translation, OCR or privacy regression is reported: disable the affected direction/pack/online path, keep original text available, remove the affected store listing claim if needed, and publish a hotfix with updated manifest/evidence.
- If an online BYOK provider key/transport issue appears: users remove key in Settings → Online providers (Keystore-encrypted key removed); offline build remains unaffected and continues to declare no INTERNET permission.

## Trigger examples for 2.0.1 hotfix
- Any crash/ANR on supported API 26–35 or on low-RAM devices in core screenshot→OCR→translate→copy flow.
- Any report of text/image leaving device in offline build, forbidden permission appearing in merged manifest, or analytics/tracker SDK inclusion.
- Regression in fa/ru/en string parity, corrupted RTL/bidi block rendering, or accessibility blocking primary flow.
- Visual golden change without approved review reason; size/perf budget failure; or security/dependency advisory in shipped dependency.

## v2.1 / later triage
Candidates (real MPL-2.0 Bergamot pack bundling after license/quality verification, Persian/Cyrillic image OCR activation after device metrics, human corpus adequacy study, physical-device macrobenchmark/TalkBack battery pass, real human beginner study, physical store screenshots) go through the staged protocol (stage contract, tests, green CI, PROGRESS evidence) and are not claimed done in 2.0.0.
