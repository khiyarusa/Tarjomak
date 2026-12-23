# Model packs

Model weights are never committed to git (MPL-2.0 attribution is kept in NOTICE and inside packs).
This directory may hold release-built zip packs such as `en-fa.zip` in full builds; the default
offline build stays small and users can import a pack zip from Settings → Models and packs.

Build a pack offline with `tools/build_pack.py` from unpacked files matching `docs/36-pack-format.md`
(`manifest.json`, `model.bin`, `lex.bin`, `vocab.spm`, `LICENSE`, `NOTICE`).
