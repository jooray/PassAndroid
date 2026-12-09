## PassAndroid-NU 3.9.0

### What's New
- **Correct dates and times on Apple Wallet passes**: Date fields are formatted the way the pass asks for (date style, time style, time zone), so a boarding time reads "10:10 AM" instead of a raw ISO timestamp. Currency and number fields are formatted too, and large primary fields (such as departure and arrival) share the width instead of overlapping.
- **Zoomable PDF and image passes**: Tap a PDF or image pass to open it full screen, then pinch to zoom up to 10x, drag to pan, and double-tap to zoom in on a QR code and back out. PDFs are rendered at roughly twice the previous resolution, so small codes stay sharp. Re-import existing PDFs to get the sharper rendering.
- **New color picker**: The pass editor uses hue, saturation, and brightness sliders with preset colors and a hex field.
- **Map button works**: The map icon in the pass view opens navigation to the pass locations.
- **Edge-to-edge on Android 15 and 16**: The toolbar no longer slides under the status bar, and content stays clear of the navigation bar and the keyboard.
- **Modernized foundation**: Built with current Android tooling (Gradle 9, Android Gradle Plugin 9, Kotlin 2.5, target SDK 36), up-to-date libraries, java.time instead of ThreeTen, and no unmaintained JitPack dependencies. The whole test suite runs again.

### Compatibility
- Requires Android 7.0 (API 24) or newer. Android 6 is no longer supported.
- Passes imported before 3.9.0 keep working. Re-import a .pkpass to get exact date and time formatting.
