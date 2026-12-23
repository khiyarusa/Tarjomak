//! Deterministic pipeline helpers: sentence segmentation, cache keys and job phases.

use crate::pack::sha256_hex;

const ABBREVIATIONS: [&str; 11] = [
    "mr", "mrs", "ms", "dr", "prof", "etc", "e.g", "i.e", "vs", "no", "st",
];

/// Splits text into sentences while preserving decimals and common abbreviations.
#[must_use]
pub fn segment_sentences(text: &str) -> Vec<String> {
    let chars: Vec<char> = text.chars().collect();
    let mut sentences = Vec::new();
    let mut index = 0usize;
    while index < chars.len() {
        while index < chars.len() && chars[index].is_whitespace() {
            index += 1;
        }
        if index >= chars.len() {
            break;
        }
        let start = index;
        let mut emitted = false;
        while index < chars.len() {
            let ch = chars[index];
            if ch == '\n' || ch == '\r' {
                push_trimmed(&mut sentences, &chars[start..index]);
                index += 1;
                emitted = true;
                break;
            }
            if is_sentence_terminator(ch) {
                if ch == '.'
                    && (is_decimal_point(&chars, index)
                        || is_abbreviation(&chars[start..index])
                        || is_dotted_abbreviation(&chars, index))
                {
                    index += 1;
                    continue;
                }
                index += 1;
                while index < chars.len() && is_sentence_terminator(chars[index]) {
                    index += 1;
                }
                push_trimmed(&mut sentences, &chars[start..index]);
                emitted = true;
                break;
            }
            index += 1;
        }
        if !emitted {
            push_trimmed(&mut sentences, &chars[start..index]);
        }
    }
    sentences
}

fn push_trimmed(sentences: &mut Vec<String>, slice: &[char]) {
    let value: String = slice.iter().collect();
    let trimmed = value.trim();
    if !trimmed.is_empty() {
        sentences.push(trimmed.to_owned());
    }
}

fn is_sentence_terminator(ch: char) -> bool {
    matches!(ch, '.' | '!' | '?' | '\u{061F}' | '\u{061B}' | '\u{2026}')
}

fn is_decimal_point(chars: &[char], index: usize) -> bool {
    let previous_is_digit = index > 0 && chars[index - 1].is_ascii_digit();
    let next_is_digit = chars.get(index + 1).is_some_and(char::is_ascii_digit);
    previous_is_digit && next_is_digit
}

fn is_dotted_abbreviation(chars: &[char], index: usize) -> bool {
    if index == 0 || index + 2 >= chars.len() {
        return false;
    }
    let previous = chars[index - 1];
    let next = chars[index + 1];
    if !previous.is_ascii_alphabetic() || !next.is_ascii_alphabetic() || chars[index + 2] != '.' {
        return false;
    }
    let pair = format!(
        "{}{}",
        previous.to_ascii_lowercase(),
        next.to_ascii_lowercase()
    );
    matches!(pair.as_str(), "eg" | "ie")
}

fn is_abbreviation(prefix: &[char]) -> bool {
    let value: String = prefix.iter().collect();
    let token = value
        .split_whitespace()
        .last()
        .unwrap_or("")
        .trim_matches(|ch: char| !ch.is_alphanumeric() && ch != '.')
        .to_lowercase();
    let without_dot = token.trim_end_matches('.');
    ABBREVIATIONS.contains(&without_dot)
}

/// Builds a deterministic cache key from image, versions and direction.
#[must_use]
pub fn cache_key(
    image_hash: &str,
    ocr_version: &str,
    model_version: &str,
    glossary_version: &str,
    direction: &str,
) -> String {
    let joined =
        format!("{image_hash}|{ocr_version}|{model_version}|{glossary_version}|{direction}");
    sha256_hex(joined.as_bytes())
}

/// Translation job phases from the state machine in docs/31-state-machines.md.
#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub enum JobPhase {
    Queued,
    Ocr,
    Grouping,
    Translating,
    Layout,
    Done,
    PartialFailure,
    Cancelled,
    Failed,
}

impl JobPhase {
    #[must_use]
    pub fn is_terminal(self) -> bool {
        matches!(
            self,
            Self::Done | Self::PartialFailure | Self::Cancelled | Self::Failed
        )
    }
}

/// Progress snapshot for a translation job.
#[derive(Debug, Clone, PartialEq)]
pub struct JobProgress {
    pub phase: JobPhase,
    pub completed: usize,
    pub total: usize,
}

impl JobProgress {
    #[must_use]
    #[allow(clippy::cast_precision_loss)] // Progress counts fit in f32 for UI ratios.
    pub fn ratio(&self) -> f32 {
        if self.total == 0 {
            return 0.0;
        }
        (self.completed.min(self.total) as f32) / (self.total as f32)
    }
}

#[cfg(test)]
mod tests {
    use proptest::prelude::*;

    use super::*;

    #[test]
    fn segments_english_and_preserves_decimals_and_abbreviations() {
        let sentences = segment_sentences(
            "Hello world. How are you? Price is 3.14 dollars! Dr. Amin visited. E.g. this works?!",
        );
        assert_eq!(
            sentences,
            vec![
                "Hello world.",
                "How are you?",
                "Price is 3.14 dollars!",
                "Dr. Amin visited.",
                "E.g. this works?!"
            ]
        );
    }

    #[test]
    fn segments_persian_and_newlines() {
        let sentences = segment_sentences("سلام. حال شما؟ خوبم؛ ممنون!\nخط بعدی");
        assert_eq!(
            sentences,
            vec!["سلام.", "حال شما؟", "خوبم؛", "ممنون!", "خط بعدی"]
        );
        assert_eq!(segment_sentences("   ").len(), 0);
    }

    #[test]
    fn cache_key_is_deterministic_and_sensitive() {
        let base = cache_key("img", "ocr1", "model1", "g1", "en->fa");
        assert_eq!(base.len(), 64);
        assert_eq!(base, cache_key("img", "ocr1", "model1", "g1", "en->fa"));
        assert_ne!(base, cache_key("img2", "ocr1", "model1", "g1", "en->fa"));
        assert_ne!(base, cache_key("img", "ocr1", "model1", "g1", "fa->en"));
    }

    #[test]
    fn job_progress_clamps_and_flags_terminals() {
        let progress = JobProgress {
            phase: JobPhase::Translating,
            completed: 4,
            total: 3,
        };
        assert!((progress.ratio() - 1.0).abs() < f32::EPSILON);
        assert!(!JobPhase::Translating.is_terminal());
        assert!(JobPhase::Done.is_terminal());
        assert!(JobPhase::Cancelled.is_terminal());
        assert_eq!(
            JobProgress {
                phase: JobPhase::Queued,
                completed: 0,
                total: 0
            }
            .ratio(),
            0.0
        );
    }

    proptest! {
        #[test]
        fn segmentation_never_panics_and_outputs_no_empty_sentences(
            chars in prop::collection::vec(any::<char>(), 0..100)
        ) {
            let input: String = chars.into_iter().collect();
            let sentences = segment_sentences(&input);
            for sentence in &sentences {
                prop_assert!(!sentence.trim().is_empty());
            }
            let joined = sentences.join(" ");
            let input_compact: String = input.chars().filter(|ch| !ch.is_whitespace()).collect();
            let output_compact: String = joined.chars().filter(|ch| !ch.is_whitespace()).collect();
            prop_assert_eq!(input_compact, output_compact);
        }
    }
}
