//! Unicode and Persian text normalization for offline translation.

use unicode_normalization::UnicodeNormalization;

/// Translation direction accepted by the normalization policy.
#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub enum Direction {
    EnFa,
    FaEn,
    EnRu,
    RuEn,
    FaRu,
    RuFa,
}

/// Output digit policy from settings.
#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub enum DigitPolicy {
    KeepLatin,
    PersianDigits,
}

/// Result of normalization; original input stays with the caller.
#[derive(Debug, Clone, PartialEq, Eq)]
pub struct NormalizedText {
    pub text: String,
    pub direction: Direction,
    pub digit_policy: DigitPolicy,
    pub changed: bool,
}

const ZWNJ: char = '\u{200C}';
const TATWEEL: char = '\u{0640}';

/// Normalizes text for deterministic translation, caching and display.
#[must_use]
pub fn normalize_text(
    input: &str,
    direction: Direction,
    digit_policy: DigitPolicy,
) -> NormalizedText {
    let nfkc: String = input.nfkc().collect();
    let mapped = map_persian_letters(&nfkc);
    let collapsed = collapse_whitespace(&mapped);
    let zwnj = normalize_zwnj(&collapsed);
    let punct = normalize_punctuation(&zwnj);
    let digits = apply_digit_policy(&punct, digit_policy);
    let trimmed = digits.trim().to_owned();
    NormalizedText {
        changed: trimmed != input,
        text: trimmed,
        direction,
        digit_policy,
    }
}

fn map_persian_letters(input: &str) -> String {
    let mut output = String::with_capacity(input.len());
    for ch in input.chars() {
        if ch == TATWEEL {
            continue;
        }
        let mapped = match ch {
            '\u{064A}' | '\u{0649}' => '\u{06CC}', // Arabic/Persian yeh -> Persian yeh
            '\u{0643}' => '\u{06A9}',              // Arabic kaf -> Persian keheh
            '\u{0629}' => '\u{0647}',              // teh marbuta -> heh
            _ => ch,
        };
        output.push(mapped);
    }
    output
}

fn collapse_whitespace(input: &str) -> String {
    let mut output = String::with_capacity(input.len());
    let mut pending_space = false;
    for ch in input.chars() {
        if ch.is_whitespace() || ch == '\u{00A0}' {
            pending_space = !output.is_empty();
        } else {
            if pending_space {
                output.push(' ');
                pending_space = false;
            }
            output.push(ch);
        }
    }
    output
}

fn normalize_zwnj(input: &str) -> String {
    let raw: Vec<char> = input.chars().collect();
    // Drop spaces directly next to a ZWNJ before trimming invalid ZWNJs.
    let mut compact: Vec<char> = Vec::with_capacity(raw.len());
    for (index, &ch) in raw.iter().enumerate() {
        let next_to_zwnj = (index > 0 && raw[index - 1] == ZWNJ)
            || raw.get(index + 1).is_some_and(|&next| next == ZWNJ);
        if ch == ' ' && next_to_zwnj {
            continue;
        }
        compact.push(ch);
    }
    let mut output = String::with_capacity(input.len());
    for (index, &ch) in compact.iter().enumerate() {
        if ch != ZWNJ {
            output.push(ch);
            continue;
        }
        let previous = index.checked_sub(1).and_then(|i| compact.get(i)).copied();
        let next = compact.get(index + 1).copied();
        let valid_neighbors = matches!(previous, Some(prev) if prev != ' ' && prev != ZWNJ)
            && matches!(next, Some(next_ch) if next_ch != ' ' && next_ch != ZWNJ);
        if valid_neighbors {
            output.push(ZWNJ);
        }
    }
    output
}

fn normalize_punctuation(input: &str) -> String {
    let mut output = String::with_capacity(input.len());
    for ch in input.chars() {
        if is_tight_punctuation(ch) {
            while output.ends_with(' ') {
                output.pop();
            }
        }
        output.push(ch);
    }
    output
}

fn is_tight_punctuation(ch: char) -> bool {
    matches!(
        ch,
        '.' | ',' | '!' | '?' | ';' | ':' | '\u{060C}' | '\u{061B}' | '\u{061F}' | '\u{2026}'
    )
}

fn apply_digit_policy(input: &str, policy: DigitPolicy) -> String {
    input
        .chars()
        .map(|ch| match policy {
            DigitPolicy::KeepLatin => to_latin_digit(ch).unwrap_or(ch),
            DigitPolicy::PersianDigits => to_persian_digit(ch).unwrap_or(ch),
        })
        .collect()
}

fn to_latin_digit(ch: char) -> Option<char> {
    match ch {
        '0'..='9' => Some(ch),
        '\u{06F0}'..='\u{06F9}' => char::from_u32('0' as u32 + (ch as u32 - '\u{06F0}' as u32)),
        '\u{0660}'..='\u{0669}' => char::from_u32('0' as u32 + (ch as u32 - '\u{0660}' as u32)),
        _ => None,
    }
}

fn to_persian_digit(ch: char) -> Option<char> {
    match ch {
        '0'..='9' => char::from_u32('\u{06F0}' as u32 + (ch as u32 - '0' as u32)),
        '\u{0660}'..='\u{0669}' => {
            char::from_u32('\u{06F0}' as u32 + (ch as u32 - '\u{0660}' as u32))
        }
        '\u{06F0}'..='\u{06F9}' => Some(ch),
        _ => None,
    }
}

#[cfg(test)]
mod tests {
    use proptest::prelude::*;

    use super::*;

    #[test]
    fn maps_arabic_letters_and_removes_tatweel() {
        let normalized = normalize_text("ي ك ة مـــن", Direction::FaEn, DigitPolicy::KeepLatin);
        assert_eq!(normalized.text, "ی ک ه من");
    }

    #[test]
    fn collapses_whitespace_and_zwnj_spacing() {
        let normalized = normalize_text(
            "  سلام   دنیا \t\n می  \u{200C} روم  ",
            Direction::FaEn,
            DigitPolicy::KeepLatin,
        );
        assert_eq!(normalized.text, "سلام دنیا می\u{200C}روم");
    }

    #[test]
    fn digit_policy_converts_both_directions() {
        let persian = normalize_text("Price 12.5", Direction::EnFa, DigitPolicy::PersianDigits);
        assert_eq!(persian.text, "Price ۱۲.۵");
        let latin = normalize_text("قیمت ۱۲٫۵", Direction::FaEn, DigitPolicy::KeepLatin);
        assert_eq!(latin.text, "قیمت 12٫5");
        let arabic_digits = normalize_text("١٢٣", Direction::EnFa, DigitPolicy::PersianDigits);
        assert_eq!(arabic_digits.text, "۱۲۳");
    }

    #[test]
    fn tightens_punctuation_spacing_without_touching_decimals() {
        let normalized = normalize_text(
            "Hello , world ! price 3.14 ?",
            Direction::EnFa,
            DigitPolicy::KeepLatin,
        );
        assert_eq!(normalized.text, "Hello, world! price 3.14?");
    }

    proptest! {
        #[test]
        fn normalization_is_idempotent(chars in prop::collection::vec(any::<char>(), 0..80)) {
            let input: String = chars.into_iter().collect();
            let first = normalize_text(&input, Direction::EnFa, DigitPolicy::PersianDigits);
            let second = normalize_text(&first.text, Direction::EnFa, DigitPolicy::PersianDigits);
            prop_assert_eq!(first.text, second.text);
        }

        #[test]
        fn whitespace_and_zwnj_are_well_formed(chars in prop::collection::vec(any::<char>(), 0..80)) {
            let input: String = chars.into_iter().collect();
            let result = normalize_text(&input, Direction::FaEn, DigitPolicy::KeepLatin).text;
            prop_assert!(!result.starts_with(' '));
            prop_assert!(!result.ends_with(' '));
            prop_assert!(!result.contains("  "));
            prop_assert!(!result.starts_with(ZWNJ));
            prop_assert!(!result.ends_with(ZWNJ));
            let bad_zwnj = result.contains(&format!(" {ZWNJ}"))
                || result.contains(&format!("{ZWNJ} "))
                || result.contains(&format!("{ZWNJ}{ZWNJ}"));
            prop_assert!(!bad_zwnj);
        }

        #[test]
        fn digit_policy_produces_only_requested_digits(chars in prop::collection::vec(any::<char>(), 0..60)) {
            let input: String = chars.into_iter().collect();
            let persian = normalize_text(&input, Direction::EnFa, DigitPolicy::PersianDigits).text;
            prop_assert!(!persian.chars().any(|c| c.is_ascii_digit()));
            let latin = normalize_text(&input, Direction::EnFa, DigitPolicy::KeepLatin).text;
            let has_persian = latin.chars().any(|c| ('\u{06F0}'..='\u{06F9}').contains(&c));
            let has_arabic = latin.chars().any(|c| ('\u{0660}'..='\u{0669}').contains(&c));
            prop_assert!(!has_persian);
            prop_assert!(!has_arabic);
        }

        #[test]
        fn punctuation_has_no_preceding_space(chars in prop::collection::vec(any::<char>(), 0..60)) {
            let input: String = chars.into_iter().collect();
            let result = normalize_text(&input, Direction::EnFa, DigitPolicy::KeepLatin).text;
            for punct in ['.', ',', '!', '?', ';', ':', '،', '؛', '؟'] {
                let has_space = result.contains(&format!(" {punct}"));
                prop_assert!(!has_space);
            }
        }
    }
}
