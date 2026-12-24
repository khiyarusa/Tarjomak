//! Candidate reranking with placeholder, length, repetition, numeric and negation checks.

/// Candidate translation from an engine.
#[derive(Debug, Clone, PartialEq)]
pub struct Candidate {
    pub text: String,
    pub engine_id: String,
    pub raw_score: f32,
}

/// Risk flags found during reranking.
#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub enum RerankFlag {
    MissingPlaceholder,
    NumericMismatch,
    NegationLost,
    TooLong,
    Repetition,
    Empty,
}

/// Selected candidate plus score and risk flags.
#[derive(Debug, Clone, PartialEq)]
pub struct RerankResult {
    pub text: String,
    pub engine_id: String,
    pub score: f32,
    pub flags: Vec<RerankFlag>,
}

/// Reranks candidates and chooses the safest highest-scoring one.
#[must_use]
pub fn rerank(
    candidates: &[Candidate],
    source: &str,
    required_tokens: &[String],
    max_length_ratio: f32,
) -> Option<RerankResult> {
    candidates
        .iter()
        .map(|candidate| score_candidate(candidate, source, required_tokens, max_length_ratio))
        .max_by(|a, b| {
            a.score
                .total_cmp(&b.score)
                .then_with(|| a.text.cmp(&b.text))
        })
}

#[allow(clippy::cast_precision_loss)] // Length ratio heuristic for reranking.
fn score_candidate(
    candidate: &Candidate,
    source: &str,
    required_tokens: &[String],
    max_length_ratio: f32,
) -> RerankResult {
    let mut score = if candidate.raw_score.is_finite() {
        candidate.raw_score.clamp(0.0, 1.0)
    } else {
        0.0
    };
    let mut flags = Vec::new();
    if candidate.text.trim().is_empty() {
        flags.push(RerankFlag::Empty);
        return RerankResult {
            text: candidate.text.clone(),
            engine_id: candidate.engine_id.clone(),
            score: -100.0,
            flags,
        };
    }
    if required_tokens
        .iter()
        .any(|token| !candidate.text.contains(token.as_str()))
    {
        flags.push(RerankFlag::MissingPlaceholder);
        score -= 1.0;
    }
    if numeric_signature(source) != numeric_signature(&candidate.text) {
        flags.push(RerankFlag::NumericMismatch);
        score -= 0.5;
    }
    if has_negation(source) && !has_negation(&candidate.text) {
        flags.push(RerankFlag::NegationLost);
        score -= 0.35;
    }
    let source_len = source.chars().count().max(1);
    let candidate_len = candidate.text.chars().count();
    let ratio_limit = max_length_ratio.max(1.0);
    if candidate_len > 0 && (candidate_len as f32 / source_len as f32) > ratio_limit * 4.0 {
        flags.push(RerankFlag::TooLong);
        score -= 0.2;
    }
    if has_repetition(&candidate.text) {
        flags.push(RerankFlag::Repetition);
        score -= 0.15;
    }
    RerankResult {
        text: candidate.text.clone(),
        engine_id: candidate.engine_id.clone(),
        score,
        flags,
    }
}

fn numeric_signature(text: &str) -> String {
    text.chars()
        .filter(|ch| ch.is_ascii_digit() || ('\u{06F0}'..='\u{06F9}').contains(ch))
        .collect()
}

fn has_negation(text: &str) -> bool {
    let lower = text.to_lowercase();
    [
        "not", "no ", "never", "none", "cannot", "نیست", "نه ", "نمی",
    ]
    .iter()
    .any(|marker| lower.contains(marker))
}

fn has_repetition(text: &str) -> bool {
    let words: Vec<&str> = text.split_whitespace().collect();
    words
        .windows(4)
        .any(|window| window[0] == window[1] && window[1] == window[2] && window[2] == window[3])
}

#[cfg(test)]
mod tests {
    use super::*;

    fn cand(engine: &str, text: &str, score: f32) -> Candidate {
        Candidate {
            text: text.to_owned(),
            engine_id: engine.to_owned(),
            raw_score: score,
        }
    }

    #[test]
    fn placeholder_preservation_beats_slightly_higher_raw_score() {
        let source = "Pay __TM_0__ to Amin";
        let result = rerank(
            &[
                cand("a", "پرداخت به امین", 0.95),
                cand("b", "پرداخت __TM_0__ به امین", 0.80),
            ],
            source,
            &["__TM_0__".to_owned()],
            2.0,
        )
        .expect("result");
        assert_eq!(result.text, "پرداخت __TM_0__ به امین");
        assert_eq!(result.flags.len(), 0);
    }

    #[test]
    fn numeric_and_negation_loss_are_flagged_and_penalized() {
        let source = "Do not pay 49.90";
        let bad = rerank(&[cand("a", "پرداخت 49.90", 0.9)], source, &[], 2.0).expect("bad");
        assert!(bad.flags.contains(&RerankFlag::NegationLost));
        assert_eq!(
            bad.flags
                .iter()
                .filter(|f| **f == RerankFlag::NegationLost)
                .count(),
            1
        );

        let wrong_number =
            rerank(&[cand("a", "پرداخت نکنید 49.99", 0.9)], source, &[], 2.0).expect("number");
        assert!(wrong_number.flags.contains(&RerankFlag::NumericMismatch));
        assert!(wrong_number.score < 0.7);
    }

    #[test]
    fn repetition_length_and_empty_are_handled() {
        let repeated =
            rerank(&[cand("a", "سلام سلام سلام سلام", 0.9)], "hello", &[], 2.0).expect("repeat");
        assert!(repeated.flags.contains(&RerankFlag::Repetition));
        let long = rerank(&[cand("a", &"x".repeat(100), 0.9)], "hi", &[], 1.0).expect("long");
        assert!(long.flags.contains(&RerankFlag::TooLong));
        let empty = rerank(&[cand("a", "  ", 0.9)], "hi", &[], 2.0).expect("empty");
        assert!(empty.flags.contains(&RerankFlag::Empty));
        assert_eq!(rerank(&[], "hi", &[], 2.0), None);
    }
}
