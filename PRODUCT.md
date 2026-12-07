# Product

<!-- impeccable:product-schema 1 -->

## Platform

android

## Users

Privacy-conscious Android users — including ZapStore and FOSS ecosystem users — who want to store, organize, and present digital passes (boarding passes, event tickets, coupons, store cards, vouchers, and custom passes) without cloud accounts, tracking, or Google Play Services lock-in.

## Product Purpose

An open-source, offline-first Android pass wallet (**PassAndroid-NU**), forked and rebranded from PassAndroid. It lets users import, view, organize, create, and edit digital passes locally on their device, replacing paper and plastic cards while keeping personal travel, event, and membership data strictly on-device.

Success means a user can reliably open any supported pass in time-critical, zero-connectivity moments (airport gates, venue doors, retail checkouts) with immediate, scannable barcode presentation (automatic light mode + full screen brightness during pass viewing, even when the app is in dark mode) — and manage or create their own passes locally with zero vendor tracking.

## Positioning

A privacy-first, GPLv3 open-source pass wallet distributed via ZapStore that combines complete independence from Google Play Services (no proprietary Maps SDK, no Analytics, no cloud account lock-in) with full local control over passes — supporting `.pkpass`, `.espass`, PDF/image fallback imports, and on-device pass creation and editing.

## Operating Context

- **Real-world scanning moments:** Gates, turnstiles, ticket checks, and checkout counters where network reception may be absent, lighting varies (requiring automatic screen brightness boost for barcodes), and fast one-handed access matters.
- **Pass ingestion flows:** Opening `.pkpass` or `.espass` attachments from email, messaging apps, downloads, or local storage; scanning device storage for pass files; importing barcodes from PDFs or images; creating custom passes on-device.
- **Distribution channel:** Distributed through ZapStore rather than F-Droid or Google Play.

## Capabilities and Constraints

### Confirmed Capabilities
- **Offline-first pass viewing & dark mode:** Full dark mode support across the app, while pass viewing and fullscreen barcode screens automatically switch to light mode and full screen brightness for reliable barcode scanning (QR, Aztec, PDF417, Code 39, Code 128).
- **Broad format support:** Native `.pkpass` (Passbook) and `.espass` (esPass) parsing, plus PDF and image import fallbacks.
- **Local pass creation & editing:** Create and edit passes on-device (category, front/back fields, time, location, barcode generation/scanning, images).
- **Organization:** Topic-based grouping (e.g., new, archive, trash, custom topics) and sorting (date, type, temporal distance).
- **Pass actions:** Add pass dates to calendar, share passes, print passes, and open locations via privacy-respecting map/location intents (without Google Maps SDK).

### Durable Constraints
- **Zero Google Play Services dependency:** Must not require proprietary Google Play Services, Google Maps SDK, or Google Analytics.
- **Strict offline reliability:** Viewing passes, displaying barcodes, and auto-brightness must function with zero network access.
- **Privacy & on-device processing:** Personal pass data stays on-device; no telemetry or cloud account requirement.
- **Open-source license:** Inherits GPLv3 from PassAndroid (`COPYING`).
- **UI stack modernization permitted:** Not locked to legacy XML/ViewBinding or `minSdk 23`; Jetpack Compose and a newer `minSdk` are open options.
- **F-Droid not required:** F-Droid build flavor compatibility is not a constraint (ZapStore is the target distribution channel).

### Open Decisions
- **Exact `minSdk` and Jetpack Compose migration scope:** Undecided.
- **Localization scope:** Legacy repo includes 11 `strings.xml` locales; target language coverage for the rebrand is undecided.

## Brand Commitments

- **Product name:** **PassAndroid-NU** (forked and rebranded from PassAndroid; legacy visual assets are not binding).
- **Legal/attribution:** Must preserve GPLv3 licensing and appropriate open-source attribution from upstream PassAndroid; unaffiliated with Apple (Passbook/`.pkpass` supported as an interoperable format).

## Evidence on Hand

- **Upstream codebase & assets:** Full Android app source in `android/src/main/`, store copy in `meta/txt/`, legacy promo/design assets in `meta/gfx/`, and GPLv3 license in `COPYING` (legacy branding — do not carry over legacy PassAndroid branding assets as final brand truth).
- **Privacy posture:** `privacy_policy.txt` documents on-device processing and open-source nature (must be updated once proprietary Google services are removed and PassAndroid-NU branding is applied).
- **Absences (do not fabricate):** No finalized new logo, store listing copy, user testimonials, or ZapStore release metadata yet.

## Product Principles

1. **Instant, offline-first utility at the gate:** A pass and its scannable barcode must load immediately with zero network dependency and reliable screen brightness.
2. **Privacy by architecture, not policy:** No Google Play Services, no analytics, no accounts, and no off-device data sync by default.
3. **Full local ownership:** Users can import standard passes, rescue PDF/image tickets, and create or edit their own passes entirely on-device.
4. **Open and interoperable:** Support open and de facto pass standards (`.pkpass`, `.espass`) and hand off cleanly to user-chosen system apps for calendar, maps, printing, and sharing.
