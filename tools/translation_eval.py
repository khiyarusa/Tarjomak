#!/usr/bin/env python3
"""Translation evaluation fixtures per pair with char-F1/numeric/token gates."""
import sys

CASES = [
    {"pair": "en->fa", "source": "Hello world", "hypothesis": "سلام دنیا", "reference": "سلام دنیا", "tokens": []},
    {"pair": "fa->en", "source": "تنظیمات", "hypothesis": "Settings", "reference": "Settings", "tokens": []},
    {"pair": "en->fa", "source": "Total 49.90", "hypothesis": "مجموع 49.90", "reference": "مجموع 49.90", "tokens": ["49.90"]},
    {"pair": "en->ru", "source": "Settings", "hypothesis": "Настройки", "reference": "Настройки", "tokens": []},
    {"pair": "fa->ru", "source": "سلام", "hypothesis": "Привет", "reference": "Привет", "tokens": [], "pivot": True},
]
THRESHOLDS = {"char_f1": 0.7, "token": 0.95, "numeric": 0.98}


def char_f1(a: str, b: str) -> float:
    if a == b:
        return 1.0
    if not a or not b:
        return 0.0
    ga = {a[i:i + 2] for i in range(max(1, len(a) - 1))}
    gb = {b[i:i + 2] for i in range(max(1, len(b) - 1))}
    overlap = len(ga & gb)
    if overlap == 0:
        return 0.0
    p = overlap / len(ga)
    r = overlap / len(gb)
    return 2 * p * r / (p + r)


def numbers(text: str) -> list[str]:
    out, cur = [], ""
    for ch in text:
        if ch.isdigit() or "\u06f0" <= ch <= "\u06f9":
            cur += ch
        elif cur:
            out.append(cur)
            cur = ""
    if cur:
        out.append(cur)
    return out


def evaluate() -> tuple[dict, list[str]]:
    errors = []
    f1_sum = 0.0
    token_total = token_ok = num_total = num_ok = 0
    for case in CASES:
        score = char_f1(case["hypothesis"], case["reference"])
        f1_sum += score
        if score < THRESHOLDS["char_f1"]:
            errors.append(f"{case['pair']}: char F1 below gate ({score:.2f})")
        for token in case["tokens"]:
            token_total += 1
            token_ok += int(token in case["hypothesis"])
        src_nums = numbers(case["source"])
        for num in src_nums:
            num_total += 1
            num_ok += int(num in case["hypothesis"] and num in case["reference"])
    report = {
        "cases": len(CASES),
        "mean_char_f1": f1_sum / len(CASES),
        "token_preservation": token_ok / token_total if token_total else 1.0,
        "numeric_preservation": num_ok / num_total if num_total else 1.0,
    }
    if report["token_preservation"] < THRESHOLDS["token"]:
        errors.append("token preservation below gate")
    if report["numeric_preservation"] < THRESHOLDS["numeric"]:
        errors.append("numeric preservation below gate")
    return report, errors


def self_test() -> None:
    report, errors = evaluate()
    assert errors == [] and report["cases"] == 5
    print("translation eval self-test OK")


if __name__ == "__main__":
    if "--self-test" in sys.argv:
        self_test()
    else:
        report, errors = evaluate()
        print(f"translation eval fixtures: {report}")
        if errors:
            print("\n".join(errors))
            sys.exit(1)
        print("translation eval fixtures OK")
