# Stage 00 — Repo, CI and docs skeleton

> مرحله کوچک و مستقل؛ فقط با کامیت پوش‌شده + CI سبز + شواهد در PROGRESS تمام می‌شود.

## Scope
Gradle+Rust workspace skeletons, docs-check, manifest-audit placeholder, PROGRESS protocol.

## Tasks
- Read `AGENTS.md`, this stage, and linked docs before coding.
- Implement only this stage scope; no drive-by refactors.
- Add/adjust unit tests (Rust and/or Kotlin) and UI tests where user-visible.
- Update fa+en strings for every new user-visible text; check RTL and LTR.
- Record evidence in `PROGRESS.md`: commit, CI run, tests, screenshots/artifacts where relevant.

## Acceptance criteria
- [ ] Feature works in airplane mode (offline flavor) unless stage explicitly says otherwise.
- [ ] Permission-denied and error paths show human fa/en messages with a fix action.
- [ ] No new INTERNET permission, analytics, or tracker dependency.
- [ ] Performance budgets in `docs/11-performance-budgets.md` not regressed (measure if touched).
- [ ] `cargo fmt/clippy/test` and Android lint/unit tests green in CI.
- [ ] PROGRESS.md updated with evidence; stage marked done only after push + green CI.

## Risks / edge cases
- Weak-device memory and process death; OEM background killing; partial photo access; dark-mode and tiny-font screenshots; mixed bidi text with numbers/URLs; model pack missing/corrupt.
- If blocked by a real external dependency, document the blocker with evidence and stop; never fake completion.

## Owner additions (apply to every stage)
- UI languages: **Persian primary (RTL) + Russian + English**, complete strings, no missing translations.
- Animations everywhere with varied per-element expression per `docs/17-animation-interaction.md`; reduced-motion respected.
- Modern lively menu/UI per `docs/18-modern-menu-navigation.md`; never dry/dead/old, never crowded.
- Heavy builds/tests on **GitHub Actions** per `docs/20-github-actions-heavy-work.md`; weak server only coordinates.
- Super optimized per `docs/21-optimization-deep.md`; budgets are gates.
- Lessons in `docs/19-lessons-from-past-projects.md` are rules; edge cases in `docs/22-edge-cases-probabilities.md` must be considered.
