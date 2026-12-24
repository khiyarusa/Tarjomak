# Post-release watch and hotfix protocol (v1.0.0)

## Monitoring (privacy-preserving)
- No analytics/crash upload by design. Monitor GitHub issues, store reviews (fa/ru/en), and user reports with redacted diagnostics only.
- Never ask users for original screenshots containing private data; ask for redacted diagnostics or a synthetic reproduction.
- Triage labels: `bug`, `privacy`, `quality`, `device-oem`, `feature-request`, `docs`.
- Weekly watch checklist: open issues, red CI on main, `v1.0.x` tag registry, model pack attribution/license changes, store policy/permission changes.

## Hotfix protocol
1. Create `hotfix/v1.0.x` from the release tag and keep the fix minimal with a regression test.
2. Bump patch `versionName`/`versionCode` and add fa/ru/en entry to `CHANGELOG.md`.
3. Run full CI (docs, Rust fmt/clippy/test, Android lint/unit, merged-manifest privacy audit, APK size gate).
4. Build/verify signed artifact with `release.yml`; archive checksum and run evidence in `PROGRESS.md`.
5. Publish direct APK checksums and store update; tag `vX.Y.Z`; never rewrite release artifacts silently.

## Rollback
- Previous signed APK and model pack versions remain available for rollback; packs keep previous version directories.
- If a bad translation or privacy regression is reported, disable the affected direction/pack in settings, keep original available, and publish a hotfix with updated manifest/evidence.

## v1.1 roadmap triage
See `docs/roadmap-v1.1.md`; candidates pass through the same staged protocol (stage file, tests, green CI, PROGRESS evidence).
