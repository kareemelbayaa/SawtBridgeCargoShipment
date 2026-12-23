# Cargo & Winch App — Project Roadmap & Agent Handoff

**Repo:** `kareemelbayaa/SawtBridgeCargoShipment`
**Latest verified commit:** `4d7426a` (`feat: Sprint 1 Stage 1 Build Hardening`)
**Current package ID:** `com.tajalhowah.myapplication` *(paused — rename once after final brand name is locked, BEFORE Firebase/Play Console)*
**Working slogan:** EN: `Ship smarter. Arrive faster.` | AR: `اشحن أذكى. اوصل أسرع.`
**Current status:** Sprint 1 complete → **Next: Sprint 2A**

---

## Agent Rules (Read Before Editing)
- **Scope:** Edit only `app/src/main/` (plus `app/build.gradle.kts` / `.github/` when explicitly scoped). Never recreate `src/customer/` or `src/driver/`.
- **Do NOT run `find /`.** Only inspect `./app/`.
- **Do NOT pipe Gradle output** through `tail` or `head`. Run commands directly.
- **Do NOT rename `applicationId`, `namespace`, or Kotlin packages** until the final brand name is locked.
- **Do NOT break these working pieces:**
  - `MainActivity.kt`: `AppCompatActivity`, `installSplashScreen()`, `enableEdgeToEdge()`, `CompositionLocalProvider(LocalNavigationEventDispatcherOwner provides this)`.
  - `themes.xml` & `values-night/themes.xml`: `Theme.AppCompat.Light.NoActionBar` / `Theme.AppCompat.NoActionBar` parent.
  - `BrandSplashScreen.kt`: animated truck, flashing headlights, alternating beacons, upright bridge triangle, `app_name` + `app_slogan`, bottom amber sweep bar.
  - `VehicleIconMapper.kt` (all 11 `VehicleType` icons).
  - `rejectBid` flow (`RejectBidUseCase` -> `ShipmentDetailsViewModel` -> `ShipmentDetailsScreen`).
  - Driver workflow: no "Live Tracking" button for drivers; `Start Trip` -> embedded route map -> **Open in Google Maps** FAB (`<queries>` in `AndroidManifest.xml`).
  - `values/strings.xml` keeps ONLY two intentional Arabic switcher labels: `language` (`Language / اللغة`) and `arabic` (`العربية`).
- **Keep existing Hilt, Retrofit, osmdroid, and domain architecture intact.**
- **Verify every sprint with:**
  - `./gradlew :app:testDebugUnitTest :app:compileDebugKotlin :app:assembleDebug --no-daemon`
  - If Hilt/KSP throws `NoClassDefFoundError: *_GeneratedInjector`, rebuild with `--no-build-cache --no-configuration-cache` and reinstall APK cleanly.

---

## Stage 0–1 — Completed Foundation (Do NOT Redo)
- [x] Repo cleanup: deleted `drawables-pack/`, `.artifacts/`, `handle-work.md`, `DRIVER_TRIP_NAVIGATION_CHANGES.md`, and 13 dead files in `app/src/customer/` & `app/src/driver/`.
- [x] Localization parity: EN/AR strings 202/202 in sync, zero duplicates, all 7 domain enums use `LocaleHelper.isArabicLocale()`, `Formatters.kt` uses dynamic locale, hardcoded Arabic replaced.
- [x] Assets & UI polish: `BrandSplashScreen.kt`, adaptive launcher icon, `ic_stat_sawt_truck`, `VehicleIconMapper.kt` (11 icons), all 33/33 drawables wired, dark-mode map filter fixed, unused template colors removed.
- [x] Architecture hardening (`4d7426a`): `BuildConfig.USE_DEMO_DATA` + `BuildConfig.API_BASE_URL`, debug-only HTTP body logging, `object DataModule` with `Lazy<>` switching between `InMemory*` and `Retrofit*`.
- [x] Encrypted local session store: `SessionStoreImpl` uses `EncryptedSharedPreferences` (`InMemoryAuthRepository` remains demo-only until Stage 4).
- [x] GitHub Actions CI: `.github/workflows/android-ci.yml` (`master`/`main`, Temurin 17, `testDebugUnitTest` + `assembleDebug`).
  - [ ] **Manual check:** confirm the first CI run is green (switch `java-version` to `21` if JDK 17 conflicts with AGP 9.5 / SDK 37).

---

## Stage 2 — Android UX, Auth & KYC (Finish Before Backend)
*Build against `BuildConfig.USE_DEMO_DATA` first so every screen is testable on a real phone before spending on servers/SMS. Skip legacy password eye-toggle fixes (replaced by 2B).*

### Sprint 2A — Onboarding, Account & 3-Tab Navigation
- [x] `OnboardingStore` (`DataStore<Preferences>`, `preferencesDataStore("app_onboarding")`) with `completedFlow`, `markCompleted()`, and `reset()` — provided from `object DataModule`.
- [x] `OnboardingViewModel` (`completedFlow` exposed as `Boolean?`, `null` until first DataStore emission so Login never flashes).
- [x] `OnboardingAnimations.kt`: 5 animated Petrol Teal + Amber Compose Canvas scenes (zero extra Gradle deps, loops only run while `isActive == true`).
  1. Load & Compare Bids — worker loads boxes into petrol-teal truck bed, amber offer cards pop with a check.
  2. 3-Tap Urgent Winch — tilted flatbed winch, alternating amber beacons, cable pulls sedan into cyan radar rings.
  3. Verified & Certified Trust — ID & License silhouettes behind glowing teal shield, `PathMeasure` self-drawing checkmark, gleaming amber Certified star crest.
  4. Live Map & Trip Control — glowing amber bezier route, miniature truck drives along it via `PathMeasure.getPosTan`.
  5. One Screen, Smart Alerts — stacked cards settle, pulsing bell with wave rings, phone shield-lock snaps closed for OTP sign-in.
- [x] `OnboardingScreen`: 5-slide `HorizontalPager`, animated expanding pill indicator, RTL-safe Skip (top end), Next, Get Started on slide 5.
- [x] Wired into `MainActivity.kt`: shows `OnboardingScreen` when `onboardingCompleted == false && state.destination is AuthDestination.Login`; `BrandSplashScreen` stays until both session & onboarding emit.
- [x] Shared `AccountScreen`: avatar, name, phone/email, role badge, Driver badge + "X / 10 trips to Certified" progress bar (verified drivers not yet certified), KYC status placeholder (links to Sprint 2C), `LocaleHelper` language toggle (clean LTR/RTL), Replay App Walkthrough (`onboardingStore.reset()`), placeholder Delete Account row (coming-soon dialog — Stage 4/5), Sign Out button.
- [x] `CustomerNavHost`: `customer/home` (`ic_nav_home`), `customer/shipments` (`ic_nav_shipments`), `customer/account` (`Icons.Rounded.Person`, `nav_account`). Bottom bar only on those 3 routes.
- [x] `DriverNavHost`: `driver/available` (`ic_nav_available`), `driver/my-shipments` (`ic_nav_shipments`), `driver/account` (`Icons.Rounded.Person`, `nav_account`). Bottom bar only on those 3 routes.
- [x] `VehicleTypeBadge.kt`: `painterResource(type.iconRes())` with `tint = Color.Unspecified` inside soft rounded badge container (`#EBF4F5` light / subtle light-teal dark).
- [x] `VehicleTypePicker.kt`: tappable selector card opening Material 3 `ModalBottomSheet` 2-column visual grid of all 11 `VehicleType` values (selected teal/amber border + checkmark) + "Any suitable vehicle" option. Localized EN/AR capacity hints.
- [x] Replaced `VehicleTypeDropdown` (`ExposedDropdownMenuBox`) in `CreateShipmentScreen.kt` with `VehicleTypePicker`.
- [x] `DriverAvailableScreen.kt`: tinted `Icon` replaced with `VehicleTypeBadge`.
- [x] `AuthScreens.kt`: `FilterChip` list replaced with `VehicleTypePicker` for driver signup.
- [x] `domain/model/DriverBadge.kt`: `DriverBadgeTier { NONE, VERIFIED, CERTIFIED }` + pure `DriverBadgeEvaluator.evaluate(...)`.
- [x] `Bid.kt`: added `driverIsVerified`, `driverRecentCancellationRate`, computed `driverBadgeTier`. Demo values seeded in `InMemoryShipmentDataSource.kt` so both `VERIFIED` and `CERTIFIED` bids appear.
- [x] `DriverBadgeChip.kt`: `VERIFIED` (Petrol Teal shield) / `CERTIFIED` (Warm Amber star shield) + `4.8 ★ · 24 trips` with `fontFeatureSettings = "tnum"`. Wired into `BidCard` in `ShipmentDetailsScreen.kt` and `AccountScreen.kt`.
- [x] Unit tests for `DriverBadgeEvaluator` (unverified, verified < 10 trips, rating 4.49 vs 4.5, cancel rate >= 10%).
- [x] All new string keys 1:1 in `values/strings.xml` and `values-ar/strings.xml` (EN 202 → 236, AR 202 → 236). Zero duplicates, zero hardcoded UI text.

**Approved revisions applied:**
- Visual `VehicleType` modal bottom sheet grid + `Color.Unspecified` soft badge container.
- Two-tier driver trust system: `VERIFIED` (KYC APPROVED) and `CERTIFIED` (KYC APPROVED + rating >= 4.5 + >= 10 completed trips + < 10% cancel rate), shared with Stage 4 Smart Wave Dispatch ranking.
- Post-delivery `RateDriverSheet` planned in Sprint 2D feeding the rating/Certified algorithm (placeholder KYC status row in AccountScreen links to Sprint 2C).
- 5 animated Petrol Teal + Amber Compose Canvas onboarding scenes (zero extra Gradle deps, paused when off-screen).

### Sprint 2B — Phone-First Unified Auth (Sign Up & Sign In)
- [ ] Single `+20` E.164 phone input → 6-digit OTP (paste/autofill, 60s resend timer) → smart routing:
  - Existing users → straight to Home.
  - New users → role picker (`Customer` / `Driver`) + profile completion.
- [ ] Pluggable `PhoneAuthProvider` interface with `FakePhoneAuthProvider` (demo OTP `123456`) gated by `BuildConfig.USE_DEMO_DATA`, ready for Firebase Phone Auth or Spring Boot SMS OTP swap.
- [ ] Standardize Western digits (`0–9`) for phone, OTP, 14-digit National ID, license plates, and EGP prices even in Arabic mode.

### Sprint 2C — Driver KYC Verification (`الرقم القومي` + `رخصة القيادة`)
- [ ] **Required to bid / accept jobs:**
  - National ID (`الرقم القومي`): front & back + 14-digit format check.
  - Driver's License (`رخصة القيادة`): front & back + expiry date picker (30-day amber / expired red warnings).
- [ ] **Optional at soft launch:** Vehicle Registration (`رخصة المركبة` front/back) — post-soft-launch mandatory candidate.
- [ ] **Passive selfie / liveness:** post-soft-launch only.
- [ ] **Access rule:** Unverified/pending drivers browse available loads **read-only**; cannot bid or accept winch jobs until `verification_status == APPROVED`.
- [ ] **UX:** ID-frame camera overlay + `PickVisualMedia` gallery fallback, client-side JPEG compression (`<= 1280px`, ~75% quality) for weak 4G, `PENDING_REVIEW` waiting room (2–4h SLA + WhatsApp support bridge after repeated rejections), per-document rejection reasons with targeted **Retake**, and **Verified Driver** badge + rating/trip count on `BidCard`.

### Sprint 2D — Unified Shipments, Driver Trip Map & Fonts
- [ ] **Unified Shipments screen:** remove top status tabs; single smart-sorted scrolling feed (active → pending bids → open → completed) with status badge + quick action per card.
- [ ] **Full-screen Driver Trip Map:** slide-to-confirm status action sheet (`Start Trip` → `Arrived` → `In Transit` → `Delivered`) + Google Maps navigation FAB.
- [ ] **Active-trip actions:** one-tap **Call / WhatsApp** + **Report Issue / SOS** button; clear cancellation reason codes.
- [ ] **Driver earnings summary:** compact *Today / This Week* earnings + completed trips card.
- [ ] **Weak-4G resilience:** draft auto-save / retry banner for shipment posting, bidding, and trip status updates.
- [ ] **Bundle brand fonts:** static TTFs in `app/src/main/res/font/` for `Plus Jakarta Sans` (EN) & `IBM Plex Sans Arabic` (AR) wired in `ui/theme/Type.kt` with `fontFeatureSettings = "tnum"` on numeric prices/weights/ETAs.

---

## Stage 3 — Book Winch Vertical
- [ ] Urgent 3-tap roadside tow flow reusing `FLATBED` / `LOWBED` / `CRANE_TRUCK` (`ServiceType = CARGO | WINCH`).
- [ ] Pickup pin → destination/repair shop → vehicle condition & instant dispatch.
- [ ] **Cancellation / no-show policy:** define free cancel window vs. driver-en-route protection rules for both Cargo and Winch.

---

## Brand Lock & Package Rename Gate (Before Firebase / Play Console)
- [ ] Pick final Cargo + Winch brand name and confirm live `.com` / `.app` / `.eg` availability at registrar checkout.
- [ ] One-time rename of `applicationId`, `namespace`, Kotlin packages, `app_name`, and Firebase/Play branding.
- [ ] Regenerate & save `play_feature_graphic.jpg` (1024×500) and store screenshots with the final brand (old `drawables-pack/` graphic is no longer in git).

---

## Stage 4 — Spring Boot 3 + Kotlin Backend (Separate Repo)
*Separate repo with `docker-compose.yml` for local PostgreSQL + PostGIS, matching `SawtBridgeApi.kt` DTOs.*
- [ ] **Auth & Security:** SMS OTP verification + JWT access/refresh tokens (`security-crypto` / Keystore on Android), rate limiting, and **Account Deletion** endpoint.
- [ ] **KYC & Admin:** `driver_verifications` Flyway table (`UNVERIFIED → PENDING_REVIEW → APPROVED / REJECTED`), private object storage (S3/R2/GCS) with short-lived signed URLs (never public buckets), masked National IDs in public responses, admin review endpoints (`GET / approve / reject`), and 30d/7d license-expiry FCM reminders.
- [ ] **Smart Filtered Wave Dispatch (NOT city-wide blast):**
  - Hard eligibility filters: `verification_status == APPROVED`, `online == true`, matching `vehicle_type` (or winch-capable & free for `WINCH`), PostGIS `ST_DWithin` real GPS radius, anti-spam rate limiting.
  - **`CARGO` waves:** Wave 1 (0–2 min, top 15–30 in 10–15 km ranked by distance 50% / response 20% / rating 15% / idle fairness 15%), Wave 2 (2–5 min, 35–50 km if `< 3` bids), Wave 3 (5–15 min, full city/corridor if `< 3` bids); auto-stop at `>= 5` bids, accepted, or cancelled.
  - **`WINCH` urgent waves:** Free winch-capable trucks only — Wave 1 (0–30 s, nearest 5–10 in 5–10 km), Wave 2 (30–90 s, 15–30 km, high-priority FCM + deep link).
  - Configurable soft-launch mode (generous radii/caps for first 10–20 drivers, tightened via config as fleet grows).
- [ ] **Real-time & Push:** WebSocket (STOMP) live GPS updates + FCM with separate Android notification channels (*Urgent Winch* high-priority, *New Bids*, *Trip Updates*, *KYC/Expiry*) and tap-to-open deep links.
- [ ] **Payments rule (soft launch):** Cash-to-driver + **0% commission** (optional manual Instapay / Vodafone Cash settlement ledger). Online payment gateway deferred post-soft-launch.

---

## Stage 5 — Soft Launch & Google Play Ship Gate
- [ ] **Foreground-only location:** GPS foreground service during active trips (`R.drawable.ic_stat_sawt_truck` icon) with runtime rationale — avoid `ACCESS_BACKGROUND_LOCATION` at soft launch to prevent Play review delays.
- [ ] **Proof of Delivery:** confirmation PIN or delivery photo before marking `DELIVERED`.
- [ ] **Release & Compliance:** release keystore & signing (never commit secrets), R8 check, `android:allowBackup="false"` / `backup_rules.xml`, confirm `compileSdk` / `targetSdk` (`37`) stability for Play Console, Crashlytics, Privacy Policy (location + KYC IDs), and **in-app + web Account Deletion**.
- [ ] **Real-device QA:** API 24–30 + Android 12+ in Light/Dark and EN (LTR) / AR (RTL) on weak 4G.
- [ ] **Soft launch scope:** 1 corridor, 10–20 trusted drivers, 20–50 shippers.
- [ ] **Soft-launch KPIs:**
  - Median time to first bid: `< 3 min` (`CARGO`), `< 90 s` (`WINCH`).
  - Driver KYC review SLA: `< 4 hours`.
  - Track bid-to-accept rate and trip completion rate.
  - Crash-free sessions: `>= 99.5%`.

---

## Quick Resume Command for Tomorrow
Read `ROADMAP.md` and start **Sprint 2A** (`OnboardingStore` via DataStore, 3-slide `HorizontalPager` `OnboardingScreen`, shared `AccountScreen`, and 3-tab bottom nav in `CustomerNavHost` & `DriverNavHost` — keeping EN/AR strings 1:1 in sync and package name untouched). Run `./gradlew :app:testDebugUnitTest :app:compileDebugKotlin :app:assembleDebug --no-daemon` when done.