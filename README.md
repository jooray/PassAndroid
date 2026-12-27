# PassAndroid-NU

Offline Android wallet for `.pkpass`, `.pkpasses`, `.espass`, PDF, and image tickets.

- **Website:** [https://cypherpunk.today/passandroid-nu/](https://cypherpunk.today/passandroid-nu/) (English, Slovak, Czech, Spanish, German)
- **ZapStore:** [https://zapstore.dev/apps/today.cypherpunk.passandroid.nu](https://zapstore.dev/apps/today.cypherpunk.passandroid.nu)
- **Nostr:** `passandroid-nu@cypherpunk.today` ([profile on njump.me](https://njump.me/nprofile1qqsf5a69eqk7n2td9tdfj58fn7vn6vmlua3m60jz98nyn3hnl29k8jspr3mhxue69uhkummnw3ezucmewp5x2unsw4hxktn5dajxz7gpzemhxue69uhhyetvv9ujuurjd9kkzmpwdejhghvfdjy))
- **Support:** [https://hackyourself.io/support/s/passandroid-nu](https://hackyourself.io/support/s/passandroid-nu) (EUR, USD, or Bitcoin Lightning sats; zaps: `passandroid-nu@pay.cypherpunk.today`)

## What is PassAndroid-NU?

PassAndroid-NU is an actively maintained GPLv3 fork of [PassAndroid](https://github.com/ligi/PassAndroid), originally created by [ligi](https://ligi.de). It keeps your boarding passes, event tickets, rail tickets, coupons, and loyalty cards locally on your phone without Google Play Services, accounts, or analytics.

It uses its own application ID (`today.cypherpunk.passandroid.nu`), so you can install it side by side with the original PassAndroid app.

## Highlights

- **Material 3 Boarding Stub UI:** Dark Mode for everyday browsing and a clean Light Mode twin, with a new adaptive launcher icon.
- **Automatic Scan Mode:** Opening any pass, fullscreen barcode, or zoomed PDF/image switches to Light Mode at maximum screen brightness so optical scanners read codes reliably.
- **Wide format support:** Opens `.pkpass`, multi-pass `.pkpasses` bundles, `.espass`, PDFs (rendered on a white background), and images, and acts as an Android Share Target (`ACTION_SEND`).
- **Passes from photos:** Photograph a ticket or a screen (or import a picture). A QR code or barcode in it is recognised on the device and redrawn sharply in its place; you can switch between the photo with the redrawn code, the code alone, and the original photo.
- **Barcodes:** QR, Aztec, PDF417, Code 39, and Code 128 with UTF-8 character encoding and full-width barcode sizing.
- **Offline ZIP Backup & Restore:** Export all passes and categories into a single ZIP file via Android's Storage Access Framework and restore them on another phone offline.
- **Android 13–15 fixes:** Fixes storage permission errors, ViewPager2 view-lookup bugs, file-sharing URI permissions, and stream leaks present in older upstream builds.
- **Languages:** English, Slovak, Czech, German, Spanish, plus community translations inherited from upstream.

## Building

Requires JDK 17+ (the JBR bundled with Android Studio works) and Android SDK 37:

```sh
./gradlew :android:assembleDebug
```

## Credits & License

Originally created by [ligi](https://github.com/ligi/PassAndroid), with design and code contributions from Luis Torrecilla, cketti, Simon Tenbeitel, Jonas Bögle, and the open-source community.

Licensed under the [GNU General Public License v3.0](COPYING). Not affiliated with Apple.
