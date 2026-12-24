//! Paragraph/sentence reconstruction with UI-element separation and placeholder protection.

use crate::grouping::{GroupKind, TextGroup};
use crate::placeholder::{protect_placeholders, restore_placeholders, Placeholder};

/// Reconstructed translation unit.
#[derive(Debug, Clone, PartialEq, Eq)]
pub struct ResultSegment {
    pub group_id: String,
    pub kind: GroupKind,
    pub text: String,
    pub placeholders: Vec<Placeholder>,
}

impl ResultSegment {
    /// Restores protected spans after MT.
    #[must_use]
    pub fn restore(&self, translated: &str) -> String {
        restore_placeholders(translated, &self.placeholders)
    }
}

/// Reconstructs wrapped paragraph text, preserving separate UI controls (button/label/title) as slices.
#[must_use]
pub fn reconstruct_segments(groups: &[TextGroup]) -> Vec<ResultSegment> {
    let mut segments = Vec::new();
    for group in groups {
        let joined = if group.kind == GroupKind::Body {
            join_wrapped_text(&group.merged_text)
        } else {
            group
                .merged_text
                .split_whitespace()
                .collect::<Vec<_>>()
                .join(" ")
        };
        if joined.is_empty() {
            continue;
        }
        let protected = protect_placeholders(&joined);
        segments.push(ResultSegment {
            group_id: group.id.clone(),
            kind: group.kind,
            text: protected.text,
            placeholders: protected.placeholders,
        });
    }
    segments
}

/// Splits reconstructed body text into sentence-level units for translation batching.
#[must_use]
pub fn split_paragraph_sentences(groups: &[TextGroup]) -> Vec<String> {
    let mut result = Vec::new();
    for group in groups {
        let joined = join_wrapped_text(&group.merged_text);
        if joined.is_empty() {
            continue;
        }
        if group.kind == GroupKind::Body {
            result.extend(crate::pipeline::segment_sentences(&joined));
        } else {
            result.push(joined);
        }
    }
    result
}

fn join_wrapped_text(text: &str) -> String {
    let mut output = String::with_capacity(text.len());
    for raw_line in text.lines() {
        let line = raw_line.trim();
        if line.is_empty() {
            continue;
        }
        if output.is_empty() {
            output.push_str(line);
        } else if output.ends_with('-') && !output.ends_with(" -") {
            output.pop();
            output.push_str(line);
        } else {
            output.push(' ');
            output.push_str(line);
        }
    }
    output.split_whitespace().collect::<Vec<_>>().join(" ")
}

#[cfg(test)]
mod tests {
    use super::*;
    use crate::ocr::NormalizedBox;

    fn group(id: &str, kind: GroupKind, text: &str) -> TextGroup {
        TextGroup {
            id: id.to_owned(),
            block_indices: Vec::new(),
            reading_order: 0,
            kind,
            merged_text: text.to_owned(),
            bounds: NormalizedBox {
                x: 0.0,
                y: 0.0,
                width: 1.0,
                height: 0.1,
            },
        }
    }

    #[test]
    fn reconstructs_body_lines_and_separates_buttons() {
        let groups = vec![
            group(
                "g0",
                GroupKind::Body,
                "This is a long para-\ngraph with a URL https://example.com and number 42.",
            ),
            group("g1", GroupKind::Button, "Save  changes"),
            group("g2", GroupKind::Label, "Wi-Fi"),
        ];
        let segments = reconstruct_segments(&groups);
        assert_eq!(segments.len(), 3);
        assert_eq!(segments[0].kind, GroupKind::Body);
        assert!(segments[0].text.contains("paragraph"));
        assert!(!segments[0].text.contains("24"));
        assert!(segments[0]
            .placeholders
            .iter()
            .any(|p| p.original == "https://example.com"));
        assert_eq!(segments[1].text, "Save changes");
        assert_eq!(segments[2].restore(&segments[2].text), "Wi-Fi");
        assert_eq!(segments[2].placeholders[0].original, "Wi-Fi");
        assert_eq!(
            segments[0].restore(&segments[0].text),
            "This is a long paragraph with a URL https://example.com and number 42."
        );
    }

    #[test]
    fn splits_body_into_sentences_but_keeps_ui_whole() {
        let groups = vec![
            group(
                "g0",
                GroupKind::Body,
                "Hello world. How are you? Price 3.14!",
            ),
            group("g1", GroupKind::Button, "Open settings"),
        ];
        let sentences = split_paragraph_sentences(&groups);
        assert_eq!(
            sentences,
            vec![
                "Hello world.",
                "How are you?",
                "Price 3.14!",
                "Open settings"
            ]
        );
    }

    #[test]
    fn empty_groups_produce_no_segments() {
        let groups = vec![group("g0", GroupKind::Body, "   ")];
        assert_eq!(reconstruct_segments(&groups).len(), 0);
        assert_eq!(split_paragraph_sentences(&groups).len(), 0);
    }
}
