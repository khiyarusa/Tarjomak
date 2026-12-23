# Auto-continue protocol — Tarjomak v2 (stages 70-79)

> For the building agent on app-01 (OpenCode tunnel session, High thinking) and for the
> supervising watch. Read with `docs/200-v2-mega-plan.md` and `prompts/master-prompt-v2.md`.

## Non-negotiable rules (every stage)
- The building agent codes; Muse only writes documentation, gives orders, and supervises.
- Thinking level: **High** for the whole v2 run. Small steps, short reasoning per step, no silent multi-hour thinking.
- Heavy work runs on **GitHub Actions**, never as a long local build on app-01: full Android builds,
  Rust cross-compiles, native Bergamot/OCR builds, screenshot rendering, benchmark corpora, APK/AAB
  packaging, lint, and release artifact production all belong in CI. The local machine only edits,
  runs fast targeted checks, commits, and pushes.
- A stage is done **only** with: (1) a pushed implementation commit on `main`, (2) green CI on that
  exact commit, and (3) an evidence row in `PROGRESS.md` naming commit, CI run, tests, and artifacts.
  The agent's own claim, a local pass, or a screenshot alone never counts.
- Never disturb, delete, or rewrite history of stages 00-69 work. v2 builds on top of the verified
  00-69 result; if 00-69 evidence is incomplete, finish/verify that first and record the gap honestly.
- Persian is the primary language; Russian and English are complete first-class locales, not partial
  translations. Every new string ships in fa + ru + en in the same commit or the stage is not done.
- Creator credit is discreet: `Amin · Telegram @mozrd` at the very end of About only. Nowhere else:
  not on Home, not in onboarding, not in the overlay, not in notifications, not in store screenshots
  as a headline.
- No inflated numbers, no stub screens presented as finished, no fake quality claims. If a language,
  OCR script, or model pack is not measured, the UI says so plainly and the docs record it as such.
- Offline-first promise stays honest: core screenshot -> OCR -> translation works with airplane mode
  on for installed packs; online providers are optional, opt-in, BYOK where applicable, and clearly
  labelled before any text leaves the device.
- Privacy: screenshots and recognized text never leave the device except through an explicit,
  user-visible online translation action. No analytics SDKs, no ad SDKs, no silent uploads, no
  crash reporter that sends image or text content.
- Weak phones are the reference device, not the flagship: 2-3 GB RAM, slow eMMC, 720p, Android Go
  class hardware must stay smooth, cool, and battery-friendly (budgets in the mega plan).
- Every button, chip, toggle, card, and list row gets a deliberate micro-interaction (press, state
  change, success, error) that is lively but interruptible, respects reduced-motion, and never blocks
  input. Animation is communication, not decoration that delays the user.
- Spacious and uncluttered beats dense and clever: one primary action per screen, generous padding,
  advanced power hidden behind progressive disclosure until the moment it is needed.

## When v2 starts
- Only after stages 00-69 are verified complete: every stage pushed, CI green on HEAD,
  PROGRESS.md evidence complete. If anything is unverified, finish/verify it first.
- Merge the `next-mega-update-docs` branch docs into `main`, push, confirm CI green on the merge.
- Start/continue the agent session on app-01 at High thinking with `prompts/master-prompt-v2.md`.
- Keep the 15-minute watch running for the whole v2; remove it only after v2 is verified complete.

## Loop (repeat until stage 79 verified)
1. Read the current stage file fully. Work its checklist in small steps, short reasoning.
2. Commit and push frequently; keep CI green; fix red CI before any new feature work.
3. Heavy builds/tests/screenshots/benchmarks run on GitHub Actions, not locally on app-01.
4. Verify the pushed SHA and the green CI run on that exact SHA. Never trust a local pass or
   the agent's own claim.
5. Write the PROGRESS.md evidence row (stage, SHA, CI run, tests, artifacts, numbers), push it.
6. Only then move to the next stage. Do not skip, reorder, or parallelize stages.
7. Notify the owner in concise Persian only on: verified completion of v2/release, a problem
   that was fixed, or an unfixable blocker. Otherwise stay silent.

## Stuck / dead / idle handling
- If the session is dead, idle, or stuck thinking >20 minutes, or CI is red and not being fixed:
  intervene in the same watch run — interrupt, give a short anti-overthinking prompt (small steps,
  skip the bug it is circling, commit what works), restart/continue at High, verify it is working.
- Check the session/server itself, not GitHub alone. GitHub only shows which stage is done.
- If `gh` auth/push is broken, fix and prove a push before continuing implementation.
- Tunnel unreachable: retry next watch, notify owner in Persian if it persists across checks.

## Stop conditions (only these)
- Real blocker needing a secret/account/owner decision (signing keys, store accounts, provider keys).
- Irreversible choice (deleting user data formats, dropping a locale/pair, licence conflict).
- Verified completion of stage 79 + Release 2.0.0.
Everything else: decide logically, document the decision, keep going. Do not ask obvious questions.

## Definition of done (v2)
- Stages 70-79 each: pushed commit + green CI + PROGRESS evidence + screenshot set.
- Beginner acceptance passed per locale; budgets met or honestly waived with numbers.
- Release 2.0.0 published from a green commit; fa/ru/en notes; creator credit only at end of About.
- Owner notified in concise Persian; only then is the watch cron removed.
