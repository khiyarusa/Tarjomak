//! OCR result data contracts shared with the Kotlin layer.

/// A box normalized to the image dimensions (all values in 0..=1).
#[derive(Debug, Clone, Copy, PartialEq)]
pub struct NormalizedBox {
    pub x: f32,
    pub y: f32,
    pub width: f32,
    pub height: f32,
}

impl NormalizedBox {
    /// Creates a box if all values are finite and within the unit square.
    #[must_use]
    pub fn new(x: f32, y: f32, width: f32, height: f32) -> Option<Self> {
        let candidate = Self {
            x,
            y,
            width,
            height,
        };
        candidate.is_valid().then_some(candidate)
    }

    /// True when the box is finite, non-negative and lies inside 0..=1.
    #[must_use]
    pub fn is_valid(&self) -> bool {
        let eps = 1e-4_f32;
        [self.x, self.y, self.width, self.height]
            .iter()
            .all(|v| v.is_finite())
            && self.x >= -eps
            && self.y >= -eps
            && self.width >= -eps
            && self.height >= -eps
            && self.x + self.width <= 1.0 + eps
            && self.y + self.height <= 1.0 + eps
    }

    /// Right edge of the box.
    #[must_use]
    pub fn right(&self) -> f32 {
        self.x + self.width
    }

    /// Bottom edge of the box.
    #[must_use]
    pub fn bottom(&self) -> f32 {
        self.y + self.height
    }
}

#[derive(Debug, Clone, PartialEq)]
pub struct OcrElement {
    pub text: String,
    pub bounds: NormalizedBox,
    pub confidence: f32,
    pub language: Option<String>,
}

#[derive(Debug, Clone, PartialEq)]
pub struct OcrLine {
    pub text: String,
    pub bounds: NormalizedBox,
    pub confidence: f32,
    pub angle: f32,
    pub elements: Vec<OcrElement>,
    pub language: Option<String>,
}

#[derive(Debug, Clone, PartialEq)]
pub struct OcrBlock {
    pub text: String,
    pub bounds: NormalizedBox,
    pub confidence: f32,
    pub lines: Vec<OcrLine>,
    pub language: Option<String>,
}

#[derive(Debug, Clone, PartialEq)]
pub struct OcrResult {
    pub engine_id: String,
    pub engine_version: String,
    pub image_width: u32,
    pub image_height: u32,
    pub blocks: Vec<OcrBlock>,
}

impl OcrResult {
    /// True when no block contains visible text.
    #[must_use]
    pub fn is_empty(&self) -> bool {
        self.blocks.iter().all(|block| block.text.trim().is_empty())
    }

    /// Number of text blocks.
    #[must_use]
    pub fn block_count(&self) -> usize {
        self.blocks.len()
    }

    /// Number of text lines across all blocks.
    #[must_use]
    pub fn line_count(&self) -> usize {
        self.blocks.iter().map(|block| block.lines.len()).sum()
    }

    /// Number of word/element nodes across all lines.
    #[must_use]
    pub fn element_count(&self) -> usize {
        self.blocks
            .iter()
            .flat_map(|block| &block.lines)
            .map(|line| line.elements.len())
            .sum()
    }
}

#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub enum OcrValidationError {
    InvalidImageSize,
    InvalidBox,
    InvalidConfidence,
    InvalidAngle,
}

/// Clamps arbitrary confidence values into 0..=1 and maps NaN to 0.
#[must_use]
pub fn clamp_confidence(value: f32) -> f32 {
    if value.is_finite() {
        value.clamp(0.0, 1.0)
    } else {
        0.0
    }
}

/// Converts pixel coordinates to a clamped normalized box.
#[must_use]
#[allow(clippy::cast_precision_loss)] // Pixel coordinates fit comfortably in f32 for OCR boxes.
pub fn normalize_rect(
    left: i32,
    top: i32,
    right: i32,
    bottom: i32,
    image_width: u32,
    image_height: u32,
) -> NormalizedBox {
    if image_width == 0 || image_height == 0 {
        return NormalizedBox {
            x: 0.0,
            y: 0.0,
            width: 0.0,
            height: 0.0,
        };
    }
    let w = image_width as f32;
    let h = image_height as f32;
    let x1 = (left as f32 / w).clamp(0.0, 1.0);
    let y1 = (top as f32 / h).clamp(0.0, 1.0);
    let x2 = (right as f32 / w).clamp(0.0, 1.0);
    let y2 = (bottom as f32 / h).clamp(0.0, 1.0);
    NormalizedBox {
        x: x1,
        y: y1,
        width: (x2 - x1).max(0.0),
        height: (y2 - y1).max(0.0),
    }
}

/// Validates all geometry and confidence values in an OCR result.
///
/// # Errors
/// Returns the first validation problem found.
pub fn validate_ocr_result(result: &OcrResult) -> Result<(), OcrValidationError> {
    if result.image_width == 0 || result.image_height == 0 {
        return Err(OcrValidationError::InvalidImageSize);
    }
    for block in &result.blocks {
        validate_node(&block.bounds, block.confidence)?;
        for line in &block.lines {
            validate_node(&line.bounds, line.confidence)?;
            if !line.angle.is_finite() || line.angle.abs() > 180.0 {
                return Err(OcrValidationError::InvalidAngle);
            }
            for element in &line.elements {
                validate_node(&element.bounds, element.confidence)?;
            }
        }
    }
    Ok(())
}

fn validate_node(box_: &NormalizedBox, confidence: f32) -> Result<(), OcrValidationError> {
    if !box_.is_valid() {
        return Err(OcrValidationError::InvalidBox);
    }
    if !confidence.is_finite() || !(0.0..=1.0).contains(&confidence) {
        return Err(OcrValidationError::InvalidConfidence);
    }
    Ok(())
}

#[cfg(test)]
mod tests {
    use super::*;

    fn sample_result() -> OcrResult {
        OcrResult {
            engine_id: "fake".to_owned(),
            engine_version: "1".to_owned(),
            image_width: 1000,
            image_height: 2000,
            blocks: vec![OcrBlock {
                text: "Hello".to_owned(),
                bounds: NormalizedBox::new(0.1, 0.2, 0.4, 0.1).expect("valid box"),
                confidence: 0.9,
                lines: vec![OcrLine {
                    text: "Hello".to_owned(),
                    bounds: NormalizedBox::new(0.1, 0.2, 0.4, 0.1).expect("valid box"),
                    confidence: 0.92,
                    angle: 0.0,
                    elements: vec![OcrElement {
                        text: "Hello".to_owned(),
                        bounds: NormalizedBox::new(0.1, 0.2, 0.4, 0.1).expect("valid box"),
                        confidence: 0.95,
                        language: Some("en".to_owned()),
                    }],
                    language: Some("en".to_owned()),
                }],
                language: Some("en".to_owned()),
            }],
        }
    }

    #[test]
    fn counts_blocks_lines_and_elements() {
        let result = sample_result();
        assert!(!result.is_empty());
        assert_eq!(result.block_count(), 1);
        assert_eq!(result.line_count(), 1);
        assert_eq!(result.element_count(), 1);
    }

    #[test]
    fn normalize_rect_clamps_out_of_bounds() {
        let box_ = normalize_rect(-10, 40, 120, 60, 100, 100);
        assert!((box_.x - 0.0).abs() < 1e-6);
        assert!((box_.y - 0.4).abs() < 1e-6);
        assert!((box_.width - 1.0).abs() < 1e-6);
        assert!((box_.height - 0.2).abs() < 1e-6);
        let zero = normalize_rect(0, 0, 10, 10, 0, 100);
        assert_eq!(zero.width, 0.0);
    }

    #[test]
    fn clamps_confidence_and_rejects_bad_values() {
        assert_eq!(clamp_confidence(-1.0), 0.0);
        assert_eq!(clamp_confidence(2.0), 1.0);
        assert_eq!(clamp_confidence(f32::NAN), 0.0);
        let valid = sample_result();
        assert_eq!(validate_ocr_result(&valid), Ok(()));
        let mut invalid = valid.clone();
        invalid.blocks[0].confidence = 1.5;
        assert_eq!(
            validate_ocr_result(&invalid),
            Err(OcrValidationError::InvalidConfidence)
        );
        let mut bad_box = sample_result();
        bad_box.blocks[0].bounds = NormalizedBox {
            x: 0.9,
            y: 0.0,
            width: 0.5,
            height: 0.1,
        };
        assert_eq!(
            validate_ocr_result(&bad_box),
            Err(OcrValidationError::InvalidBox)
        );
    }

    #[test]
    fn empty_and_invalid_dimensions_are_detected() {
        let mut result = sample_result();
        result.blocks.clear();
        assert!(result.is_empty());
        assert_eq!(validate_ocr_result(&result), Ok(()));
        result.image_width = 0;
        assert_eq!(
            validate_ocr_result(&result),
            Err(OcrValidationError::InvalidImageSize)
        );
    }
}
