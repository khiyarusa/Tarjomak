#!/usr/bin/env python3
"""Build and validate Tarjomak model pack zips (manifest + SHA-256 per file)."""
import argparse
import hashlib
import json
import pathlib
import sys
import tempfile
import zipfile

REQUIRED = ["model.bin", "lex.bin", "vocab.spm", "LICENSE", "NOTICE"]


def sha256_bytes(data: bytes) -> str:
    return hashlib.sha256(data).hexdigest()


def safe_rel(path: str) -> bool:
    if not path or path.startswith("/") or "\\" in path:
        return False
    return all(part not in ("", ".", "..") for part in path.split("/"))


def build_pack(input_dir: pathlib.Path, output_zip: pathlib.Path, manifest_meta: dict) -> dict:
    files = []
    for required in REQUIRED:
        if not (input_dir / required).is_file():
            raise SystemExit(f"missing required file: {required}")
    for path in sorted(p for p in input_dir.rglob("*") if p.is_file()):
        rel = path.relative_to(input_dir).as_posix()
        if rel == "manifest.json":
            continue
        if not safe_rel(rel):
            raise SystemExit(f"unsafe path: {rel}")
        data = path.read_bytes()
        files.append({"path": rel, "sha256": sha256_bytes(data), "size": len(data)})
    manifest = {
        "schema": 1,
        "id": manifest_meta["id"],
        "direction": manifest_meta["direction"],
        "engine": manifest_meta["engine"],
        "version": manifest_meta["version"],
        "minAppVersion": manifest_meta["min_app_version"],
        "license": manifest_meta["license"],
        "attribution": manifest_meta["attribution"],
        "files": files,
    }
    output_zip.parent.mkdir(parents=True, exist_ok=True)
    with zipfile.ZipFile(output_zip, "w", compression=zipfile.ZIP_DEFLATED) as zf:
        zf.writestr("manifest.json", json.dumps(manifest, ensure_ascii=False, indent=2))
        for item in files:
            zf.write(input_dir / item["path"], arcname=item["path"])
    return manifest


def self_test() -> None:
    with tempfile.TemporaryDirectory() as tmp:
        root = pathlib.Path(tmp)
        src = root / "src"
        src.mkdir()
        for name in REQUIRED:
            (src / name).write_bytes(f"demo-{name}".encode())
        out = root / "en-fa.zip"
        manifest = build_pack(
            src,
            out,
            {
                "id": "en-fa",
                "direction": "en->fa",
                "engine": "bergamot",
                "version": "1.0.0",
                "min_app_version": "0.1.0",
                "license": "MPL-2.0",
                "attribution": "self-test",
            },
        )
        with zipfile.ZipFile(out) as zf:
            parsed = json.loads(zf.read("manifest.json"))
            assert parsed["schema"] == 1
            assert len(parsed["files"]) == len(REQUIRED)
            for item in parsed["files"]:
                data = zf.read(item["path"])
                assert len(data) == item["size"]
                assert sha256_bytes(data) == item["sha256"]
        assert manifest["id"] == "en-fa"
        print("build_pack self-test OK")


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--self-test", action="store_true")
    parser.add_argument("--input")
    parser.add_argument("--output")
    parser.add_argument("--id")
    parser.add_argument("--direction")
    parser.add_argument("--engine", default="bergamot")
    parser.add_argument("--version", default="1.0.0")
    parser.add_argument("--min-app-version", default="0.1.0")
    parser.add_argument("--license", default="MPL-2.0")
    parser.add_argument("--attribution", default="Mozilla Firefox Translations")
    args = parser.parse_args()
    if args.self_test:
        self_test()
        return
    if not all([args.input, args.output, args.id, args.direction]):
        parser.error("--input, --output, --id and --direction are required")
    manifest = build_pack(
        pathlib.Path(args.input),
        pathlib.Path(args.output),
        {
            "id": args.id,
            "direction": args.direction,
            "engine": args.engine,
            "version": args.version,
            "min_app_version": args.min_app_version,
            "license": args.license,
            "attribution": args.attribution,
        },
    )
    print(f"built {args.output}: {len(manifest['files'])} files")


if __name__ == "__main__":
    main()
