# Overlay Layout Algorithm

> الگوریتم چیدمان کارت‌های ترجمه

## Fit

Start from OCR box, expand vertically within neighbors, binary-search font size to fit translated lines, min 11sp equivalent at image scale

## Overflow

If still overflowing: card grows with scroll hint + tap expands; never clip silently

## Contrast

Sample background luminance behind box; choose light/dark card; verify contrast ratio ≥4.5 for body text

## Bidi

Paragraph direction by target language; embedded LTR runs isolated; numbers keep logical order
