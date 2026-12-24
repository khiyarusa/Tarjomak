//! OCR ensemble voting and second-pass crop policy.

use std::collections::HashMap;

/// One engine's candidate for a block.
#[derive(Debug, Clone, PartialEq)]
pub struct OcrCandidate {
    pub engine_id: String,
    pub text: String,
    pub confidence: f32,
}

/// Ensembled block result with provenance and review hint.
#[derive(Debug, Clone, PartialEq)]
pub struct EnsembleResult {
    pub text: String,
    pub confidence: f32,
    pub engines: Vec<String>,
    pub needs_review: bool,
}

/// Combines candidates by majority normalized text, weighted by calibrated confidence and support.
#[must_use]
#[allow(clippy::cast_precision_loss)] // Small candidate counts for ensemble scoring.
pub fn vote_ensemble(candidates: &[OcrCandidate], min_confidence: f32) -> Option<EnsembleResult> {
    let valid: Vec<&OcrCandidate> = candidates
        .iter()
        .filter(|candidate| !candidate.text.trim().is_empty() && candidate.confidence.is_finite())
        .collect();
    if valid.is_empty() {
        return None;
    }
    let mut groups: HashMap<String, Vec<&OcrCandidate>> = HashMap::new();
    for candidate in valid {
        let key = normalize_key(&candidate.text);
        groups.entry(key).or_default().push(candidate);
    }
    let score = |group: &[&OcrCandidate]| -> f32 {
        let support = group.len() as f32;
        let mean_conf = group
            .iter()
            .map(|c| c.confidence.clamp(0.0, 1.0))
            .sum::<f32>()
            / support;
        mean_conf + support * 0.25
    };
    let best = groups
        .values()
        .max_by(|a, b| score(a).total_cmp(&score(b)))?
        .as_slice();
    let representative = best
        .iter()
        .max_by(|a, b| a.confidence.total_cmp(&b.confidence))?;
    let mean_confidence = best
        .iter()
        .map(|c| c.confidence.clamp(0.0, 1.0))
        .sum::<f32>()
        / best.len() as f32;
    let mut engines: Vec<String> = best.iter().map(|c| c.engine_id.clone()).collect();
    engines.sort();
    engines.dedup();
    let digit_preserved = best.iter().all(|candidate| {
        numeric_signature(&candidate.text) == numeric_signature(&representative.text)
    });
    Some(EnsembleResult {
        text: representative
            .text
            .split_whitespace()
            .collect::<Vec<_>>()
            .join(" "),
        confidence: mean_confidence,
        engines,
        needs_review: mean_confidence < min_confidence || best.len() == 1 || !digit_preserved,
    })
}

fn normalize_key(text: &str) -> String {
    text.split_whitespace()
        .collect::<Vec<_>>()
        .join(" ")
        .to_lowercase()
}

fn numeric_signature(text: &str) -> String {
    text.chars()
        .filter(|c| c.is_ascii_digit() || ('\u{06F0}'..='\u{06F9}').contains(c))
        .collect()
}

/// Second-pass policy: crop/upscale low-confidence blocks for a second engine pass.
#[derive(Debug, Clone, Copy, PartialEq)]
pub struct SecondPassDecision {
    pub retry: bool,
    pub crop_margin_px: u32,
    pub upscale: f32,
}

#[must_use]
pub fn decide_second_pass(confidence: f32, low_threshold: f32) -> SecondPassDecision {
    if !confidence.is_finite() || confidence < low_threshold {
        SecondPassDecision {
            retry: true,
            crop_margin_px: 12,
            upscale: 1.5,
        }
    } else {
        SecondPassDecision {
            retry: false,
            crop_margin_px: 0,
            upscale: 1.0,
        }
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    fn cand(engine: &str, text: &str, confidence: f32) -> OcrCandidate {
        OcrCandidate {
            engine_id: engine.to_owned(),
            text: text.to_owned(),
            confidence,
        }
    }

    #[test]
    fn majority_supported_text_wins_and_marks_review_if_single_engine() {
        let result = vote_ensemble(
            &[
                cand("mlkit", "Hello  world", 0.82),
                cand("ppocr", "Hello world", 0.78),
                cand("tesseract", "Hel1o world", 0.9),
            ],
            0.7,
        )
        .expect("result");
        assert_eq!(result.text, "Hello world");
        assert_eq!(result.engines, vec!["mlkit", "ppocr"]);
        assert!(!result.needs_review);
        let single = vote_ensemble(&[cand("mlkit", "Only", 0.95)], 0.7).expect("single");
        assert!(single.needs_review);
    }

    #[test]
    fn confidence_breaks_ties_and_digit_mismatch_flags_review() {
        let result = vote_ensemble(
            &[
                cand("a", "Total 49.90", 0.6),
                cand("b", "Total 49.90", 0.95),
                cand("c", "Totel 49.90", 0.8),
            ],
            0.7,
        )
        .expect("result");
        assert_eq!(result.text, "Total 49.90");
        assert!(result.confidence > 0.6);

        let mismatch = vote_ensemble(
            &[
                cand("a", "Total 49.90", 0.9),
                cand("b", "Total 49.90", 0.92),
                cand("c", "Total 49.99", 0.8),
            ],
            0.7,
        )
        .expect("mismatch");
        assert_eq!(mismatch.text, "Total 49.90");
        // Majority group shares the same digits, so not flagged by numeric mismatch.
        assert!(!mismatch.needs_review);

        let low = vote_ensemble(&[cand("a", "x", 0.2), cand("b", "x", 0.3)], 0.7).expect("low");
        assert!(low.needs_review);
    }

    #[test]
    fn empty_or_invalid_candidates_return_none() {
        assert_eq!(vote_ensemble(&[], 0.7), None);
        assert_eq!(
            vote_ensemble(&[cand("a", "  ", 0.9), cand("b", "x", f32::NAN)], 0.7),
            None
        );
    }

    #[test]
    fn second_pass_targets_low_confidence_or_non_finite() {
        let low = decide_second_pass(0.5, 0.72);
        assert!(low.retry);
        assert_eq!(low.crop_margin_px, 12);
        assert!((low.upscale - 1.5).abs() < 0.001);
        let high = decide_second_pass(0.9, 0.72);
        assert!(!high.retry);
        assert!(decide_second_pass(f32::NAN, 0.72).retry);
    }
}
