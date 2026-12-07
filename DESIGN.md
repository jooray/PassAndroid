---
name: PassAndroid-NU
description: Offline-first Boarding Stub Material 3 design system for PassAndroid-NU
colors:
  signal-amber-dark: "#F59E0B"
  signal-amber-light: "#D97706"
  on-amber-dark: "#111318"
  on-amber-light: "#FFFFFF"
  amber-container-dark: "#3B2808"
  on-amber-container-dark: "#FCD34D"
  amber-container-light: "#FEF3C7"
  on-amber-container-light: "#78350F"
  deep-slate-ground: "#111318"
  elevated-slate-card: "#1B1F28"
  elevated-slate-high: "#242936"
  slate-outline: "#32394A"
  slate-outline-subtle: "#262C3A"
  slate-text-primary: "#F3F4F6"
  slate-text-secondary: "#9CA3AF"
  cool-paper-ground: "#F6F7F9"
  crisp-white-card: "#FFFFFF"
  paper-outline: "#D8DEE9"
  paper-outline-subtle: "#E2E8F0"
  paper-text-primary: "#111318"
  paper-text-secondary: "#525B6E"
  sky-secondary-dark: "#38BDF8"
  slate-secondary-light: "#334155"
  error-dark: "#F87171"
  error-light: "#DC2626"
  perforation-dark: "#32394A"
  perforation-light: "#CBD5E1"
typography:
  title-large:
    fontFamily: "Roboto, sans-serif"
    fontSize: "22sp"
    fontWeight: 700
    lineHeight: 1.27
    letterSpacing: "-0.01em"
  title-medium:
    fontFamily: "Roboto, sans-serif"
    fontSize: "16sp"
    fontWeight: 700
    lineHeight: 1.4
    letterSpacing: "0em"
  body-large:
    fontFamily: "Roboto, sans-serif"
    fontSize: "16sp"
    fontWeight: 400
    lineHeight: 1.5
    letterSpacing: "0em"
  label-large:
    fontFamily: "Roboto, sans-serif"
    fontSize: "14sp"
    fontWeight: 700
    lineHeight: 1.4
    letterSpacing: "0.06em"
  label-medium:
    fontFamily: "Roboto, sans-serif"
    fontSize: "12sp"
    fontWeight: 700
    lineHeight: 1.33
    letterSpacing: "0.02em"
    fontFeature: "tnum"
rounded:
  badge: "8dp"
  card: "16dp"
  fab: "16dp"
  pill: "999dp"
spacing:
  xs: "4dp"
  sm: "8dp"
  md: "16dp"
  lg: "20dp"
  xl: "24dp"
components:
  pass-card:
    backgroundColor: "{colors.elevated-slate-card}"
    textColor: "{colors.slate-text-primary}"
    rounded: "{rounded.card}"
    padding: "14dp 16dp"
  countdown-badge:
    backgroundColor: "{colors.amber-container-dark}"
    textColor: "{colors.on-amber-container-dark}"
    rounded: "{rounded.badge}"
    padding: "3dp 8dp"
  fab-add-pass:
    backgroundColor: "{colors.signal-amber-dark}"
    textColor: "{colors.on-amber-dark}"
    rounded: "{rounded.fab}"
    padding: "0dp 20dp"
  scan-mode-pill:
    backgroundColor: "{colors.amber-container-light}"
    textColor: "{colors.on-amber-container-light}"
    rounded: "{rounded.pill}"
    padding: "4dp 12dp"
---

# Design System: PassAndroid-NU

## Overview

**Creative North Star: "Boarding Stub"**

PassAndroid-NU is a gate-ready, offline-first Android pass wallet designed around the clarity of European departure boards and physical boarding stubs. In everyday browsing, the wallet lives comfortably in Deep Slate Dark Mode (with a crisp Cool Paper Light Mode twin), letting bold pass titles, Signal Amber time badges, and per-pass category badges carry instant hierarchy without visual noise.

The moment the user opens a pass or fullscreen barcode, the interface shifts deliberately into **Scan Mode**: forced Light Mode (`AppCompatDelegate.MODE_NIGHT_NO`) and full screen brightness (`BRIGHTNESS_OVERRIDE_FULL`) over a pure white barcode quiet zone so optical and laser scanners read the code on the first pass.

**Key Characteristics:**
- Material Design 3 native Android shell with zero drop-shadow clutter (`0dp` card elevation + `1dp` hairline borders).
- Signal Amber reserved strictly for active tabs, time/countdown badges, card actions, and the primary `+ Add pass` FAB.
- Dashed perforation dividers separating pass identity from quick actions (Calendar / Navigate).
- Tabular numerals (`tnum`) on all dates, times, and barcode values for effortless vertical scanning.
- Automatic Light Mode + 100% brightness in pass detail and fullscreen barcode screens.

## Colors

A restrained slate-and-paper neutral architecture punctuated by a single functional Signal Amber accent.

### Primary
- **Signal Amber** (`nu_primary`): Primary interactive accent for the `+ Add pass` Extended FAB, active topic tab indicator, and quick card actions. Uses deeper amber in light mode and luminous amber in dark mode for >7:1 text/icon contrast.
- **Amber Container** (`nu_primary_container` / `nu_on_primary_container`): Tinted pill surface for departure/time badges and the Scan Mode indicator chip.

### Secondary
- **Transit Sky / Slate Secondary** (`nu_secondary`): Supporting emphasis for secondary controls and tonal buttons.

### Neutral
- **Deep Slate Ground / Cool Paper Ground** (`nu_background`): Primary app canvas in dark and light themes, matched seamlessly to system status and navigation bars.
- **Elevated Slate Card / Crisp White Card** (`nu_surface_container`): Tonal card container surface framed by `1dp` hairline strokes (`nu_outline`).
- **Primary & Secondary Ink** (`nu_on_surface` / `nu_on_surface_variant`): High-contrast text roles for titles and supporting metadata.
- **Perforation Stroke** (`nu_perforation`): Dashed `1dp` separator between a pass stub's header and its action bar.

### Named Rules
- **The Scan Mode Light Rule.** Pass detail (`PassViewActivity`) and fullscreen barcode (`FullscreenBarcodeActivity`) always lock to Light Mode with full brightness and a pure white barcode quiet zone, even when the rest of the wallet runs in Dark Mode.
- **The Signal-Only Amber Rule.** Signal Amber appears only on actionable controls, active navigation indicators, and time urgency badges — never as decorative fills behind pass content.

## Typography

**Display & Body Font:** Roboto (Android system sans-serif)
**Numeric Setting:** `fontFeatureSettings="tnum"` (tabular numerals) on dates, times, pass counts, and barcode alternative text.

**Character:** Utilitarian, fast-scanning Android Material 3 type scale where bold titles lead every card and tracked uppercase labels anchor navigation tabs.

### Hierarchy
- **Title Large** (`22sp`, bold): App bar wordmark, drawer header, and bottom sheet titles.
- **Title Medium** (`16sp`, bold): Pass card titles (always leading at the top of the card with no eyebrow kicker above).
- **Body Large** (`16sp`, regular/bold): Pass front-field values and empty-state guidance.
- **Label Large** (`14sp`, bold, `0.06em` tracking, uppercase on tabs): Topic tabs and card quick-action buttons.
- **Label Medium** (`12sp`, bold, `tnum`): Time/countdown pills and pass field keys.

## Layout

Single-column vertical feed on compact Android viewports with `16dp` horizontal screen gutters, `12dp` vertical rhythm between pass cards, and `88dp` bottom list padding so the last card clears the Extended FAB. All interactive controls meet or exceed the `48×48dp` Android touch target minimum.

## Elevation & Depth

Surfaces are flat by default (`0dp` card elevation and `0dp` resting AppBar elevation). Hierarchy is communicated through tonal surface steps (`nu_background` → `nu_surface_container` → `nu_surface_container_high`) paired with `1dp` hairline borders (`nu_outline`).

### Named Rules
- **The Hairline Over Shadow Rule.** Cards and containers use `1dp` outline strokes rather than heavy drop shadows so light and dark themes share identical structural sharpness.

## Shapes

Consistent Material 3 geometry: `16dp` rounded corners on pass cards and the Extended FAB, `8dp` corners on countdown badges, and `999dp` full pills for the Scan Mode status indicator. Dashed horizontal perforation lines (`6dp` dash, `4dp` gap) echo physical boarding stubs.

## Components

### Buttons & FAB
- **Extended FAB (`+ Add pass`):** `16dp` corner radius, Signal Amber fill (`nu_primary`), high-contrast ink (`nu_on_primary`), anchored bottom-end; opens the Add Pass `BottomSheetDialog` instead of a cluttered multi-FAB speed dial.
- **Card Quick Actions:** Borderless `48dp`-tall text buttons (`Calendar`, `Navigate`) in Signal Amber inside `TimeAndNavBar`.
- **Editor Actions:** Material 3 Outlined and Tonal buttons for adding pass images and barcodes.

### Cards / Containers
- **Pass Stub Card (`MaterialCardView`):** `16dp` radius, `0dp` elevation, `1dp` `nu_outline` stroke, `nu_surface_container` fill, `16dp × 14dp` header padding, bold leading title + tabular countdown badge + per-pass colored `CategoryIndicatorViewWithIcon`, dashed perforation separator, and `TimeAndNavBar`.

### Barcode Scanner Stage
- **Inline Barcode Frame:** Full-width-capable pure white quiet zone (`16dp` padding) supporting up to `88%` viewport width for wide 1D/PDF417 boarding passes, with `48×48dp` zoom controls and fullscreen hint placed cleanly underneath.
- **Fullscreen Barcode View:** Edge-to-edge pure white canvas with `24dp` quiet zone, locked optimal orientation (portrait for QR/Aztec, landscape for PDF417/1D), forced Light Mode, and 100% brightness.

### Navigation
- **Top App Bar & Topic Tabs:** Flat `MaterialToolbar` on `nu_background` with `TabLayout` using uppercase bold labels and a `3dp` Signal Amber active indicator.
- **Navigation Drawer:** `PassNavigationView` on `nu_surface_container` with a header showing the `PassAndroid-NU` wordmark and live tabular pass + category counts.

## Do's and Don'ts

### Do:
- **Do** force Light Mode and maximum brightness on any screen whose primary job is optical barcode scanning.
- **Do** lead every pass card with the pass title and pair dates/times with `fontFeatureSettings="tnum"`.
- **Do** keep barcode zoom controls below the barcode frame so 1D/PDF417 codes can use full screen width.
- **Do** use Material 3 semantic color tokens (`nu_*`) so dark and light modes stay balanced automatically.

### Don't:
- **Don't** place an eyebrow kicker above a pass card's title or add one-sided colored bars to rounded cards.
- **Don't** render barcodes on dark or tinted backgrounds without a pure white quiet zone.
- **Don't** introduce Google Play Services, Google Maps SDK, or telemetry/rate-nag banners into any flow.
