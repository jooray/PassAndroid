# PassAndroid-NU 3.8.0

First release of PassAndroid-NU (`today.cypherpunk.passandroid.nu`), an actively maintained GPLv3 fork of PassAndroid (originally by ligi).

## Highlights

- Material 3 Boarding Stub redesign with full Dark Mode and Light Mode, plus a new adaptive launcher icon.
- Automatic Scan Mode: pass detail, fullscreen barcode, and zoomed PDF/image views lock to Light Mode at maximum brightness for reliable scanning.
- Multi-pass `.pkpasses` bundle import and Android Share Target (`ACTION_SEND`) support for `.pkpass`, `.pkpasses`, `.espass`, PDF, and images.
- Offline ZIP Backup & Restore of all passes and categories via Storage Access Framework.
- Android 13–15 compatibility fixes (storage permissions, FileProvider URI grants, ViewPager2 view-lookup bug, transparent PDF white canvas, UTF-8 barcode encoding, and wider barcode sizing).
- Full localization in English, Slovak, Czech, German, and Spanish.
- Zero Google Play Services, Google Maps SDK, or analytics.
