# Architecture Decisions

> تصمیم‌های معماری و دلیل‌ها

## ADR-001 Kotlin UI + Rust core

Native Compose for Android quality; Rust for deterministic logic/perf. Rejected: full Rust UI (overlay/service friction), Flutter/React Native (overlay, service, native model integration pain, owner wants Rust).

## ADR-002 Bergamot over ML Kit Translate

Bundlable, MPL-2.0, no runtime download, no INTERNET. ML Kit Translate cannot bundle models and adds logging transport.

## ADR-003 MediaStore observer over accessibility

Accessibility scraping is policy/trust risky and brittle. MediaStore + explicit permission + zero-permission paths is honest and store-defensible.

## ADR-004 No INTERNET in offline flavor

Strongest privacy proof; CI-enforced. Pack updates via app updates or file import.
