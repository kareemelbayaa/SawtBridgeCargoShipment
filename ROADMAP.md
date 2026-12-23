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
- [ ] Delete temp/bloat folders & files from git:
    - `drawables-pack/` (2.8 MB duplicate binaries — larger than `app/` at 2.3 MB)
    - `.artifacts/`
    - `handle-work.md`
    - `DRIVER_TRIP_NAVIGATION_CHANGES.md`
- [ ] Delete the **13 dead duplicate Kotlin files** in `app/src/customer/` and `app/src/driver/` (not compiled by Gradle; confuse AI tools).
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
- [ ] **Rename `applicationId` & `namespace`** from template `com.tajalhowah.myapplication` (e.g., to `com.sawtbridge.cargo`) — Google Play permanently locks `applicationId` on first upload.
- [ ] **Add GitHub Actions CI** (`.github/workflows/android-ci.yml`) running `./gradlew :app:testDebugUnitTest :app:assembleDebug --no-daemon` on every push/PR so broken builds never land on `main`.
- [ ] **Add `BuildConfig.USE_DEMO_DATA` flag** so `DataModule.kt` can cleanly toggle between fake in-memory data sources and real Retrofit/remote implementations.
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

## Quick Resume Command for Tomorrow
Tell Claude or Gemini:
> "Read `ROADMAP.md` and complete **P0** item by item, obeying all Agent Rules at the top. Run `./gradlew :app:testDebugUnitTest :app:compileDebugKotlin :app:assembleDebug --no-daemon` when done and check off each completed box."