---
version: 1
slug: "android-src-main-res-layout-pass-list-xml"
primary_target: "android/src/main/res/layout/pass_list.xml"
related_targets: ["android/src/main/res/layout/pass_list_item.xml","android/src/main/res/layout/activity_pass_view_base.xml","android/src/main/res/layout/fullscreen_image.xml"]
---

# PassAndroid-NU Core Wallet Surface

- **Scope:** PassAndroid-NU Android app (`PassListActivity`, `PassViewActivity`, `FullscreenBarcodeActivity`, `PassEditActivity`, `PreferenceActivity`, `HelpActivity`, `PassScanActivity`, and shared Material 3 theme/components).
- **Visitor mode:** Operate
- **Audience & job:** Privacy-conscious Android / ZapStore users managing and presenting digital passes (`.pkpass`, `.espass`, PDF/image imports, custom passes) completely offline at gates, venues, and checkouts.
- **Constraints:** Zero Google Play Services / Maps SDK / Analytics; full offline reliability; Dark Mode across the wallet; automatic Light Mode + full screen brightness when viewing a pass or fullscreen barcode; preserve existing pass features in XML/ViewBinding modernized to Material 3.
- **Chosen sketch:** `.impeccable/mocks/decision/model-pick.html`

## Direction contract

- **THESIS:** PassAndroid-NU treats every stored pass like a gate-ready boarding stub — refusing generic blue/grey wallet clones and cluttered multi-FAB chrome in favor of instant scannability, per-pass color badges, and departure-style urgency cues.
- **OWN-WORLD:** Deep slate dark ground (`#111318`) with elevated slate cards (`#1B1F28`) and crisp cool-paper light ground (`#F6F7F9`) with pure white cards (`#FFFFFF`); Signal Amber (`#F59E0B` dark / `#D97706` light) reserved for active tabs, imminent countdown badges, and the primary FAB; 1dp hairline card borders, per-pass color carried cleanly in the rounded category badge, subtle perforated dashed action separator, and tabular numerals on dates and times.
- **STORY:** The user opens the app in comfortable dark mode, spots the next imminent pass immediately by its bold title and amber time badge, taps once to open a bright white light-mode scanner sheet at 100% screen brightness, and scans through the gate offline without squinting or fumbling.
- **FIRST VIEWPORT:** Material 3 top bar with navigation menu icon and bold `PassAndroid-NU` wordmark (amber `-NU` accent), uppercase tracked topic tabs with amber active indicator, vertically stacked boarding-stub cards (bold pass title leading with amber time/countdown chip, rounded per-pass colored category badge, dashed perforation divider, quick Calendar / Navigate actions), and a single extended Material 3 Signal Amber FAB (`+ Add pass`) opening a clean Material 3 bottom sheet for Open File, Create Pass, Scan Storage, and Demo Pass.
- **FORM:** Boarding Stub (candidate 1 of 7, selected as `IMPECCABLE’S PICK`), `seed:3fdad0bfeec49ead`.
- **FINISH:** unreviewed and undocumented is unfinished; this build ends with the finish review, the verdict, DESIGN.md, and every shipping raster carrying its provenance
