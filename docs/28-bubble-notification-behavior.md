# Bubble & Notification Behavior Catalog

- Bubble appears only after a classified screenshot, max 1 per 20 s, auto-dismiss 8 s (setting 4–15 s).
- Actions: tap = translate now; swipe = dismiss; long-press = pause today / settings.
- No bubble: own app foreground, quiet hours, call active (if detectable), suggestion paused/off.
- Notification fallback mirrors bubble actions; foreground-service notification always honest with Pause/Stop.
- All texts fa/ru/en; bubble respects RTL placement and safe areas, works in landscape, split-screen and foldables (reposition on configuration change).
