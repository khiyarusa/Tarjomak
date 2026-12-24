//! Russian/Cyrillic OCR tuning and honest measurement gate.

use crate::arabic_ocr::{OcrDigitScript, ScriptPackGate};

/// Tuning options for Cyrillic OCR.
#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub struct CyrillicOcrConfig {
    pub normalize_yo: bool,
    pub fix_mixed_homoglyphs: bool,
    pub digit_script: OcrDigitScript,
}

impl Default for CyrillicOcrConfig {
    fn default() -> Self {
        Self {
            normalize_yo: true,
            fix_mixed_homoglyphs: true,
            digit_script: OcrDigitScript::Latin,
        }
    }
}

/// Normalizes Cyrillic OCR text, including mixed Latin/Cyrillic homoglyph repair.
#[must_use]
pub fn normalize_cyrillic_ocr_text(input: &str, config: &CyrillicOcrConfig) -> String {
    let chars: Vec<char> = input.chars().collect();
    let mut output = String::with_capacity(input.len());
    for (index, &ch) in chars.iter().enumerate() {
        let has_cyrillic_neighbor = index
            .checked_sub(1)
            .and_then(|i| chars.get(i))
            .is_some_and(|c| is_cyrillic(*c))
            || chars.get(index + 1).is_some_and(|c| is_cyrillic(*c));
        let mapped =
            if config.fix_mixed_homoglyphs && is_latin_lookalike(ch) && has_cyrillic_neighbor {
                latin_to_cyrillic(ch)
            } else if config.normalize_yo && matches!(ch, 'Ё' | 'ё') {
                if ch == 'Ё' {
                    'Е'
                } else {
                    'е'
                }
            } else {
                ch
            };
        output.push(apply_digit(mapped, config.digit_script));
    }
    output.split_whitespace().collect::<Vec<_>>().join(" ")
}

fn is_cyrillic(ch: char) -> bool {
    ('\u{0400}'..='\u{04FF}').contains(&ch)
}

fn is_latin_lookalike(ch: char) -> bool {
    matches!(
        ch,
        'A' | 'B'
            | 'C'
            | 'E'
            | 'H'
            | 'K'
            | 'M'
            | 'O'
            | 'P'
            | 'T'
            | 'X'
            | 'Y'
            | 'a'
            | 'b'
            | 'c'
            | 'e'
            | 'h'
            | 'k'
            | 'm'
            | 'o'
            | 'p'
            | 't'
            | 'x'
            | 'y'
    )
}

fn latin_to_cyrillic(ch: char) -> char {
    match ch {
        'A' => 'А',
        'B' => 'В',
        'C' => 'С',
        'E' => 'Е',
        'H' => 'Н',
        'K' => 'К',
        'M' => 'М',
        'O' => 'О',
        'P' => 'Р',
        'T' => 'Т',
        'X' => 'Х',
        'Y' => 'У',
        'a' => 'а',
        'b' => 'в',
        'c' => 'с',
        'e' => 'е',
        'h' => 'н',
        'k' => 'к',
        'm' => 'м',
        'o' => 'о',
        'p' => 'р',
        't' => 'т',
        'x' => 'х',
        'y' => 'у',
        other => other,
    }
}

fn apply_digit(ch: char, policy: OcrDigitScript) -> char {
    match policy {
        OcrDigitScript::KeepSource => ch,
        OcrDigitScript::Persian => match ch {
            '0'..='9' => char::from_u32('\u{06F0}' as u32 + (ch as u32 - '0' as u32)).unwrap_or(ch),
            _ => ch,
        },
        OcrDigitScript::Latin => match ch {
            '\u{06F0}'..='\u{06F9}' => {
                char::from_u32('0' as u32 + (ch as u32 - '\u{06F0}' as u32)).unwrap_or(ch)
            }
            _ => ch,
        },
    }
}

/// Fraction of Cyrillic letters among all letters.
#[must_use]
#[allow(clippy::cast_precision_loss)] // Ratio for UI/script detection, not exact accounting.
pub fn cyrillic_ratio(text: &str) -> f32 {
    let mut cyrillic = 0usize;
    let mut letters = 0usize;
    for ch in text.chars().filter(|c| c.is_alphabetic()) {
        letters += 1;
        if is_cyrillic(ch) {
            cyrillic += 1;
        }
    }
    if letters == 0 {
        0.0
    } else {
        (cyrillic as f32) / (letters as f32)
    }
}

/// Whether Russian image OCR gate has passed (intentionally not yet).
#[must_use]
pub const fn russian_image_pack_enabled() -> bool {
    false
}

/// Stage-48 gate uses the same measured thresholds as other script packs.
#[must_use]
pub fn russian_pack_passes(gate: &ScriptPackGate) -> bool {
    gate.passes() && russian_image_pack_enabled()
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn normalizes_yo_and_mixed_homoglyphs() {
        let cfg = CyrillicOcrConfig::default();
        assert_eq!(normalize_cyrillic_ocr_text("Ёлка  ёж", &cfg), "Елка еж");
        // Latin lookalikes adjacent to Cyrillic are repaired; standalone Latin stays.
        assert_eq!(
            normalize_cyrillic_ocr_text("Пpивет мир", &cfg),
            "Привет мир"
        );
        assert_eq!(normalize_cyrillic_ocr_text("Hello", &cfg), "Hello");
        let no_fix = CyrillicOcrConfig {
            fix_mixed_homoglyphs: false,
            ..cfg
        };
        assert_eq!(normalize_cyrillic_ocr_text("Пpивет", &no_fix), "Пpивет");
    }

    #[test]
    fn ratio_and_digit_policy_work() {
        assert!((cyrillic_ratio("Привет") - 1.0).abs() < 0.001);
        assert!((cyrillic_ratio("Hello") - 0.0).abs() < 0.001);
        assert!((cyrillic_ratio("123") - 0.0).abs() < 0.001);
        let cfg = CyrillicOcrConfig {
            digit_script: OcrDigitScript::Persian,
            ..CyrillicOcrConfig::default()
        };
        assert_eq!(normalize_cyrillic_ocr_text("Цена 42", &cfg), "Цена ۴۲");
    }

    #[test]
    fn gate_is_closed_until_measured() {
        let good = ScriptPackGate {
            block_recall: 0.95,
            char_accuracy: 0.98,
            box_iou: 0.85,
            p50_ms: 500,
            measured_on_device: true,
        };
        assert!(good.passes());
        assert!(!russian_pack_passes(&good));
        assert!(!russian_image_pack_enabled());
    }
}
