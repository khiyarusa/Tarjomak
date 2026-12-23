# Data Contracts

> قراردادهای داده بین Kotlin و Rust

## OcrBlock

id, text, box(normalized x,y,w,h), confidence 0..1, lines[], languageHint, script

## TextGroup

id, blockIds, readingOrder, kind(button/label/body/title), mergedText, box

## TranslatedGroup

groupId, sourceText, translatedText, direction, pivot(bool), qualityFlags, placeholdersRestored

## CardLayout

groupId, rect, fontSizeSp, lines, contrastMode, overflow

## Errors

Typed enum; no stringly-typed errors across FFI; UI maps to fa/ru/en human messages

## Versioning

contractVersion in every payload; breaking change requires migration + snapshot tests
