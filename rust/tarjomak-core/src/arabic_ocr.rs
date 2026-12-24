//! Persian/Arabic script OCR tuning helpers and comparison gate metadata.

/// Digit output policy for OCR text.
#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub enum OcrDigitScript {
    KeepSource,
    Persian,
    Latin,
}

/// Tuning options for Arabic-script OCR post-processing.
#[derive(Debug, Clone, Copy, PartialEq, Eq)]
#[allow(clippy::struct_excessive_bools)] // Independent OCR tuning flags from settings.
pub struct ArabicOcrConfig {
    pub remove_diacritics: bool,
    pub normalize_arabic_letters: bool,
    pub preserve_zwnj: bool,
    pub rtl_line_order: bool,
    pub digit_script: OcrDigitScript,
}

impl Default for ArabicOcrConfig {
    fn default() -> Self {
        Self {
            remove_diacritics: true,
            normalize_arabic_letters: true,
            preserve_zwnj: true,
            rtl_line_order: true,
            digit_script: OcrDigitScript::Persian,
        }
    }
}

/// Normalizes Arabic-script OCR output without destroying ZWNJ/meaning.
#[must_use]
pub fn normalize_arabic_ocr_text(input: &str, config: &ArabicOcrConfig) -> String {
    let mut output = String::with_capacity(input.len());
    for ch in input.chars() {
        if (config.remove_diacritics && is_diacritic(ch)) || ch == '\u{0640}' {
            continue;
        }
        let mapped = if config.normalize_arabic_letters {
            match ch {
                '\u{064A}' | '\u{0649}' => '\u{06CC}',
                '\u{0643}' => '\u{06A9}',
                '\u{0629}' => '\u{0647}',
                _ => ch,
            }
        } else {
            ch
        };
        if mapped == '\u{200C}' && !config.preserve_zwnj {
            continue;
        }
        output.push(apply_digit(mapped, config.digit_script));
    }
    output.split_whitespace().collect::<Vec<_>>().join(" ")
}

fn is_diacritic(ch: char) -> bool {
    matches!(ch, '\u{064B}'..='\u{065F}' | '\u{0670}' | '\u{06D6}'..='\u{06ED}')
}

fn apply_digit(ch: char, policy: OcrDigitScript) -> char {
    match policy {
        OcrDigitScript::KeepSource => ch,
        OcrDigitScript::Persian => match ch {
            '0'..='9' => char::from_u32('\u{06F0}' as u32 + (ch as u32 - '0' as u32)).unwrap_or(ch),
            '\u{0660}'..='\u{0669}' => {
                char::from_u32('\u{06F0}' as u32 + (ch as u32 - '\u{0660}' as u32)).unwrap_or(ch)
            }
            _ => ch,
        },
        OcrDigitScript::Latin => match ch {
            '\u{06F0}'..='\u{06F9}' => {
                char::from_u32('0' as u32 + (ch as u32 - '\u{06F0}' as u32)).unwrap_or(ch)
            }
            '\u{0660}'..='\u{0669}' => {
                char::from_u32('0' as u32 + (ch as u32 - '\u{0660}' as u32)).unwrap_or(ch)
            }
            _ => ch,
        },
    }
}

/// Sort lines in RTL reading order (top rows first, right-to-left inside a row).
#[must_use]
pub fn order_rtl_lines<T: Clone>(lines: &[(f32, f32, T)]) -> Vec<T> {
    let mut sorted = lines.to_vec();
    sorted.sort_by(|a, b| a.1.total_cmp(&b.1).then_with(|| b.0.total_cmp(&a.0)));
    sorted.into_iter().map(|(_, _, item)| item).collect()
}

/// Comparison gate record; fa/ar OCR pack is not enabled until device metrics pass.
#[derive(Debug, Clone, Copy, PartialEq)]
pub struct ScriptPackGate {
    pub block_recall: f32,
    pub char_accuracy: f32,
    pub box_iou: f32,
    pub p50_ms: u32,
    pub measured_on_device: bool,
}

impl ScriptPackGate {
    /// Checks stage-07 thresholds.
    #[must_use]
    pub fn passes(&self) -> bool {
        self.measured_on_device
            && self.block_recall >= 0.92
            && self.char_accuracy >= 0.97
            && self.box_iou >= 0.80
            && self.p50_ms <= 800
    }
}

/// Current decision: gate intentionally not passed (no device measurement).
#[must_use]
pub const fn persian_image_pack_enabled() -> bool {
    false
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn normalizes_diacritics_letters_zwnj_and_digits() {
        let config = ArabicOcrConfig::default();
        let output = normalize_arabic_ocr_text("مَـ\u{06CC}‌روم  ك 12", &config);
        assert!(output.contains("می\u{200C}روم"));
        assert!(output.contains("ک"));
        assert!(output.contains("۱۲"));
        assert!(!output.contains('\u{064E}'));
        let keep = ArabicOcrConfig {
            preserve_zwnj: false,
            normalize_arabic_letters: false,
            digit_script: OcrDigitScript::Latin,
            ..config
        };
        let raw = normalize_arabic_ocr_text("١٢ ي", &keep);
        assert_eq!(raw, "12 ي");
    }

    #[test]
    fn orders_rtl_rows_top_to_bottom_right_to_left() {
        let lines = vec![(0.1, 0.3, "left"), (0.7, 0.3, "right"), (0.2, 0.1, "title")];
        assert_eq!(order_rtl_lines(&lines), vec!["title", "right", "left"]);
    }

    #[test]
    fn gate_requires_measured_thresholds() {
        let good = ScriptPackGate {
            block_recall: 0.95,
            char_accuracy: 0.98,
            box_iou: 0.85,
            p50_ms: 600,
            measured_on_device: true,
        };
        assert!(good.passes());
        assert!(!good.with_unmeasured().passes());
        assert!(!ScriptPackGate {
            p50_ms: 900,
            ..good
        }
        .passes());
        assert!(!persian_image_pack_enabled());
    }

    impl ScriptPackGate {
        const fn with_unmeasured(mut self) -> Self {
            self.measured_on_device = false;
            self
        }
    }
}
