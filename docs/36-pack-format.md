# Model Pack Format

> فرمت بسته مدل

## Layout

pack.zip: manifest.json, model.bin, lex.bin, vocab.spm, LICENSE, NOTICE

## Manifest

id, direction, engine, version, sha256 per file, size, minAppVersion, attribution

## Install

Copy to private storage, verify hashes, atomic rename activate, keep previous for rollback, delete temp on failure
