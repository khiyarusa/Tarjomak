//! RapidOCR-style PP-OCR mobile preprocessing/decoding primitives.

/// PP-OCR pipeline configuration for Android ONNX Runtime.
#[derive(Debug, Clone, PartialEq, Eq)]
pub struct PpOcrConfig {
    pub det_model: String,
    pub rec_model: String,
    pub dictionary_size: usize,
    pub max_side: u32,
    pub det_limit_side_len: u32,
    pub stride: u32,
    pub enable_cls: bool,
    pub scripts: Vec<String>,
}

impl Default for PpOcrConfig {
    fn default() -> Self {
        Self {
            det_model: "ch_PP-OCRv5_det".to_owned(),
            rec_model: "arabic_PP-OCRv5_rec".to_owned(),
            dictionary_size: 6623,
            max_side: 960,
            det_limit_side_len: 960,
            stride: 32,
            enable_cls: false,
            scripts: vec!["arabic".to_owned(), "cyrillic".to_owned()],
        }
    }
}

/// Letterbox geometry plan for detector input.
#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub struct PreprocessPlan {
    pub scale_num: u32,
    pub scale_den: u32,
    pub resized_width: u32,
    pub resized_height: u32,
    pub pad_width: u32,
    pub pad_height: u32,
}

/// Computes deterministic aspect-preserving resize + stride padding.
///
/// # Errors
/// Returns `None` for zero dimensions or stride.
#[must_use]
pub fn plan_preprocess(
    source_width: u32,
    source_height: u32,
    max_side: u32,
    stride: u32,
) -> Option<PreprocessPlan> {
    if source_width == 0 || source_height == 0 || max_side == 0 || stride == 0 {
        return None;
    }
    let long_side = source_width.max(source_height);
    let (scale_num, scale_den) = if long_side > max_side {
        (max_side, long_side)
    } else {
        (1, 1)
    };
    let resized_width = u32::try_from(
        (u64::from(source_width) * u64::from(scale_num) / u64::from(scale_den)).max(1),
    )
    .unwrap_or(1);
    let resized_height = u32::try_from(
        (u64::from(source_height) * u64::from(scale_num) / u64::from(scale_den)).max(1),
    )
    .unwrap_or(1);
    let pad_width = round_up(resized_width, stride);
    let pad_height = round_up(resized_height, stride);
    Some(PreprocessPlan {
        scale_num,
        scale_den,
        resized_width,
        resized_height,
        pad_width,
        pad_height,
    })
}

fn round_up(value: u32, stride: u32) -> u32 {
    let remainder = value % stride;
    if remainder == 0 {
        value
    } else {
        value.saturating_add(stride - remainder)
    }
}

/// CTC greedy decoder: merges repeated indices and drops blank tokens.
#[must_use]
pub fn ctc_greedy_decode(indices: &[usize], blank_index: usize, dictionary: &[String]) -> String {
    let mut output = String::new();
    let mut previous: Option<usize> = None;
    for &index in indices {
        if index != blank_index && Some(index) != previous {
            if let Some(token) = dictionary.get(index) {
                output.push_str(token);
            }
        }
        previous = Some(index);
    }
    output
}

/// Gate status: adapter is implemented, but measured OCR gate from stage 07 still blocks enabling fa/ru image OCR.
#[must_use]
pub const fn image_ocr_gate_passed() -> bool {
    false
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn plans_letterbox_resize_and_stride_padding() {
        let plan = plan_preprocess(1920, 1080, 960, 32).expect("plan");
        assert_eq!(plan.scale_num, 960);
        assert_eq!(plan.scale_den, 1920);
        assert_eq!(plan.resized_width, 960);
        assert_eq!(plan.resized_height, 540);
        assert_eq!(plan.pad_width, 960);
        assert_eq!(plan.pad_height, 544);
        let small = plan_preprocess(100, 50, 960, 32).expect("small");
        assert_eq!(small.resized_width, 100);
        assert_eq!(small.resized_height, 50);
        assert_eq!(small.pad_width, 128);
        assert_eq!(small.pad_height, 64);
        assert_eq!(plan_preprocess(0, 10, 960, 32), None);
        assert_eq!(plan_preprocess(10, 10, 960, 0), None);
    }

    #[test]
    fn decodes_ctc_repeats_and_blanks() {
        let dict: Vec<String> = vec![
            "a".to_owned(),
            "b".to_owned(),
            "c".to_owned(),
            " ".to_owned(),
        ];
        // a a blank b b a blank c -> "aba c" (repeat a merged, blank separates)
        let decoded = ctc_greedy_decode(&[0, 0, 99, 1, 1, 0, 99, 3, 2], 99, &dict);
        assert_eq!(decoded, "aba c");
        assert_eq!(ctc_greedy_decode(&[], 0, &dict), "");
    }

    #[test]
    fn config_and_gate_are_honest() {
        let config = PpOcrConfig::default();
        assert!(config.det_model.starts_with("ch_PP-OCR"));
        assert!(config.scripts.contains(&"arabic".to_owned()));
        assert!(!image_ocr_gate_passed());
    }
}
