# Performance Budgets

> بودجه‌های سرعت و مصرف

## Budgets

| Area | Budget |
|---|---|
| Cold start | ≤ 1.2 s p50 mid, ≤ 2.5 s weak (3 GB) |
| OCR typical screenshot | ≤ 800 ms p50 |
| Translation 40 blocks | ≤ 2.5 s p50 weak device |
| Bubble latency | ≤ 1.5 s p50 |
| Idle service battery | < 0.5%/day lab |
| Peak RSS during translate | ≤ 450 MB weak device |
| APK arm64 no packs | ≤ 45 MB; full with both packs ≤ 95 MB |
| Jank result screen | < 1% frames > 16 ms in scripted scroll/zoom |

## Techniques

Bounds-first decode, OCR downscale, block batching, model warm-up on bubble show (speculative, cancellable), cache, lazy pack load, R8 + resource shrinking, baseline profiles, ABI splits. Thermal: if device hot, reduce beam width and show subtle “حالت سبک” indicator.

## Measurement

Macrobenchmark for startup/result, perfetto traces in lab, model latency harness with fixed sentence set, APK size CI gate, battery historian lab run per release.
