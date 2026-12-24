# Beta quality pass — real scenarios & dangerous errors (stage 68)

Scenarios from `docs/23-user-journeys.md` reviewed against the implemented flows:
- First run fa onboarding → sample translate → permission explanation; skip path keeps zero-permission mode.
- Game/shopping/study scenarios: overlay cards, slider, hold-to-peek, text list, OCR edit/retranslate/undo, glossary apply, export/share.
- Russian UI + ru directions: UI complete; ru image OCR/translation gates remain honestly disabled/planned.
- Weak phone/airplane: no INTERNET permission, tier light mode, bounds decode, batch cancel, job journal restore.
- Permission denied/partial: explanation dialogs, denied path stops nagging, picker/share/clipboard unaffected.

Dangerous-error checks implemented in Rust `danger_checks`: numeric change, negation loss, payment term risk, dosage risk, medical term risk; any flag sets `requires_human_review` and is surfaced through needs-review/source-kept UI. Tests cover payment/negation/dosage/medical/safe cases.

Known limitations for release notes: real Bergamot weights not bundled, human adequacy review and device-lab macrobenchmarks pending; no claim of human-level translation quality.
