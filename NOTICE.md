# Notices

- Bergamot Translator and Firefox Translations models: Mozilla Public License 2.0. Attribution and license texts ship with model packs and in-app About screen.
- ML Kit Text Recognition (bundled): Google ML Kit terms apply to that component.
- Vazirmatn font: SIL Open Font License 1.1 (OFL text at `app/src/main/assets/licenses/Vazirmatn-OFL.txt`, source: https://github.com/rastikerdar/vazirmatn).
- Exact component versions and licenses are pinned in the version catalog / model manifest at integration time and audited before release.

- ML Kit bundled text-recognition declares transitive network permissions; the offline flavor removes `INTERNET`, `ACCESS_NETWORK_STATE` and `ACCESS_WIFI_STATE` via manifest merger `tools:node="remove"` and CI audits the merged manifest.
- Dependency/license audit script: `tools/license_audit.py` (CI self-test + repo audit); models are never committed.
