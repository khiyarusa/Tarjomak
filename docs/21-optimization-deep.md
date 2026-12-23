# Deep Optimization

> فوق بهینه: سرعت، حافظه، باتری، حجم؛ روی گوشی ضعیف هم روان.

## Budgets (release gates)
See `docs/11-performance-budgets.md`. Additional: bubble idle service <0.5% battery/day; translation peak RSS ≤450 MB on 3 GB device; APK arm64 without packs ≤45 MB; cold start ≤1.2 s p50 mid device.

## Techniques
- Bounds-first decode, OCR downscale to 2560 long edge, bitmap pooling, no full-res copies.
- Model warm-up speculative on bubble show; unload packs after idle timeout on low-memory devices (`onTrimMemory` handling).
- Block batching, cache by image hash+versions, glossary compiled to Aho-Corasick in Rust.
- R8 full mode, resource shrinking, ABI splits, baseline profiles, startup profile.
- Compose: stable models, derivedStateOf, avoid recomposition storms in overlay; animation on graphicsLayer only.
- Thermal/light mode: reduce beam width, disable ambient animation, show subtle indicator.
- Network: none in offline flavor — the ultimate optimization.

## Measurement
Macrobenchmark (startup, result scroll/zoom), perfetto traces, model latency harness, APK analyzer size gate in CI, battery historian lab run, memory profiler on weak device per release.
