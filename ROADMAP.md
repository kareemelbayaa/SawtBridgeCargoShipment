# Sawt Bridge Cargo Shipment — Project Roadmap & Agent Handoff

**Repo:** `kareemelbayaa/SawtBridgeCargoShipment`
**Baseline commit:** `ac876fe` (`feat(driver): add start trip confirmation flow, external maps navigation, and seeded assigned shipment`)
**Current package ID:** `com.tajalhowah.myapplication` *(to be renamed before Play Store upload)*
**Brand slogan:** EN: `Ship smarter. Arrive faster.` | AR: `اشحن أذكى. اوصل أسرع.`

---

## Agent Rules (Read Before Editing)
- **ONLY edit files under `app/src/main/`** — `app/build.gradle.kts` `sourceSets` ignores `src/customer/` and `src/driver/`.
- **Do NOT run `find /`.** Only inspect `./app/`.
- **Do NOT pipe Gradle output** through `tail` or `head`. Run commands directly.
- **Do NOT break these working pieces:**
    - `MainActivity.kt`: `AppCompatActivity`, `installSplashScreen()`, `enableEdgeToEdge()`, and `CompositionLocalProvider(LocalNavigationEventDispatcherOwner provides this)`.
    - `themes.xml` & `values-night/themes.xml`: `Theme.AppCompat.Light.NoActionBar` / `Theme.AppCompat.NoActionBar` parent.
    - `BrandSplashScreen.kt`: full animated splash (approaching truck, flashing headlights, alternating beacons, upright bridge triangle, animated `app_name` + `app_slogan`, bottom amber sweep bar).
    - `VehicleIconMapper.kt` (all 11 `VehicleType` icons).
    - `rejectBid` flow (`RejectBidUseCase` -> `ShipmentDetailsViewModel` -> `ShipmentDetailsScreen`).
    - Driver workflow: no "Live Tracking" button for drivers; `Start Trip` button -> embedded route map -> **Open in Google Maps** FAB (`<queries>` in `AndroidManifest.xml`).
    - `values/strings.xml` keeps ONLY two intentional Arabic switcher labels: `language` (`Language / اللغة`) and `arabic` (`العربية`).
- **Keep existing Hilt, Retrofit, osmdroid, and domain architecture intact.**
- **Verify every phase with:**
    - `./gradlew :app:testDebugUnitTest --no-daemon`
    - `./gradlew :app:compileDebugKotlin --no-daemon`
    - `./gradlew :app:assembleDebug --no-daemon`

---

## Already Complete (Do NOT Redo)
- [x] Animated `BrandSplashScreen.kt` rewritten & wired in `MainActivity.kt` (`bg_splash_hero`).
- [x] Adaptive launcher icon, `ic_sawt_logo_mark`, `ic_empty_cargo`, `ic_error_route`, `illu_home_bridge`, `ic_stat_sawt_truck` notification icon.
- [x] `VehicleIconMapper.kt` + all 11 `ic_vehicle_*.xml` icons created & wired.
- [x] `ic_nav_home.xml` present in `res/drawable/`.
- [x] `AuthRepository` injected in `CreateShipmentViewModel` & `ShipmentsViewModel` (no `"cust-demo"` UI fallbacks).
- [x] `DriverMyShipmentsViewModel` uses `flatMapLatest` (no `"driver-demo-1"` fallback).
- [x] `LocationPickerScreen` wired into `CustomerNavHost`.
- [x] `ShipmentDetailsViewModel` cancellable `load()`, `Money.ofMajor(...)` rounding, and `rejectBid`.
- [x] `InMemoryAuthRepository` persists accounts via `SharedPreferences` (demo only).
- [x] `TrackingScreen.kt` `step.labelEn` bug fixed.
- [x] `values/strings.xml` has 0 duplicate keys with `values/strings_additions.xml`.

---

## P0 — Clean Repo & Finish UI/Localization (Do First)

### 1. Repo Hygiene & Dead Code Removal
- [ ] Move `drawables-pack/store/play_feature_graphic.jpg` **outside** the git repo (save for Play Console).
- [x] Delete temp/bloat folders & files from git:
    - `drawables-pack/` (2.8 MB duplicate binaries — larger than `app/` at 2.3 MB)
    - `.artifacts/`
    - `handle-work.md`
    - `DRIVER_TRIP_NAVIGATION_CHANGES.md`
- [x] Delete the **13 dead duplicate Kotlin files** in `app/src/customer/` and `app/src/driver/` (not compiled by Gradle; confuse AI tools).
- [x] Remove unused template colors (`Purple80`, `PurpleGrey80`, `Pink80`, `Purple40`, `PurpleGrey40`, `Pink40`) from `app/src/main/java/com/tajalhowah/myapplication/ui/theme/Color.kt`.

### 2. Fix In-App Language Switching (6 of 7 Enums)
Switch `.label` getters from `java.util.Locale.getDefault()` to `com.tajalhowah.myapplication.ui.components.LocaleHelper.isArabicLocale()` (matching `ShipmentStatus.label` in `ShipmentEnums.kt:39`):
- [x] `domain/model/AuthSession.kt:15` (`UserRole`)
- [x] `domain/model/Bid.kt:67` (`BidStatus`)
- [x] `domain/model/ShipmentEnums.kt:56` (`CargoType`)
- [x] `domain/model/ShipmentEnums.kt:73` (`VehicleType`)
- [x] `domain/model/ShipmentEnums.kt:84` (`PaymentMethod`)
- [x] `domain/model/ShipmentEnums.kt:97` (`PaymentStatus`)
- [x] `domain/model/ShipmentEnums.kt:107` (`Urgency`)

### 3. Fix String Parity & Hardcoded Arabic in UI/ViewModels
- [x] Add `<string name="english">English</string>` to `app/src/main/res/values/strings.xml` (already in `values-ar/strings.xml`).
- [x] Replace hardcoded Arabic text with `stringResource(...)` / `@StringRes` / `LocaleHelper.isArabicLocale()`:
    - [x] `ui/map/MapView.kt` (lines 132–133, 178–179, remaining marker titles — 15 lines)
    - [x] `ui/details/ShipmentDetailsViewModel.kt` (13 lines)
    - [x] `ui/create/CreateShipmentViewModel.kt` (12 lines)
    - [x] `ui/auth/AuthViewModel.kt` (7 lines)
    - [x] `ui/details/ShipmentDetailsScreen.kt` (line 156 `"إلغاء من قبل العميل"`, line 521 `"سائق"`)
    - [x] `ui/shipments/ShipmentsScreen.kt` (line 62 `contentDescription = "إضافة شحنة"`)
    - [x] `ui/components/SharedComponents.kt` (2 lines), `ui/components/Formatters.kt` (2 lines)
    - [x] `ui/driver/DriverAvailableViewModel.kt` (1 line), `ui/shipments/ShipmentsViewModel.kt` (1 line)

### 4. Wire the 11 Remaining Unreferenced Drawables
- [x] Bottom nav icons:
    - [x] `CustomerNavHost.kt`: `R.drawable.ic_nav_home` (Home) & `R.drawable.ic_nav_shipments` (Shipments)
    - [x] `DriverNavHost.kt`: `R.drawable.ic_nav_available` (Available) & `R.drawable.ic_nav_shipments` (My Shipments)
- [x] Map markers (`ui/map/MapView.kt`):
    - [x] Replace manual Canvas pins with `ContextCompat.getDrawable(...)` for `R.drawable.ic_pin_pickup`, `R.drawable.ic_pin_dropoff`, and `R.drawable.ic_marker_truck`.
    - [x] Apply dark-mode `ColorMatrixColorFilter` to osmdroid tiles when `isSystemInDarkTheme()`.
- [x] Cargo icons:
    - [x] `ui/create/CreateShipmentScreen.kt`: `R.drawable.ic_cargo_box` (`CargoType` chips), `R.drawable.ic_cargo_heavy` (weight input), `R.drawable.ic_cargo_fragile` (fragile switch).
    - [x] `ui/details/ShipmentDetailsScreen.kt`: `R.drawable.ic_cargo_heavy` (weight row), `R.drawable.ic_cargo_fragile` (when `isFragile`).
- [x] Empty-state illustrations:
    - [x] `ui/shipments/ShipmentsScreen.kt`: `R.drawable.illu_empty_shipments` (`180.dp`, `RoundedCornerShape(16.dp)`).
    - [x] `ui/details/ShipmentDetailsScreen.kt`: `R.drawable.illu_empty_bids` (`160.dp`, `RoundedCornerShape(16.dp)`) when `no_bids_yet`.

### 5. Bundle Brand Fonts (Optional P0/P1)
- [ ] Add static TTFs to `app/src/main/res/font/` for `Plus Jakarta Sans` (EN) and `IBM Plex Sans Arabic` (AR) and wire them in `ui/theme/Type.kt` with `fontFeatureSettings = "tnum"` on numeric prices/weights/ETAs.

---

## P1 — Identity, CI & Build Reliability (Before External Sharing)
- [ ] **Rename `applicationId` & `namespace`** from template `com.tajalhowah.myapplication` (e.g., to `com.sawtbridge.cargo`) — Google Play permanently locks `applicationId` on first upload. **PAUSED** until final Cargo+Winch brand name is locked (must happen BEFORE Firebase/Play Console).
- [x] **Add GitHub Actions CI** (`.github/workflows/android-ci.yml`) running `./gradlew :app:testDebugUnitTest :app:assembleDebug --no-daemon` on every push/PR so broken builds never land on `main`.
- [x] **Add `BuildConfig.USE_DEMO_DATA` flag** + `BuildConfig.API_BASE_URL` so `DataModule.kt` / `NetworkModule.kt` can cleanly toggle between fake in-memory data sources and real Retrofit/remote implementations (commit `4d7426a`).
- [ ] **Verify Hilt/KSP clean build**: if `NoClassDefFoundError: *_GeneratedInjector` reappears, rebuild with `--no-build-cache --no-configuration-cache` and reinstall APK cleanly.

---

## P2 — Prototype -> Real Two-Sided Marketplace
- [ ] **Connect a real backend**: `DataModule.kt` currently binds `InMemoryShipmentDataSource`, `InMemoryBidDataSource`, and `InMemoryAuthRepository`, and `NetworkModule.kt:33` points to placeholder `https://api.sawtbridge.example/v1/`. Stand up the real REST/WebSocket backend matching `SawtBridgeApi.kt` (or choose Firebase/Supabase).
- [ ] **Replace demo `SharedPreferences` auth** with real hashed authentication + token storage/refresh using `security-crypto` / Keystore.
- [ ] **Live driver GPS foreground service** during `IN_TRANSIT` / `OUT_FOR_DELIVERY` (using `R.drawable.ic_stat_sawt_truck` notification icon) + runtime permission rationale.
- [ ] **Push notifications (FCM)** for core marketplace loop: new bid, bid accepted/rejected, trip started, arrived/delivered.
- [ ] **Trust & marketplace polish**:
    - [ ] Driver rating & completed-trip count on `BidCard`.
    - [ ] Proof-of-delivery photo or confirmation PIN before marking `DELIVERED`.
    - [ ] One-tap Call / WhatsApp action on active trips.

---

## P3 — Google Play Ship Gate
- [ ] Real-device QA pass (API 24–30 + Android 12+) in Light/Dark and EN (LTR) / AR (RTL).
- [ ] Configure release keystore & signing config (never commit keystores or passwords).
- [ ] Review `android:allowBackup` and `backup_rules.xml` so auth tokens are never backed up.
- [ ] Review `compileSdk` / `targetSdk` (`37`) stability with Play Console requirements.
- [ ] Publish Privacy Policy covering foreground/background location & account data.
- [ ] Upload `play_feature_graphic.jpg` (1024x500 crop) and store screenshots.

---

## Product Decisions (Finalized — Do Not Modify Code, Document Only)

### 1. Phone-First Unified Auth (Sign Up & Sign In) — Stage 2
- **Flow:** Single `+20` E.164 phone input → 6-digit OTP verification (paste/autofill, 60s resend timer) → smart routing:
  - Existing users → straight to home
  - New users → role picker (`Customer` vs `Driver`) + profile completion
- **Architecture:** Pluggable `PhoneAuthProvider` interface with:
  - `FakePhoneAuthProvider` (demo OTP `123456`) gated by `BuildConfig.USE_DEMO_DATA`
  - Ready for Firebase Phone Auth or Spring Boot SMS OTP swap

### 2. Driver KYC Verification (`الرقم القومي` + `رخصة القيادة`) — Stage 2
- **Required for bidding/accepting jobs:**
  - National ID (`الرقم القومي`): front & back + 14-digit format check
  - Driver's License (`رخصة القيادة`): front & back + expiry date picker (30-day amber / expired red warnings)
- **Optional at soft launch:** Vehicle Registration (`رخصة المركبة` front/back) — clearly noted as post-soft-launch mandatory candidate
- **Passive selfie/liveness:** Post-soft-launch only
- **Access rule:** Unverified/pending drivers CAN browse available loads **read-only**, but CANNOT place bids or accept winch jobs until `status == APPROVED`
- **UX details:**
  - ID-frame camera overlay + `PickVisualMedia` gallery fallback
  - Client-side JPEG compression (≤ 1280px, ~75% quality) for weak 4G
  - Transparent `PENDING_REVIEW` waiting room (2–4h SLA + WhatsApp support bridge after repeated rejections)
  - Per-document rejection reasons with targeted **Retake**
  - **Verified Driver** badge on `BidCard`
- **Backend/Security (Stage 4):**
  - Private object storage (S3/R2/GCS) with short-lived signed URLs (never public buckets)
  - Masked National IDs (never expose full IDs in public responses)
  - `driver_verifications` Flyway table (`UNVERIFIED → PENDING_REVIEW → APPROVED / REJECTED`)
  - Admin review endpoints (`GET / approve / reject`)
  - Scheduled 30-day / 7-day license-expiry FCM reminders

### 3. Smart Filtered Wave Dispatch Algorithm (NOT City-Wide Blast) — Stage 4
- **Replace** any "notify all drivers in the city" notes with:
  - **Hard eligibility filters:** `verification_status == APPROVED`, `online == true`, matching `vehicle_type` (or winch-capable & free for `WINCH`), PostGIS `ST_DWithin` real GPS radius (not city string), anti-spam rate limiting
  - **`CARGO` expanding waves:**
    - Wave 1 (0–2 min): top 15–30 within 10–15 km ranked by distance 50% / response rate 20% / rating 15% / idle fairness 15%
    - Wave 2 (2–5 min): if `< 3` bids, 35–50 km
    - Wave 3 (5–15 min): if still `< 3` bids, full city/corridor
    - Auto-stop at `>= 5` bids, accepted, or cancelled
  - **`WINCH` urgent waves:** Free winch-capable trucks only
    - Wave 1 (0–30 s): nearest 5–10 within 5–10 km
    - Wave 2 (30–90 s): 15–30 km, high-priority FCM push & deep link
  - **Configurable soft-launch mode:** Generous radii/wave caps for first 10–20 drivers, tightened via config as fleet grows

### 4. Preserved Existing Stage 0–5 Items
- Unified status-free-tabs Shipments screen
- Full-screen Driver Trip Map with slide-to-confirm status action sheet + Google Maps FAB
- Onboarding Walkthrough via `DataStore`
- Book Winch 3-tap flow
- Spring Boot 3 + Kotlin + PostgreSQL/PostGIS + WebSocket + FCM backend
- Rename `applicationId` before Firebase/Play Console
- Soft Launch metrics

---

## Current Checkpoint (2026-12-23)

**Latest verified commit:** `4d7426a` (Sprint 1 complete: BuildConfig flags, debug-only HTTP logging, object DataModule with Lazy<> switching, GitHub Actions CI).

**Agreed order:**
1. **Finish Sprint 2 (Android UI)** first:
   - `2A` Onboarding + 3-tab nav + Account → `2B` Phone-First OTP → `2C` Driver KYC + read-only gate → `2D` Unified Shipments + Driver Trip Map + TTF fonts
2. **Stage 3** Book Winch
3. **Name Lock & Package Rename** (before Firebase/Play Console)
4. **Stage 4** Spring Boot 3 + Kotlin + PostGIS backend (separate repo with docker-compose)

**Note:** Check the first GitHub Actions CI run in the Actions tab (switch `java-version` to `21` if JDK 17 complains about AGP 9.5 / SDK 37).

**Skip legacy password eye-toggle fix** (replaced by Sprint 2B Phone OTP).

---

## Quick Resume Command for Tomorrow
Read `ROADMAP.md` and start **Sprint 2A** (DataStore `OnboardingStore`, 3-slide `HorizontalPager` `OnboardingScreen`, shared `AccountScreen`, and 3-tab bottom nav in `CustomerNavHost` & `DriverNavHost` — keeping EN/AR strings 1:1 in sync and package name untouched). Run `./gradlew :app:testDebugUnitTest :app:compileDebugKotlin :app:assembleDebug --no-daemon` when done.