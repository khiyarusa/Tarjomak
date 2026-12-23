---
name: security-mobile
description: Image decoder safety, pack tampering, backup exclusion
---

# security-mobile

Use this skill when working on: Image decoder safety, pack tampering, backup exclusion.

## Rules
- Read the relevant stage file and docs before changing code.
- Keep changes inside stage scope; add tests for every behavior change.
- Offline flavor must never gain INTERNET permission, analytics, or trackers.
- User-visible text needs fa+en strings and RTL/LTR check.
- A stage is done only with pushed commit + green CI + PROGRESS evidence.
- Never claim quality/performance without measured evidence.
