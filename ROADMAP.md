# Cargo & Winch App — Project Roadmap & Agent Handoff

**Repo:** `kareemelbayaa/SawtBridgeCargoShipment`
**Latest verified commit:** `70529f1`
**Current package ID:** `com.tajalhowah.myapplication` *(paused — rename once after final brand name is locked, BEFORE Firebase/Play Console)*
**Working slogan:** EN: `Ship smarter. Arrive faster.` | AR: `اشحن أذكى. اوصل أسرع.`
**Current status:** Sprint 2A complete → **Next: Sprint 2B**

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

---

## Stage 0–1 — Completed Foundation (Do NOT Redo)
- [x] Repo cleanup: deleted `drawables-pack/`, `.artifacts/`, `handle-work.md`, `DRIVER_TRIP_NAVIGATION_CHANGES.md`, and 13 dead files.
- [x] Localization parity: EN/AR strings 236/236 in sync, zero duplicates, all 7 domain enums use `LocaleHelper.isArabicLocale()`.
- [x] Assets & UI polish: `BrandSplashScreen.kt`, adaptive launcher icon, `ic_stat_sawt_truck`, `VehicleIconMapper.kt` (11 icons).
- [x] Architecture hardening: `BuildConfig.USE_DEMO_DATA` + `BuildConfig.API_BASE_URL`, debug-only HTTP body logging, `object DataModule`.
- [x] Encrypted local session store: `SessionStoreImpl` uses `EncryptedSharedPreferences`.
- [x] GitHub Actions CI: `.github/workflows/android-ci.yml`.

---

## Stage 2 — Android UX, Auth & KYC (Finish Before Backend)
*Build against `BuildConfig.USE_DEMO_DATA` first so every screen is testable on a real phone.*

### Sprint 2A — Onboarding, Account & 3-Tab Navigation (Completed)
- [x] `OnboardingStore`, `OnboardingViewModel`, `OnboardingAnimations.kt` (5 animated Compose Canvas scenes with `isActive` pause control).
- [x] `OnboardingScreen`: 5-slide `HorizontalPager`, expanding pill indicator, RTL-safe controls.
- [x] Shared `AccountScreen` wired with real user data from `AuthViewModel`, `LanguageMenu`, walkthrough reset, and delete account placeholder.
- [x] `CustomerNavHost` & `DriverNavHost` with 3-tab bottom navigation bars.
- [x] `VehicleTypeBadge.kt` & `VehicleTypePicker.kt` with visual grid and capacity hints.
- [x] Driver trust system: `VERIFIED` and `CERTIFIED` tiers with `DriverBadgeEvaluator` and `DriverBadgeChip`.

### Sprint 2B — Phone-First Unified Auth (Sign Up & Sign In)
- [ ] Single `+20` E.164 phone input → 6-digit OTP (paste/autofill, 60s resend timer) → smart routing:
  - Existing users → straight to Home.
  - New users → role picker (`Customer` / `Driver`) + profile completion.
- [ ] Pluggable `PhoneAuthProvider` interface with `FakePhoneAuthProvider` (demo OTP `123456`) gated by `BuildConfig.USE_DEMO_DATA`.
- [ ] Standardize Western digits (`0–9`) for phone, OTP, 14-digit National ID, license plates, and EGP prices even in Arabic mode.

### Sprint 2C — Driver KYC Verification (`الرقم القومي` + `رخصة القيادة`)
- [ ] National ID (`الرقم القومي`) & Driver's License (`رخصة القيادة`) verification workflow.
- [ ] Access rule: Unverified drivers browse available loads read-only until approved.

### Sprint 2D — Unified Shipments, Driver Trip Map & Wizard
- [ ] **Unified Shipments screen:** remove top status tabs; single smart-sorted scrolling feed (active → pending bids → open → completed) with status badge + quick action per card.
- [ ] **Full-screen Driver Trip Map:** slide-to-confirm status action sheet (`Start Trip` → `Arrived` → `In Transit` → `Delivered`) + Google Maps navigation FAB.
- [ ] **Active-trip actions:** one-tap **Call / WhatsApp** + **Report Issue / SOS** button; clear cancellation reason codes.
- [ ] **Driver earnings summary & badge header:** compact *Today / This Week* earnings, driver badge/rating header, urgency sorting, and empty state art in `DriverMyShipmentsScreen.kt`.
- [ ] **RateDriverSheet.kt:** 5-star rating + quick tags after trip completion, feeding Certified badge progress.
- [ ] **CreateShipmentScreen wizard:** convert from 10 stacked fields into a streamlined 3-step wizard (Cargo -> Route -> Vehicle & Budget).
- [ ] **String and Tracking cleanup:** removed hardcoded strings in `TrackingScreen.kt` and wired `DriverBadgeChip`.

---

## Stage 3 — Book Winch Vertical & Saved Addresses
- [ ] Urgent 3-tap roadside tow flow reusing `FLATBED` / `LOWBED` / `CRANE_TRUCK` (`ServiceType = CARGO | WINCH`).
- [ ] Pickup pin → destination/repair shop → vehicle condition & instant dispatch.
- [ ] **Saved Addresses + 1-Tap Rebook** (SMB + B2C together).
- [ ] **Cancellation / no-show policy:** define free cancel window vs. driver-en-route protection rules.

---

## Brand Lock & Package Rename Gate (Before Firebase / Play Console)
- [ ] Pick final Cargo + Winch brand name and confirm live `.com` / `.app` / `.eg` availability at registrar checkout.
- [ ] One-time rename of `applicationId`, `namespace`, Kotlin packages, `app_name`, and Firebase/Play branding.

---

## Stage 4 — Spring Boot 3 + Kotlin Backend (Separate Repo)
*Separate repo with `docker-compose.yml` for local PostgreSQL + PostGIS, matching `SawtBridgeApi.kt` DTOs (built after Android Stage 2/3 and brand lock).*
- [ ] **Locked Monetization Model:** **0% commission forever**, **NO prepaid top-up wallet**, tiered flat monthly `driver_subscriptions` (`FREE_TRIAL | ACTIVE | EXPIRED`, 60–90 day free launch, rollover if <2 trips, read-only browse when expired; Light 250–350, Medium & Winch 450–600, Heavy & Crane 700–1,000 EGP/mo via Instapay/Vodafone Cash/Fawry).
- [ ] Auth & Security, KYC & Admin (`driver_verifications`), Smart Filtered Wave Dispatch (CARGO & WINCH waves), Real-time & Push notifications.

---

## Stage 5 — Soft Launch & Google Play Ship Gate
- [ ] Foreground-only location, Proof of Delivery, R8 check, Play Console release, real-device QA.

---

## Quick Resume Command for Tomorrow
Read `ROADMAP.md` and start **Sprint 2B (Phone-First +20 OTP Auth)**. Run `./gradlew :app:testDebugUnitTest :app:compileDebugKotlin :app:assembleDebug --no-daemon` when done.
