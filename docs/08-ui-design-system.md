# UI Design System

> رابط کاربری زنده، رنگی و مرتب

## Direction

Material 3 Expressive-inspired, custom palette: deep teal + warm amber accent + soft cream surfaces (light) / rich charcoal-teal (dark). Rounded 20–28dp shapes, spring physics on cards/bubble, subtle gradient mesh home header, animated logo mark (speech bubble + spark), haptic ticks on bubble appear/block tap. Lively, never childish; calm when reading.

## Screens

Onboarding (3 cards: offline promise, screenshot suggestion opt-in, sample try), Home (big translate actions, recent, pack status), Result, History, Glossary, Settings, Privacy dashboard, Diagnostics, About/licenses. Home has ≤ 3 primary actions; advanced settings nested.

## Motion

Shared-element image transition home→result, staggered card pop-in (respect reduced-motion), bubble spring with overshoot, slider with haptic detents. Motion budget: no jank > 16 ms frames on mid device in result screen scroll/zoom (perfetto check).

## Typography & i18n

Vazirmatn variable font; fa default when system fa, else en; in-app switch fa/en with full RTL/LTR mirroring; numerals policy setting; strings in `strings.xml` fa+en, no hard-coded UI text; plurals and bidi-safe placeholders tested.

## Accessibility

TalkBack order = reading order, block cards focusable with original+translation announcement, 48dp targets, dynamic type to 200%, reduced motion, high-contrast theme option, confidence shown with icon+word.
