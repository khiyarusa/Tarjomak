# Result UI & Overlay

> صفحه نتیجه: ترجمه روی همان تصویر

## Layout

Full-screen image canvas (zoom/pan, double-tap), Persian cards anchored to OCR boxes with soft shadow and slight translucency; card text auto-fits (Rust layout), minimum readable size, overflow → tap to expand. Top bar: direction switch, before/after slider, copy all, share, overflow (edit, glossary, history save, settings). Bottom sheet on block tap: original, translation, confidence, copy, edit+retranslate, add to glossary, speak (system TTS if available, optional).

## Comparison modes

- **Overlay** (default): translated cards on image.
- **Slider**: drag to wipe original ↔ translated rendering.
- **Hold to peek**: press-and-hold hides cards.
- **Text list**: reading-order list of original/translation pairs for accessibility and copy.

## Rendering rules

- RTL text shaping with proper bidi for mixed numbers/English terms; font: Vazirmatn (bundled, OFL) for Persian, system/Inter for Latin.
- Card background sampled for contrast (light card on dark area and vice versa) with WCAG-ish contrast check in layout code.
- Exported translated image renders off-screen at original resolution, watermark-free, metadata stripped.

## States

Loading skeleton with shimmering block outlines (OCR boxes appear first, translations fill in progressively), partial failure per block, empty OCR, missing pack, cancelled. Progressive fill is required: user sees value before the slowest block finishes.
