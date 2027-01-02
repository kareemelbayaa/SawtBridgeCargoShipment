# SawtBridge — Master Roadmap

- **Product:** Single Android app (Kotlin, Jetpack Compose, Hilt) for both **Shippers (Customers)** and **Drivers**, plus an internal operations dashboard — Cargo Shipments + Express Winch in Egypt (`+20`).
- **Business Model:** Flat monthly driver subscription (**0% commission**, no prepaid wallet).
- **Vehicle Rule:** Single winch type only: `VehicleType.WINCH` (`"Winch"` / `"ونش"`). No flatbed/wheel-lift sub-picker.
- **Package ID:** `com.tajalhowah.myapplication` *(unchanged for now)*.
- **Working Slogan:** EN: `Ship smarter. Arrive faster.` | AR: `اشحن أذكى. اوصل أسرع.`
- **Backend Direction:** PostgreSQL + PostGIS (RLS, private storage, Realtime, Edge Functions / server-side RPCs). **Firebase, FCM, `google-services.json`, Crashlytics, and Supabase Auth remain Excluded / TBD — Pending Architecture Decision.**
- **Latest verified commit:** `f60c978` on `fix/sprint-2b-bug-bash-stable`; Gradle `:app:testDebugUnitTest :app:compileDebugKotlin` passing 98/98.
- **Active Sprint:** `Sprint 2B — Customer & Driver Refinements (Wave 1C complete; bug bash complete)`
- **Active Phase:** `Phase 2B — Wave 1C complete (bug bash complete)`

---

## Verified Commit History

| Commit | Real Verified Summary |
| --- | --- |
| `f60c978` | Vertical Winch timeline, matching Cargo timeline rail, unified RoutePreview, cancelled offer and tracking guards, real My Trips/earnings + completed winch trips, Winch receipt driver UI, busy winch placeBid guard, local notif_truck.mp3 event notifications & scoped string cleanup |
| `4076e65` | (superseded — roadmap restored & corrected) |
| `014b805` | Bug bash part 1 (InMemoryAuthRepository persistence, real AccountScreen, transparent splash icon, global CargoOfferDialog queue, TrackingScreen real bid info, removed 4.8f/cust-demo/1,800 EGP, TripReceiptViewModel winch bid load, Cargo guards, Western-digit Formatters, read-only CreateShipmentScreen addresses). |
| `41ab716` | Amber Express Winch UX overhaul, unified feed cards, rich WinchBid details & decline confirmation. |
| `47b71db` | Standalone WinchOfferDialog (amber) & CargoOfferDialog (petrol teal) components. |
| `50c0a34` | Repository-scoped Winch simulation, LocationPicker GPS + reverse-geocode, hero image, tracking map overlap/panning fixes. |
| `1c1087f` | Single Winch bid guard keeping REJECTED history, global offer popup, 4-step RESCUED status & live osmdroid tracking. |
| `1ce7a06` | Demo winch driver quick-fill chip on login screen. |
| `0bd9bd7` | Set demo cargo driver (01000000002) to VehicleType.BOX_TRUCK. |
| `b7a4a89` | Complete Winch workflow, demo winch driver, notif_truck.mp3 (trip_updates_v3), Home/Shipments icons, cleaned onboarding copy & Theme.kt Dark/amber tokens. |
| `edc5c94` | Complete Wave 1C: keyboard dismissal, shipment wizard validation, busy-driver message, truck notification WAV, theme/tracking polish, EN/AR parity, 64/64 tests passing |
| `e050c71` | Wave 1C-1: TripReceiptScreen continuous timeline connector (`IntrinsicSize.Min`, D8), load real `driverName`/`driverRating`/`driverVehiclePlate` from accepted `Bid` via `BidRepository` (D6), + unit test (59/59 passing) |
| `63072be` | docs: add Stage 2B Customer & Driver refinement waves (1C–1F) to `ROADMAP.md` |
| `0787400` | fix: update `TripReceiptScreen` to customer receipt (paid by customer), app logo icon, and uncropped bitmap sharing + EN/AR strings |
| `faa4334` | fix: `TripReceiptScreen` timeline alignment, vertical metadata stack (no cropping), and visual PNG receipt sharing via `FileProvider` |
| `48aa5e7` | feat: redesign `TripReceiptScreen` as perforated receipt ticket (no fee line) + EN/AR strings |
| `bd67701` | fix: P0 Hotfix Wave 1B polish (untrack `.claude`, skip 1-char Nominatim calls, `skipNextSearch()` on suggestion tap, localized receipt share string) |
| `91c05a3` | fix: enforce single accepted bid and active trip guards in `InMemoryShipmentDataSource` & `InMemoryWinchRepository` + `DoubleBookingGuardTest` (58/58 passing) |
| `76fa11e` | feat: initial `TripReceipt` card/share, 15 Egyptian preset places in `Geocoding.kt`, `Accept-Language: ar,en`, `rememberSaveable` on `LocationPicker` query |
| `957592c` | Synced `BrandSplashScreen` `CYCLE_MS = 1500` and added `3000ms` safety timeout in `MainActivity.kt` |
| `101d024` | Shortened `MainActivity.kt` splash delay from `5000L` to `1500L` + added Wave 1B section |
| `a24fc26` | Wave 1A-5: competing `PENDING` bid rejection + `DriverDirectionsViewModel` `PICKUP_SCHEDULED` alignment |
| `46de69a` | `ROADMAP.md`: added Navigation Simplify & AI Shipment Chat subsections |
| `069a9d4` | `ROADMAP.md`: marked Wave 1A-1 to 1A-4 complete |
| `d350329` | Staged fonts, Midnight Nile drawables, splash hero, location services & skills |
| `ad69521` | Wave 1A-1 to 1A-4: driver notification splash fix, `TripReceiptViewModel` shipment/winch paths, grouped `ShipmentFilter`, `CancellationException` handling (54/54 tests) |
| `fbed126` | Sprint 2A workflow UI (46/46 tests) |
| `d1c54d8` | Hardened `SessionStoreImpl`, excluded session in backup rules, removed dead `AuthNavHost.kt` |
| `a13a71c` | Replaced onboarding Canvas with 5 illustrations + splash update |
| `b7855fb` | Prior verified `master` baseline |
| `f6e296e` | Initial commit |

---

## Phase Overview

| Phase | Scope | Status |
| --- | --- | --- |
| **Phase 0–1** | Foundation, Localization, Maps, CI | **8/8 ✅ Complete** |
| **Phase 2A** | Structural Fixes & Security Hardening | **13/14** (device PR smoke test left) |
| **Wave 1A** | P0 Core Stability Fixes | **7/7 ✅ Complete** |
| **Wave 1B** | P0 Real-Device Bugs & Receipt Ticket | **4/4 ✅ Complete** |
| **Phase 2B — Wave 1C** | Receipt Line/Driver, Keyboard, Form Validation & Quick UI Fixes | **7/7 ✅ Complete** |
| **Phase 2B — Wave 1D** | Maps, GPS, Google Maps Handoff & Strict Winch Routing | **0/4** |
| **Phase 2B — Wave 1E** | Drawers, Archive, Editable Accounts & Trip Details | **0/7** |
| **Phase 2B — Wave 1F** | Two-Way Mandatory Ratings & Real Averages | **0/2** |
| **Phase 2B — Specs** | Backend Readiness & Product Rules (2/11 done in code) | **2/11** |
| **Phase 2C** | Brand Lock, Midnight Nile Tokens, Assets & Supabase Schema | **1/11** |
| **Phase 3** | Backend Integration & Internal Ops Dashboard | **0/10** |
| **Phase 4** | KYC, Subscriptions, AI Shipment Chat & Field UX | **0/15** |
| **Phase 5** | Release Hardening, QA & Soft Launch Gate | **0/11** |

---

## Phase 0–1 — Completed Foundation (8/8 ✅)
- [x] Dual-role single-app navigation (`CustomerNavHost`, `DriverNavHost`)
- [x] 5-screen illustrated onboarding + `DataStoreOnboardingStore` (`a13a71c`)
- [x] EN/AR localization parity (0 missing, 0 duplicates)
- [x] `osmdroid` + Nominatim (`countrycodes=eg`) + Android `Geocoder` fallback (`Geocoding.kt`)
- [x] `TrackingScreen` `"LIVE"` badge localized (`R.string.tracking_live_badge`)
- [x] `DriverBadgeEvaluator` (`NONE`, `VERIFIED`, `CERTIFIED`)
- [x] API scaffolding (`SawtBridgeApi.kt`, `ShipmentDtos.kt`, `ShipmentMappers.kt`) + `USE_DEMO_DATA` toggle
- [x] GitHub Actions Android CI passing (`./gradlew :app:testDebugUnitTest :app:assembleDebug --no-daemon`, JDK 17)

---

## Phase 2A — Structural Fixes & Hardening (13/14)
- [x] Exclude `sawt_bridge_session` in `res/xml/backup_rules.xml`
- [x] Exclude `sawt_bridge_session` in `res/xml/data_extraction_rules.xml`
- [x] Harden `SessionStoreImpl.kt` (no silent plaintext fallback, no `"{}"` overwrite on JSON error)
- [x] Fix `MainActivity.kt` (`rememberSaveable` splash state, neutral loading view while `onboarding == null`)
- [x] Stop swallowing exceptions as `emptyList()` in `BidRepositoryImpl.observeBidsForShipment`; retryable bid error UI
- [x] Clean up `Geocoding.kt` (rethrow `CancellationException`, Hilt `OkHttpClient`, locale-aware async `Geocoder`)
- [x] Fix `AuthViewModel.kt` (clear vehicle fields on `onIsDriverChange(false)`, preserve errors, drop unused use cases)
- [x] Add `driverId` filtering to `ShipmentRemoteDataSource.observeShipments(...)` and domain ratings contract
- [x] Convert `SlideToConfirmBar` (`TrackingScreen.kt`) to real drag gesture with haptics, loading state, driver gating
- [x] Update `DriverMyShipmentsScreen.kt` action label by trip status; route trip control to Tracking
- [x] Fix `RateDriverSheet.kt` (stable enum tag IDs, submit progress/error, themed star color, `contentDescription`)
- [x] Unify bottom nav vector icons in `CustomerNavHost.kt` & `DriverNavHost.kt`
- [x] Delete dead `ui/navigation/AuthNavHost.kt` stub
- [ ] Final PR review & device smoke-test across rotation, EN/AR toggle, and onboarding — *You + Gemini*

### Wave 1A — P0 Core Stability Fixes (7/7 ✅)
- [x] Fix Driver notification cold-start infinite splash deadlock (`MainActivity.kt` `initialDestinationDataReady`) (`ad69521`)
- [x] Fix `winch/{requestId}/receipt` crash (`TripReceiptViewModel` supports `shipmentId` & `requestId`, removed `"450 EGP"`) (`ad69521`)
- [x] Fix `ShipmentsViewModel` grouped status filters (`ACTIVE` / `DONE` / `CANCELLED`) + `ShipmentsFilterTest` (`ad69521`)
- [x] Fix `CancellationException` swallowing, discarded `flowOf(emptyList())`, hardcoded errors & uncancelled `retry()` jobs across `ShipmentsViewModel`, `DriverMyShipmentsViewModel`, `ShipmentDetailsViewModel` (`ad69521`)
- [x] Close/reject competing `PENDING` bids in `InMemoryShipmentDataSource.acceptBid` (`a24fc26`)
- [x] Fix `DriverDirectionsViewModel` `PICKUP_SCHEDULED` mapping alignment (`a24fc26`)
- [x] Fix `ShipmentDetailsScreen` `DriverBadgeChip.fillMaxWidth()`, localized `"Rejected"` (`bid_status_rejected`), and removed `DriverMyShipmentsScreen` duplicate `Spacer` (`91c05a3`)

### Wave 1B — P0 Real-Device Bugs & Receipt Ticket (4/4 ✅)
- [x] Enforce single accepted bid per shipment/winch & single active trip per driver (`InMemoryShipmentDataSource`, `InMemoryWinchRepository`, `ShipmentDetailsScreen`) + `DoubleBookingGuardTest` (`91c05a3`)
- [x] Redesign `TripReceiptScreen` as commission-free customer receipt ticket with copyable ID, app logo, vertical metadata stack, and PNG sharing via `FileProvider` (`48aa5e7`, `faa4334`, `0787400`)
- [x] Instant 1-character local Egyptian places autocomplete (skipped Nominatim on 1 char), `Accept-Language: ar,en`, `rememberSaveable`, `skipNextSearch()`, untracked `.claude/` (`76fa11e`, `bd67701`)
- [x] Shorten `MainActivity.kt` splash delay (`5000L` → `1500L`) with `3000ms` safety timeout & sync `BrandSplashScreen` `CYCLE_MS = 1500` (`101d024`, `957592c`)

---

## Phase 2B — Customer & Driver Refinements (Pre-Backend)
> Execute on branch **`feature/sprint-2b-customer-driver-refinements`** (cut from `63072be`). Item codes (`C#` = Customer, `D#` = Driver) map 1:1 to your requested Stage 2B edits.

### Wave 1C — Receipt, Keyboard, Validation & Quick Fixes (7/7 ✅)
- [x] **Receipt timeline connector (D8):** Replace fixed `height(40.dp)` line in `TripReceiptScreen.kt:292-297` with `IntrinsicSize.Min` + `fillMaxHeight()` so wrapped pickup/dropoff addresses stay connected (e050c71)
- [x] **Receipt real driver & plate (D6):** Inject `domain.repository.BidRepository` into `TripReceiptViewModel` to display `acceptedBid.driverName`, `driverRating`, and `driverVehiclePlate` instead of raw `assignedDriverId` (+ update `TripReceiptViewModelTest`) (e050c71)
- [x] **Global keyboard dismiss (C2):** Tap outside any text field clears focus and hides the soft keyboard across the app (`focusManager.clearFocus()`) (edc5c94)
- [x] **Create Shipment wizard fixes (C4, C5, C6, C7, C13):** Rename `"Submit shipment"` → `"Submit"` / `"إرسال"` (no clipping), change `currentStep` to `rememberSaveable`, add `BackHandler` + TopAppBar back goes to previous step, validate mandatory fields & Egyptian phone (`01[0125]\d{8}`) before advancing steps or clicking step tabs, remove coordinates below pickup/dropoff (edc5c94)
- [x] **Busy-driver custom Toast & accept error copy (D3):** Show themed Toast/Snackbar `"You currently have an ongoing shipment"` / `"لديك شحنة قيد التنفيذ حاليًا"` when a busy driver tries to bid; soften `error_accept_offer` wording for customers (`strings.xml:282`, `values-ar:280`) (edc5c94)
- [x] **Truck notification sound (C11):** Add `res/raw/notif_truck` sound asset and bind to the trip notification channel (local) (edc5c94)
- [x] **Audit polish bundle:** Fix `Theme.kt:37-61` (`LightColorScheme` missing containers causing M3 purple leaks + `LocaleHelper.isArabicLocale()`), `DriverDirectionsScreen.kt:168,313-317` (anchor recenter above sheet instead of `292.dp` + square `Modifier.size(22.dp)` spinner), `TrackingScreen.kt:91,147` (`0.5f`/`0.58f` overlap), inline Arabic strings in `DriverAvailableScreen.kt:51` & `DriverMyShipmentsScreen.kt:73`, and remove/document stale `AndroidManifest.xml:28` FCM meta-data (edc5c94)
- [x] **Unified RoutePreview:** Replace the crooked vertical dots text glyph with a real pixel-aligned vertical connector line (`IntrinsicSize.Min`, 34.dp start rail, 34.dp `RoundedCornerShape(10.dp)` Place badge, 2.dp connector, 12.dp gap, 14.dp bottom padding) with Cargo petrol-teal defaults; all Winch route blocks reuse the preview with tertiary containers (`SharedComponents.kt`) (f60c978)
- [x] **Vertical Winch timeline & matching Cargo rail:** Replace the horizontal `WinchMilestoneStrip` with a vertical stacked timeline inside a bordered 20.dp Surface card (30.dp node rail, 24.dp nodes, 2.5.dp connectors, muted nodes + red Cancelled banner when CANCELLED) and align the Cargo timeline to the same 30.dp rail (`WinchScreens.kt`, `TrackingScreen.kt`) (f60c978)
- [x] **Cancelled offer/tracking guards:** Hide Live Tracking for `CANCELLED`/`COMPLETED`/`FAILED`/`DISPUTED`; `BidCard`/`WinchBidRow` gain `parentCancelled` and show a red Cancelled pill while hiding Accept/Reject; add the closed-bidding info banner and a Call button only when a valid driver phone exists (`ShipmentDetailsScreen.kt`, `TrackingScreen.kt`) (f60c978)
- [x] **Driver My Trips overhaul:** Read real session profile (name, role, rating, trips, badge, plate), compute Today/This Week earnings from completed trips via `updatedAtEpochMs`, single LazyColumn with active-first ordering and stable `cargo-${id}`/`winch-${id}` keys, completed Winch View Receipt, no Continue trip on terminal trips (`DriverMyShipmentsScreen.kt`, `DriverMyShipmentsViewModel.kt`) (f60c978)
- [x] **Winch receipt driver details:** `TripReceiptUiState.acceptedWinchBid` renders the Winch driver name, `%.1f` rating, and plate from `acceptedWinchBid` (or Cargo `acceptedBid`); never raw `assignedDriverId` (`TripReceiptViewModel.kt`, `TripReceiptScreen.kt`) (f60c978)
- [x] **Busy-Winch guard:** `InMemoryWinchRepository.placeBid()` rejects with `IllegalStateException` when the driver already has a Winch request in `ACCEPTED`/`IN_TRANSIT`/`RESCUED` (`InMemoryWinchRepository.kt`) + `DoubleBookingGuardTest` (f60c978)
- [x] **Local notif_truck.mp3 event notifications & Winch deep-link:** `TripNotificationHelper.postEvent` (channel `trip_updates_v3`, `R.raw.notif_truck`), domain `TripEventNotifier` + fail-safe `LocalTripEventNotifier`, notifications from all 9 VMs, Winch notification taps deep-link to `winch/$requestId/tracking` (`TripNotificationHelper.kt`, `TripEventNotifier.kt`, `DataModule.kt`, `MainActivity.kt`, `CustomerNavHost.kt`, `*ViewModels`) (f60c978)
- [x] **Scoped inline string cleanup:** Moved the 7 inline pairs (Demo Customer, Winch Driver, Cargo Driver, Customer, Vehicle:, Quick dispatch shipment, Ready) into `values/strings.xml` and `values-ar/strings.xml`; EN/AR parity 421/421, 0 missing, 0 duplicates (`AccountScreen.kt`, `CustomerHomeScreen.kt`, `strings.xml`, `values-ar/strings.xml`) (f60c978)

### Wave 1D — Maps, GPS & Strict Winch Routing (0/4)
- [ ] **Location Picker GPS + Reverse Geocode (C1, C8):** Add GPS current-location icon button (`GeocodingService.currentLocation()`), reverse-geocode map pin tap directly into the search field, broaden Egyptian address recognition, and make `CreateShipmentScreen` pickup/dropoff read-only fields populated from the picker
- [ ] **Driver live GPS truck pin (D4):** Locate icon on `DriverDirectionsScreen` updates the osmdroid truck marker to the driver's live GPS location
- [ ] **Google Maps handoff (D10):** `Start navigation` notifies customer AND launches Google Maps turn-by-turn (`google.navigation:q=lat,lng` + browser fallback); `Start transit` adds `"Open directions in Google Maps"` for dropoff
- [ ] **Strict Winch-only routing (D2, D12):** Remove hardcoded `45000 EGP` auto-accept (`WinchViewModels.kt:83,87`), persist `declineRequest` (`InMemoryWinchRepository.kt:42`), add `includeWinch` to `VehicleTypePicker.kt:163` (`true` on driver signup, `false` on Cargo create), map `VehicleType.WINCH` → `ic_vehicle_winch` (`VehicleIconMapper.kt:9`), add custom EGP bid dialog (`> 0`) + customer cancel in `PENDING_BIDS`/`ACCEPTED`, and isolate feeds (**Winch drivers see ONLY winch requests; Cargo drivers see ONLY cargo shipments**)

### Wave 1E — Drawers, Archive, Editable Accounts & Trip Details (0/7)
- [ ] **Customer Navigation Drawer & Archive (C9, C10, C12, C16):** Retire `CustomerHomeScreen`, remove bottom bar & top status filter tabs (`All/Active/Done/Closed`); `My Shipments` becomes the start screen with standalone amber `ic_winch_topbar` button in TopAppBar. Drawer contains: **Account**, **Previous Shipments / Archive** (completed shipments move automatically with date, driver name/plate, **Rebook with same driver** pre-filling `CreateShipmentScreen`), **Theme** (`System`/`Light`/`Dark` persisted in DataStore), **Language** (EN/AR)
- [ ] **Driver Navigation Drawer & Previous Trips (D1, D9):** `My Trips` becomes the single main screen (remove bottom bar). Drawer contains: **Account**, **Previous Trips / Archive** (customer avatar/name + trip date), **Theme**, **Language**
- [ ] **Editable Account Screen (D7):** Allow both Customer and Driver to edit name, phone, and profile picture (Android Photo Picker)
- [ ] **Driver visibility of shipment details (C1, C3):** Display **receiver name & phone** plus **`Need help loading` / `Need help unloading`** flags on `ShipmentDetailsScreen`
- [ ] **Accepted-bid expand animation (C15):** Animate expanding the accepted bid card to display driver photo + Uber-style floating plate pill
- [ ] **Auto-generated unique UUIDs (D5):** Generate `UUID.randomUUID().toString()` for every newly created customer and driver profile
- [ ] **Clean start state (C14):** Remove or disable seeded demo shipment (`assigned-shipment-1`) and mock offer received

### Wave 1F — Two-Way Mandatory Ratings (0/2)
- [ ] **Hide Tracking & trigger rating dialog (C19, C21):** Hide Live Tracking once `status == COMPLETED`; move rating into a dialog box for **both** Customer→Driver and Driver→Customer after trip completion, blocking next app launch until any unrated completed trip is rated
- [ ] **Real average rating & trip count (D11):** Compute driver/customer average rating and completed trip count dynamically from stored ratings instead of hardcoded values (`4.9f` / `124`)

### Backend Readiness & Product Rules (2/11)
- [x] Grouped status categories/filters (`ad69521`, `ShipmentsFilterTest`)
- [x] Single-driver acceptance closing competing bids (`91c05a3`, `DoubleBookingGuardTest`)
- [ ] Specify driver eligibility UX: pending KYC/subscription drivers browse-only until approved — *You + Claude*
- [ ] Define delivery confirmation, POD requirements, and who may complete a trip — *You*
- [ ] Clarify cancellation, no-show, payment, rating & account-deletion policies — *You*
- [ ] Complete end-to-end Winch tracking contract (`ACCEPTED` → `IN_TRANSIT` → `COMPLETED` + `CANCELLED`)
- [ ] Label demo tracking as simulated and define the live-location contract
- [ ] Add pre-post shipment review step in `CreateShipmentScreen`
- [ ] Define internal-admin roles & KYC/subscription/support/audit actions — *You + Claude*
- [ ] Document backend acceptance criteria (RLS, atomic bid acceptance, status transitions, realtime, private POD, ratings, account deletion) — *Claude + Gemini*
- [ ] Smoke-test complete demo journey on device (post → bid → accept → track → complete → rate) — *You*

> **Exit Gate:** Finish Waves 1C–1F + human-owned product rules before starting Phase 3 backend integration. Cross-device push notifications (**C17** bid received with inline Accept/Reject, **C18** offer accepted alert, **C20** push provider decision) stay parked until backend + push architecture is approved.

---

## Phase 2C — Brand Lock, Midnight Nile Tokens, Assets & Database Setup (1/11)
- [x] Stage static `Plus Jakarta Sans` + `IBM Plex Sans Arabic` `.ttf` files in `app/src/main/res/font/` (`d350329`)
- [ ] Lock final brand name & buy domain (~$10–$12/yr) — *You*
- [ ] Update Nominatim `User-Agent` contact email in `Geocoding.kt`
- [ ] Enforce Western digits (`0-9`) in `Formatters` and migrate `hour_*`/`minute_*`/`since_*` to `<plurals>`
- [ ] Complete **Option A — Midnight Nile** tokens + `SawtShapes` (`14.dp`), `RateDriverSheet` amber stars, `BrandSplashScreen` insets & non-looping bar *(container leaks & `LocaleHelper` handled in Wave 1C)*
- [ ] Tune offline osmdroid Dark `ColorMatrix` to `#091114` + theme-aware polylines
- [ ] Wire staged Light/Dark drawables (15 vehicle icons, `ic_nav_*`, `ic_winch_topbar`, `ic_vehicle_winch`, empty WebPs, `bg_splash_hero` `1080×2400`)
- [ ] Adaptive/tablet polish: `Modifier.widthIn(max = 600.dp)`, side-by-side `OnboardingScreen` & `TrackingScreen` when `maxWidth >= 600.dp`, multi-form-factor & AR RTL `@Preview`s
- [ ] Create Supabase dev/beta project & separate environments — *You*
- [ ] Draft & audit versioned `supabase/migrations/*.sql` (tables, PostGIS RPCs, RLS, private buckets, Realtime) — *Gemini*
- [ ] Apply & verify migrations via Supabase CLI/local workflow — *You + Claude*

---

## Phase 3 — Backend Integration & Operations Dashboard (0/10)
- [ ] Add `supabase-kt` + Ktor OkHttp deps & `di/SupabaseModule.kt`
- [ ] Gate demo vs. live implementations in `DataModule.kt` (remove stale Spring Boot / `.example` endpoints)
- [ ] Add `@SerialName` mappings on `ShipmentDto`/`BidDto` aligned to versioned Postgres schema
- [ ] Implement live shipment/bid/winch/ratings repos (`selectAsFlow` + atomic `accept_bid` RPC)
- [ ] Build account-deletion Edge Function and wire `onDeleteAccount`
- [ ] Scaffold `dashboard/` (React + TypeScript + Vite) deployed on Cloudflare Pages preview
- [ ] Minimal authorized shipment/driver lookup + audited admin actions
- [ ] Create test shipper, pending driver, and approved/subscribed driver accounts — *You*
- [ ] Live phone end-to-end test (post → bid → accept → track → complete → rate) — *You*
- [ ] Verify RLS, atomic acceptance, Realtime, role boundaries & serialization — *Gemini + Claude*

*Hard boundary: Firebase, FCM, `google-services.json`, Crashlytics, and Supabase Auth remain Excluded / TBD until approved.*

---

## Phase 4 — KYC, Subscriptions, AI Chat & Field UX (0/15)
- [ ] Finalize cancellation/no-show rules, flat monthly EGP price, and Instapay / Vodafone Cash number — *You*
- [ ] Driver KYC upload UI (compressed 200–400 KB WebP/JPEG → `kyc-docs`; browse-only while pending)
- [ ] Subscription status banner + manual Instapay / Vodafone Cash renewal UI
- [ ] Saved Addresses CRUD + Postgres geocoding cache for Cairo/New Capital districts
- [ ] Cancellation/no-show flow + POD photo upload (`pod-photos`)
- [ ] Active-trip Safety Bar (Call / WhatsApp / SOS) + upload progress/retry states
- [ ] EN/AR microcopy for KYC, renewal banner, and approved notifications — *Gemini*
- [ ] `shipment_notifications` table + `find_nearby_drivers_for_shipment` PostGIS RPC (15 km radius)
- [ ] Architecture-approved nearby-driver push notifications (covers parked **C17, C18, C20**) + battery-friendly location heartbeat
- [ ] **AI Shipment Chat Assistant (`ui/ai/AiShipmentChatScreen.kt`):** guided EN/AR Q&A → live `ShipmentDraft` review card → explicit **Edit manually** / **Submit** confirmation via **server-side proxy only** (never put LLM keys in APK)
- [ ] Dashboard: KYC review queue (private signed docs + audited approve/reject)
- [ ] Dashboard: manual subscription verification/renewal workflow
- [ ] Dashboard: shipment support, cancellation/no-show & dispute handling
- [ ] Dashboard: admin action history & basic operational counts
- [ ] 2-phone field test (KYC/POD, Safety Bar, radius alerts) — *You*

---

## Phase 5 — Hardening, QA & Soft Launch Gate (0/11)
- [ ] Flip `USE_DEMO_DATA = false` in release build; remove remaining mock strings
- [ ] Add R8/ProGuard keep rules (`kotlinx.serialization`, Ktor, `supabase-kt`, Hilt, osmdroid)
- [ ] Add `:app:lintDebug` + release build check to `.github/workflows/android-ci.yml`
- [ ] Add dashboard typecheck/lint/test/build + Supabase migration/RLS checks to CI
- [ ] Backup/restore, account-deletion & admin audit-log verification — *You + Claude*
- [ ] Privacy Policy, Terms of Service, Data Safety answers & EN/AR Play Store listing — *Gemini*
- [ ] Register Google Play Console ($25 one-time) & submit listing — *You*
- [ ] Confirm production Supabase plan, quotas, backups & inactivity behavior — *You*
- [ ] Real-device QA on 2–3 mid/low-end Android phones (EN/AR RTL, rotation, mobile data, reinstall/backup) — *You*
- [ ] Roll out Internal Testing → Closed Testing in Cairo / New Capital — *You*
- [ ] Monitor approved diagnostics, fix Closed Testing bugs, final pre-launch audit — *You + Claude + Gemini*

---

## Deferred / Untouched Items
- `DriverLocationForegroundService.kt` & `DriverLocationPublishPolicy.kt` — untouched for now.
- `app/src/main/res/fonts/` (~4.5 MB invalid resource dir), `illu_home_bridge.jpg`, `res/animator/*`, duplicate `data/repository/` interfaces, 4 empty stubs, 4 extra vehicle icons.
- Stale comment at `app/build.gradle.kts:23` ("Stage 4 Spring Boot backend").

---

## Non-Negotiable Rules
1. **Single app, dual role:** Shipper & Driver stay in one APK sharing `profiles.id` (UUID).
2. **0% commission, flat monthly subscription:** Never add prepaid wallet tables or commission lines on receipts.
3. **Single winch type:** `VehicleType.WINCH` only (`"Winch"` / `"ونش"`). Winch drivers see ONLY winch requests; Cargo drivers see ONLY cargo shipments.
4. **Demo vs. real data:** Wave 1E removes seeded demo shipments/mock offers (C14) and Wave 1F replaces placeholder ratings/trip counts with real computed values (D11).
5. **Security & privacy:** Never commit `google-services.json`, keystores, or `service_role` keys; keep `sawt_bridge_session` excluded from backups; always rethrow `CancellationException`; never swallow errors as `emptyList()`.
6. **EN/AR parity:** Every new user-facing string goes into both `values/strings.xml` and `values-ar/strings.xml` with `0.sp` letter-spacing on Arabic and Western digits (`0-9`) for prices/weights/dates.
7. **Git hygiene:** Never use `git add -A`. Keep commits small and verify `./gradlew :app:testDebugUnitTest :app:compileDebugKotlin --no-daemon` green after every wave.
8. **Backend boundary:** Firebase, FCM, `google-services.json`, Crashlytics, and Supabase Auth stay excluded until explicitly approved.