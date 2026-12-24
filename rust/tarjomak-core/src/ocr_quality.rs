//! OCR quality policy: preprocessing decisions, confidence calibration and script routing.

use crate::mixed_language::ScriptKind;

/// Engine availability for an OCR script (honest measured-gate state).
#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub enum OcrScriptStatus {
    Ready,
    Gated,
    Unsupported,
}

/// OCR engine route per script.
#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub struct OcrRoute {
    pub script: ScriptKind,
    pub engine_id: Option<&'static str>,
    pub status: OcrScriptStatus,
    pub note: &'static str,
}

/// Preprocessing decisions bounded by memory/time budgets.
#[derive(Debug, Clone, Copy, PartialEq)]
pub struct PreprocessPlanV2 {
    pub upscale: f32,
    pub deskew: bool,
    pub binarize: bool,
    pub tile_long_edge: u32,
    pub max_long_edge: u32,
}

/// Chooses bounded preprocessing for a screenshot.
#[must_use]
pub fn decide_preprocess(
    width: u32,
    height: u32,
    estimated_angle_deg: f32,
    contrast: f32,
    engine_id: &str,
) -> PreprocessPlanV2 {
    let long_edge = width.max(height);
    let upscale = if long_edge > 0 && long_edge < 480 {
        2.0
    } else {
        1.0
    };
    let deskew = estimated_angle_deg.is_finite()
        && estimated_angle_deg.abs() >= 2.5
        && estimated_angle_deg.abs() <= 15.0;
    let low_contrast = contrast.is_finite() && contrast < 0.35;
    let binarize = low_contrast && matches!(engine_id, "tesseract" | "pp-ocr-onnx");
    let tile_long_edge = if long_edge > 4000 { 4000 } else { 0 };
    PreprocessPlanV2 {
        upscale,
        deskew,
        binarize,
        tile_long_edge,
        max_long_edge: 2560,
    }
}

/// Calibrated confidence combines engine reliability and dominant-script ratio; low values
/// must be surfaced as tap-to-correct rather than hidden.
#[must_use]
pub fn calibrate_confidence(raw: f32, engine_reliability: f32, script_ratio: f32) -> f32 {
    if !raw.is_finite() {
        return 0.0;
    }
    let reliability = if engine_reliability.is_finite() {
        engine_reliability.clamp(0.5, 1.0)
    } else {
        0.8
    };
    let script = if script_ratio.is_finite() {
        script_ratio.clamp(0.0, 1.0)
    } else {
        0.0
    };
    let calibrated = raw.clamp(0.0, 1.0) * reliability * (0.85 + 0.15 * script);
    calibrated.clamp(0.0, 1.0)
}

/// Confidence below this threshold triggers tap-to-correct and optional second pass.
pub const LOW_CONFIDENCE_THRESHOLD: f32 = 0.72;

/// Rejoins Cyrillic hyphenated line wraps (`слово-\nпродолжение` -> `словопродолжение`).
#[must_use]
pub fn rejoin_hyphenated_lines(text: &str) -> String {
    let mut result = String::with_capacity(text.len());
    for (index, line) in text.lines().enumerate() {
        let trimmed = line.trim();
        if trimmed.is_empty() {
            continue;
        }
        if index > 0 && result.ends_with('-') {
            result.pop();
            result.push_str(trimmed);
        } else {
            if !result.is_empty() {
                result.push(' ');
            }
            result.push_str(trimmed);
        }
    }
    result
}

/// Routing table generated from measured evidence; unmeasured scripts stay gated/unsupported.
#[must_use]
pub fn route_for_script(script: ScriptKind) -> OcrRoute {
    match script {
        ScriptKind::Latin => OcrRoute {
            script,
            engine_id: Some("mlkit-latin-bundled"),
            status: OcrScriptStatus::Ready,
            note: "Bundled ML Kit Latin model; measured on Latin corpus",
        },
        ScriptKind::Arabic => OcrRoute {
            script,
            engine_id: None,
            status: OcrScriptStatus::Gated,
            note: "Persian/Arabic image OCR gated until stage-07/47 device metrics pass; text import available",
        },
        ScriptKind::Cyrillic => OcrRoute {
            script,
            engine_id: None,
            status: OcrScriptStatus::Gated,
            note: "Cyrillic image OCR gated until stage-48 device metrics pass; text import available",
        },
        ScriptKind::Cjk => OcrRoute {
            script,
            engine_id: None,
            status: OcrScriptStatus::Unsupported,
            note: "Bundled Latin-only package does not include CJK models in this APK",
        },
        ScriptKind::Devanagari => OcrRoute {
            script,
            engine_id: None,
            status: OcrScriptStatus::Unsupported,
            note: "Devanagari OCR not bundled in this APK",
        },
        ScriptKind::Other => OcrRoute {
            script,
            engine_id: None,
            status: OcrScriptStatus::Unsupported,
            note: "Unknown script; paste text or use share/import manually",
        },
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn preprocessing_is_bounded_and_selective() {
        let tiny = decide_preprocess(320, 200, 0.0, 0.8, "mlkit-latin-bundled");
        assert_eq!(tiny.upscale, 2.0);
        assert!(!tiny.deskew);
        assert!(!tiny.binarize);
        let huge = decide_preprocess(8000, 6000, 6.0, 0.2, "tesseract");
        assert_eq!(huge.upscale, 1.0);
        assert!(huge.deskew);
        assert!(huge.binarize);
        assert_eq!(huge.tile_long_edge, 4000);
        let mlkit_low = decide_preprocess(2000, 1000, 0.0, 0.2, "mlkit-latin-bundled");
        assert!(!mlkit_low.binarize);
    }

    #[test]
    fn confidence_calibration_clamps_and_flags_low() {
        let high = calibrate_confidence(0.95, 0.98, 1.0);
        assert!(high > 0.85 && high <= 1.0);
        let low = calibrate_confidence(0.5, 0.8, 0.5);
        assert!(low < LOW_CONFIDENCE_THRESHOLD);
        assert_eq!(calibrate_confidence(f32::NAN, 0.9, 1.0), 0.0);
        assert_eq!(calibrate_confidence(2.0, 2.0, 2.0), 1.0);
        assert_eq!(calibrate_confidence(-1.0, 0.9, 1.0), 0.0);
    }

    #[test]
    fn hyphen_rejoin_and_routing_are_honest() {
        assert_eq!(
            rejoin_hyphenated_lines("Это слово-\nпродолжение строки"),
            "Это словопродолжение строки"
        );
        assert_eq!(rejoin_hyphenated_lines("emm-dash — ok"), "emm-dash — ok");
        let latin = route_for_script(ScriptKind::Latin);
        assert_eq!(latin.status, OcrScriptStatus::Ready);
        assert_eq!(latin.engine_id, Some("mlkit-latin-bundled"));
        let arabic = route_for_script(ScriptKind::Arabic);
        assert_eq!(arabic.status, OcrScriptStatus::Gated);
        assert!(arabic.engine_id.is_none());
        assert_eq!(
            route_for_script(ScriptKind::Cjk).status,
            OcrScriptStatus::Unsupported
        );
    }
}
