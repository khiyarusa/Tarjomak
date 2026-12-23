# Screenshot Detection

> تشخیص اسکرین‌شات و پیشنهاد ترجمه

## Reality of Android APIs

- Android 14 `Activity.ScreenCaptureCallback` only tells **our own visible activity** it was captured and gives no image. It does not detect screenshots taken in other apps. It is therefore not the mechanism for this feature.
- The working mechanism is observing `MediaStore.Images` with a `ContentObserver` and classifying new images as screenshots. This needs full image-read permission and a process that stays alive (foreground service) for instant suggestions.
- Partial/selected photo access (Android 14+) does not reliably expose new screenshots; detect and explain.

## Classifier

A new image is a screenshot candidate when most hold: relative path/name contains `Screenshots` (locale variants), dimensions match a display size/aspect, `DATE_ADDED` within seconds, MIME png/jpeg/webp, not from camera DCIM path. Score threshold tuned on device lab; every decision logged locally in diagnostics (no image content).

Dedupe by MediaStore id + hash; ignore our own exported translated images (mark via relative path + internal registry) to avoid suggestion loops.

## Service design

- Opt-in only, explained before permission asks.
- Foreground service with honest persistent notification: «ترجمک آماده‌ست؛ اسکرین‌شات بگیری پیشنهاد ترجمه می‌ده» with Pause/Stop actions.
- Observer callbacks debounced; query only the changed URI; no gallery scanning.
- Battery: observer is event-driven; no polling, no wakelock. Budget: < 0.5% battery/day in idle lab test.
- OEM killers (Xiaomi/Samsung/Huawei): in-app guidance for autostart/battery exemption, detection health check screen.

## Suggestion bubble

- Small spring-animated bubble (logo + «ترجمه کنم؟») appears near edge, auto-dismiss 8 s, swipe away, long-press for “pause today / never for this app” (app identity only if reliably known; otherwise global pause).
- Tap → open result screen with that image; translation starts immediately.
- Frequency caps: max 1 bubble per 20 s, no bubble while Tarjomak itself is foreground, no bubble during calls/fullscreen video if detectable, quiet hours setting.
- Fallback without overlay permission: heads-up notification with Translate/Dismiss actions.

## No-permission paths

Share sheet target («ترجمه با ترجمک»), photo picker import, clipboard image/text, QS tile, app shortcut. These are first-class and marketed as the private zero-permission mode.
