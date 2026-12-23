//! Glossary matching: word-boundary aware, longest-match wins and per-entry case policy.

use aho_corasick::{AhoCorasick, AhoCorasickBuilder, MatchKind};

use crate::placeholder::{Placeholder, ProtectedText};

/// One glossary term with its preferred translation.
#[derive(Debug, Clone, PartialEq, Eq)]
pub struct GlossaryEntry {
    pub id: String,
    pub source: String,
    pub target: String,
    pub direction: String,
    pub case_sensitive: bool,
}

/// Protects glossary terms before MT; restores preferred targets afterwards.
#[must_use]
pub fn protect_glossary_terms(text: &str, entries: &[GlossaryEntry]) -> ProtectedText {
    let matches = find_matches(text, entries);
    if matches.is_empty() {
        return ProtectedText {
            text: text.to_owned(),
            placeholders: Vec::new(),
        };
    }
    let mut prefix = String::from("__GL");
    while text.contains(&prefix) {
        prefix.push('X');
    }
    prefix.push('_');
    let mut output = String::with_capacity(text.len() + matches.len() * 8);
    let mut placeholders = Vec::with_capacity(matches.len());
    let mut cursor = 0usize;
    for (index, found) in matches.iter().enumerate() {
        output.push_str(&text[cursor..found.start]);
        let token = format!("{prefix}{index}__");
        output.push_str(&token);
        placeholders.push(Placeholder {
            token,
            original: entries[found.entry_index].target.clone(),
        });
        cursor = found.end;
    }
    output.push_str(&text[cursor..]);
    ProtectedText {
        text: output,
        placeholders,
    }
}

/// Post-pass: replaces matching source terms directly with preferred targets.
#[must_use]
pub fn apply_glossary_post(text: &str, entries: &[GlossaryEntry]) -> String {
    let matches = find_matches(text, entries);
    if matches.is_empty() {
        return text.to_owned();
    }
    let mut output = String::with_capacity(text.len());
    let mut cursor = 0usize;
    for found in matches {
        output.push_str(&text[cursor..found.start]);
        output.push_str(&entries[found.entry_index].target);
        cursor = found.end;
    }
    output.push_str(&text[cursor..]);
    output
}

#[derive(Debug, Clone, Copy)]
struct FoundMatch {
    start: usize,
    end: usize,
    entry_index: usize,
}

fn find_matches(text: &str, entries: &[GlossaryEntry]) -> Vec<FoundMatch> {
    let mut candidates = Vec::new();
    collect_case_sensitive(text, entries, &mut candidates);
    collect_case_insensitive(text, entries, &mut candidates);
    candidates.sort_by(|a, b| {
        a.start
            .cmp(&b.start)
            .then_with(|| (b.end - b.start).cmp(&(a.end - a.start)))
    });
    let mut selected: Vec<FoundMatch> = Vec::new();
    for candidate in candidates {
        if !has_word_boundaries(text, candidate.start, candidate.end) {
            continue;
        }
        let overlaps = selected
            .last()
            .is_some_and(|last| candidate.start < last.end);
        if !overlaps {
            selected.push(candidate);
        }
    }
    selected
}

fn collect_case_sensitive(text: &str, entries: &[GlossaryEntry], out: &mut Vec<FoundMatch>) {
    let subset: Vec<(usize, &str)> = entries
        .iter()
        .enumerate()
        .filter(|(_, entry)| entry.case_sensitive && !entry.source.is_empty())
        .map(|(index, entry)| (index, entry.source.as_str()))
        .collect();
    run_matcher(text, &subset, out);
}

fn collect_case_insensitive(text: &str, entries: &[GlossaryEntry], out: &mut Vec<FoundMatch>) {
    let lower_text = text.to_ascii_lowercase();
    let lower_patterns: Vec<(usize, String)> = entries
        .iter()
        .enumerate()
        .filter(|(_, entry)| !entry.case_sensitive && !entry.source.is_empty())
        .map(|(index, entry)| (index, entry.source.to_ascii_lowercase()))
        .collect();
    let subset: Vec<(usize, &str)> = lower_patterns
        .iter()
        .map(|(index, pattern)| (*index, pattern.as_str()))
        .collect();
    run_matcher(&lower_text, &subset, out);
}

fn run_matcher(text: &str, patterns: &[(usize, &str)], out: &mut Vec<FoundMatch>) {
    if patterns.is_empty() {
        return;
    }
    let built: Result<AhoCorasick, _> = AhoCorasickBuilder::new()
        .match_kind(MatchKind::LeftmostLongest)
        .build(patterns.iter().map(|(_, pattern)| *pattern))
        .map_err(|_| ());
    let Ok(ac) = built else { return };
    for found in ac.find_iter(text) {
        out.push(FoundMatch {
            start: found.start(),
            end: found.end(),
            entry_index: patterns[found.pattern()].0,
        });
    }
}

fn has_word_boundaries(text: &str, start: usize, end: usize) -> bool {
    let before_ok = text[..start]
        .chars()
        .next_back()
        .is_none_or(|ch| !is_word_char(ch));
    let after_ok = text[end..]
        .chars()
        .next()
        .is_none_or(|ch| !is_word_char(ch));
    before_ok && after_ok
}

fn is_word_char(ch: char) -> bool {
    ch.is_alphanumeric() || ch == '_'
}

#[cfg(test)]
mod tests {
    use super::*;
    use crate::placeholder::restore_placeholders;

    fn entry(id: &str, source: &str, target: &str, case_sensitive: bool) -> GlossaryEntry {
        GlossaryEntry {
            id: id.to_owned(),
            source: source.to_owned(),
            target: target.to_owned(),
            direction: "any".to_owned(),
            case_sensitive,
        }
    }

    #[test]
    fn protects_and_restores_longest_match_with_word_boundaries() {
        let entries = vec![
            entry("1", "New York", "نیویورک", false),
            entry("2", "York", "یورک", false),
            entry("3", "cat", "گربه", false),
        ];
        let protected = protect_glossary_terms("New York category cat", &entries);
        assert_eq!(protected.placeholders.len(), 2);
        assert_eq!(protected.placeholders[0].original, "نیویورک");
        assert_eq!(protected.placeholders[1].original, "گربه");
        assert!(!protected.text.contains("New York"));
        assert!(protected.text.contains("category"));
        let restored = restore_placeholders(&protected.text, &protected.placeholders);
        assert_eq!(restored, "نیویورک category گربه");
    }

    #[test]
    fn restores_targets_and_post_pass_replaces() {
        let entries = vec![entry("1", "brand", "برند", false)];
        let protected = protect_glossary_terms("Brand name", &entries);
        assert_eq!(
            restore_placeholders(&protected.text, &protected.placeholders),
            "برند name"
        );
        assert_eq!(
            apply_glossary_post("my BRAND here", &entries),
            "my برند here"
        );
    }

    #[test]
    fn respects_case_policy_and_token_collisions() {
        let entries = vec![entry("1", "API", "رابط", true)];
        let lower = protect_glossary_terms("api and API", &entries);
        assert_eq!(lower.placeholders.len(), 1);
        let colliding = protect_glossary_terms("API __GL_0__", &entries);
        assert!(colliding
            .placeholders
            .iter()
            .all(|p| !"API __GL_0__".contains(&p.token)));
        assert_eq!(
            restore_placeholders(&colliding.text, &colliding.placeholders),
            "رابط __GL_0__"
        );
        assert_eq!(apply_glossary_post("nothing", &entries), "nothing");
    }
}
