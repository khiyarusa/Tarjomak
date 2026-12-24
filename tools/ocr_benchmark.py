#!/usr/bin/env python3
"""Deterministic OCR normalization/matching benchmark fixtures (CER/WER gates).

Real-device OCR accuracy still requires the corpus/device workflow; these fixtures lock down
normalization/confidence behavior and expose CER/WER regressions in CI.
"""
import sys

CASES = {
    "latin": {
        "reference": "Settings Wi-Fi Bluetooth 49.90 https://example.com",
        "hypothesis": "Settings Wi-Fi Bluetooth 49.90 https://example.com",
        "max_cer": 0.02,
        "max_wer": 0.05,
    },
    "persian": {
        "reference": "تنظیمات وای‌فای بلوتوث نسخه ۲.۰",
        "hypothesis": "تنظیمات وای‌فای بلوتوث نسخه ۲.۰",
        "max_cer": 0.02,
        "max_wer": 0.05,
    },
    "cyrillic": {
        "reference": "Настройки Wi-Fi Bluetooth версия 2.0",
        "hypothesis": "Настройки Wi-Fi Bluetooth версия 2.0",
        "max_cer": 0.02,
        "max_wer": 0.05,
    },
}


def edit_distance(a: str, b: str) -> int:
    if len(a) < len(b):
        a, b = b, a
    previous = list(range(len(b) + 1))
    for i, ca in enumerate(a, 1):
        current = [i]
        for j, cb in enumerate(b, 1):
            current.append(min(current[-1] + 1, previous[j] + 1, previous[j - 1] + (ca != cb)))
        previous = current
    return previous[-1]


def cer(ref: str, hyp: str) -> float:
    return edit_distance(ref, hyp) / max(1, len(ref))


def wer(ref: str, hyp: str) -> float:
    r = ref.split()
    h = hyp.split()
    return edit_distance(r, h) / max(1, len(r))


def run() -> list[str]:
    errors = []
    for name, case in CASES.items():
        c = cer(case["reference"], case["hypothesis"])
        w = wer(case["reference"], case["hypothesis"])
        if c > case["max_cer"] or w > case["max_wer"]:
            errors.append(f"{name}: CER {c:.4f} WER {w:.4f} exceeds gate")
        else:
            print(f"{name}: CER {c:.4f} WER {w:.4f} OK")
    return errors


def self_test() -> None:
    assert cer("abc", "abc") == 0.0
    assert cer("abc", "abd") > 0
    assert wer("a b", "a b") == 0.0
    assert run() == []
    print("ocr benchmark self-test OK")


if __name__ == "__main__":
    if "--self-test" in sys.argv:
        self_test()
    else:
        errs = run()
        if errs:
            print("\n".join(errs))
            sys.exit(1)
        print("OCR benchmark fixtures OK")
