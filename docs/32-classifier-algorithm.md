# Screenshot Classifier Algorithm

> الگوریتم تشخیص اسکرین‌شات

## Signals

Path/name contains Screenshots (locale variants) +40; dimensions match display +25; DATE_ADDED <10s +20; png/webp +5; camera DCIM path -50; own export registry -100

## Threshold

Score ≥60 = screenshot; 40–59 = ask only in diagnostics, no bubble; tune on device lab corpus of screenshots vs photos/downloads

## Dedupe

MediaStore id + size + hash prefix; burst debounce 800ms; latest wins

## Privacy

Query only changed URI columns needed; never scan gallery; no image content in logs
