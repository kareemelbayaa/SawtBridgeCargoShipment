# SawtBridge — Master Roadmap

- **Product:** Single Android app (Kotlin, Jetpack Compose, Hilt) for both **Shippers (Customers)** and **Drivers**, plus an internal operations dashboard — Cargo Shipments + Express Winch in Egypt (`+20`).
- **Business Model:** Flat monthly driver subscription (**0% commission**, no prepaid wallet).
- **Vehicle Rule:** Single winch type only: `VehicleType.WINCH` (`"Winch"` / `"ونش"`). No flatbed/wheel-lift sub-picker.
- **Package ID:** `com.tajalhowah.myapplication` *(unchanged for now)*.
- **Working Slogan:** EN: `Ship smarter. Arrive faster.` | AR: `اشحن أذكى. اوصل أسرع.`
- **Backend Direction:** PostgreSQL + PostGIS (RLS, private storage, Realtime, Edge Functions / server-side RPCs). **Firebase, FCM, `google-services.json`, Crashlytics, and Supabase Auth remain Excluded / TBD — Pending Architecture Decision.**
- **Latest verified commit:** `014b805` on `fix/sprint-2b-bug-bash-stable`; Gradle `:app:testDebugUnitTest :app:compileDebugKotlin` passing 93/93.
- **Active Sprint:** `Sprint 2B — Customer & Driver Refinements & Bug Bash (Stable Complete)`
- **Active Phase:** `Phase 2B — Bug Bash Stable Complete`

---

## Verified Commit History

| Commit | Real Verified Summary |
| --- | --- |
| `014b805` | fix: resolve 15 core bugs across profiles, tracking, winch offers, earnings, and trip guards (93/93 tests passing) |
| `f0cef52` | docs: mark Phase 2B / Wave 1C-2 Express Winch & offer dialogs complete in ROADMAP.md |
| `56278c4` | fix: align Winch timeline connectors and wire global CargoOfferDialog popup |
| `41ab716` | feat: amber Express Winch UX overhaul, unified feed cards, rich bids & decline confirmation |
| `47b71db` | feat: add standalone WinchOfferDialog and CargoOfferDialog components |
| `50c0a34` | fix: redesign Winch offer dialog, move route simulation to repository, fix tracking map overlap & panning |
| `1c1087f` | fix: Winch timeline connectors and active trip indicators |
| `1ce7a06` | fix: handle Winch receipt fallback and cancel states |
| `0bd9bd7` | feat: implement Winch bidirectional bidding and live dispatch |
| `b7a4a89` | feat: add initial Express Winch domain models and repositories |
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
| **Phase 2B — Bug Bash Stable** | Profiles, Earnings, Winch Offers, Receipts, Splash & Guards (15/15) | **15/15 ✅ Complete (93/93 tests)** |
| **Phase 2B — Wave 1D** | Maps, GPS, Google Maps Handoff & Strict Winch Routing | **0/4** |
| **Phase 2B — Wave 1E** | Drawers, Archive, Editable Accounts & Trip Details | **0/7** |
| **Phase 2B — Wave 1F** | Two-Way Mandatory Ratings & Real Averages | **0/2** |
| **Phase 2B — Specs** | Backend Readiness & Product Rules (2/11 done in code) | **2/11** |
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
> Execute on branch **`fix/sprint-2b-bug-bash-stable`**. Item codes map 1:1 to resolved bug bash fixes.

### Wave 1C — Receipt, Keyboard, Validation & Quick Fixes (7/7 ✅)
- [x] **Receipt timeline connector (D8):** Replace fixed `height(40.dp)` line in `TripReceiptScreen.kt:292-297` with `IntrinsicSize.Min` + `fillMaxHeight()` so wrapped pickup/dropoff addresses stay connected (e050c71)
- [x] **Receipt real driver & plate (D6):** Inject `domain.repository.BidRepository` into `TripReceiptViewModel` to display `acceptedBid.driverName`, `driverRating`, and `driverVehiclePlate` instead of raw `assignedDriverId` (+ update `TripReceiptViewModelTest`) (e050c71)
- [x] **Global keyboard dismiss (C2):** Tap outside any text field clears focus and hides the soft keyboard across the app (`focusManager.clearFocus()`) (edc5c94)
- [x] **Create Shipment wizard fixes (C4, C5, C6, C7, C13):** Rename `"Submit shipment"` → `"Submit"` / `"إرسال"` (no clipping), change `currentStep` to `rememberSaveable`, add `BackHandler` + TopAppBar back goes to previous step, validate mandatory fields & Egyptian phone (`01[0125]\d{8}`) before advancing steps or clicking step tabs, remove coordinates below pickup/dropoff (edc5c94)
- [x] **Busy-driver custom Toast & accept error copy (D3):** Show themed Toast/Snackbar `"You currently have an ongoing shipment"` / `"لديك شحنة قيد التنفيذ حاليًا"` when a busy driver tries to bid; soften `error_accept_offer` wording for customers (`strings.xml:282`, `values-ar:280`) (edc5c94)
- [x] **Truck notification sound (C11):** Add `res/raw/notif_truck` sound asset and bind to the trip notification channel (local) (edc5c94)
- [x] **Audit polish bundle:** Fix `Theme.kt:37-61` (`LightColorScheme` missing containers causing M3 purple leaks + `LocaleHelper.isArabicLocale()`), `DriverDirectionsScreen.kt:168,313-317` (anchor recenter above sheet instead of `292.dp` + square `Modifier.size(22.dp)` spinner), `TrackingScreen.kt:91,147` (`0.5f`/`0.58f` overlap), inline Arabic strings in `DriverAvailableScreen.kt:51` & `DriverMyShipmentsScreen.kt:73`, and remove/document stale `AndroidManifest.xml:28` FCM meta-data (edc5c94)

### Wave 1E — Sprint 2B Bug Bash & Refinements Stable (15/15 ✅)
- [x] Persist driver profiles & fix `AccountScreen` for Customer / Cargo / Winch (`014b805`)
- [x] Remove hardcoded ratings, trip counts & earnings + show completed Winch trips in My Trips (`014b805`)
- [x] Seamless splash screen (`ic_splash_transparent.xml`, themes) (`014b805`)
- [x] Global `CargoOfferDialog` queue via `CustomerCargoOffersViewModel` (`014b805`)
- [x] Winch milestone strip alignment & unsafe `!!` removal (`014b805`)
- [x] Winch receipt bidding & accepted winch bid loading (`014b805`)
- [x] `TripEventNotifier` interface with unit test fake & local truck notifications (`014b805`)
- [x] Repository guards (`InMemoryShipmentDataSource.placeBid` checking all statuses, cancel/terminal status guards) (`014b805`)
- [x] Western digits (`0-9`) enforcement in `Formatters.kt` & removal of broken `Application()` calls (`014b805`)
- [x] Read-only pickup/dropoff fields in `CreateShipmentScreen` (`014b805`)
- [x] Unit tests (`CustomerCargoOffersViewModelTest`, `FormattersTest`) & EN/AR string parity (93/93 tests passing) (`014b805`)
