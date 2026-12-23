# Requirements

> نیازمندی‌های کامل عملکردی و غیرعملکردی

## Functional requirements

| ID | Requirement | Priority |
|---|---|---|
| FR-01 | Import image via photo picker, share target, drag/drop (where supported), clipboard image | Must |
| FR-02 | Detect new screenshots and show suggestion bubble (opt-in) | Must |
| FR-03 | OCR with blocks/lines/elements, boxes, confidence, language hints | Must |
| FR-04 | Offline en→fa and fa→en translation with bundled/downloadable packs | Must |
| FR-05 | Overlay Persian cards on original layout; tap block for detail | Must |
| FR-06 | Before/after slider, hold-to-peek original, zoom/pan | Must |
| FR-07 | Copy original/translation, share translated image and text | Must |
| FR-08 | Edit OCR text and retranslate a block | Must |
| FR-09 | Personal glossary (term → preferred translation) applied before/after MT | Should |
| FR-10 | History (opt-in), favorites, search, delete-all | Should |
| FR-11 | Manual crop / region translate | Should |
| FR-12 | Batch translate multiple screenshots | Could |
| FR-13 | Clipboard text translate, QS tile, app shortcuts, widget | Should |
| FR-14 | Camera import (photo of screen/sign) | Could |
| FR-15 | Export side-by-side image, text file, PDF | Could |

## Non-functional requirements

- **Privacy:** no INTERNET permission in `offline` flavor; no analytics; history off by default; temp files in app-private cache, auto-deleted.
- **Performance:** budgets in `docs/14-performance-budgets.md` are CI/manual release gates.
- **Accessibility:** TalkBack labels fa/en, 48dp targets, dynamic type, reduced motion, color-blind-safe confidence cues (icon+text, not color alone).
- **Localization:** Persian RTL default for fa locale, English LTR; in-app language switch independent of system.
- **Compatibility:** minSdk 26 (Android 8), target latest stable; arm64-v8a primary, armeabi-v7a and x86_64 builds where feasible.
- **Reliability:** every pipeline stage cancellable, resumable after process death for imports, no duplicate bubbles.

## Permissions matrix

| Permission | Why | When asked | If denied |
|---|---|---|---|
| READ_MEDIA_IMAGES (API 33+) / READ_EXTERNAL_STORAGE (≤32) | See new screenshots for suggestion mode | Only when enabling suggestion mode, with explanation screen | Share/import/photo-picker still fully work |
| SYSTEM_ALERT_WINDOW | Suggestion bubble over other apps | Only when enabling bubble | Notification suggestion fallback |
| POST_NOTIFICATIONS (API 33+) | Foreground-service + suggestion fallback | With suggestion mode | Bubble-only or in-app only |
| FOREGROUND_SERVICE (+ mediaProcessing type where required) | Keep MediaStore observer alive | With suggestion mode | Observer only while app open |
| INTERNET | **Not declared** in offline flavor | Never | Model packs installed via APK/assets or user-picked file import |

Partial photo access (Android 14 selected-photos) cannot reliably reveal *new* screenshots; the app must detect this state and explain that suggestion mode needs full access, without nagging.

## Acceptance themes

Every release candidate must pass: airplane-mode end-to-end test, permission-denied paths, weak-device performance run, RTL/LTR screenshot review, TalkBack pass, and the golden screenshot corpus in `docs/17-testing-strategy.md`.
