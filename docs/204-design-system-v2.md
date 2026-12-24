# Design System 2.0 — spacious, lively, animated everywhere (stage 71)

## Tokens (`ui/theme/DesignTokens.kt`, `Theme.kt`)
- Spacing scale: 4/8/12/16/24/32/48 dp; screen padding 24dp; 48dp touch targets; 24dp card radius.
- Motion: 80/150/250/400 ms; spring presets Standard (380/0.78), Emphasized (300/0.68), Gentle (180/0.9); press scale 0.97, card press 0.99; reduced-motion returns 1.0 and caps animation to fades ≤120ms.
- Colour: light/dark/high-contrast palettes preserved, all WCAG-checked in `DesignTokensTest`.
- Typography: Vazirmatn for Persian (RTL), system sans pairing for Latin/Cyrillic ru/en selected from app locale; line heights tuned per script.

## DS2 components (`ui/ds2/AnimatedComponents.kt`)
- `DsButton` (primary/secondary/tonal/text): spring press scale, ripple, loading spinner morph, success check morph, subtle one-shot error shake, disabled alpha + semantics; interruptible and reduced-motion safe.
- `DsCard`: soft press scale with card ripple; `DsChip`: spring selection/press; `ShimmerBox`: infinite shimmer disabled under reduced motion.
- `ComponentGalleryScreen`: internal gallery of every component state, accessible from Settings → Advanced (hidden advanced power); included in visual snapshot CI.

## Applied to production
- Home primary action + onboarding next/start use `DsButton`; Home action cards use `DsCard`.
- Bottom navigation icon selection springs; screen transitions keep shared fade/scale within 260ms critical path budget.
- Remaining v1 Material buttons inherit DS2 tokens/theme and are progressively rebuilt in stages 72/75.

## Screenshots/QA
- CI `visual` job renders 192 deterministic SVG snapshots (16 screens × fa/ru/en × light/dark × 1.0/1.3 font) as artifact `visual-snapshots`.
- Human device visual review of animation frames remains a device-lab checklist item (documented, not claimed).
- Tests: `DesignSystem2Test` (spacing/motion/spring/press scale bounds) + existing contrast/motion tests.
