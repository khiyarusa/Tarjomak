//! Deterministic block grouping, reading order and UI-element classification.

use crate::ocr::{NormalizedBox, OcrBlock};

/// Base reading direction for ordering blocks within a row.
#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub enum ReadingDirection {
    Ltr,
    Rtl,
}

/// Coarse UI classification used by overlay cards and layout fitting.
#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub enum GroupKind {
    Title,
    Label,
    Button,
    Body,
}

impl GroupKind {
    #[must_use]
    pub fn as_str(self) -> &'static str {
        match self {
            Self::Title => "title",
            Self::Label => "label",
            Self::Button => "button",
            Self::Body => "body",
        }
    }
}

/// A reading-order group of one or more OCR blocks.
#[derive(Debug, Clone, PartialEq)]
pub struct TextGroup {
    pub id: String,
    pub block_indices: Vec<usize>,
    pub reading_order: usize,
    pub kind: GroupKind,
    pub merged_text: String,
    pub bounds: NormalizedBox,
}

/// Groups OCR blocks in reading order, merging aligned body paragraphs.
#[must_use]
pub fn group_blocks(blocks: &[OcrBlock], direction: ReadingDirection) -> Vec<TextGroup> {
    if blocks.is_empty() {
        return Vec::new();
    }
    let ordered = order_indices(blocks, direction);
    let median_height = median_block_height(blocks);
    let mut groups: Vec<TextGroup> = Vec::new();

    for (position, &index) in ordered.iter().enumerate() {
        let block = &blocks[index];
        let kind = classify(block, position == 0, median_height);
        if kind == GroupKind::Body {
            if let Some(previous) = groups.last_mut() {
                if previous.kind == GroupKind::Body && can_merge_body(previous, block) {
                    previous.block_indices.push(index);
                    previous.merged_text = join_text(&previous.merged_text, block.text.trim());
                    previous.bounds = union(previous.bounds, block.bounds);
                    continue;
                }
            }
        }
        groups.push(TextGroup {
            id: String::new(),
            block_indices: vec![index],
            reading_order: groups.len(),
            kind,
            merged_text: block.text.trim().to_owned(),
            bounds: block.bounds,
        });
    }

    for (index, group) in groups.iter_mut().enumerate() {
        group.reading_order = index;
        group.id = format!("g{index}");
    }
    groups
}

fn order_indices(blocks: &[OcrBlock], direction: ReadingDirection) -> Vec<usize> {
    let mut remaining: Vec<usize> = (0..blocks.len()).collect();
    let mut ordered = Vec::with_capacity(blocks.len());
    while !remaining.is_empty() {
        let anchor = remaining
            .iter()
            .copied()
            .min_by(|&a, &b| {
                center_y(&blocks[a].bounds)
                    .partial_cmp(&center_y(&blocks[b].bounds))
                    .unwrap_or(std::cmp::Ordering::Equal)
                    .then_with(|| blocks[a].bounds.x.total_cmp(&blocks[b].bounds.x))
            })
            .unwrap_or(0);
        let anchor_y = center_y(&blocks[anchor].bounds);
        let anchor_h = blocks[anchor].bounds.height.max(0.005);
        let mut row: Vec<usize> = remaining
            .iter()
            .copied()
            .filter(|&idx| {
                let row_tolerance = (anchor_h.max(blocks[idx].bounds.height.max(0.005))) * 0.65;
                (center_y(&blocks[idx].bounds) - anchor_y).abs() <= row_tolerance
            })
            .collect();
        row.sort_by(|&a, &b| {
            let x_order = blocks[a].bounds.x.total_cmp(&blocks[b].bounds.x);
            match direction {
                ReadingDirection::Ltr => x_order,
                ReadingDirection::Rtl => x_order.reverse(),
            }
            .then_with(|| a.cmp(&b))
        });
        ordered.extend(row.iter().copied());
        remaining.retain(|idx| !row.contains(idx));
    }
    ordered
}

fn median_block_height(blocks: &[OcrBlock]) -> f32 {
    let mut heights: Vec<f32> = blocks
        .iter()
        .map(|block| block.bounds.height.max(0.005))
        .collect();
    heights.sort_by(f32::total_cmp);
    heights.get(heights.len() / 2).copied().unwrap_or(0.02)
}

fn classify(block: &OcrBlock, first_in_order: bool, median_height: f32) -> GroupKind {
    let text = block.text.trim();
    let words = text.split_whitespace().count();
    let chars = text.chars().count();
    let height = block.bounds.height.max(0.005);
    let width = block.bounds.width.max(0.005);
    let aspect = width / height;
    let center = center_y(&block.bounds);
    let ends_sentence = text.ends_with(['.', '!', '?', '؟', '…']);

    if first_in_order && center <= 0.2 && words <= 8 && !ends_sentence {
        return GroupKind::Title;
    }
    if words <= 3
        && chars <= 28
        && aspect >= 2.0
        && width >= 0.25
        && height >= median_height * 0.75
        && !ends_sentence
    {
        return GroupKind::Button;
    }
    if words <= 4 && chars <= 36 && height <= median_height * 1.35 {
        return GroupKind::Label;
    }
    GroupKind::Body
}

fn can_merge_body(previous: &TextGroup, block: &OcrBlock) -> bool {
    let x_diff = (previous.bounds.x - block.bounds.x).abs();
    let max_x = previous.bounds.width.max(block.bounds.width).max(0.01);
    let min_w = previous.bounds.width.min(block.bounds.width);
    let width_ratio = min_w / max_x;
    let vertical_gap = block.bounds.y - previous.bounds.bottom();
    let line_height = previous.bounds.height.max(block.bounds.height).max(0.005);
    x_diff <= 0.08
        && width_ratio >= 0.7
        && vertical_gap <= line_height * 1.6
        && vertical_gap >= -0.03
}

fn union(a: NormalizedBox, b: NormalizedBox) -> NormalizedBox {
    let x1 = a.x.min(b.x).clamp(0.0, 1.0);
    let y1 = a.y.min(b.y).clamp(0.0, 1.0);
    let x2 = a.right().max(b.right()).clamp(0.0, 1.0);
    let y2 = a.bottom().max(b.bottom()).clamp(0.0, 1.0);
    NormalizedBox {
        x: x1,
        y: y1,
        width: (x2 - x1).max(0.0),
        height: (y2 - y1).max(0.0),
    }
}

fn join_text(left: &str, right: &str) -> String {
    if left.is_empty() {
        return right.to_owned();
    }
    if right.is_empty() {
        return left.to_owned();
    }
    format!("{left} {right}")
}

fn center_y(bounds: &NormalizedBox) -> f32 {
    bounds.y + bounds.height / 2.0
}

#[cfg(test)]
mod tests {
    use super::*;

    fn block(text: &str, x: f32, y: f32, w: f32, h: f32) -> OcrBlock {
        OcrBlock {
            text: text.to_owned(),
            bounds: NormalizedBox {
                x,
                y,
                width: w,
                height: h,
            },
            confidence: 0.95,
            lines: Vec::new(),
            language: None,
        }
    }

    fn snapshot(groups: &[TextGroup]) -> String {
        groups
            .iter()
            .map(|group| {
                let ids = group
                    .block_indices
                    .iter()
                    .map(usize::to_string)
                    .collect::<Vec<_>>()
                    .join(",");
                format!(
                    "{}|{}|{}|{}|{:.2},{:.2},{:.2},{:.2}",
                    group.reading_order,
                    group.kind.as_str(),
                    ids,
                    group.merged_text,
                    group.bounds.x,
                    group.bounds.y,
                    group.bounds.width,
                    group.bounds.height
                )
            })
            .collect::<Vec<_>>()
            .join("\n")
    }

    fn corpus_groups() -> Vec<(&'static str, Vec<TextGroup>)> {
        let ui_blocks = vec![
            block("Settings", 0.08, 0.05, 0.3, 0.04),
            block("Wi-Fi", 0.08, 0.12, 0.14, 0.03),
            block("Bluetooth", 0.08, 0.17, 0.2, 0.03),
            block(
                "Long body paragraph text that wraps onto another line in the screenshot.",
                0.08,
                0.3,
                0.82,
                0.08,
            ),
            block(
                "Second line of the paragraph continues here with more detail.",
                0.08,
                0.39,
                0.82,
                0.08,
            ),
            block("Home", 0.1, 0.8, 0.3, 0.06),
            block("Search", 0.6, 0.8, 0.3, 0.06),
        ];
        let rtl_blocks = vec![
            block("عنوان", 0.1, 0.1, 0.3, 0.05),
            block("راست", 0.7, 0.3, 0.2, 0.04),
            block("چپ", 0.1, 0.3, 0.2, 0.04),
        ];
        vec![
            ("ui-ltr", group_blocks(&ui_blocks, ReadingDirection::Ltr)),
            ("rtl-row", group_blocks(&rtl_blocks, ReadingDirection::Rtl)),
        ]
    }

    #[test]
    fn snapshot_corpus_matches_golden() {
        let actual = corpus_groups()
            .into_iter()
            .map(|(name, groups)| format!("## {name}\n{}", snapshot(&groups)))
            .collect::<Vec<_>>()
            .join("\n");
        let expected = include_str!("../tests/fixtures/grouping_snapshots.txt").trim_end();
        assert_eq!(actual, expected);
    }

    #[test]
    fn empty_input_is_empty() {
        assert_eq!(group_blocks(&[], ReadingDirection::Ltr).len(), 0);
    }

    #[test]
    fn rtl_row_orders_right_to_left() {
        let blocks = vec![
            block("right", 0.7, 0.2, 0.2, 0.04),
            block("left", 0.1, 0.2, 0.2, 0.04),
        ];
        let groups = group_blocks(&blocks, ReadingDirection::Rtl);
        assert_eq!(groups[0].merged_text, "right");
        assert_eq!(groups[1].merged_text, "left");
    }
}
