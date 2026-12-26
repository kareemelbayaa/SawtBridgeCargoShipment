# SawtBridge — Project Roadmap (Supabase Edition)

- **Product:** Single Android app (Kotlin, Jetpack Compose, Hilt) for both **Shippers** and **Drivers**, plus an internal operations dashboard — Cargo Shipments + Winch Service in Egypt (`+20`).
- **Business Model:** Flat monthly driver subscription (**0% commission**, no prepaid wallet).
- **Backend:** **Supabase** (PostgreSQL + PostGIS, Auth, Realtime, Storage, Edge Functions, RLS).
  - *Pivot note:* Moved from a planned separate Spring Boot 3 repo to Supabase for faster solo development and lower soft-launch cost. Standard Postgres schema keeps future migration open.
- **Package ID:** `com.tajalhowah.myapplication` *(rename at Brand Lock before Firebase/Play Console).*
- **Working slogan:** EN: `Ship smarter. Arrive faster.` | AR: `اشحن أذكى. اوصل أسرع.`
- **Latest verified commit:** `d1c54d8` on `master` (Sprint 2A hardening completed successfully).
- **Active Sprint:** `Sprint 2A — Structural Fixes & Cleanup`

---

## Verified Commits

| Commit | Summary |
| --- | --- |
| `d1c54d8` | Sprint 2A hardening: excluded `sawt_bridge_session` in backup/data extraction rules, hardened `SessionStoreImpl` against plaintext fallback & JSON parse errors, and removed dead `AuthNavHost.kt` stub |
| `a13a71c` | Replaced onboarding Canvas with 5 illustration images + splash update |
| `b7855fb` | Prior verified `master` baseline |
| `f6e296e` | Initial commit (foundation + leftover `data/repository/AuthRepository.kt` duplicate scheduled for removal in Sprint 2A) |

---

## Master Progress Checklist

### Stage 0–1 — Completed Foundation (8/8 ✅)
- [x] Dual-role single-app navigation (`CustomerNavHost`, `DriverNavHost`) — *Done*
- [x] 5-screen illustrated onboarding + `DataStoreOnboardingStore` (`a13a71c`) — *Done*
- [x] EN/AR localization parity (`268 / 268` unique keys, 0 missing, 0 duplicates) — *Done*
- [x] `osmdroid` + Nominatim (`countrycodes=eg`) + Android `Geocoder` fallback (`Geocoding.kt`) — *Done*
- [x] `TrackingScreen` `"LIVE"` badge localized (`R.string.tracking_live_badge`) — *Done*
- [x] `DriverBadgeEvaluator` (`NONE`, `VERIFIED`, `CERTIFIED`) — *Done*
- [x] API scaffolding (`SawtBridgeApi.kt` 13 endpoints, `ShipmentDtos.kt`, `ShipmentMappers.kt`) + `USE_DEMO_DATA` toggle — *Done*
- [x] GitHub Actions Android CI passing (`./gradlew :app:testDebugUnitTest :app:assembleDebug --no-daemon`, JDK 17) — *Done*

### Sprint 2A — Structural Fixes & Cleanup (13/14)
> *Note: Keep intentional demo/test strings and `MainActivity.kt` `5000L` splash animation delay until Sprint 5.*

- [x] Exclude `sawt_bridge_session` in `res/xml/backup_rules.xml` — *Claude*
- [x] Exclude `sawt_bridge_session` in `res/xml/data_extraction_rules.xml` — *Claude*
- [x] Harden `SessionStoreImpl.kt` (remove silent plaintext fallback, stop writing `"{}"` on JSON error) — *Claude*
- [x] Fix `MainActivity.kt` (`rememberSaveable` on `showBrandSplash`, neutral loading view instead of `NavHost("login")` while `onboarding == null`) — *Claude*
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

### Sprint 2C — Brand Lock, Typography & Supabase Setup (0/10)

**Brand and Android identity — Android Gradle/Kotlin/Compose**
- [ ] Lock final brand name & buy domain (~$10–$12/yr on Cloudflare Registrar) — *You*
- [ ] Rename `applicationId`, `namespace`, and Kotlin packages from `com.tajalhowah.myapplication` — *Claude*
- [ ] Update Nominatim `User-Agent` contact email in `Geocoding.kt` — *Claude*
- [ ] Add static `Plus Jakarta Sans` + `IBM Plex Sans Arabic` `.ttf` files to `app/src/main/res/font/` — *You*
- [ ] Wire fonts into Compose `Typography`; enforce Western digits (`0-9`), LTR isolation for `+20`/plates, and `Formatters.money(...)` — *Claude*

**Backend foundation — Supabase/PostgreSQL/PostGIS**
- [ ] Create Supabase project for development/beta and configure separate environments — *You*
- [ ] Draft and audit versioned `supabase/migrations/*.sql` (tables, PostGIS RPCs/views, RLS, private buckets, Realtime) — *Gemini*
- [ ] Apply and verify migrations with Supabase CLI/local database workflow; avoid an untracked SQL-Editor-only schema — *You + Claude*

**Firebase and secrets — FCM/Crashlytics + CI secrets**
- [ ] Create Firebase project (FCM + Crashlytics) using final package ID and place `google-services.json` — *You*
- [ ] Save `SUPABASE_URL` & public `SUPABASE_ANON_KEY` in local/CI configuration; keep privileged keys server-side — *You*

### Sprint 3 — Supabase Integration, Live Auth & Dashboard Foundation (0/13)

**Android/backend integration — Kotlin + `supabase-kt`/Ktor OkHttp + Supabase**
- [ ] Add `supabase-kt` + Ktor OkHttp deps and `di/SupabaseModule.kt` — *Claude*
- [ ] Gate Auth, shipment, and bid implementations by build variant in `DataModule.kt`; remove stale Spring Boot and `.example` endpoint assumptions — *Claude*
- [ ] Add `@SerialName` mappings on `ShipmentDto` / `BidDto` and cross-check against versioned Postgres schema — *Claude + Gemini*
- [ ] Enable Email/Password or Google Sign-In in Supabase Auth for beta; defer paid SMS OTP until approved — *You*
- [ ] Build Supabase auth/shipment/bid/ratings implementations using repository interfaces, `selectAsFlow`, and atomic `rpc("accept_bid")` — *Claude*
- [ ] Add notification/location foreground-service permissions only for approved, implemented use cases — *Claude*
- [ ] Build account-deletion Edge Function and wire `onDeleteAccount` in both NavHosts — *Claude*

**Internal dashboard foundation — React + TypeScript + Vite + Supabase JS**
- [ ] Scaffold `dashboard/` with typecheck/lint/build scripts and a Cloudflare Pages preview deployment — *Claude*
- [ ] Add staff sign-in and least-privilege admin roles using Supabase Auth/RLS; keep service-role credentials out of browser code — *Claude + Gemini*
- [ ] Add a minimal authorized shipment/driver lookup shell and record admin access/actions for audit — *Claude*

**Live integration verification — local Supabase + device tests**
- [ ] Create test shipper, pending driver, and approved/subscribed driver accounts — *You*
- [ ] Run live end-to-end trip test on phone (post → bid → accept → track → complete → rate) — *You*
- [ ] Test RLS, atomic acceptance, Realtime, dashboard role boundaries, and serialization; resolve failures — *Gemini + Claude*

### Sprint 4 — Cargo + Winch MVP, Radius Push & Field UX (0/17)

**Business decisions**
- [ ] Finalize cancellation/no-show rules, flat monthly EGP price, and Instapay / Vodafone Cash receiving number — *You*

**Android Cargo/Winch and field UX — Kotlin/Compose, Supabase Storage, FCM**
- [ ] Build Driver KYC upload UI (compressed ~200–400 KB WebP/JPEG → `kyc-docs`; browse-only while pending) — *Claude*
- [ ] Build subscription status banner + manual Instapay / Vodafone Cash renewal UI — *Claude*
- [ ] Build Winch vertical (`ServiceType.WINCH`, flatbed/wheel-lift) + fast-track "Emergency Winch" shipper flow — *Claude*
- [ ] Build Saved Addresses CRUD + Postgres geocoding cache for Cairo/New Capital districts — *Claude*
- [ ] Build cancellation/no-show flow + POD photo upload (`pod-photos`) — *Claude*
- [ ] Add active-trip Safety Bar (Call / WhatsApp / SOS), loading/retry states, and upload progress indicators — *Claude*
- [ ] Draft EN/AR microcopy for KYC, renewal banner, and Cargo/Winch push alerts — *Gemini*

**Backend notifications and location — PostGIS, Edge Functions, Firebase Cloud Messaging**
- [ ] Add `shipment_notifications` table + `find_nearby_drivers_for_shipment` PostGIS RPC (15 km v1 radius; optional v1.1 `pg_cron` 5 → 15 → 30 km waves) — *Claude + Gemini*
- [ ] Add Firebase service-account JSON & `WEBHOOK_SECRET` to Supabase Secrets — *You*
- [ ] Deploy `notify-nearby-drivers` Edge Function + configure `INSERT` webhook on `public.shipments` (`status = 'OPEN'`) — *Claude + You*
- [ ] Add Android `FirebaseMessagingService` (token sync, Cargo/Winch channels, deep-link) + battery-friendly driver location heartbeat (2–5 min / >500 m while `is_available = true`) — *Claude*

**Operations dashboard — React/TypeScript/Vite + Supabase JS**
- [ ] Add KYC review queue with authorized private-document access and auditable approve/reject actions — *Claude*
- [ ] Add manual subscription verification/renewal workflow with server-side role checks — *Claude*
- [ ] Add shipment support lookup and authorized cancellation/no-show/dispute handling — *Claude*
- [ ] Add admin action history and basic operational counts without exposing unnecessary personal data — *Claude*

**Field verification**
- [ ] Test KYC/POD uploads, Safety Bar, and radius push notifications on 2 real phones (inside/outside radius) — *You*

### Sprint 5 — Hardening, QA & Soft Launch Gate (0/11)

**Android release and CI — Gradle, R8, GitHub Actions**
- [ ] Flip `USE_DEMO_DATA = false` in release build, remove temporary mock strings, shorten `MainActivity.kt` `5000L` splash delay — *Claude*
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
- [ ] Monitor Firebase Crashlytics, fix Closed Testing bugs, and run final pre-launch audit — *You + Claude + Gemini*

---

## Shared Workstream & Technology Choices

- **Android:** Keep Kotlin, Jetpack Compose, Hilt, coroutines/Flow, and the existing repository/use-case boundaries. Use build variants to separate demo data from live data.
- **Backend:** Prefer Supabase PostgreSQL/PostGIS, Auth, RLS, Storage, Realtime, and Edge Functions for the relational shipment/bid model and geospatial search. Use versioned migrations and local Supabase CLI workflows.
- **Android/backend client:** Use `supabase-kt` + Ktor OkHttp behind repository interfaces. Keep Retrofit only if a separate REST service is deliberately retained; remove placeholder `.example` configuration when selecting the production path.
- **Operations dashboard:** Use React + TypeScript + Vite + Supabase JS for an internal-only admin SPA, with static hosting such as Cloudflare Pages. Use Supabase Auth/RLS for staff access; privileged actions go through checked RPCs/Edge Functions. Never expose a service-role key in browser code.
- **Maps/geocoding:** Continue OpenStreetMap/Nominatim with caching, rate limiting, and required attribution. Its public endpoints are not a production SLA; evaluate paid maps only if volume/reliability requires it.
- **Push/diagnostics:** Firebase Cloud Messaging and Crashlytics are suitable low-cost candidates; shipment state remains authoritative in Supabase, not push payloads.
- **Testing:** Android JUnit/Compose tests, local Supabase migrations/RLS tests (for example pgTAP), dashboard typecheck/lint/unit tests, and real-device end-to-end checks.
- **Alternatives:** Firebase can cover push/auth/diagnostics but Firestore is a weaker fit for relational bid assignment and PostGIS. A separate hosted Postgres may have a free tier, but auth, realtime, storage, and privileged functions must then be assembled and secured separately. Prefer the simplest system that satisfies current workflows.

## Low-Cost Launch Summary

| Phase | Monthly Cost | One-Time / Annual |
| --- | --- | --- |
| **Dev & Closed Beta** (Sprints 2A–4) | **$0/mo** (Supabase Free, osmdroid/Nominatim, Firebase Free, email/Google beta auth) | ~$10–$12/yr domain |
| **Live Soft Launch** (Sprint 5+) | **$25/mo planning estimate** (Supabase Pro) + SMS OTP only when enabled | **$25** Play Console |

> Free-tier quotas, inactivity pauses, backup retention, commercial-use terms, and vendor prices change. Verify them before production; “free” is for development/closed beta and must not compromise authorization, data recovery, or operational reliability.

---

## Agent Rules (Claude & Gemini)

### 1. Role Split
- **1.1 Claude (in-repo builder):**
  - Edit Kotlin, Compose, Hilt, Gradle, SQL/migrations, Edge Functions, React/TypeScript dashboard files, and CI YAML directly in the repo.
  - Handle one focused task per prompt; do not bundle unrelated refactors.
  - Delete dead/duplicate files only when approved by the user or listed in the sprint.
- **1.2 Gemini (architect, reviewer & assets):**
  - Audit GitHub diffs/PRs for regressions, silent errors, and architecture drift.
  - Design and review Supabase SQL, PostGIS views, and RLS policies.
  - Cross-check DTO `@SerialName` mappings against database columns.
  - Draft EN/AR Egypt copy, Privacy Policy, Play Store Data Safety answers, and store assets.
  - Debug pasted Supabase, Gradle, or Crashlytics logs.
- **1.3 Human-only (never fake or assume done):**
  - Brand name, domain, pricing, and cancellation/no-show policy decisions.
  - Creating Supabase, Firebase, Cloudflare, and Play Console accounts.
  - Managing API keys, secrets, and `google-services.json`.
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
  - Leave the `5000L` splash animation delay in `MainActivity.kt` alone until Sprint 5 (only fix `rememberSaveable` and loading overlay state).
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
  - Use email/password or Google Sign-In during closed beta; do not integrate paid SMS OTP without explicit approval.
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
