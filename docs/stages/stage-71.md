# Stage 71 — Design system 2.0 — spacious, lively, animated everywhere

> Tarjomak v2 mega update (stages 70-79). Read `docs/200-v2-mega-plan.md` first, then this stage.
> Persian primary, Russian + English complete. Offline screenshot translator.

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

## Goal
Replace the v1 look with a calm, spacious, professional design system where every control feels alive: springy presses, animated state changes, shared-element transitions, and tasteful ambient motion that never costs battery or clarity.

## Entry criteria
- Previous stage verified done: pushed commit + green CI + PROGRESS.md evidence row. Do not start
  this stage on an unverified predecessor; if the predecessor is red, fix it first.
- Working tree clean, `gh auth status` verified, push to `main` proven with a trivial docs commit if
  auth was ever in doubt. Never discover at the end of a stage that pushes were failing silently.
- Heavy builds/tests for this stage planned as GitHub Actions jobs; app-01 only edits and pushes.

## Work checklist
- [ ] Define spacing scale (4/8/12/16/24/32/48), minimum touch target 48dp, screen padding 20-24dp, card radius 20-28dp, and a strict one-primary-action-per-screen rule; document tokens in code and docs.
- [ ] Colour: light, dark, and high-contrast palettes with WCAG-checked pairs; dynamic colour optional and never breaking contrast; screenshot-result surfaces stay readable over any wallpaper/image.
- [ ] Typography: Vazirmatn for fa, a matching high-quality Cyrillic/Latin pairing for ru/en, tabular numbers for confidence/sizes, line-height tuned per script, no clipped ascenders/descenders in any locale.
- [ ] Motion tokens: durations (80/150/250/400ms), easings, spring stiffness/damping presets; every animation interruptible and cancellable; reduced-motion replaces movement with fades/instant state.
- [ ] Button system: primary, secondary, tonal, text, icon, FAB, chip, segmented control, switch, slider — each with press scale/ripple, loading morph, success check morph, error shake (subtle, once), disabled explanation on long-press/tap where helpful.
- [ ] Animated navigation: bottom bar indicator slide + icon morph, screen enter/exit shared-axis, overlay/result sheet spring from the bubble, language-picker flag/script chips animating selection.
- [ ] Living details: OCR scanning shimmer over detected blocks, translation text reveal per block, copy-to-clipboard confirmation animation, pack download progress with speed/ETA, empty states with gentle looping illustration (paused off-screen and in battery saver).
- [ ] Icon set: one consistent stroke/fill family, RTL-mirrored where directional, animated icons for translate/scan/history/settings states; no emoji as UI icons.
- [ ] Elevation, blur, and glass only where cheap: pre-rendered or hardware-accelerated, automatically reduced on low-tier devices; never blur the whole screenshot continuously.
- [ ] Component gallery screen (debug/internal or hidden advanced) rendering every component in every state and locale for screenshot CI in stage 78.

## Detailed expectations
- Break the checklist into small commits, each pushed, each keeping CI green. A giant end-of-stage
  commit is a failure of process even if the code is good.
- Every user-visible change ships with fa + ru + en strings in the same commit and is covered by the
  i18n completeness check.
- Every visual change is captured in the screenshot set for this stage (fa/ru/en, light/dark) and
  attached as a CI artifact; the evidence row links it.
- Every performance-relevant change reports its number against the stage-70 baseline and the plan
  budgets; 'feels faster' is not evidence.
- Animation: every new or touched control gets press/state/success/error micro-interactions from the
  design-system tokens, interruptible, reduced-motion safe, and never delaying input or results.
- Spaciousness: check the touched screens against the one-primary-action rule, 20-24dp screen
  padding, 48dp targets, and progressive disclosure of advanced options. If a screen feels crowded,
  remove or hide something before adding anything.
- Honesty: unsupported languages/scripts, missing packs, online-only paths, and low-confidence
  results are labelled plainly in UI and docs. No stub presented as finished.
- Privacy: no new data leaves the device in this stage without an explicit, labelled, opt-in user
  action documented here and in the privacy docs.
- Tests: unit + UI/flow + corpus/benchmark coverage proportional to risk; a bug fix lands with a
  regression test that fails before and passes after.
- Docs: update the relevant docs in the same stage (plan catalogs, settings catalog, help, README)
  so documentation never lags the shipped behaviour.

## Non-goals
- [ ] No feature logic changes except where a component contract forces it; behaviour parity tests must stay green.
- [ ] No animation longer than 400ms on the critical screenshot-to-result path.
- No scope creep into later stages; note ideas in PROGRESS.md 'later' instead of building them now.

## Risks and pitfalls
- Over-animating: motion that delays results, drains battery, or annoys on the tenth screenshot of
  the day. Keep the critical path fast and ambient motion pausable.
- Crowding: every 'just one more button' breaks the spacious promise. Hide advanced power until needed.
- Locale drift: fa polished, ru/en stale. The i18n gate and screenshot set exist to catch exactly this.
- Silent push/CI failure: verify the pushed commit and the green run on that exact SHA before
  writing the evidence row. The agent's own claim never counts.
- Model/pack licensing: never commit weights; record licence and source for every pack/asset.
- Weak-phone blindness: testing only on a fast emulator profile. Always check the low-tier profile.

## Exit gates (all required)
- [ ] Every production screen rebuilt on design system 2.0; zero screens left on v1 components.
- [ ] Screenshot set (fa/ru/en x light/dark) attached as CI artifact and visually reviewed in the stage evidence.
- [ ] Frame-time budget met on the low-tier profile: no jank frames in scripted navigation/overlay animations.
- [ ] Implementation commit(s) pushed to `main`; CI green on the final stage SHA.
- [ ] PROGRESS.md evidence row: stage, commit SHA, CI run link/ID, tests run, artifacts, numbers.
- [ ] Screenshot set for touched screens (fa/ru/en x light/dark) attached/reviewed.
- [ ] No regression in stages 00-69 behaviour or in earlier v2 stages; full suite green.

## Annex A — Screen/state QA matrix for Stage 71 — Design system 2.0 — spacious, lively, animated everywhere

Check every screen touched by this stage in every applicable state; screenshot evidence for fa/ru/en x light/dark at minimum. Mark N/A with a reason instead of silently skipping.

- [ ] Home: default · pressed/ripple · loading · success · error · disabled with explanation · offline (airplane mode) · dark theme · high-contrast theme verified or N/A with reason.
- [ ] Onboarding card 1: default · pressed/ripple · loading · success · error · disabled with explanation · offline (airplane mode) · dark theme · high-contrast theme verified or N/A with reason.
- [ ] Onboarding card 2: default · pressed/ripple · loading · success · error · disabled with explanation · offline (airplane mode) · dark theme · high-contrast theme verified or N/A with reason.
- [ ] Onboarding card 3: default · pressed/ripple · loading · success · error · disabled with explanation · offline (airplane mode) · dark theme · high-contrast theme verified or N/A with reason.
- [ ] Permission explanation sheet: default · pressed/ripple · loading · success · error · disabled with explanation · offline (airplane mode) · dark theme · high-contrast theme verified or N/A with reason.
- [ ] Screenshot suggestion bubble: default · pressed/ripple · loading · success · error · disabled with explanation · offline (airplane mode) · dark theme · high-contrast theme verified or N/A with reason.
- [ ] Suggestion expanded pill: default · pressed/ripple · loading · success · error · disabled with explanation · offline (airplane mode) · dark theme · high-contrast theme verified or N/A with reason.
- [ ] OCR progress over screenshot: default · pressed/ripple · loading · success · error · disabled with explanation · offline (airplane mode) · dark theme · high-contrast theme verified or N/A with reason.
- [ ] Result bottom sheet: default · pressed/ripple · loading · success · error · disabled with explanation · offline (airplane mode) · dark theme · high-contrast theme verified or N/A with reason.
- [ ] Full-screen reader: default · pressed/ripple · loading · success · error · disabled with explanation · offline (airplane mode) · dark theme · high-contrast theme verified or N/A with reason.
- [ ] Crop/region selector: default · pressed/ripple · loading · success · error · disabled with explanation · offline (airplane mode) · dark theme · high-contrast theme verified or N/A with reason.
- [ ] Manual image import: default · pressed/ripple · loading · success · error · disabled with explanation · offline (airplane mode) · dark theme · high-contrast theme verified or N/A with reason.
- [ ] Manual text input: default · pressed/ripple · loading · success · error · disabled with explanation · offline (airplane mode) · dark theme · high-contrast theme verified or N/A with reason.
- [ ] Language pair picker: default · pressed/ripple · loading · success · error · disabled with explanation · offline (airplane mode) · dark theme · high-contrast theme verified or N/A with reason.
- [ ] Source language picker: default · pressed/ripple · loading · success · error · disabled with explanation · offline (airplane mode) · dark theme · high-contrast theme verified or N/A with reason.
- [ ] Target language picker: default · pressed/ripple · loading · success · error · disabled with explanation · offline (airplane mode) · dark theme · high-contrast theme verified or N/A with reason.
- [ ] History list: default · pressed/ripple · loading · success · error · disabled with explanation · offline (airplane mode) · dark theme · high-contrast theme verified or N/A with reason.
- [ ] History detail: default · pressed/ripple · loading · success · error · disabled with explanation · offline (airplane mode) · dark theme · high-contrast theme verified or N/A with reason.
- [ ] Favourites: default · pressed/ripple · loading · success · error · disabled with explanation · offline (airplane mode) · dark theme · high-contrast theme verified or N/A with reason.
- [ ] Glossary list: default · pressed/ripple · loading · success · error · disabled with explanation · offline (airplane mode) · dark theme · high-contrast theme verified or N/A with reason.
- [ ] Glossary editor: default · pressed/ripple · loading · success · error · disabled with explanation · offline (airplane mode) · dark theme · high-contrast theme verified or N/A with reason.
- [ ] Model packs list: default · pressed/ripple · loading · success · error · disabled with explanation · offline (airplane mode) · dark theme · high-contrast theme verified or N/A with reason.
- [ ] Pack detail/download: default · pressed/ripple · loading · success · error · disabled with explanation · offline (airplane mode) · dark theme · high-contrast theme verified or N/A with reason.
- [ ] Online providers list: default · pressed/ripple · loading · success · error · disabled with explanation · offline (airplane mode) · dark theme · high-contrast theme verified or N/A with reason.
- [ ] Provider key entry: default · pressed/ripple · loading · success · error · disabled with explanation · offline (airplane mode) · dark theme · high-contrast theme verified or N/A with reason.
- [ ] Settings root: default · pressed/ripple · loading · success · error · disabled with explanation · offline (airplane mode) · dark theme · high-contrast theme verified or N/A with reason.
- [ ] Settings: Translation: default · pressed/ripple · loading · success · error · disabled with explanation · offline (airplane mode) · dark theme · high-contrast theme verified or N/A with reason.
- [ ] Settings: Screenshot suggestion: default · pressed/ripple · loading · success · error · disabled with explanation · offline (airplane mode) · dark theme · high-contrast theme verified or N/A with reason.
- [ ] Settings: Appearance: default · pressed/ripple · loading · success · error · disabled with explanation · offline (airplane mode) · dark theme · high-contrast theme verified or N/A with reason.
- [ ] Settings: Languages: default · pressed/ripple · loading · success · error · disabled with explanation · offline (airplane mode) · dark theme · high-contrast theme verified or N/A with reason.
- [ ] Settings: Storage and packs: default · pressed/ripple · loading · success · error · disabled with explanation · offline (airplane mode) · dark theme · high-contrast theme verified or N/A with reason.
- [ ] Settings: Privacy: default · pressed/ripple · loading · success · error · disabled with explanation · offline (airplane mode) · dark theme · high-contrast theme verified or N/A with reason.
- [ ] Settings: Accessibility: default · pressed/ripple · loading · success · error · disabled with explanation · offline (airplane mode) · dark theme · high-contrast theme verified or N/A with reason.
- [ ] Help index: default · pressed/ripple · loading · success · error · disabled with explanation · offline (airplane mode) · dark theme · high-contrast theme verified or N/A with reason.
- [ ] Help article: default · pressed/ripple · loading · success · error · disabled with explanation · offline (airplane mode) · dark theme · high-contrast theme verified or N/A with reason.
- [ ] About: default · pressed/ripple · loading · success · error · disabled with explanation · offline (airplane mode) · dark theme · high-contrast theme verified or N/A with reason.
- [ ] Privacy center: default · pressed/ripple · loading · success · error · disabled with explanation · offline (airplane mode) · dark theme · high-contrast theme verified or N/A with reason.
- [ ] Error: no text found: default · pressed/ripple · loading · success · error · disabled with explanation · offline (airplane mode) · dark theme · high-contrast theme verified or N/A with reason.
- [ ] Error: unsupported script: default · pressed/ripple · loading · success · error · disabled with explanation · offline (airplane mode) · dark theme · high-contrast theme verified or N/A with reason.
- [ ] Error: missing pack: default · pressed/ripple · loading · success · error · disabled with explanation · offline (airplane mode) · dark theme · high-contrast theme verified or N/A with reason.
- [ ] Error: low confidence: default · pressed/ripple · loading · success · error · disabled with explanation · offline (airplane mode) · dark theme · high-contrast theme verified or N/A with reason.
- [ ] Empty history: default · pressed/ripple · loading · success · error · disabled with explanation · offline (airplane mode) · dark theme · high-contrast theme verified or N/A with reason.
- [ ] Empty glossary: default · pressed/ripple · loading · success · error · disabled with explanation · offline (airplane mode) · dark theme · high-contrast theme verified or N/A with reason.
- [ ] Search in history: default · pressed/ripple · loading · success · error · disabled with explanation · offline (airplane mode) · dark theme · high-contrast theme verified or N/A with reason.
- [ ] Search in settings: default · pressed/ripple · loading · success · error · disabled with explanation · offline (airplane mode) · dark theme · high-contrast theme verified or N/A with reason.

## Annex B — Locale matrix

### fa — Persian, RTL, Vazirmatn, Persian digits policy
- [ ] Home in fa: strings complete, no truncation/clipping, direction correct, numbers/dates localized.
- [ ] Onboarding card 1 in fa: strings complete, no truncation/clipping, direction correct, numbers/dates localized.
- [ ] Onboarding card 2 in fa: strings complete, no truncation/clipping, direction correct, numbers/dates localized.
- [ ] Onboarding card 3 in fa: strings complete, no truncation/clipping, direction correct, numbers/dates localized.
- [ ] Permission explanation sheet in fa: strings complete, no truncation/clipping, direction correct, numbers/dates localized.
- [ ] Screenshot suggestion bubble in fa: strings complete, no truncation/clipping, direction correct, numbers/dates localized.
- [ ] Suggestion expanded pill in fa: strings complete, no truncation/clipping, direction correct, numbers/dates localized.
- [ ] OCR progress over screenshot in fa: strings complete, no truncation/clipping, direction correct, numbers/dates localized.
- [ ] Result bottom sheet in fa: strings complete, no truncation/clipping, direction correct, numbers/dates localized.
- [ ] Full-screen reader in fa: strings complete, no truncation/clipping, direction correct, numbers/dates localized.
- [ ] Crop/region selector in fa: strings complete, no truncation/clipping, direction correct, numbers/dates localized.
- [ ] Manual image import in fa: strings complete, no truncation/clipping, direction correct, numbers/dates localized.
- [ ] Manual text input in fa: strings complete, no truncation/clipping, direction correct, numbers/dates localized.
- [ ] Language pair picker in fa: strings complete, no truncation/clipping, direction correct, numbers/dates localized.
- [ ] Source language picker in fa: strings complete, no truncation/clipping, direction correct, numbers/dates localized.
- [ ] Target language picker in fa: strings complete, no truncation/clipping, direction correct, numbers/dates localized.
- [ ] History list in fa: strings complete, no truncation/clipping, direction correct, numbers/dates localized.
- [ ] History detail in fa: strings complete, no truncation/clipping, direction correct, numbers/dates localized.
- [ ] Favourites in fa: strings complete, no truncation/clipping, direction correct, numbers/dates localized.
- [ ] Glossary list in fa: strings complete, no truncation/clipping, direction correct, numbers/dates localized.
- [ ] Glossary editor in fa: strings complete, no truncation/clipping, direction correct, numbers/dates localized.
- [ ] Model packs list in fa: strings complete, no truncation/clipping, direction correct, numbers/dates localized.
### ru — Russian, LTR Cyrillic, ё policy
- [ ] Home in ru: strings complete, no truncation/clipping, direction correct, numbers/dates localized.
- [ ] Onboarding card 1 in ru: strings complete, no truncation/clipping, direction correct, numbers/dates localized.
- [ ] Onboarding card 2 in ru: strings complete, no truncation/clipping, direction correct, numbers/dates localized.
- [ ] Onboarding card 3 in ru: strings complete, no truncation/clipping, direction correct, numbers/dates localized.
- [ ] Permission explanation sheet in ru: strings complete, no truncation/clipping, direction correct, numbers/dates localized.
- [ ] Screenshot suggestion bubble in ru: strings complete, no truncation/clipping, direction correct, numbers/dates localized.
- [ ] Suggestion expanded pill in ru: strings complete, no truncation/clipping, direction correct, numbers/dates localized.
- [ ] OCR progress over screenshot in ru: strings complete, no truncation/clipping, direction correct, numbers/dates localized.
- [ ] Result bottom sheet in ru: strings complete, no truncation/clipping, direction correct, numbers/dates localized.
- [ ] Full-screen reader in ru: strings complete, no truncation/clipping, direction correct, numbers/dates localized.
- [ ] Crop/region selector in ru: strings complete, no truncation/clipping, direction correct, numbers/dates localized.
- [ ] Manual image import in ru: strings complete, no truncation/clipping, direction correct, numbers/dates localized.
- [ ] Manual text input in ru: strings complete, no truncation/clipping, direction correct, numbers/dates localized.
- [ ] Language pair picker in ru: strings complete, no truncation/clipping, direction correct, numbers/dates localized.
- [ ] Source language picker in ru: strings complete, no truncation/clipping, direction correct, numbers/dates localized.
- [ ] Target language picker in ru: strings complete, no truncation/clipping, direction correct, numbers/dates localized.
- [ ] History list in ru: strings complete, no truncation/clipping, direction correct, numbers/dates localized.
- [ ] History detail in ru: strings complete, no truncation/clipping, direction correct, numbers/dates localized.
- [ ] Favourites in ru: strings complete, no truncation/clipping, direction correct, numbers/dates localized.
- [ ] Glossary list in ru: strings complete, no truncation/clipping, direction correct, numbers/dates localized.
- [ ] Glossary editor in ru: strings complete, no truncation/clipping, direction correct, numbers/dates localized.
- [ ] Model packs list in ru: strings complete, no truncation/clipping, direction correct, numbers/dates localized.
### en — English, LTR Latin
- [ ] Home in en: strings complete, no truncation/clipping, direction correct, numbers/dates localized.
- [ ] Onboarding card 1 in en: strings complete, no truncation/clipping, direction correct, numbers/dates localized.
- [ ] Onboarding card 2 in en: strings complete, no truncation/clipping, direction correct, numbers/dates localized.
- [ ] Onboarding card 3 in en: strings complete, no truncation/clipping, direction correct, numbers/dates localized.
- [ ] Permission explanation sheet in en: strings complete, no truncation/clipping, direction correct, numbers/dates localized.
- [ ] Screenshot suggestion bubble in en: strings complete, no truncation/clipping, direction correct, numbers/dates localized.
- [ ] Suggestion expanded pill in en: strings complete, no truncation/clipping, direction correct, numbers/dates localized.
- [ ] OCR progress over screenshot in en: strings complete, no truncation/clipping, direction correct, numbers/dates localized.
- [ ] Result bottom sheet in en: strings complete, no truncation/clipping, direction correct, numbers/dates localized.
- [ ] Full-screen reader in en: strings complete, no truncation/clipping, direction correct, numbers/dates localized.
- [ ] Crop/region selector in en: strings complete, no truncation/clipping, direction correct, numbers/dates localized.
- [ ] Manual image import in en: strings complete, no truncation/clipping, direction correct, numbers/dates localized.
- [ ] Manual text input in en: strings complete, no truncation/clipping, direction correct, numbers/dates localized.
- [ ] Language pair picker in en: strings complete, no truncation/clipping, direction correct, numbers/dates localized.
- [ ] Source language picker in en: strings complete, no truncation/clipping, direction correct, numbers/dates localized.
- [ ] Target language picker in en: strings complete, no truncation/clipping, direction correct, numbers/dates localized.
- [ ] History list in en: strings complete, no truncation/clipping, direction correct, numbers/dates localized.
- [ ] History detail in en: strings complete, no truncation/clipping, direction correct, numbers/dates localized.
- [ ] Favourites in en: strings complete, no truncation/clipping, direction correct, numbers/dates localized.
- [ ] Glossary list in en: strings complete, no truncation/clipping, direction correct, numbers/dates localized.
- [ ] Glossary editor in en: strings complete, no truncation/clipping, direction correct, numbers/dates localized.
- [ ] Model packs list in en: strings complete, no truncation/clipping, direction correct, numbers/dates localized.

## Annex C — Edge cases that must not break this stage

- [ ] Screenshot is 64MP / extremely tall scrolling capture: behaviour defined, implemented or explicitly deferred with reason, covered by test or screenshot where feasible.
- [ ] Screenshot contains only an image, no text: behaviour defined, implemented or explicitly deferred with reason, covered by test or screenshot where feasible.
- [ ] Screenshot is mostly fa with embedded en UI labels: behaviour defined, implemented or explicitly deferred with reason, covered by test or screenshot where feasible.
- [ ] Screenshot is mostly ru with embedded en brand names: behaviour defined, implemented or explicitly deferred with reason, covered by test or screenshot where feasible.
- [ ] Mixed RTL+LTR lines with numbers and URLs: behaviour defined, implemented or explicitly deferred with reason, covered by test or screenshot where feasible.
- [ ] Very small font (chat timestamps): behaviour defined, implemented or explicitly deferred with reason, covered by test or screenshot where feasible.
- [ ] Low contrast text on photo background: behaviour defined, implemented or explicitly deferred with reason, covered by test or screenshot where feasible.
- [ ] Dark-mode screenshot translated in light-mode app: behaviour defined, implemented or explicitly deferred with reason, covered by test or screenshot where feasible.
- [ ] Screenshot taken while Tarjomak itself is foreground: behaviour defined, implemented or explicitly deferred with reason, covered by test or screenshot where feasible.
- [ ] Two screenshots taken within one second: behaviour defined, implemented or explicitly deferred with reason, covered by test or screenshot where feasible.
- [ ] Screenshot deleted before suggestion is tapped: behaviour defined, implemented or explicitly deferred with reason, covered by test or screenshot where feasible.
- [ ] Storage full during pack download: behaviour defined, implemented or explicitly deferred with reason, covered by test or screenshot where feasible.
- [ ] Pack download interrupted by network loss: behaviour defined, implemented or explicitly deferred with reason, covered by test or screenshot where feasible.
- [ ] Corrupt/truncated pack file import: behaviour defined, implemented or explicitly deferred with reason, covered by test or screenshot where feasible.
- [ ] User revokes overlay/media permission mid-flow: behaviour defined, implemented or explicitly deferred with reason, covered by test or screenshot where feasible.
- [ ] Battery saver enabled mid-OCR: behaviour defined, implemented or explicitly deferred with reason, covered by test or screenshot where feasible.
- [ ] Do Not Disturb / focus mode active: behaviour defined, implemented or explicitly deferred with reason, covered by test or screenshot where feasible.
- [ ] Excluded app screenshot: behaviour defined, implemented or explicitly deferred with reason, covered by test or screenshot where feasible.
- [ ] History at pruning limit: behaviour defined, implemented or explicitly deferred with reason, covered by test or screenshot where feasible.
- [ ] Glossary term conflicts with placeholder token: behaviour defined, implemented or explicitly deferred with reason, covered by test or screenshot where feasible.
- [ ] Online provider timeout / 429 / invalid key: behaviour defined, implemented or explicitly deferred with reason, covered by test or screenshot where feasible.
- [ ] Airplane mode toggled mid-translation: behaviour defined, implemented or explicitly deferred with reason, covered by test or screenshot where feasible.
- [ ] Process killed during OCR, relaunched from recents: behaviour defined, implemented or explicitly deferred with reason, covered by test or screenshot where feasible.
- [ ] Font scale changed while result sheet is open: behaviour defined, implemented or explicitly deferred with reason, covered by test or screenshot where feasible.
- [ ] Locale switched fa->ru->en without restart: behaviour defined, implemented or explicitly deferred with reason, covered by test or screenshot where feasible.
- [ ] TalkBack enabled during suggestion appearance: behaviour defined, implemented or explicitly deferred with reason, covered by test or screenshot where feasible.
- [ ] One-handed use, primary action reachable by thumb: behaviour defined, implemented or explicitly deferred with reason, covered by test or screenshot where feasible.
- [ ] Copy/share target app unavailable: behaviour defined, implemented or explicitly deferred with reason, covered by test or screenshot where feasible.
- [ ] Clipboard contains sensitive text (never auto-read without explicit action): behaviour defined, implemented or explicitly deferred with reason, covered by test or screenshot where feasible.
- [ ] Screenshot of a password/OTP screen (never suggest/store by default policy): behaviour defined, implemented or explicitly deferred with reason, covered by test or screenshot where feasible.

## Annex D — Test matrix (heavy jobs on GitHub Actions)

- [ ] Unit: normalization fa (ZWNJ, ي/ی, ك/ک, tatweel, digits): passing on the stage SHA, result linked in PROGRESS evidence.
- [ ] Unit: normalization ru (ё, hyphenation, quotes): passing on the stage SHA, result linked in PROGRESS evidence.
- [ ] Unit: placeholder protect/restore round-trip property: passing on the stage SHA, result linked in PROGRESS evidence.
- [ ] Unit: reading order RTL rows: passing on the stage SHA, result linked in PROGRESS evidence.
- [ ] Unit: reading order LTR columns: passing on the stage SHA, result linked in PROGRESS evidence.
- [ ] Unit: block grouping title/body/button: passing on the stage SHA, result linked in PROGRESS evidence.
- [ ] Unit: pack manifest verify + hash mismatch: passing on the stage SHA, result linked in PROGRESS evidence.
- [ ] Unit: pack atomic install/rollback: passing on the stage SHA, result linked in PROGRESS evidence.
- [ ] Unit: translation cache key invalidation on glossary change: passing on the stage SHA, result linked in PROGRESS evidence.
- [ ] Unit: routing mixed-language blocks: passing on the stage SHA, result linked in PROGRESS evidence.
- [ ] UI: onboarding skip + replay: passing on the stage SHA, result linked in PROGRESS evidence.
- [ ] UI: suggestion accept -> result -> copy: passing on the stage SHA, result linked in PROGRESS evidence.
- [ ] UI: suggestion dismiss / not-now / never-for-app: passing on the stage SHA, result linked in PROGRESS evidence.
- [ ] UI: manual image translation offline: passing on the stage SHA, result linked in PROGRESS evidence.
- [ ] UI: manual text translation offline: passing on the stage SHA, result linked in PROGRESS evidence.
- [ ] UI: pair picker fa/ru/en: passing on the stage SHA, result linked in PROGRESS evidence.
- [ ] UI: history search/pin/delete-undo: passing on the stage SHA, result linked in PROGRESS evidence.
- [ ] UI: glossary add/edit/export/import: passing on the stage SHA, result linked in PROGRESS evidence.
- [ ] UI: settings search: passing on the stage SHA, result linked in PROGRESS evidence.
- [ ] UI: privacy clear history/cache: passing on the stage SHA, result linked in PROGRESS evidence.
- [ ] UI: TalkBack suggest->translate->copy flow: passing on the stage SHA, result linked in PROGRESS evidence.
- [ ] Screenshot: every screen fa light: passing on the stage SHA, result linked in PROGRESS evidence.
- [ ] Screenshot: every screen fa dark: passing on the stage SHA, result linked in PROGRESS evidence.
- [ ] Screenshot: every screen ru light/dark: passing on the stage SHA, result linked in PROGRESS evidence.
- [ ] Screenshot: every screen en light/dark: passing on the stage SHA, result linked in PROGRESS evidence.
- [ ] Screenshot: large font fa/ru/en: passing on the stage SHA, result linked in PROGRESS evidence.
- [ ] Benchmark: OCR corpus Latin CER/WER: passing on the stage SHA, result linked in PROGRESS evidence.
- [ ] Benchmark: OCR corpus Cyrillic CER/WER: passing on the stage SHA, result linked in PROGRESS evidence.
- [ ] Benchmark: OCR corpus Arabic/Persian CER/WER: passing on the stage SHA, result linked in PROGRESS evidence.
- [ ] Benchmark: translation fa<->en evaluation set: passing on the stage SHA, result linked in PROGRESS evidence.
- [ ] Benchmark: translation ru<->en evaluation set: passing on the stage SHA, result linked in PROGRESS evidence.
- [ ] Benchmark: translation fa<->ru evaluation set: passing on the stage SHA, result linked in PROGRESS evidence.
- [ ] Perf: cold start low-tier profile: passing on the stage SHA, result linked in PROGRESS evidence.
- [ ] Perf: screenshot->suggestion latency: passing on the stage SHA, result linked in PROGRESS evidence.
- [ ] Perf: OCR+translation typical chat screenshot: passing on the stage SHA, result linked in PROGRESS evidence.
- [ ] Perf: idle RAM + watcher battery simulated hour: passing on the stage SHA, result linked in PROGRESS evidence.
- [ ] Size: APK/AAB per ABI budget gate: passing on the stage SHA, result linked in PROGRESS evidence.
- [ ] Manifest: permissions + offline flavour network audit: passing on the stage SHA, result linked in PROGRESS evidence.
- [ ] i18n: 100% fa/ru/en string completeness: passing on the stage SHA, result linked in PROGRESS evidence.
- [ ] A11y: contrast audit AA all screens: passing on the stage SHA, result linked in PROGRESS evidence.

## Annex E — Animation inventory touched/verified

- [ ] Primary button press scale+ripple: token-based, interruptible, reduced-motion safe, 60fps on low-tier profile, never blocks input.
- [ ] Secondary/tonal button press: token-based, interruptible, reduced-motion safe, 60fps on low-tier profile, never blocks input.
- [ ] FAB morph to progress: token-based, interruptible, reduced-motion safe, 60fps on low-tier profile, never blocks input.
- [ ] Chip select spring: token-based, interruptible, reduced-motion safe, 60fps on low-tier profile, never blocks input.
- [ ] Segmented control indicator slide: token-based, interruptible, reduced-motion safe, 60fps on low-tier profile, never blocks input.
- [ ] Switch thumb spring + track colour: token-based, interruptible, reduced-motion safe, 60fps on low-tier profile, never blocks input.
- [ ] Slider thumb grow on grab: token-based, interruptible, reduced-motion safe, 60fps on low-tier profile, never blocks input.
- [ ] Bottom nav indicator + icon morph: token-based, interruptible, reduced-motion safe, 60fps on low-tier profile, never blocks input.
- [ ] Screen shared-axis transition: token-based, interruptible, reduced-motion safe, 60fps on low-tier profile, never blocks input.
- [ ] Bubble entrance spring: token-based, interruptible, reduced-motion safe, 60fps on low-tier profile, never blocks input.
- [ ] Bubble auto-dismiss progress ring/bar: token-based, interruptible, reduced-motion safe, 60fps on low-tier profile, never blocks input.
- [ ] Bubble -> result sheet shared element: token-based, interruptible, reduced-motion safe, 60fps on low-tier profile, never blocks input.
- [ ] OCR block highlight reveal stagger: token-based, interruptible, reduced-motion safe, 60fps on low-tier profile, never blocks input.
- [ ] Scanning shimmer over image: token-based, interruptible, reduced-motion safe, 60fps on low-tier profile, never blocks input.
- [ ] Translation per-block fade/slide reveal: token-based, interruptible, reduced-motion safe, 60fps on low-tier profile, never blocks input.
- [ ] Copy confirmation check morph: token-based, interruptible, reduced-motion safe, 60fps on low-tier profile, never blocks input.
- [ ] Share/save confirmation: token-based, interruptible, reduced-motion safe, 60fps on low-tier profile, never blocks input.
- [ ] Delete swipe + undo snackbar slide: token-based, interruptible, reduced-motion safe, 60fps on low-tier profile, never blocks input.
- [ ] Pack download progress + speed/ETA: token-based, interruptible, reduced-motion safe, 60fps on low-tier profile, never blocks input.
- [ ] Pack install success morph: token-based, interruptible, reduced-motion safe, 60fps on low-tier profile, never blocks input.
- [ ] Language picker selection: token-based, interruptible, reduced-motion safe, 60fps on low-tier profile, never blocks input.
- [ ] Pair swap button rotate/flip: token-based, interruptible, reduced-motion safe, 60fps on low-tier profile, never blocks input.
- [ ] History item enter/exit: token-based, interruptible, reduced-motion safe, 60fps on low-tier profile, never blocks input.
- [ ] Empty-state gentle loop (pausable): token-based, interruptible, reduced-motion safe, 60fps on low-tier profile, never blocks input.
- [ ] Error shake once, subtle: token-based, interruptible, reduced-motion safe, 60fps on low-tier profile, never blocks input.
- [ ] Loading skeleton shimmer: token-based, interruptible, reduced-motion safe, 60fps on low-tier profile, never blocks input.
- [ ] Pull-to-refresh where applicable: token-based, interruptible, reduced-motion safe, 60fps on low-tier profile, never blocks input.
- [ ] Reader block sync highlight: token-based, interruptible, reduced-motion safe, 60fps on low-tier profile, never blocks input.
- [ ] Crop handle drag feedback: token-based, interruptible, reduced-motion safe, 60fps on low-tier profile, never blocks input.
- [ ] Settings row expand/collapse: token-based, interruptible, reduced-motion safe, 60fps on low-tier profile, never blocks input.

## Annex F — Performance and lightness checks

- [ ] Cold/warm start vs baseline: measured in CI, number in evidence, budget met or waiver with reason.
- [ ] Idle RAM vs baseline: measured in CI, number in evidence, budget met or waiver with reason.
- [ ] Peak RAM during OCR/translation: measured in CI, number in evidence, budget met or waiver with reason.
- [ ] Screenshot->suggestion latency: measured in CI, number in evidence, budget met or waiver with reason.
- [ ] Suggestion->first block latency: measured in CI, number in evidence, budget met or waiver with reason.
- [ ] Full result latency, typical chat screenshot: measured in CI, number in evidence, budget met or waiver with reason.
- [ ] Frame jank in scripted navigation/overlay animation: measured in CI, number in evidence, budget met or waiver with reason.
- [ ] APK/AAB + installed size per ABI: measured in CI, number in evidence, budget met or waiver with reason.
- [ ] Watcher/bubble battery, simulated hour: measured in CI, number in evidence, budget met or waiver with reason.
- [ ] Network bytes in offline mode = 0: measured in CI, number in evidence, budget met or waiver with reason.
- [ ] Pack download resume/delta correctness: measured in CI, number in evidence, budget met or waiver with reason.
- [ ] Cache size bounded and pruned: measured in CI, number in evidence, budget met or waiver with reason.
