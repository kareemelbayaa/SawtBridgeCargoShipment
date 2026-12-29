# SawtBridge — Project Roadmap (Supabase Edition)

- **Product:** Single Android app (Kotlin, Jetpack Compose, Hilt) for both **Shippers** and **Drivers**, plus an internal operations dashboard — Cargo Shipments + Winch Service in Egypt (`+20`).
- **Business Model:** Flat monthly driver subscription (**0% commission**, no prepaid wallet).
- **Backend:** PostgreSQL + PostGIS schema/RLS/subscription design; Supabase, Realtime, Storage, Edge Functions, and separate hosting options remain under architecture review.
  - *Pivot note:* Moved from a planned separate Spring Boot 3 repo to Supabase for faster solo development and lower soft-launch cost. Standard Postgres schema keeps future migration open.
- **Package ID:** `com.tajalhowah.myapplication` *(unchanged for now).*
- **Working slogan:** EN: `Ship smarter. Arrive faster.` | AR: `اشحن أذكى. اوصل أسرع.`
- **Latest verified commit:** `91c05a3` on `feature/sprint-2a-workflow-completion`; Gradle `:app:compileDebugKotlin :app:testDebugUnitTest` passing 58/58.
- **Active Sprint:** `Sprint 2A Completed — Transitioning to Sprint 2B / 2C`

---

## Verified Commits

| Commit | Summary |
| --- | --- |
| `0787400` | Sprint 2A audit fixes & winch flow hardening |
| `faa4334` | Midnight Nile design system tokens & theme cleanup |
| `48aa5e7` | Navigation simplify & archive integration |
| `bd67701` | Localization & Arabic font typography polish |
| `91c05a3` | Sprint 2A polish & guards: single active bid/trip enforcement in InMemoryShipmentDataSource & InMemoryWinchRepository + DoubleBookingGuardTest (58/58 tests passing), TripReceipt details & sharing, LocationPicker 1-char Egyptian autocomplete & rememberSaveable |
| `76fa11e` | Sprint 2A initial polish commit |
| `fbed126` | Verified build: Gradle `:app:compileDebugKotlin :app:testDebugUnitTest` passing 46/46 |
| `d1c54d8` | Sprint 2A hardening: excluded `sawt_bridge_session` in backup/data extraction rules, hardened `SessionStoreImpl` against plaintext fallback & JSON parse errors, and removed dead `AuthNavHost.kt` stub |
| `a13a71c` | Replaced onboarding Canvas with 5 illustration images + splash update |
| `b7855fb` | Prior verified `master` baseline |
| `f6e296e` | Initial commit (foundation + leftover `data/repository/AuthRepository.kt` duplicate scheduled for removal in Sprint 2A) |

---

## Master Progress Checklist

### Stage 0–1 — Completed Foundation (8/8 ✅)
- [x] Dual-role single-app navigation (`CustomerNavHost`, `DriverNavHost`) — *Done*
- [x] 5-screen illustrated onboarding + `DataStoreOnboardingStore` (`a13a71c`) — *Done*
- [x] EN/AR localization parity (`336 / 336` unique keys, 0 missing, 0 duplicates) — *Done*
- [x] `osmdroid` + Nominatim (`countrycodes=eg`) + Android `Geocoder` fallback (`Geocoding.kt`) — *Done*
- [x] `TrackingScreen` `"LIVE"` badge localized (`R.string.tracking_live_badge`) — *Done*
- [x] `DriverBadgeEvaluator` (`NONE`, `VERIFIED`, `CERTIFIED`) — *Done*
- [x] API scaffolding (`SawtBridgeApi.kt` 13 endpoints, `ShipmentDtos.kt`, `ShipmentMappers.kt`) + `USE_DEMO_DATA` toggle — *Done*
- [x] GitHub Actions Android CI passing (`./gradlew :app:testDebugUnitTest :app:assembleDebug --no-daemon`, JDK 17) — *Done*

### Sprint 2A — Structural Fixes & Cleanup (13/14)
> *Note: Keep intentional demo/test strings until Sprint 5.*

- [x] Exclude `sawt_bridge_session` in `res/xml/backup_rules.xml` — *Claude*
- [x] Exclude `sawt_bridge_session` in `res/xml/data_extraction_rules.xml` — *Claude*
- [x] Harden `SessionStoreImpl.kt` (remove silent plaintext fallback, stop writing `"{}"` on JSON error) — *Claude*
- [x] Fix `MainActivity.kt` (`rememberSaveable` on `showBrandSplash`, neutral loading view instead of `NavHost("login")` while `onboarding == null`)
- [x] Stop swallowing exceptions as `emptyList()` in `BidRepositoryImpl.observeBidsForShipment`; show a retryable bid-load error — *Claude*
- [x] Clean up `Geocoding.kt` (rethrow `CancellationException`, inject Hilt `OkHttpClient`, respect app locale, use async `Geocoder` on API 33+ with a legacy fallback) — *Claude*
- [x] Fix `AuthViewModel.kt` (clear vehicle fields on `onIsDriverChange(false)`, preserve session/form failures, drop unused injected use cases) — *Claude*
- [x] Add `driverId` filtering to `ShipmentRemoteDataSource.observeShipments(...)` and add a ratings contract under `domain/` — *Claude*
- [x] Convert `SlideToConfirmBar` (`TrackingScreen.kt`) to a real drag gesture with haptics, loading state, and assigned-driver gating — *Claude*
- [x] Update `DriverMyShipmentsScreen.kt` action label by trip status; route trip control to Tracking — *You + Claude*
- [x] Fix `RateDriverSheet.kt` (stable enum tag IDs, submit progress/error, themed star color, star `contentDescription`) — *Claude*
- [x] Unify bottom nav vector icons in `CustomerNavHost.kt` & `DriverNavHost.kt` — *Claude*
- [x] Delete approved dead/duplicate files (`ui/navigation/AuthNavHost.kt`) — *Claude*
- [ ] Review Sprint 2A diff/PR & smoke-test rotation, EN/AR toggle, and onboarding on device — *Gemini + You*

#### P0 Audit Fixes (Wave 1)
- [x] Fix Driver notification cold-start infinite splash deadlock (`MainActivity.kt` `initialDestinationDataReady`) — *Done (working tree, 49/49 tests passing)*
- [x] Fix `winch/{requestId}/receipt` crash (`TripReceiptViewModel` must support both `shipmentId` and `requestId`, remove hardcoded `"450 EGP"`) — *Done (working tree, `TripReceiptViewModelTest`, 49/49 tests passing)*
- [x] Fix `ShipmentsViewModel` grouped status filters (`ACTIVE` / `DONE` / `CANCELLED` instead of exact equality) — *Done (working tree, `ShipmentsFilterTest`, 54/54 tests passing)*
- [x] Fix `CancellationException` swallowing, discarded `flowOf(emptyList())` in `.catch`, hardcoded error strings, and uncancelled `retry()` jobs in `ShipmentsViewModel`, `DriverMyShipmentsViewModel`, and `ShipmentDetailsViewModel` — *Done (working tree)*
- [x] Close/reject competing `PENDING` bids in `InMemoryShipmentDataSource.acceptBid`
- [x] Fix `DriverDirectionsViewModel` `PICKUP_SCHEDULED` `null` action fallback
- [x] Fix `ShipmentDetailsScreen` `CountryColumn` bid header row (`DriverBadgeChip.fillMaxWidth()`), hardcoded `"Rejected"`, and `DriverMyShipmentsScreen` double `Spacer`

- [x] Enforce single accepted bid per shipment/winch & single active trip per driver (InMemoryShipmentDataSource, InMemoryWinchRepository, ShipmentDetailsViewModel/Screen) + unit tests
- [x] Redesign TripReceiptScreen using loaded shipment/winchRequest details and add Share Receipt (Intent.ACTION_SEND text/plain) with EN/AR strings
- [x] Add instant 1-character Egyptian places autocomplete merged ahead of Nominatim/Geocoder, send Accept-Language header, fix re-search on suggestion tap, and use rememberSaveable in LocationPicker
- [x] Shorten `MainActivity.kt` splash delay from `5000L` to `1500L` with a safety timeout and sync `BrandSplashScreen` `CYCLE_MS` to `1500`

### Sprint 2B — Workflow Completion & Backend Readiness (0/14)
> Complete after Sprint 2A and before backend project/schema setup. Keep demo behavior clearly separate from production guarantees.

**Driver workflow — Android Compose/ViewModels + in-memory fixtures**
- [ ] Seed deterministic open shipments, bid scenarios, and assigned-trip data for both demo roles — *Claude*
- [ ] Specify driver eligibility UX: pending KYC/subscription drivers may browse but cannot bid until both are approved — *You + Claude*
- [ ] Complete the bid-to-assignment handoff and show newly assigned shipments in the correct driver state — *Claude*
- [ ] Implement state-specific trip actions from pickup through completion and replace the tracking screen's no-op confirmation — *Claude*
- [ ] Define delivery confirmation, proof-of-delivery requirements, and who is allowed to complete a trip — *You*
- [ ] Replace or label placeholder driver earnings, badges, and ratings; specify their authoritative data sources — *Claude*

**Shipper workflow — Android Compose/ViewModels + in-memory fixtures**
- [ ] Clarify sample defaults, validate locations/contact details, and add a pre-post shipment review — *Claude*
- [ ] Improve offer comparison and ensure the demo acceptance flow selects one driver and closes competing bids — *Claude*
- [ ] Fix status categories/filters so open, assigned, active, completed, and cancelled shipments are discoverable — *Claude*
- [ ] Make tracking copy match available data; label demo tracking as simulated and define the live-location contract — *Claude*
- [ ] Define cancellation, no-show, payment, rating, and account-deletion rules; keep unavailable actions clearly unavailable — *You*

**Operations readiness and acceptance criteria — workflow specs + database contract**
- [ ] Define internal-admin roles and the KYC, subscription, shipment-support, and audit actions needed for launch — *You + Claude*
- [ ] Document backend acceptance criteria for ownership/RLS, KYC and subscription bid gating, atomic bid acceptance, status transitions, realtime tracking, private POD, ratings, and account deletion — *Claude + Gemini*
- [ ] Demonstrate the complete demo journey: shipper posts → driver bids → shipper accepts → driver completes → shipper rates; record remaining backend-only guarantees — *You + Claude*

**Exit gate:** Complete the demo journey, resolve the listed human-owned product rules, and review the backend/admin acceptance criteria before starting Sprint 2C. Do not treat demo checks as proof of production authorization or atomicity.

#### Express Winch Workflow Completion (Mandatory Contract)
- [x] Launched ONLY from dedicated `48dp` Winch TopAppBar button in `ShipmentsScreen` (per Navigation Simplify)
- [ ] Single winch type `VehicleType.WINCH` ("Winch" / "ونش") — no sub-picker; re-enable `VehicleType.WINCH` in `VehicleTypePicker` for driver registration (`includeWinch = false` on Cargo create screen)
- [ ] Repository-level filtering (`observePendingRequestsForDriver`) so ONLY `vehicleType == VehicleType.WINCH` drivers receive winch requests
- [ ] Persisted driver decline state in `InMemoryWinchRepository`
- [ ] Custom EGP amount bid dialog (`> 0`, no hardcoded `450 EGP`) with explicit customer approval (remove auto-accept inside `placeBid`)
- [ ] Customer cancel allowed in `PENDING_BIDS` and `ACCEPTED` (confirmation dialog; blocked once `IN_TRANSIT`/`COMPLETED`)
- [ ] Live customer tracking with ONLY 3 winch statuses (`ACCEPTED -> IN_TRANSIT -> COMPLETED`) + `CANCELLED`, live map, driver controls, and real-price `TripReceiptScreen` (Western digits + Done)

#### Stage 2B — Wave 1C: Receipt, Keyboard, Validation & Quick Fixes
- [ ] Fix `TripReceiptScreen` timeline line gap between Pickup and Dropoff (`IntrinsicSize.Min` / continuous connector) so wrapped addresses stay connected (D8)
- [ ] Wire accepted bid `driverName`, `driverRating`, and `driverVehiclePlate` into `TripReceiptViewModel`/`TripReceiptScreen` (D6)
- [ ] Add global tap-outside keyboard dismiss (`focusManager.clearFocus()`) across the app (C2)
- [ ] Fix `CreateShipmentScreen`: rename `"Submit shipment"` -> `"Submit"`/`"إرسال"` (no clipping), `currentStep` -> `rememberSaveable`, `BackHandler` + TopAppBar back goes to previous step, strict step-by-step validation (valid Egyptian phone, non-empty addresses/cargo/vehicle, positive budget), and remove coordinate text under pickup/dropoff (C4, C5, C6, C7, C13)
- [ ] Show themed custom Toast/Snackbar `"You currently have an ongoing shipment"` when a busy driver bids, and soften `error_accept_offer` wording for customers (D3)
- [ ] Add custom truck notification sound in `res/raw/` bound to the trip notification channel (C11)
- [ ] Fix `Theme.kt` Light container tokens (stop M3 lavender leak) + `LocaleHelper.isArabicLocale()`, `DriverDirectionsScreen` (`292.dp` FAB offset + square `size(22.dp)` spinner), `TrackingScreen` overlap, and inline Arabic strings in `DriverAvailableScreen`/`DriverMyShipmentsScreen`

#### Stage 2B — Wave 1D: Maps, GPS & Strict Winch Routing
- [ ] `LocationPicker`: add GPS current-location icon button (`GeocodingService.currentLocation()`), reverse-geocode pin tap straight into search box, read-only address display on `CreateShipmentScreen`, and broader Egyptian address recognition (C1, C8)
- [ ] `DriverDirectionsScreen`: locate icon updates osmdroid truck marker to driver's live GPS (D4)
- [ ] Google Maps handoff: `Start navigation` notifies customer + opens Google Maps turn-by-turn; `Start transit` adds `"Open directions in Google Maps"` for dropoff (D10)
- [ ] Strict Winch routing: remove hardcoded `45000 EGP` auto-accept, persist `declineRequest`, enable `VehicleType.WINCH` at driver signup (`includeWinch`), map `ic_vehicle_winch`, and isolate feeds (Winch drivers ONLY receive winch requests; Cargo drivers ONLY receive cargo shipments) (D2, D12)

#### Stage 2B — Wave 1E: Drawers, Archive, Editable Accounts & Trip Details
- [ ] Customer Navigation Drawer (`My Shipments` start screen with amber `ic_winch_topbar`, remove Home + bottom bar + top filter tabs): Account, Archive/Previous Shipments (date, driver name/plate, **Rebook with same driver** pre-filling Create Shipment), Theme (Auto/Light/Dark), Language (C9, C10, C12, C16)
- [ ] Driver Navigation Drawer (`My Trips` main screen, remove bottom bar): Account, Previous Trips/Archive (customer image/name, trip date) (D1, D9)
- [ ] Editable `AccountScreen` for both roles: name, phone, and profile photo picker (D7)
- [ ] Driver view of `ShipmentDetailsScreen`: show receiver name/phone + `Need help loading` / `Need help unloading` flags (C1, C3)
- [ ] Accepted-bid expand animation showing driver photo + Uber-style floating plate pill (C15)
- [ ] Auto-generate unique `UUID.randomUUID()` IDs for every customer and driver profile (D5)
- [ ] Remove/disable seeded demo shipment and mock offer received (C14)

#### Stage 2B — Wave 1F: Two-Way Mandatory Ratings
- [ ] Hide Tracking button when `status == COMPLETED`; move rating into a mandatory dialog for BOTH Customer->Driver and Driver->Customer after completion (blocks next app open until unrated trip is rated) and compute real average rating + trip count from stored ratings (C19, C21, D11)

### Sprint 2C — Brand Lock, Typography & Supabase Setup (0/10)

**Brand and Android identity — Android Gradle/Kotlin/Compose**
- [ ] Lock final brand name & buy domain (~$10–$12/yr on Cloudflare Registrar) — *You*
- [ ] Keep `applicationId`, `namespace`, and Kotlin packages unchanged at `com.tajalhowah.myapplication` for now — *Claude*
- [ ] Update Nominatim `User-Agent` contact email in `Geocoding.kt` — *Claude*
- [x] Stage static `Plus Jakarta Sans` + `IBM Plex Sans Arabic` `.ttf` files in `app/src/main/res/font/` — *Done*
- [ ] Fix `Theme.kt` locale check to use `LocaleHelper.isArabicLocale()`, apply Arabic font to `BrandSplashScreen` slogan, enforce Western digits (`0-9`) in `Formatters`, and migrate `hour_*` / `minute_*` / `since_*` to Android `<plurals>` — *Claude*

#### Midnight Nile Design System & Assets (Waves 2–3)
- [ ] Apply **Option A — Midnight Nile** full Light & Dark M3 tokens (including `surfaceContainerLowest..Highest`, `secondaryContainer`/`onSecondaryContainer`, `tertiaryContainer`/`onTertiaryContainer`, `errorContainer`/`onErrorContainer`) to eliminate all default M3 purple leaks
- [ ] Standardize `RoundedCornerShape(14.dp)` buttons via `SawtShapes`, fix `DriverDirectionsScreen` oval spinner (`Modifier.size(20.dp)`), `AuthScreens`/`WinchRequestScreen` spinner tints, `RateDriverSheet` amber stars, `CreateShipmentScreen` `rememberSaveable` step, and `BrandSplashScreen` insets + non-looping progress bar
- [ ] Tune offline osmdroid Dark `ColorMatrix` to `#091114` + theme-aware route polylines
- [ ] Integrate user-supplied Light (`drawable/`) + Dark (`drawable-night/`) assets, including all 15 vehicle icons, monochrome `ic_nav_*`, `ic_winch_topbar`, `ic_vehicle_winch`, transparent empty-state WebPs, and high-res `bg_splash_hero` (`1080×2400` Light + Dark) — *Assets extracted & validated (2 duplicate JPGs removed); awaiting Compose wiring + `BrandSplashScreen` `1080×2400` curve recalibration*
- [ ] Unify `findStartDestination()` bottom-bar `popUpTo` across both NavHosts (`winch/{requestId}/receipt` Done `popUpTo` already fixed in Wave 1A-2)

#### Navigation Simplify (Home -> Drawer + Archive)
- [ ] Retire `CustomerHomeScreen` (`customer/home`) and set `customer/shipments` (active/pending only) as the Customer `startDestination` with the standalone amber `ic_winch_topbar` button in `ShipmentsScreen` TopAppBar (remove bottom NavigationBar from Customer flow) — *Claude*
- [ ] Add `ModalNavigationDrawer` (`☰` top-start button) containing: **Archive** (past/DONE/CANCELLED shipments + 1-Tap Rebook moved from Home), inline **Theme** selector (`System` / `Light` / `Dark`, persisted in DataStore), **Language**, **Account & Settings**, **AI Shipment Chat (Soon)**, **Replay Walkthrough**, and **Logout** — *Claude*
- [ ] Open `AccountScreen` from the drawer with a Back (`←`) icon (no bottom tab bar) — *Claude*

#### Adaptive & Configuration-Change Resilience (Wave 2 — `targetSdk = 37`)
- [ ] Replace `remember` with `rememberSaveable` (+ `Saver` where needed) across `CreateShipmentScreen`, `ShipmentDetailsScreen`, `RateDriverSheet`, `LocationPicker`, and `VehicleTypePicker` so rotation, fold, and EN↔AR locale switches keep user state
- [ ] Replace fixed card heights (`CustomerHomeScreen` `160dp`/`150dp`) with `heightIn(min = ...)` so Arabic `fontScale 1.3×` never clips
- [ ] Fix landscape/short-height map & sheet layout in `DriverDirectionsScreen` (anchor recenter button above sheet instead of hardcoded `bottom = 292.dp`), `TrackingScreen` (eliminate `0.5f`/`0.58f` overlap; side-by-side when `maxWidth >= 600.dp`), and `OnboardingScreen` (side-by-side when `maxWidth >= 600.dp`)
- [ ] Constrain single-column form/feed screens with `Modifier.widthIn(max = 600.dp)` centered on tablets/foldables + add multi-form-factor & AR RTL `@Preview`s (no `screenOrientation` or `configChanges` locks in Manifest)

**Backend foundation — Supabase/PostgreSQL/PostGIS**
- [ ] Create Supabase project for development/beta and configure separate environments — *You*
- [ ] Draft and audit versioned `supabase/migrations/*.sql` (tables, PostGIS RPCs/views, RLS, private buckets, Realtime) — *Gemini*
- [ ] Apply and verify migrations with Supabase CLI/local database workflow; avoid an untracked SQL-Editor-only schema — *You + Claude*

**Architecture exclusions / TBD — pending architecture decision**
- Firebase, FCM, `google-services.json`, Crashlytics, and Supabase Auth are **Excluded / TBD — Pending Architecture Decision**.
- Do not add these integrations in Sprint 2C, 3, 4, or 5; this is a hard boundary until the architecture decision is approved.
- Keep PostgreSQL + PostGIS schema/RLS/subscription design rules intact.
- Clean up the stale `app/build.gradle.kts:23` comment ("Stage 4 Spring Boot backend") later.

### Sprint 3 — Backend Integration & Dashboard Foundation (0/13)

**Android/backend integration — Kotlin + `supabase-kt`/Ktor OkHttp + Supabase**
- [ ] Add `supabase-kt` + Ktor OkHttp deps and `di/SupabaseModule.kt` — *Claude*
- [ ] Gate Auth, shipment, and bid implementations by build variant in `DataModule.kt`; remove stale Spring Boot and `.example` endpoint assumptions — *Claude*
- [ ] Add `@SerialName` mappings on `ShipmentDto` / `BidDto` and cross-check against versioned Postgres schema — *Claude + Gemini*
- Supabase Auth is **Excluded / TBD — Pending Architecture Decision**; do not implement Email/Password or Google Sign-In now.
- [ ] Build shipment/bid/ratings implementations using repository interfaces, `selectAsFlow`, and an atomic bid-acceptance contract; authentication implementation remains excluded until architecture approval — *Claude*
- [ ] Add notification/location foreground-service permissions only for approved, implemented use cases — *Claude*
- [ ] Build account-deletion Edge Function and wire `onDeleteAccount` in both NavHosts — *Claude*

**Internal dashboard foundation — React + TypeScript + Vite + Supabase JS**
- [ ] Scaffold `dashboard/` with typecheck/lint/build scripts and a Cloudflare Pages preview deployment — *Claude*
- Defer staff sign-in and Supabase Auth/RLS role setup until the architecture decision; keep PostgreSQL RLS and service-role boundaries intact.
- [ ] Add a minimal authorized shipment/driver lookup shell and record admin access/actions for audit — *Claude*

**Live integration verification — local Supabase + device tests**
- [ ] Create test shipper, pending driver, and approved/subscribed driver accounts — *You*
- [ ] Run live end-to-end trip test on phone (post → bid → accept → track → complete → rate) — *You*
- [ ] Test RLS, atomic acceptance, Realtime, dashboard role boundaries, and serialization; resolve failures — *Gemini + Claude*

### Sprint 4 — Cargo + Winch MVP, Radius Push & Field UX (0/17)

**Business decisions**
- [ ] Finalize cancellation/no-show rules, flat monthly EGP price, and Instapay / Vodafone Cash receiving number — *You*

**Android Cargo/Winch and field UX — Kotlin/Compose**
- [ ] Build Driver KYC upload UI (compressed ~200–400 KB WebP/JPEG → `kyc-docs`; browse-only while pending) — *Claude*
- [ ] Build subscription status banner + manual Instapay / Vodafone Cash renewal UI — *Claude*
- [ ] Build Winch vertical (`ServiceType.WINCH`, flatbed/wheel-lift) + fast-track "Emergency Winch" shipper flow — *Claude*
- [ ] Build Saved Addresses CRUD + Postgres geocoding cache for Cairo/New Capital districts — *Claude*
- [ ] Build cancellation/no-show flow + POD photo upload (`pod-photos`) — *Claude*
- [ ] Add active-trip Safety Bar (Call / WhatsApp / SOS), loading/retry states, and upload progress indicators — *Claude*
- [ ] Draft EN/AR microcopy for KYC, renewal banner, and architecture-approved Cargo/Winch notifications — *Gemini*

**Backend notifications and location — PostGIS and architecture-selected services**
- [ ] Add `shipment_notifications` table + `find_nearby_drivers_for_shipment` PostGIS RPC (15 km v1 radius; optional v1.1 `pg_cron` 5 → 15 → 30 km waves) — *Claude + Gemini*

#### AI Shipment Chat Assistant (Planned — Server-Side Proxy)
- [ ] UI slot: `ui/ai/AiShipmentChatScreen.kt`, reachable from `ShipmentsScreen` start view, `☰` Hamburger Drawer, and a "Prefer to chat?" banner in `CreateShipmentScreen` (manual 3-step wizard stays as fallback) — *Claude*
- [ ] Guided EN/AR Q&A collecting pickup, dropoff, cargo/weight, vehicle (single `WINCH`), and optional budget -> live `ShipmentDraft` review card -> explicit **Edit manually** or **Submit shipment** confirmation — *Claude*
- [ ] Route AI calls through a backend proxy / Edge Function (never embed LLM keys inside the Android APK) — *You + Claude*
- Firebase/FCM service-account setup and Android push integration remain **Excluded / TBD — Pending Architecture Decision**.
- [ ] Deploy an architecture-approved nearby-driver notification implementation and configure an approved shipment trigger — *Claude + You*
- [ ] Add a battery-friendly driver location heartbeat (2–5 min / >500 m while `is_available = true`) after location/push architecture is decided — *Claude*

**Operations dashboard — React/TypeScript/Vite + Supabase JS**
- [ ] Add KYC review queue with authorized private-document access and auditable approve/reject actions — *Claude*
- [ ] Add manual subscription verification/renewal workflow with server-side role checks — *Claude*
- [ ] Add shipment support lookup and authorized cancellation/no-show/dispute handling — *Claude*
- [ ] Add admin action history and basic operational counts without exposing unnecessary personal data — *Claude*

**Field verification**
- [ ] Test KYC/POD uploads, Safety Bar, and radius push notifications on 2 real phones (inside/outside radius) — *You*

### Sprint 5 — Hardening, QA & Soft Launch Gate (0/11)

**Android release and CI — Gradle, R8, GitHub Actions**
- [ ] Flip `USE_DEMO_DATA = false` in release build, remove temporary mock strings — *Claude*
- [ ] Add R8/ProGuard keep rules (`kotlinx.serialization`, Ktor, `supabase-kt`, Hilt, osmdroid) — *Claude*
- [ ] Add `:app:lintDebug` + release build check to `.github/workflows/android-ci.yml` — *Claude*

**Backend/dashboard verification — Supabase local CLI, pgTAP, React/TypeScript**
- [ ] Add dashboard typecheck/lint/test/build checks and Supabase migration/RLS tests to CI — *Claude*
- [ ] Run backup/restore and account-deletion verification; review admin access and audit logs before launch — *You + Claude*

**Policy and store readiness**
- [ ] Draft Privacy Policy, Terms of Service, Data Safety answers & EN/AR Play Store listing + assets — *Gemini*
- [ ] Register Google Play Console ($25 one-time) & submit store listing — *You*

**Production operations and release**
- [ ] Select/upgrade Supabase plan based on current production quotas, backups, inactivity behavior, and support needs — *You*
- [ ] Run real-device QA on 2–3 mid/low-end Android devices (EN/AR RTL, rotation, mobile data, push alerts, reinstall/backup) — *You*
- [ ] Roll out Internal Testing → Closed Testing with initial Cairo/New Capital shippers & drivers — *You*
- [ ] Monitor the architecture-approved diagnostics provider, fix Closed Testing bugs, and run final pre-launch audit — *You + Claude + Gemini*

---

## Deferred Items — Leave Untouched
- `DriverLocationForegroundService.kt` — untouched for now.
- `DriverLocationPublishPolicy.kt` — untouched for now.
- `app/src/main/res/fonts/` — untracked ~4.5 MB invalid resource directory; kept for now, cleanup deferred.
- `illu_home_bridge.jpg` — kept for now.
- `res/animator/*` — kept for now.
- Duplicate `data/repository/` interfaces — kept for now.
- 4 empty stubs — kept for now.
- 4 extra vehicle icons — kept for now.

## Shared Workstream & Technology Choices

- **Android:** Keep Kotlin, Jetpack Compose, Hilt, coroutines/Flow, and the existing repository/use-case boundaries. Use build variants to separate demo data from live data.
- **Backend:** Keep PostgreSQL/PostGIS relational shipment/bid design, RLS, private storage, realtime, and server-side privileged operations as hard design rules. Supabase Auth and other platform integrations remain pending architecture decisions.
- **Android/backend client:** Use `supabase-kt` + Ktor OkHttp behind repository interfaces. Keep Retrofit only if a separate REST service is deliberately retained; remove placeholder `.example` configuration when selecting the production path.
- **Operations dashboard:** Use React + TypeScript + Vite for an internal-only admin SPA with static hosting such as Cloudflare Pages. Staff authentication and RLS remain architecture-TBD; privileged actions go through checked server-side RPCs/Edge Functions. Never expose a service-role key in browser code.
- **Maps/geocoding:** Continue OpenStreetMap/Nominatim with caching, rate limiting, and required attribution. Its public endpoints are not a production SLA; evaluate paid maps only if volume/reliability requires it.
- **Push/diagnostics:** Firebase Cloud Messaging and Crashlytics are **Excluded / TBD — Pending Architecture Decision**. Shipment state remains authoritative in the selected PostgreSQL backend, not push payloads. Cross-device **bid received (with inline Accept/Reject)** and **offer accepted** push notifications (C17, C18, C20) remain parked until backend + push provider (Firebase/FCM vs. alternative) is approved.
- **Testing:** Android JUnit/Compose tests, local Supabase migrations/RLS tests (for example pgTAP), dashboard typecheck/lint/unit tests, and real-device end-to-end checks.
- **Alternatives:** Firebase push/auth/diagnostics remain excluded until architecture approval; Firestore is a weaker fit for relational bid assignment and PostGIS. A separate hosted Postgres may have a free tier, but auth, realtime, storage, and privileged functions must then be assembled and secured separately. Prefer the simplest system that satisfies current workflows.

## Low-Cost Launch Summary

| Phase | Monthly Cost | One-Time / Annual |
| --- | --- | --- |
| **Dev & Closed Beta** (Sprints 2A–4) | **$0/mo** (selected backend free tier, osmdroid/Nominatim) | ~$10–$12/yr domain |
| **Live Soft Launch** (Sprint 5+) | **$25/mo planning estimate** (Supabase Pro) + SMS OTP only when enabled | **$25** Play Console |

> Free-tier quotas, inactivity pauses, backup retention, commercial-use terms, and vendor prices change. Verify them before production; “free” is for development/closed beta and must not compromise authorization, data recovery, or operational reliability.

---

## Agent Rules

### 1. Role Split
- **Architect / Designer (Gemini/Antigravity):**
  - Designs architecture, UI/UX specs, reviews diffs/PRs, and supplies scoped execution prompts.
- **In-Repo Builder (Claude):**
  - Executes one focused prompt at a time directly in the repo and reports diffs + Gradle test output.
- **Human-only (never fake or assume done):**
  - Brand name, domain, pricing, and cancellation/no-show policy decisions.
  - Creating Supabase, Cloudflare, and Play Console accounts.
  - Managing API keys and secrets; provisioning Firebase/FCM/Crashlytics and `google-services.json` remains excluded/TBD.
  - Approving driver KYC and Instapay / Vodafone Cash subscriptions.
  - Real-device QA (2–3 Android phones) and Play Store submissions.

### 2. Code & Architecture Rules
- **2.1 Clean Architecture boundaries:**
  - Keep `domain/` pure (no `supabase-kt`, Retrofit, Android UI, or Room imports).
  - Keep `ui/` free of direct network or storage calls; go through ViewModels/UseCases.
  - Swap demo vs. live implementations only inside `di/DataModule.kt` via `BuildConfig.USE_DEMO_DATA`.
  - Keep dashboard privileged operations in verified server-side RPCs/Edge Functions; never ship `service_role` credentials to browser code.
- **2.2 CI & build hygiene:**
  - Keep `./gradlew :app:testDebugUnitTest :app:assembleDebug --no-daemon` green after every change.
  - Remove unused imports, dead parameters, and stubs touched by the task.
  - Update latest verified commit SHA in `ROADMAP.md` only after CI passes.
- **2.3 Respect intentional dev items:**
  - Leave temporary demo/test names, mock earnings, and placeholder ratings alone until Sprint 5.
  - Fix `rememberSaveable` and loading overlay state.
- **2.4 Safe, small diffs:**
  - Scope each edit strictly to the requested file(s) and sprint task.
  - Never rewrite or erase completed milestone history in `ROADMAP.md`.
  - Avoid mixing formatting sweeps with behavior changes in the same commit.

### 3. Security, Privacy & Data Rules
- **3.1 Secrets & credentials:**
  - Store `SUPABASE_URL` and `SUPABASE_ANON_KEY` in `local.properties` and GitHub Actions Secrets only.
  - Keep `google-services.json` and signing keystores untracked.
  - Never put a Supabase `service_role` key inside the Android app.
- **3.2 Session & backup safety:**
  - Exclude `sawt_bridge_session` in both `res/xml/backup_rules.xml` and `res/xml/data_extraction_rules.xml`.
  - Never silently fall back to plaintext `SharedPreferences` if Keystore fails.
  - Never silently overwrite session data with `"{}"` on JSON serialization errors.
- **3.3 Explicit error handling:**
  - Never catch or swallow `CancellationException`.
  - Never return `emptyList()` to hide network, timeout, or server errors—surface explicit error states.
  - Log or pass underlying exceptions in ViewModels instead of discarding them.
- **3.4 Supabase RLS & storage rules:**
  - Enable Row Level Security on every new table before going live.
  - Customers can read/edit only their own shipments and bids on their own shipments.
  - Drivers can read `OPEN` shipments + their assigned shipments only.
  - Give internal admins explicit, least-privilege roles and audited actions; do not grant broad access to every authenticated user.
  - Block client-side edits to `is_kyc_approved`, `rating_avg`, `completed_shipments`, `recent_cancellation_rate`, and `driver_subscriptions`.
  - Keep `kyc-docs` and `pod-photos` buckets private with folder-scoped policies.
- **3.5 Stable backend payloads:**
  - Send enum IDs/codes to Supabase (e.g., `ON_TIME`, `CAREFUL_CARGO`, `FAIR_PRICE`, `POLITE`), never localized UI text.
  - Store all money values in EGP minor units (`piasters`, integer `bigint`).

### 4. Localization & Cost Discipline
- **4.1 EN/AR parity:**
  - Add every new user-facing string to both `values/strings.xml` and `values-ar/strings.xml` in the same commit.
  - Verify 0 missing keys and 0 duplicate keys on both sides.
  - Avoid hardcoded UI strings or inline `if (LocaleHelper.isArabicLocale())` branches in ViewModels/UseCases.
- **4.2 Keep soft-launch costs minimal:**
  - Compress KYC and POD images on-device (~200–400 KB WebP/JPEG) before upload.
  - Cache repeated Cairo/New Capital geocoding lookups in Postgres to avoid Nominatim rate limits.
  - Keep Supabase Auth and all email/password or Google Sign-In integration excluded/TBD; do not integrate paid SMS OTP.
  - Use manual Instapay / Vodafone Cash subscription approvals for soft launch; do not add payment gateways early.

### 5. Business Logic Guardrails
- **5.1 Single-app dual-role model:**
  - Keep Shipper and Driver flows inside one APK sharing `profiles.id` (`auth.users.id`).
  - Do not split into separate shipper/driver apps without explicit approval.
- **5.2 Subscription & KYC gating:**
  - Enforce **0% commission** flat monthly driver subscriptions (no prepaid wallet tables or flows).
  - Allow drivers without approved KYC or active subscription to **browse** `OPEN` shipments.
  - Block placing bids in both UI and RLS until `is_kyc_approved = true` and `has_active_subscription(driver_id)` is true.
- **5.3 Workflow & verification discipline:**
  - Confirm `DriverNavHost` tracking navigation rules with the user before changing driver trip flows.
  - Use `accept_bid(...)` atomic RPC when assigning drivers so double-booking cannot happen.
  - Never mark a bug fixed, test passing, or feature complete without a real Gradle/CI result or user confirmation on device.
