//! Per-block language/script detection for mixed-language text.

/// Writing system of a run/block.
#[derive(Debug, Clone, Copy, PartialEq, Eq, Hash)]
pub enum ScriptKind {
    Latin,
    Arabic,
    Cyrillic,
    Cjk,
    Devanagari,
    Other,
}

/// Contiguous script run.
#[derive(Debug, Clone, PartialEq, Eq)]
pub struct ScriptRun {
    pub script: ScriptKind,
    pub text: String,
}

/// Per-block detection result.
#[derive(Debug, Clone, PartialEq)]
pub struct BlockDetection {
    pub block_index: usize,
    pub primary_script: ScriptKind,
    pub runs: Vec<ScriptRun>,
    pub mixed: bool,
    pub confidence: f32,
}

/// Detects dominant script by letter counts.
#[must_use]
pub fn detect_script(text: &str) -> ScriptKind {
    let mut counts = [0usize; 6];
    for ch in text.chars() {
        let script = char_script(ch);
        counts[script_index(script)] += 1;
    }
    let max = counts.iter().copied().max().unwrap_or(0);
    if max == 0 {
        return ScriptKind::Other;
    }
    let index = counts.iter().position(|&count| count == max).unwrap_or(0);
    script_at(index)
}

/// Splits text into contiguous script runs, keeping neutral chars with the current run.
#[must_use]
pub fn split_script_runs(text: &str) -> Vec<ScriptRun> {
    let mut runs: Vec<ScriptRun> = Vec::new();
    for ch in text.chars() {
        let script = char_script(ch);
        let extend_current = script == ScriptKind::Other && !runs.is_empty();
        if extend_current {
            if let Some(last) = runs.last_mut() {
                last.text.push(ch);
            }
            continue;
        }
        if let Some(last) = runs.last_mut() {
            if last.script == script {
                last.text.push(ch);
                continue;
            }
        }
        runs.push(ScriptRun {
            script,
            text: ch.to_string(),
        });
    }
    runs.retain(|run| run.script != ScriptKind::Other || !run.text.trim().is_empty());
    runs
}

/// Detects script/language per block and flags mixed blocks.
#[must_use]
#[allow(clippy::cast_precision_loss)] // Letter-count confidence ratio for UI hints.
pub fn analyze_blocks(blocks: &[&str]) -> Vec<BlockDetection> {
    blocks
        .iter()
        .enumerate()
        .map(|(index, text)| {
            let runs = split_script_runs(text);
            let script_runs: Vec<&ScriptRun> = runs
                .iter()
                .filter(|run| {
                    run.script != ScriptKind::Other && run.text.chars().any(char::is_alphabetic)
                })
                .collect();
            let primary = detect_script(text);
            let total: usize = script_runs
                .iter()
                .map(|run| run.text.chars().filter(|c| c.is_alphabetic()).count())
                .sum();
            let dominant = script_runs
                .iter()
                .filter(|run| run.script == primary)
                .map(|run| run.text.chars().filter(|c| c.is_alphabetic()).count())
                .sum::<usize>();
            let confidence = if total == 0 {
                0.0
            } else {
                dominant as f32 / total as f32
            };
            let mixed = script_runs
                .iter()
                .map(|run| run.script)
                .collect::<std::collections::HashSet<_>>()
                .len()
                > 1;
            BlockDetection {
                block_index: index,
                primary_script: primary,
                runs,
                mixed,
                confidence,
            }
        })
        .collect()
}

fn char_script(ch: char) -> ScriptKind {
    if !ch.is_alphabetic() {
        return ScriptKind::Other;
    }
    let code = ch as u32;
    match code {
        0x0600..=0x06FF | 0x0750..=0x077F | 0x08A0..=0x08FF | 0xFB50..=0xFDFF | 0xFE70..=0xFEFF => {
            ScriptKind::Arabic
        }
        0x0400..=0x052F => ScriptKind::Cyrillic,
        0x0900..=0x097F => ScriptKind::Devanagari,
        0x4E00..=0x9FFF | 0x3400..=0x4DBF | 0x3040..=0x30FF | 0xAC00..=0xD7AF => ScriptKind::Cjk,
        0x0041..=0x005A | 0x0061..=0x007A | 0x00C0..=0x024F => ScriptKind::Latin,
        _ => ScriptKind::Other,
    }
}

fn script_index(script: ScriptKind) -> usize {
    match script {
        ScriptKind::Latin => 0,
        ScriptKind::Arabic => 1,
        ScriptKind::Cyrillic => 2,
        ScriptKind::Cjk => 3,
        ScriptKind::Devanagari => 4,
        ScriptKind::Other => 5,
    }
}

fn script_at(index: usize) -> ScriptKind {
    match index {
        0 => ScriptKind::Latin,
        1 => ScriptKind::Arabic,
        2 => ScriptKind::Cyrillic,
        3 => ScriptKind::Cjk,
        4 => ScriptKind::Devanagari,
        _ => ScriptKind::Other,
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn detects_dominant_scripts() {
        assert_eq!(detect_script("Hello world 123"), ScriptKind::Latin);
        assert_eq!(detect_script("سلام دنیا"), ScriptKind::Arabic);
        assert_eq!(detect_script("Привет мир"), ScriptKind::Cyrillic);
        assert_eq!(detect_script("こんにちは"), ScriptKind::Cjk);
        assert_eq!(detect_script("12345 !!!"), ScriptKind::Other);
    }

    #[test]
    fn splits_mixed_runs_and_flags_mixed_blocks() {
        let runs = split_script_runs("سلام hello 42");
        assert!(runs.iter().any(|r| r.script == ScriptKind::Arabic));
        assert!(runs.iter().any(|r| r.script == ScriptKind::Latin));
        let detections = analyze_blocks(&["سلام دنیا hello", "hello world", "Цена 42"]);
        assert!(detections[0].mixed);
        assert_eq!(detections[0].primary_script, ScriptKind::Arabic);
        assert!(!detections[1].mixed);
        assert_eq!(detections[1].confidence, 1.0);
        assert_eq!(detections[2].primary_script, ScriptKind::Cyrillic);
    }

    #[test]
    fn confidence_reflects_dominance() {
        let detections = analyze_blocks(&["سلام hello"]);
        assert!(detections[0].confidence < 1.0);
        assert!(detections[0].confidence > 0.4);
        assert_eq!(
            analyze_blocks(&[""]).first().map(|d| d.confidence),
            Some(0.0)
        );
    }
}
