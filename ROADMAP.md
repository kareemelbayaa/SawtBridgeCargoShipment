# SawtBridge — Project Roadmap (Supabase Edition)

- **Product:** Single Android app (Kotlin, Jetpack Compose, Hilt) for both **Shippers** and **Drivers** — Cargo Shipments + Winch Service in Egypt (`+20`).
- **Business Model:** Flat monthly driver subscription (**0% commission**, no prepaid wallet).
- **Backend:** **Supabase** (PostgreSQL + PostGIS, Auth, Realtime, Storage, Edge Functions, RLS).
  - *Pivot note:* Moved from a planned separate Spring Boot 3 repo to Supabase for faster solo development and lower soft-launch cost. Standard Postgres schema keeps future migration open.
- **Package ID:** `com.tajalhowah.myapplication` *(rename at Brand Lock before Firebase/Play Console).*
- **Latest verified commit:** `a13a71c` on `master` (Android CI run `#13` passed in `57s`; runs `#8`–`#13` passing).
- **Active Sprint:** `Sprint 2A — Structural Fixes & Cleanup`

---

## Verified Commits

| Commit | Summary |
| --- | --- |
| `a13a71c` | Replaced onboarding Canvas with 5 illustration images + splash update (CI `#13` passed, `57s`) |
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

### Sprint 2A — Structural Fixes & Cleanup (0/14)
> *Note: Keep intentional demo/test strings and `MainActivity.kt` `5000L` splash animation delay until Sprint 5.*

- [ ] Exclude `sawt_bridge_session` in `res/xml/backup_rules.xml` — *Claude*
- [ ] Exclude `sawt_bridge_session` in `res/xml/data_extraction_rules.xml` — *Claude*
- [ ] Harden `SessionStoreImpl.kt` (remove silent plaintext fallback, stop writing `"{}"` on JSON error, separate filename/key) — *Claude*
- [ ] Fix `MainActivity.kt` (`rememberSaveable` on `showBrandSplash`, neutral loading view instead of `NavHost("login")` while `onboarding == null`) — *Claude*
- [ ] Stop swallowing exceptions as `emptyList()` in `BidRepositoryImpl.observeBidsForShipment` — *Claude*
- [ ] Clean up `Geocoding.kt` (rethrow `CancellationException`, inject Hilt `OkHttpClient`, respect app locale instead of `ar-EG` / `”， ”`, migrate deprecated `Geocoder`) — *Claude*
- [ ] Fix `AuthViewModel.kt` (line 181 override, clear vehicle fields on `onIsDriverChange(false)`, stop swallowing errors in `init`/`submit`, drop unused injected use cases) — *Claude*
- [ ] Add `driverId` filter to `ShipmentRemoteDataSource.observeShipments(...)` & add ratings interface to `domain/repository/` — *Claude*
- [ ] Convert `SlideToConfirmBar` (`TrackingScreen.kt`) to a real drag gesture with haptics, loading state, and assigned-driver gating — *Claude*
- [ ] Update `DriverMyShipmentsScreen.kt` action button label by state (`ASSIGNED` vs `IN_TRANSIT`) & confirm `onOpenTracking` rule — *You + Claude*
- [ ] Fix `RateDriverSheet.kt` (submit stable enum tag IDs, spinner/error before dismiss, theme color token, star `contentDescription`) — *Claude*
- [ ] Unify bottom nav vector icons in `CustomerNavHost.kt` & `DriverNavHost.kt` — *Claude*
- [ ] Delete approved dead/duplicate files (`.artifacts/`, `ui/navigation/AuthNavHost.kt`, `data/remote/dto/BidDtos.kt`, duplicate `data/repository/{Auth,Shipment}Repository.kt`) + clean `AuthUseCases.kt` / `ShipmentUseCases.kt` / stale `InMemoryShipmentDataSource.kt` KDoc — *You approve + Claude*
- [ ] Review Sprint 2A diff/PR & smoke-test rotation, EN/AR toggle, and onboarding on device — *Gemini + You*

### Sprint 2B — Brand Lock, Typography & Supabase Setup (0/10)
- [ ] Lock final brand name & buy domain (~$10–$12/yr on Cloudflare Registrar) — *You*
- [ ] Rename `applicationId`, `namespace`, and Kotlin packages from `com.tajalhowah.myapplication` — *Claude*
- [ ] Update Nominatim `User-Agent` contact email in `Geocoding.kt` — *Claude*
- [ ] Add static `Plus Jakarta Sans` + `IBM Plex Sans Arabic` `.ttf` files to `app/src/main/res/font/` — *You*
- [ ] Wire fonts into Compose `Typography`; enforce Western digits (`0-9`), LTR isolation for `+20`/plates, and `Formatters.money(...)` — *Claude*
- [ ] Create Supabase project (Free tier for dev/beta) — *You*
- [ ] Draft & audit `supabase/schema.sql` (tables, PostGIS RPCs, `lat`/`lng` view, RLS, private buckets, Realtime) — *Gemini*
- [ ] Run `supabase/schema.sql` in Supabase SQL Editor — *You*
- [ ] Create Firebase project (FCM + Crashlytics) using final package ID & place `google-services.json` — *You*
- [ ] Save `SUPABASE_URL` & `SUPABASE_ANON_KEY` in `local.properties` and GitHub Actions Secrets — *You*

### Sprint 3 — `supabase-kt` Integration & Live Auth (0/10)
- [ ] Add `supabase-kt` + Ktor OkHttp deps and `di/SupabaseModule.kt` — *Claude*
- [ ] Gate `AuthRepository`, `ShipmentRemoteDataSource`, and `BidRemoteDataSource` behind `BuildConfig.USE_DEMO_DATA` in `DataModule.kt` — *Claude*
- [ ] Add `@SerialName` mappings on `ShipmentDto` / `BidDto` and cross-check against Postgres view — *Claude + Gemini*
- [ ] Enable Email/Password (or Google Sign-In) in Supabase Auth for $0 beta OTP — *You*
- [ ] Build `SupabaseAuthRepository`, `SupabaseShipmentDataSource` (`selectAsFlow`, `rpc("accept_bid")`), `SupabaseBidDataSource`, and `SupabaseRatingsRepository` — *Claude*
- [ ] Add `POST_NOTIFICATIONS` + `FOREGROUND_SERVICE` / `FOREGROUND_SERVICE_LOCATION` permissions to `AndroidManifest.xml` — *Claude*
- [ ] Build account-deletion Edge Function & wire `onDeleteAccount` in both NavHosts — *Claude*
- [ ] Create 1 test shipper + 1 test driver (approve KYC + 30-day subscription in Table Editor) — *You*
- [ ] Run end-to-end live trip test on phone (post → bid → accept → track → complete → rate) — *You*
- [ ] Debug any RLS, Realtime, or serialization errors — *Gemini*

### Sprint 4 — Cargo + Winch MVP, Radius Push & Field UX (0/13)
- [ ] Finalize cancellation/no-show rules, flat monthly EGP price, and Instapay / Vodafone Cash receiving number — *You*
- [ ] Build Driver KYC upload UI (compressed ~200–400 KB WebP/JPEG → `kyc-docs`; browse-only while pending) — *Claude*
- [ ] Build subscription status banner + manual Instapay / Vodafone Cash renewal UI — *Claude*
- [ ] Build Winch vertical (`ServiceType.WINCH`, flatbed/wheel-lift) + fast-track "Emergency Winch" shipper flow — *Claude*
- [ ] Build Saved Addresses CRUD + Postgres geocoding cache for Cairo/New Capital districts — *Claude*
- [ ] Build cancellation/no-show flow + POD photo upload (`pod-photos`) — *Claude*
- [ ] Add active-trip Safety Bar (Call / WhatsApp / SOS), loading/retry states, and upload progress indicators — *Claude*
- [ ] Draft EN/AR microcopy for KYC, renewal banner, and Cargo/Winch push alerts — *Gemini*
- [ ] Add `shipment_notifications` table + `find_nearby_drivers_for_shipment` PostGIS RPC (15 km v1 radius; optional v1.1 `pg_cron` 5 → 15 → 30 km waves) — *Claude + Gemini*
- [ ] Add Firebase service-account JSON & `WEBHOOK_SECRET` to Supabase Secrets — *You*
- [ ] Deploy `notify-nearby-drivers` Edge Function + configure `INSERT` webhook on `public.shipments` (`status = 'OPEN'`) — *Claude + You*
- [ ] Add Android `FirebaseMessagingService` (token sync, Cargo/Winch channels, deep-link) + battery-friendly driver location heartbeat (2–5 min / >500 m while `is_available = true`) — *Claude*
- [ ] Test KYC/POD uploads, Safety Bar, and radius push notifications on 2 real phones (inside/outside radius) — *You*

### Sprint 5 — Hardening, QA & Soft Launch Gate (0/9)
- [ ] Flip `USE_DEMO_DATA = false` in release build, remove temporary mock strings, shorten `MainActivity.kt` `5000L` splash delay — *Claude*
- [ ] Add R8/ProGuard keep rules (`kotlinx.serialization`, Ktor, `supabase-kt`, Hilt, osmdroid) — *Claude*
- [ ] Add `:app:lintDebug` + release build check to `.github/workflows/android-ci.yml` — *Claude*
- [ ] Draft Privacy Policy, Terms of Service, Data Safety answers & EN/AR Play Store listing + assets — *Gemini*
- [ ] Upgrade Supabase to Pro ($25/mo) before real users join (removes 7-day pause, adds daily backups) — *You*
- [ ] Register Google Play Console ($25 one-time) & submit store listing — *You*
- [ ] Run real-device QA on 2–3 mid/low-end Android devices (EN/AR RTL, rotation, mobile data, push alerts, reinstall/backup) — *You*
- [ ] Roll out Internal Testing → Closed Testing with initial Cairo/New Capital shippers & drivers — *You*
- [ ] Monitor Firebase Crashlytics, fix Closed Testing bugs, and run final pre-launch audit — *You + Claude + Gemini*

---

## Low-Cost Launch Summary

| Phase | Monthly Cost | One-Time / Annual |
| --- | --- | --- |
| **Dev & Closed Beta** (Sprints 2A–4) | **$0/mo** (Supabase Free, osmdroid/Nominatim, Firebase Free, email/Google beta auth) | ~$10–$12/yr domain |
| **Live Soft Launch** (Sprint 5+) | **$25/mo** (Supabase Pro) + SMS OTP only when enabled | **$25** Play Console |

---

## Agent Rules (Claude & Gemini)

### 1. Role Split
- **1.1 Claude (in-repo builder):**
  - Edit Kotlin, Compose, Hilt, Gradle, SQL files, Edge Functions, and CI YAML directly in the repo.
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
