# Animation & Interaction Language

> همه‌جا انیمیشن، هر دکمه با حس خودش؛ ولی هماهنگ، سبک و بدون آزار.

## Principle
Every interactive element responds with motion, but motion has a grammar: same family (spring physics), varied expression per action meaning. Animation is feedback and delight, never decoration that delays the task. All animations respect system animator duration scale and in-app reduced-motion setting (fade-only, ≤120 ms).

## Per-element animation catalog
| Element | Animation | Timing |
|---|---|---|
| Primary buttons | Press scale 0.97 + ripple from touch point + icon micro-move | spring, ~180 ms |
| Suggestion bubble | Slide+spring overshoot in, gentle idle bob (pauses after 3 s), swipe-away with fling physics | ~350 ms in |
| Result cards | Staggered pop-in by reading order, 30 ms stagger, scale 0.92→1 + fade | ≤600 ms total |
| Direction switch | Cards flip/crossfade with shared-element morph | ~300 ms |
| Before/after slider | Haptic detents at 0/50/100%, thumb elastic stretch | continuous |
| Bottom sheet | Spring drag with velocity, content parallax | physics-based |
| Home header | Slow gradient mesh drift + logo spark pulse on new screenshot detected | ambient, battery-aware |
| History list | Item enter/exit + swipe-to-delete with undo snackbar slide | ~250 ms |
| Settings toggles | Thumb spring + track color morph + icon rotation where meaningful | ~200 ms |
| Loading | OCR box outlines shimmer, translation fills block-by-block (progressive) | data-driven |
| Success (copy/save) | Check morph + tiny confetti-free spark burst | ~400 ms |
| Error | Gentle shake (once) + card tint, never flashing | ~300 ms |
| Tab/menu switch | Icon morph + label slide + indicator spring | ~280 ms |
| FAB / main action | Morph to result header via shared element | ~400 ms |
| Empty states | Looping soft illustration motion (Lottie-free, Compose-drawn), pauses off-screen | ambient |

## Rules
- 60 fps target on mid device, 120 Hz aware; no frame >16 ms in scripted interactions (perfetto gate).
- No animation blocks input; every animation is interruptible.
- Ambient animations stop when screen off, battery saver on, or reduced motion enabled.
- Haptics paired sparingly: bubble appear (light), block tap (tick), copy success (double tick), slider detents.
- Screenshot/visual QA captures mid-animation frames to catch clipping/RTL mirroring bugs.
