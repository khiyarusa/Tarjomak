//! Protection and restoration of non-translatable spans (URLs, emails,
//! numbers, codes, handles, tags and template variables).

use std::sync::LazyLock;

use regex::Regex;

/// One protected span; `token` is what the MT engine sees, `original` is restored.
#[derive(Debug, Clone, PartialEq, Eq)]
pub struct Placeholder {
    pub token: String,
    pub original: String,
}

/// Protected text with its placeholder map.
#[derive(Debug, Clone, PartialEq, Eq)]
pub struct ProtectedText {
    pub text: String,
    pub placeholders: Vec<Placeholder>,
}

struct ProtectionPattern {
    regex: Regex,
}

static PATTERNS: LazyLock<Vec<ProtectionPattern>> = LazyLock::new(|| {
    let raw_patterns = [
        // Email addresses come before bare-domain matching.
        r"(?i)\b[a-z0-9._%+-]+@[a-z0-9.-]+\.[a-z]{2,}\b",
        // URLs and www/domain forms.
        r#"(?i)\b(?:https?://|www\.)[^\s<>"']+"#,
        r#"(?i)\b[a-z0-9][a-z0-9.-]*\.(?:com|org|net|ir|io|dev|app|co|ru|fa|me|info|gov|edu)(?:/[^\s<>"']*)?"#,
        // Template variables / printf placeholders.
        r"\{[A-Za-z_][A-Za-z0-9_]*\}",
        r"%\([A-Za-z_][A-Za-z0-9_]*\)[sd]",
        r"%\d+\$[sd]",
        r"%[sd]",
        // Phone-like sequences and numbers (Latin and Persian/Arabic digits).
        r"\+?\d(?:[\d -]{6,}\d)",
        r"[\p{Nd}]+(?:[.,:/-][\p{Nd}]+)*%?",
        // Handles and hashtags (Unicode-aware for Persian tags).
        r"(?i)\B@[A-Za-z0-9_]{2,32}",
        r"\B#[\p{L}\p{N}_]{2,}",
        // Code-like tokens (mixed letters/digits, snake_case, dashed IDs, versions).
        r"\b[A-Za-z]+_[A-Za-z0-9_]+\b",
        r"\b[A-Za-z]+-[A-Za-z0-9-]+\b",
        r"\bv\d+(?:\.\d+)+\b",
        r"\b[A-Za-z0-9]*\d[A-Za-z][A-Za-z0-9]*\b",
        r"\b[A-Za-z]+\d+[A-Za-z0-9]*\b",
    ];
    raw_patterns
        .iter()
        .filter_map(|pattern| {
            Regex::new(pattern)
                .ok()
                .map(|regex| ProtectionPattern { regex })
        })
        .collect()
});

/// Protects non-translatable spans with stable, collision-free tokens.
#[must_use]
pub fn protect_placeholders(input: &str) -> ProtectedText {
    let prefix = choose_prefix(input);
    let mut occupied: Vec<(usize, usize)> = Vec::new();
    let mut spans: Vec<(usize, usize)> = Vec::new();

    for pattern in PATTERNS.iter() {
        for found in pattern.regex.find_iter(input) {
            let (start, end) = (found.start(), found.end());
            if start >= end || input[start..end].trim().is_empty() {
                continue;
            }
            let overlaps = occupied
                .iter()
                .any(|&(used_start, used_end)| start < used_end && end > used_start);
            if !overlaps {
                occupied.push((start, end));
                spans.push((start, end));
            }
        }
    }

    spans.sort_unstable();
    let mut output = String::with_capacity(input.len() + spans.len() * 8);
    let mut placeholders = Vec::with_capacity(spans.len());
    let mut cursor = 0usize;
    for (index, (start, end)) in spans.into_iter().enumerate() {
        output.push_str(&input[cursor..start]);
        let token = format!("{prefix}{index}__");
        output.push_str(&token);
        placeholders.push(Placeholder {
            token,
            original: input[start..end].to_owned(),
        });
        cursor = end;
    }
    output.push_str(&input[cursor..]);
    ProtectedText {
        text: output,
        placeholders,
    }
}

/// Restores every protected token back to its original text.
#[must_use]
pub fn restore_placeholders(text: &str, placeholders: &[Placeholder]) -> String {
    let mut restored = text.to_owned();
    for placeholder in placeholders {
        restored = restored.replace(&placeholder.token, &placeholder.original);
    }
    restored
}

fn choose_prefix(input: &str) -> String {
    let mut prefix = String::from("__TM");
    while input.contains(&prefix) {
        prefix.push('X');
    }
    prefix.push('_');
    prefix
}

#[cfg(test)]
mod tests {
    use proptest::prelude::*;

    use super::*;

    #[test]
    fn protects_urls_numbers_codes_and_handles() {
        let input =
            "Visit https://example.com/a?b=1 or www.test.ir; call +98 912 123 4567, code ABC_123, @amin, #تست and {name} 42%";
        let protected = protect_placeholders(input);
        assert_eq!(protected.placeholders.len(), 8);
        assert!(!protected.text.contains("https://"));
        assert!(!protected.text.contains("ABC_123"));
        assert!(!protected.text.contains("@amin"));
        assert!(!protected.text.contains("{name}"));
        assert_eq!(
            restore_placeholders(&protected.text, &protected.placeholders),
            input
        );
    }

    #[test]
    fn emails_and_printf_placeholders_are_protected() {
        let input = "Mail amin@example.com about %1$s / %s and {user_name}.";
        let protected = protect_placeholders(input);
        assert!(protected
            .placeholders
            .iter()
            .any(|p| p.original == "amin@example.com"));
        assert!(protected.placeholders.iter().any(|p| p.original == "%1$s"));
        assert!(protected.placeholders.iter().any(|p| p.original == "%s"));
        assert!(protected
            .placeholders
            .iter()
            .any(|p| p.original == "{user_name}"));
        assert_eq!(
            restore_placeholders(&protected.text, &protected.placeholders),
            input
        );
    }

    #[test]
    fn handles_literal_token_collisions() {
        let input = "literal __TM_0__ and number 123";
        let protected = protect_placeholders(input);
        assert!(protected
            .placeholders
            .iter()
            .all(|p| !input.contains(&p.token)));
        assert_eq!(
            restore_placeholders(&protected.text, &protected.placeholders),
            input
        );
    }

    #[test]
    fn persian_digits_and_tags_are_protected() {
        let input = "قیمت ۱۲۳۴ تومان #خرید_ویژه @کاربر";
        let protected = protect_placeholders(input);
        assert!(protected.placeholders.iter().any(|p| p.original == "۱۲۳۴"));
        assert_eq!(
            restore_placeholders(&protected.text, &protected.placeholders),
            input
        );
    }

    #[test]
    fn text_without_protectable_spans_is_unchanged() {
        let protected = protect_placeholders("hello world");
        assert_eq!(protected.text, "hello world");
        assert_eq!(protected.placeholders.len(), 0);
    }

    proptest! {
        #[test]
        fn round_trip_restores_exact_input(chars in prop::collection::vec(any::<char>(), 0..120)) {
            let input: String = chars.into_iter().collect();
            let protected = protect_placeholders(&input);
            prop_assert_eq!(restore_placeholders(&protected.text, &protected.placeholders), input);
        }

        #[test]
        fn tokens_are_unique_and_absent_from_input(chars in prop::collection::vec(any::<char>(), 0..120)) {
            let input: String = chars.into_iter().collect();
            let protected = protect_placeholders(&input);
            let mut tokens: Vec<&str> = protected.placeholders.iter().map(|p| p.token.as_str()).collect();
            tokens.sort_unstable();
            tokens.dedup();
            prop_assert_eq!(tokens.len(), protected.placeholders.len());
            for placeholder in &protected.placeholders {
                prop_assert!(!input.contains(placeholder.token.as_str()));
                prop_assert!(!placeholder.original.is_empty());
            }
        }
    }
}
