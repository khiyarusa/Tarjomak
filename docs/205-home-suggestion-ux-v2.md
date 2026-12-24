# Home, onboarding and screenshot-suggestion UX (stage 72)

- Home keeps one primary screenshot action + two secondary actions (pick image, translate text); clipboard paste moved behind a calm "More tools" disclosure; batch remains in Settings → Advanced; status chips communicate offline pack/suggestion state.
- Onboarding stays 3 animated cards, skippable/replayable; permission asks happen only when enabling suggestions with explanation/partial/denied dialogs and zero-permission fallback paths.
- Watcher: MediaStore ContentObserver + 350ms debounce, classifier thresholds, own-export/dedupe exclusions, 20s frequency cap, own-app foreground suppression, quiet hours, pause-today, and Do Not Disturb/focus suppression (setting default on, policy-tested).
- Bubble: spring entrance, auto-dismiss 8s with visible progress bar, swipe-away dismiss, tap translate, long-press pause today, explicit Never action disables suggestions and stops watcher; reduced-motion fade (120ms), no sound/vibration.
- Processing: screenshot preview remains visible with scanning overlay + shimmer; Cancel button aborts OCR/translation and clears job journal; result sheet pairs original/translation per block and offers copy original/translation + save history + share + re-translate + full-screen reader/text list.
- Failure honesty preserved: no text, unsupported direction, missing pack, import errors all show next-step actions in fa/ru/en.
- First-success flow state machine tested in `FirstSuccessFlowTest`; fa/ru/en strings 100% parity; visual snapshots artifact covers suggestion pill/reader/home/onboarding.
- Latency/battery device-lab budgets remain documented waivers (CI cannot emulate 2-3GB phone); watcher debounce and policy limits are unit/policy tested.
