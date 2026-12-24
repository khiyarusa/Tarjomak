# Corpus review rubric (human adequacy gate)

Reviews are done by a native Persian/Russian speaker on dummy-data screenshots only.
Each target block is rated 1–5:

1. Wrong or dangerous meaning
2. Mostly wrong, key information missing
3. Understandable with noticeable errors
4. Correct everyday meaning, minor awkwardness
5. Natural and accurate

Release gates (see `corpus/quality_manifest.json`):
- median adequacy ≥ 4.0 on everyday set;
- numbers, URLs, negation and payment/medical-like terms preserved (≥ 98% numeric preservation);
- original text always available; low-confidence/needs-review blocks marked.

Record review date, reviewer language, corpus commit, sample size and median in PROGRESS.
Machine translation must never be labeled "human quality" without this review.
