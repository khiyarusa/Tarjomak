//! Evaluation metrics and regression gates for translation corpora.

/// One evaluation example.
#[derive(Debug, Clone, PartialEq)]
pub struct EvalCase {
    pub source: String,
    pub hypothesis: String,
    pub reference: String,
    pub required_tokens: Vec<String>,
}

/// Aggregate corpus report (signals; human adequacy remains the release gate).
#[derive(Debug, Clone, Copy, PartialEq)]
pub struct EvalReport {
    pub cases: usize,
    pub mean_char_f1: f32,
    pub token_preservation: f32,
    pub numeric_preservation: f32,
    pub mean_length_ratio: f32,
}

/// Regression thresholds.
#[derive(Debug, Clone, Copy, PartialEq)]
pub struct EvalThresholds {
    pub min_char_f1: f32,
    pub min_token_preservation: f32,
    pub min_numeric_preservation: f32,
    pub max_length_ratio: f32,
}

/// Character n-gram F1 score.
#[must_use]
#[allow(clippy::cast_precision_loss)] // Small corpus metrics for regression signals.
pub fn char_ngram_f1(candidate: &str, reference: &str, n: usize) -> f32 {
    if candidate == reference {
        return 1.0;
    }
    let n = n.max(1);
    let a = ngrams(candidate, n);
    let b = ngrams(reference, n);
    if a.is_empty() || b.is_empty() {
        return 0.0;
    }
    let overlap = a.iter().filter(|gram| b.contains(*gram)).count() as f32;
    let precision = overlap / a.len() as f32;
    let recall = overlap / b.len() as f32;
    if precision + recall == 0.0 {
        0.0
    } else {
        2.0 * precision * recall / (precision + recall)
    }
}

/// Evaluates a set of cases; returns None for empty corpus.
#[must_use]
#[allow(clippy::cast_precision_loss)]
pub fn evaluate_cases(cases: &[EvalCase]) -> Option<EvalReport> {
    if cases.is_empty() {
        return None;
    }
    let count = cases.len() as f32;
    let mut f1_sum = 0.0;
    let mut token_ok = 0usize;
    let mut token_total = 0usize;
    let mut numeric_ok = 0usize;
    let mut numeric_total = 0usize;
    let mut length_ratio_sum = 0.0;
    for case in cases {
        f1_sum += char_ngram_f1(&case.hypothesis, &case.reference, 2);
        for token in &case.required_tokens {
            token_total += 1;
            if case.hypothesis.contains(token.as_str()) {
                token_ok += 1;
            }
        }
        let source_numbers = numbers(&case.source);
        let hypothesis_numbers = numbers(&case.hypothesis);
        let reference_numbers = numbers(&case.reference);
        for number in &source_numbers {
            numeric_total += 1;
            if hypothesis_numbers.contains(number) && reference_numbers.contains(number) {
                numeric_ok += 1;
            }
        }
        let ref_len = case.reference.chars().count().max(1) as f32;
        length_ratio_sum += case.hypothesis.chars().count() as f32 / ref_len;
    }
    Some(EvalReport {
        cases: cases.len(),
        mean_char_f1: f1_sum / count,
        token_preservation: if token_total == 0 {
            1.0
        } else {
            token_ok as f32 / token_total as f32
        },
        numeric_preservation: if numeric_total == 0 {
            1.0
        } else {
            numeric_ok as f32 / numeric_total as f32
        },
        mean_length_ratio: length_ratio_sum / count,
    })
}

/// Checks regression gates; human adequacy review is still required separately.
#[must_use]
pub fn passes_regression(report: &EvalReport, thresholds: &EvalThresholds) -> bool {
    report.cases > 0
        && report.mean_char_f1 >= thresholds.min_char_f1
        && report.token_preservation >= thresholds.min_token_preservation
        && report.numeric_preservation >= thresholds.min_numeric_preservation
        && report.mean_length_ratio <= thresholds.max_length_ratio
}

fn ngrams(text: &str, n: usize) -> Vec<String> {
    let chars: Vec<char> = text.chars().collect();
    if chars.len() < n {
        return vec![text.to_owned()];
    }
    chars
        .windows(n)
        .map(|window| window.iter().collect())
        .collect()
}

fn numbers(text: &str) -> Vec<String> {
    let mut out = Vec::new();
    let mut current = String::new();
    for ch in text.chars() {
        if ch.is_ascii_digit() || ('\u{06F0}'..='\u{06F9}').contains(&ch) {
            current.push(ch);
        } else if !current.is_empty() {
            out.push(std::mem::take(&mut current));
        }
    }
    if !current.is_empty() {
        out.push(current);
    }
    out
}

#[cfg(test)]
mod tests {
    use super::*;

    fn sample_case() -> EvalCase {
        EvalCase {
            source: "Price 49.90 https://example.com".to_owned(),
            hypothesis: "قیمت 49.90 https://example.com".to_owned(),
            reference: "قیمت 49.90 https://example.com".to_owned(),
            required_tokens: vec!["49.90".to_owned(), "https://example.com".to_owned()],
        }
    }

    #[test]
    fn char_f1_equals_one_for_exact_and_zero_for_disjoint() {
        assert_eq!(char_ngram_f1("سلام", "سلام", 2), 1.0);
        assert_eq!(char_ngram_f1("abc", "xyz", 2), 0.0);
        assert!(char_ngram_f1("سلام دنیا", "سلام", 2) > 0.5);
        assert_eq!(char_ngram_f1("", "x", 2), 0.0);
    }

    #[test]
    fn report_computes_preservation_and_length_ratios() {
        let report = evaluate_cases(&[sample_case(), sample_case()]).expect("report");
        assert_eq!(report.cases, 2);
        assert!((report.mean_char_f1 - 1.0).abs() < 0.0001);
        assert!((report.token_preservation - 1.0).abs() < 0.0001);
        assert!((report.numeric_preservation - 1.0).abs() < 0.0001);
        assert!((report.mean_length_ratio - 1.0).abs() < 0.0001);
        assert_eq!(evaluate_cases(&[]), None);
    }

    #[test]
    fn regression_gate_fails_on_lost_numbers_or_low_f1() {
        let thresholds = EvalThresholds {
            min_char_f1: 0.8,
            min_token_preservation: 0.95,
            min_numeric_preservation: 0.98,
            max_length_ratio: 2.0,
        };
        let good = evaluate_cases(&[sample_case()]).expect("good");
        assert!(passes_regression(&good, &thresholds));
        let bad_case = EvalCase {
            source: "Pay 49.90".to_owned(),
            hypothesis: "پرداخت 49".to_owned(),
            reference: "پرداخت 49.90".to_owned(),
            required_tokens: vec!["49.90".to_owned()],
        };
        let bad = evaluate_cases(&[bad_case]).expect("bad");
        assert!(!passes_regression(&bad, &thresholds));
    }
}
