//! Advanced layout reading order: columns, table rows, vertical text and RTL/LTR.

use crate::grouping::ReadingDirection;
use crate::ocr::OcrBlock;

/// Layout ordering options.
#[derive(Debug, Clone, Copy, PartialEq)]
pub struct LayoutConfig {
    pub direction: ReadingDirection,
    pub min_column_gap: f32,
    pub row_overlap_ratio: f32,
    pub vertical_aspect_threshold: f32,
}

impl Default for LayoutConfig {
    fn default() -> Self {
        Self {
            direction: ReadingDirection::Ltr,
            min_column_gap: 0.06,
            row_overlap_ratio: 0.5,
            vertical_aspect_threshold: 2.2,
        }
    }
}

/// A detected column span.
#[derive(Debug, Clone, Copy, PartialEq)]
pub struct ColumnSpan {
    pub left: f32,
    pub right: f32,
    pub indices: usize,
}

/// Orders block indices for complex layouts, returning block indices in reading order.
#[must_use]
pub fn order_blocks_layout(blocks: &[OcrBlock], config: &LayoutConfig) -> Vec<usize> {
    if blocks.is_empty() {
        return Vec::new();
    }
    let columns = split_columns(blocks, config.min_column_gap);
    let mut ordered_columns = columns;
    if config.direction == ReadingDirection::Rtl {
        ordered_columns.sort_by(|a, b| b.left.total_cmp(&a.left));
    } else {
        ordered_columns.sort_by(|a, b| a.left.total_cmp(&b.left));
    }
    let mut result = Vec::with_capacity(blocks.len());
    for column in ordered_columns {
        let mut indices: Vec<usize> = blocks
            .iter()
            .enumerate()
            .filter(|(_, block)| {
                block.bounds.x >= column.left && block.bounds.right() <= column.right + 1e-4
            })
            .map(|(index, _)| index)
            .collect();
        indices.sort_by(|&a, &b| compare_rows(&blocks[a], &blocks[b], config));
        result.extend(indices);
    }
    result
}

/// True when a block looks like vertical/CJK-style text.
#[must_use]
pub fn is_vertical_text(block: &OcrBlock, config: &LayoutConfig) -> bool {
    let width = block.bounds.width.max(0.001);
    let height = block.bounds.height.max(0.001);
    height / width >= config.vertical_aspect_threshold
        && block.lines.len() <= 1
        && block.text.chars().count() <= 12
}

/// Detects columns by projecting horizontal gaps between block spans.
#[must_use]
fn split_columns(blocks: &[OcrBlock], min_gap: f32) -> Vec<ColumnSpan> {
    let mut intervals: Vec<(f32, f32)> = blocks
        .iter()
        .map(|block| (block.bounds.x, block.bounds.right()))
        .collect();
    intervals.sort_by(|a, b| a.0.total_cmp(&b.0));
    let mut merged: Vec<(f32, f32)> = Vec::new();
    for (left, right) in intervals {
        if let Some(last) = merged.last_mut() {
            if left <= last.1 + min_gap {
                last.1 = last.1.max(right);
                continue;
            }
        }
        merged.push((left, right));
    }
    merged
        .into_iter()
        .enumerate()
        .map(|(indices, (left, right))| ColumnSpan {
            left,
            right,
            indices,
        })
        .collect()
}

fn compare_rows(a: &OcrBlock, b: &OcrBlock, config: &LayoutConfig) -> std::cmp::Ordering {
    let overlap = vertical_overlap(a, b);
    let min_height = a.bounds.height.min(b.bounds.height).max(0.001);
    if overlap / min_height >= config.row_overlap_ratio {
        match config.direction {
            ReadingDirection::Ltr => a.bounds.x.total_cmp(&b.bounds.x),
            ReadingDirection::Rtl => b.bounds.x.total_cmp(&a.bounds.x),
        }
    } else {
        a.bounds.y.total_cmp(&b.bounds.y)
    }
}

fn vertical_overlap(a: &OcrBlock, b: &OcrBlock) -> f32 {
    let top = a.bounds.y.max(b.bounds.y);
    let bottom = a.bounds.bottom().min(b.bounds.bottom());
    (bottom - top).max(0.0)
}

#[cfg(test)]
mod tests {
    use super::*;
    use crate::ocr::NormalizedBox;

    fn block(text: &str, x: f32, y: f32, w: f32, h: f32) -> OcrBlock {
        OcrBlock {
            text: text.to_owned(),
            bounds: NormalizedBox {
                x,
                y,
                width: w,
                height: h,
            },
            confidence: 0.9,
            lines: Vec::new(),
            language: None,
        }
    }

    #[test]
    fn orders_two_columns_left_to_right_then_right_to_left() {
        let blocks = vec![
            block("left-1", 0.05, 0.1, 0.4, 0.05),
            block("right-1", 0.55, 0.1, 0.4, 0.05),
            block("left-2", 0.05, 0.2, 0.4, 0.05),
            block("right-2", 0.55, 0.2, 0.4, 0.05),
        ];
        let ltr = order_blocks_layout(&blocks, &LayoutConfig::default());
        assert_eq!(ltr, vec![0, 2, 1, 3]);
        let rtl_config = LayoutConfig {
            direction: ReadingDirection::Rtl,
            ..LayoutConfig::default()
        };
        let rtl = order_blocks_layout(&blocks, &rtl_config);
        assert_eq!(rtl, vec![1, 3, 0, 2]);
    }

    #[test]
    fn orders_table_row_items_in_direction_within_row() {
        let blocks = vec![
            block("cell-a", 0.05, 0.1, 0.2, 0.05),
            block("cell-b", 0.1, 0.1, 0.2, 0.05),
            block("cell-c", 0.5, 0.1, 0.2, 0.05),
            block("next-row", 0.05, 0.3, 0.2, 0.05),
        ];
        let config = LayoutConfig {
            min_column_gap: 0.4,
            ..LayoutConfig::default()
        };
        let ordered = order_blocks_layout(&blocks, &config);
        // Column span merges all top-row blocks if gap large; row sort left-to-right then next row.
        assert_eq!(ordered.first().copied(), Some(0));
        assert_eq!(ordered.last().copied(), Some(3));
        let rtl_config = LayoutConfig {
            direction: ReadingDirection::Rtl,
            min_column_gap: 0.4,
            ..config
        };
        let ordered_rtl = order_blocks_layout(&blocks, &rtl_config);
        assert_eq!(ordered_rtl.first().copied(), Some(2));
    }

    #[test]
    fn detects_vertical_text_blocks() {
        let vertical = block("縦書き", 0.1, 0.1, 0.05, 0.4);
        let normal = block("normal", 0.1, 0.1, 0.4, 0.05);
        let config = LayoutConfig::default();
        assert!(is_vertical_text(&vertical, &config));
        assert!(!is_vertical_text(&normal, &config));
        assert_eq!(order_blocks_layout(&[], &config).len(), 0);
    }
}
