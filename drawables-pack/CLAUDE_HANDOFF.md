# Sawt Bridge Cargo Shipment — UI/UX & Drawables Implementation Brief

You are working inside the native Android (Kotlin + Jetpack Compose) repository **`kareemelbayaa/SawtBridgeCargoShipment`** (package `com.tajalhowah.myapplication`).

Apply the UI/UX audit fixes and integrate the provided drawables from `SawtBridge-Android-Drawables-Pack.zip` (already extracted into `app/src/main/res/`). Keep all existing Hilt, Retrofit, osmdroid, and domain architecture intact.

> **Brand Slogan:** Update the app tagline across Splash, Login, and Home strings (`values/strings.xml` and `values-ar/strings.xml`) to **`Ship smarter. Arrive faster.`** (Arabic: **`اشحن أذكى. اوصل أسرع.`**).

---

## 1. Gradle & Manifest Setup

Add to `gradle/libs.versions.toml`:
```toml
splashscreen = "1.0.1"
androidx-core-splashscreen = { group = "androidx.core", name = "core-splashscreen", version.ref = "splashscreen" }
```

Add to `app/build.gradle.kts` dependencies:
```kotlin
implementation(libs.androidx.core.splashscreen)
```

In `app/src/main/AndroidManifest.xml`:
- Set `android:theme="@style/Theme.SawtBridge"` on `<application>`.
- Set `android:theme="@style/Theme.SawtBridge.Splash"` on `MainActivity`.

---

## 2. Drawables Included (28 Vector/AVD XMLs + 6 Raster Assets)

### Splash & Branding
- `res/drawable/avd_sawt_splash.xml` (+ `ic_sawt_splash_static.xml` and `res/animator/anim_*.xml`)
- `res/drawable/ic_launcher_foreground.xml` (replaces Android robot)
- `res/drawable/ic_launcher_background.xml` (replaces green grid)
- `res/drawable/ic_launcher_monochrome.xml` (Android 13+ themed icon)
- `res/mipmap-anydpi-v26/ic_launcher.xml` & `ic_launcher_round.xml`
- `res/drawable/ic_sawt_logo_mark.xml` (replaces `Text("SB")` in `AuthScreens.kt`)
- `res/drawable/ic_stat_sawt_truck.xml` (Android monochrome status-bar push notification icon)

### Navigation & Map Markers
- `res/drawable/ic_nav_home.xml` (Customer Home tab)
- `res/drawable/ic_nav_available.xml` (Driver Available tab — replaces misused Home icon)
- `res/drawable/ic_nav_shipments.xml` (My Shipments tab)
- `res/drawable/ic_pin_pickup.xml`, `ic_pin_dropoff.xml`, `ic_marker_truck.xml` (osmdroid markers)
- `res/drawable/ic_empty_cargo.xml` (replaces `ShoppingCart` in `EmptyState`)
- `res/drawable/ic_error_route.xml` (replaces `DateRange` in `ErrorState`)

### Complete `VehicleType` Icons (11/11 Enum Values)
Add `VehicleIconMapper.kt` at `app/src/main/java/com/tajalhowah/myapplication/ui/components/VehicleIconMapper.kt` and use `leadingIcon = { Icon(painterResource(type.iconRes()), contentDescription = null) }` in `CreateShipmentScreen.kt` and `RegisterScreen` (`AuthScreens.kt`):
- `app/src/main/res/drawable/ic_vehicle_pickup.xml` (Vehicle — Pickup)
- `app/src/main/res/drawable/ic_vehicle_flatbed.xml` (Vehicle — Flatbed Truck)
- `app/src/main/res/drawable/ic_vehicle_container.xml` (Vehicle — Container Truck)
- `app/src/main/res/drawable/ic_vehicle_van.xml` (Vehicle — Van)
- `app/src/main/res/drawable/ic_vehicle_box_truck.xml` (Vehicle — Box Truck)
- `app/src/main/res/drawable/ic_vehicle_heavy_truck.xml` (Vehicle — Heavy Truck)
- `app/src/main/res/drawable/ic_vehicle_trailer.xml` (Vehicle — Semi Trailer)
- `app/src/main/res/drawable/ic_vehicle_lowbed.xml` (Vehicle — Lowbed)
- `app/src/main/res/drawable/ic_vehicle_tanker.xml` (Vehicle — Tanker)
- `app/src/main/res/drawable/ic_vehicle_crane_truck.xml` (Vehicle — Crane Truck)
- `app/src/main/res/drawable/ic_vehicle_other.xml` (Vehicle — Other / Custom)

### Cargo Icons
- `res/drawable/ic_cargo_box.xml`, `ic_cargo_fragile.xml`, `ic_cargo_heavy.xml`

### Localization XML Additions (zero conflicts with existing keys)
- `res/values/strings_additions.xml` — merge into `values/strings.xml`
- `res/values-ar/strings_additions.xml` — merge into `values-ar/strings.xml`

### Brand & Store Raster Artworks (`res/drawable-nodpi/` & `store/`)
- `app/src/main/res/mipmap-xxxhdpi/ic_launcher_art.jpg` — Default Android Studio green robot launcher icon
- `app/src/main/res/drawable-nodpi/bg_splash_hero.jpg` — Plain CircularProgressIndicator in MainActivity.kt
- `app/src/main/res/drawable-nodpi/illu_home_bridge.jpg` — Generic Icons.Filled.Person inside CustomerHomeScreen card
- `app/src/main/res/drawable-nodpi/illu_empty_shipments.jpg` — Icons.Filled.ShoppingCart inside SharedComponents.kt EmptyState
- `app/src/main/res/drawable-nodpi/illu_empty_bids.jpg` — Text-only no_bids_yet state in ShipmentDetailsScreen.kt
- `store/play_feature_graphic.jpg` — Missing Google Play Store promotional banner

---

## 3. UI/UX Code Changes to Implement (24 remaining of 24)

### 1. [High] No Splash Screen — raw spinner on cold launch
- **File:** `app/src/main/java/com/tajalhowah/myapplication/MainActivity.kt` (Lines 35–39)
- **Problem:** On startup while isLoadingSession is true, the app renders an unbranded CircularProgressIndicator centered on a blank surface.
- **Required change:** Install androidx.core:core-splashscreen, add Theme.SawtBridge.Splash using avd_sawt_splash.xml, and keep the splash visible while session loads.
```kotlin
override fun onCreate(savedInstanceState: Bundle?) {
    val splash = installSplashScreen()
    splash.setKeepOnScreenCondition { authViewModel.state.value.isLoadingSession }
    enableEdgeToEdge()
    super.onCreate(savedInstanceState)
    ...
}
```

### 2. [High] Default Android Studio robot launcher icon still active
- **File:** `app/src/main/res/drawable/ic_launcher_foreground.xml` (Full file)
- **Problem:** Both ic_launcher_foreground.xml and ic_launcher_background.xml still ship with the default green grid and white Android head.
- **Required change:** Replace foreground, background, and add ic_launcher_monochrome.xml using the exported Sawt Bridge adaptive icon files.
```kotlin
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@drawable/ic_launcher_background" />
    <foreground android:drawable="@drawable/ic_launcher_foreground" />
    <monochrome android:drawable="@drawable/ic_launcher_monochrome" />
</adaptive-icon>
```

### 3. [Medium] Login screen draws literal "SB" text as the brand logo
- **File:** `app/src/main/java/com/tajalhowah/myapplication/ui/auth/AuthScreens.kt` (Line 90)
- **Problem:** LoginScreen renders Text("SB", fontWeight = FontWeight.ExtraBold) inside a plain box instead of a vector logo mark.
- **Required change:** Drop in ic_sawt_logo_mark.xml with tint = Color.Unspecified and pair it with Display/Headline styling.
```kotlin
Image(
    painter = painterResource(R.drawable.ic_sawt_logo_mark),
    contentDescription = stringResource(R.string.app_name),
    modifier = Modifier.size(64.dp),
)
```

### 4. [High] Wrong semantic icons in EmptyState & ErrorState
- **File:** `app/src/main/java/com/tajalhowah/myapplication/ui/components/SharedComponents.kt` (Lines 198 & 223)
- **Problem:** EmptyState defaults to Icons.Filled.ShoppingCart (e-commerce) and ErrorState renders Icons.Filled.DateRange (a calendar!).
- **Required change:** Swap ShoppingCart for ic_empty_cargo.xml (or illu_empty_shipments.jpg) and DateRange for ic_error_route.xml.
```kotlin
Image(
    painter = painterResource(R.drawable.ic_empty_cargo),
    contentDescription = null,
    modifier = Modifier.size(96.dp),
)
```

### 5. [High] Hardcoded Arabic & English strings break language switching
- **File:** `ui/components/SharedComponents.kt · TrackingScreen.kt · ShipmentDetailsScreen.kt · ShipmentsScreen.kt` (Multiple lines)
- **Problem:** Even though values/strings.xml and values-ar/strings.xml exist, key UI labels remain hardcoded: "الاستلام", "التسليم", "حدث خطأ", "إعادة المحاولة" (SharedComponents), "إضافة شحنة" (ShipmentsScreen), "Live Map" & "Updated ..." (TrackingScreen), and "سائق" (ShipmentDetailsScreen).
- **Required change:** Move every hardcoded label into stringResource(R.string.*) across both values/ and values-ar/.
```kotlin
// Replace hardcoded "Live Map" and "Last driver location"
InfoCard(title = stringResource(R.string.live_map_title)) { ... }
Text(stringResource(R.string.last_driver_location))
```

### 6. [High] Formatters locked to Arabic Egypt locale regardless of app language
- **File:** `app/src/main/java/com/tajalhowah/myapplication/ui/components/Formatters.kt` (Lines 10–74)
- **Problem:** dateTime(), relativeTime(), weightKg() ("كجم"), durationMinutes() ("دقيقة"/"ساعة"), and deadlineRemaining() hardcode Arabic strings instead of checking Locale.getDefault().
- **Required change:** Resolve Locale.getDefault() dynamically and pass localized unit strings via context.getString(...) or plural resources.
```kotlin
fun weightKg(kg: Double?, isArabic: Boolean = isAr()): String =
    kg?.let { "${formatDecimal(it)} ${if (isArabic) "كجم" else "kg"}" } ?: "—"
```

### 7. [High] Tracking timeline hardcodes step.labelEn — breaks Arabic UI
- **File:** `app/src/main/java/com/tajalhowah/myapplication/ui/tracking/TrackingScreen.kt` (Line 161)
- **Problem:** TimelineStep passes label = step.labelEn instead of step.label, forcing English step names ("Pending bids", "Loading", "In transit", "Delivered") even when the app language is Arabic.
- **Required change:** Change step.labelEn to step.label so it switches cleanly between Arabic and English.
```kotlin
// Line 161 — change step.labelEn to step.label
TimelineStep(
    label = step.label,
    reached = reached,
    isCurrent = isCurrent,
    isLast = index == TrackingSteps.ordered.lastIndex,
)
```

### 8. [High] Tracking map is buried & timeline dots lack connecting line/checkmarks
- **File:** `app/src/main/java/com/tajalhowah/myapplication/ui/tracking/TrackingScreen.kt` (Lines 126–210)
- **Problem:** Live Map sits inside a scrolled InfoCard below header and warning text, and TimelineStep draws disconnected plain circles with no connecting progress line, checkmark icons, or Call Driver action.
- **Required change:** Anchor TrackingMap at the top of the screen, place a clean rounded sheet below with ETA/Call Driver row, and connect vertical timeline steps with a teal progress rail + checkmark icons.
```kotlin
// Connected vertical TimelineStep rail
Row(verticalAlignment = Alignment.Top) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier.size(if (isCurrent) 22.dp else 18.dp)
                .background(if (reached) colorScheme.primary else colorScheme.surfaceVariant, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (reached && !isCurrent) Icon(Icons.Rounded.Check, null, tint = Color.White, modifier = Modifier.size(12.dp))
        }
        if (!isLast) Box(Modifier.width(2.dp).height(28.dp).background(if (reached) colorScheme.primary else colorScheme.surfaceVariant))
    }
    Spacer(Modifier.width(12.dp))
    Text(label, fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal)
}
```

### 9. [High] TrackingViewModel never catches Flow errors & ErrorState has no Retry
- **File:** `ui/tracking/TrackingViewModel.kt · ui/tracking/TrackingScreen.kt` (TrackingViewModel lines 13, 35–47 · Screen line 69)
- **Problem:** TrackingViewModel imports kotlinx.coroutines.flow.catch on line 13 but never calls .catch { ... } on trackShipment(shipmentId), and TrackingScreen renders ErrorState without onRetry.
- **Required change:** Attach .catch { ... } to emit a localized error state, expose a retry() trigger in TrackingViewModel, and pass onRetry = viewModel::retry to ErrorState.
```kotlin
fun observeTracking() {
    viewModelScope.launch {
        _state.update { it.copy(isLoading = true, errorMessage = null) }
        trackShipment(shipmentId)
            .catch { e -> _state.update { it.copy(isLoading = false, errorMessage = e.message) } }
            .collect { shipment ->
                _state.update { TrackingUiState(isLoading = false, shipment = shipment) }
            }
    }
}
```

### 10. [High] Generic status confirmation dialog & false "Completed" message on Cancelled/Failed
- **File:** `app/src/main/java/com/tajalhowah/myapplication/ui/details/ShipmentDetailsScreen.kt` (Lines 59–79 & 213–254)
- **Problem:** Every status advance opens the exact same generic text without naming current → target status; buttons show no spinner during isMutating; and the else branch on line 250 shows shipment_completed_msg even when status is CANCELLED, FAILED, or DISPUTED.
- **Required change:** Show "current.label → target.label" inside AlertDialog, render a compact CircularProgressIndicator inside the active button when isMutating, add a 4-stage driver stepper, and explicitly handle CANCELLED / FAILED / DISPUTED.
```kotlin
text = {
    Text(stringResource(R.string.confirm_status_transition_fmt, shipment.status.label, target.label))
}
// Replace else -> shipment_completed_msg with explicit branch:
ShipmentStatus.COMPLETED -> Text(stringResource(R.string.shipment_completed_msg), color = colorScheme.primary)
ShipmentStatus.CANCELLED -> Text(stringResource(R.string.shipment_cancelled_msg), color = colorScheme.error)
ShipmentStatus.FAILED, ShipmentStatus.DISPUTED -> StatusChip(shipment.status)
```

### 11. [High] Customer "Cancel Shipment" fires immediately with no confirmation dialog
- **File:** `app/src/main/java/com/tajalhowah/myapplication/ui/details/ShipmentDetailsScreen.kt` (Lines 279–287)
- **Problem:** Tapping the outlined Cancel Shipment button calls viewModel.cancelShipment("إلغاء من قبل العميل") instantly with no confirmation prompt and no reason selector.
- **Required change:** Guard cancelShipment behind a destructive AlertDialog with optional reason chips (Changed mind, Found another driver, Delay, Other).
```kotlin
if (showCancelDialog) {
    AlertDialog(
        onDismissRequest = { showCancelDialog = false },
        title = { Text(stringResource(R.string.cancel_shipment)) },
        text = { CancelReasonPicker(selected = cancelReason, onSelect = { cancelReason = it }) },
        confirmButton = {
            TextButton(onClick = { showCancelDialog = false; viewModel.cancelShipment(cancelReason) }) {
                Text(stringResource(R.string.confirm), color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = { TextButton(onClick = { showCancelDialog = false }) { Text(stringResource(R.string.back)) } },
    )
}
```

### 12. [Medium] ShipmentDetailsViewModel hardcodes Arabic snackbars & stale navigation ID
- **File:** `ui/details/ShipmentDetailsViewModel.kt · ShipmentDetailsScreen.kt` (VM lines 53, 120, 152, 169, 185 · Screen line 48)
- **Problem:** All ShowMessage events emit hardcoded Arabic strings from the ViewModel, and NavigateToTracking relies on a captured state.shipment?.id inside LaunchedEffect(true).
- **Required change:** Pass shipmentId directly in NavigateToTracking(val shipmentId: String) and emit @StringRes message IDs resolved via context.getString(...) in the UI.
```kotlin
sealed interface ShipmentDetailsEvent {
    data class NavigateToTracking(val shipmentId: String) : ShipmentDetailsEvent
    data class ShowMessage(@StringRes val messageRes: Int) : ShipmentDetailsEvent
}
```

### 13. [Medium] Driver "Available" tab reuses Home icon & lacks top-bar controls
- **File:** `DriverNavHost.kt · ui/driver/DriverMyShipmentsScreen.kt` (DriverNavHost lines 43, 60)
- **Problem:** DriverNavHost renders Icons.Filled.Home for the Available Bids feed, and DriverMyShipmentsScreen omits LanguageMenu and Sign Out actions.
- **Required change:** Use ic_nav_available.xml (radar) for Available Bids and ic_nav_shipments.xml (parcel cube) for My Shipments; add consistent TopAppBar actions.
```kotlin
NavigationBarItem(
    selected = currentRoute == "driver/available",
    icon = { Icon(painterResource(R.drawable.ic_nav_available), null) },
    label = { Text(stringResource(R.string.nav_available)) },
    ...
)
```

### 14. [Medium] Incomplete DarkColorScheme & missing values-night/themes.xml
- **File:** `ui/theme/Theme.kt · res/values/colors.xml · res/values/themes.xml` (Theme.kt lines 10–22)
- **Problem:** DarkColorScheme omits onTertiary, error, errorContainer, and onErrorContainer; colors.xml still defines unused Material Purple tokens; no values-night/themes.xml exists.
- **Required change:** Complete DarkColorScheme tokens, remove unused Purple80/Pink80 template colors from Color.kt/colors.xml, and add values-night/themes.xml.
```kotlin
private val DarkColorScheme = darkColorScheme(
    primary = BridgePrimaryDark,
    onPrimary = BridgeOnPrimaryDark,
    primaryContainer = BridgePrimaryContainerDark,
    onPrimaryContainer = BridgeOnPrimaryContainerDark,
    secondary = BridgeSecondaryDark,
    tertiary = BridgeTertiaryDark,
    onTertiary = Color(0xFF472500),
    error = Color(0xFFFFB4AB),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
)
```

### 15. [Medium] Material 3 Typography scale left at commented defaults
- **File:** `app/src/main/java/com/tajalhowah/myapplication/ui/theme/Type.kt` (Lines 10–34)
- **Problem:** Only bodyLarge is defined using FontFamily.Default. Headline, title, and label styles fall back to generic system Roboto.
- **Required change:** Bundle IBM Plex Sans Arabic (or Cairo) for Arabic/bilingual copy and configure display/headline/title/label weights plus tabular numerals for prices.
```kotlin
val SawtFont = FontFamily(
    Font(R.font.ibm_plex_sans_arabic_regular, FontWeight.Normal),
    Font(R.font.ibm_plex_sans_arabic_medium, FontWeight.Medium),
    Font(R.font.ibm_plex_sans_arabic_semibold, FontWeight.SemiBold),
    Font(R.font.ibm_plex_sans_arabic_bold, FontWeight.Bold),
)
```

### 16. [Medium] Password visibility toggle & demo quick-fill missing on Login
- **File:** `app/src/main/java/com/tajalhowah/myapplication/ui/auth/AuthScreens.kt` (Lines 105–135)
- **Problem:** Demo credentials are printed as static text ("01000000001 • 123456") requiring manual typing, and password fields lack an eye toggle icon.
- **Required change:** Add trailing show/hide password IconButton and compact one-tap Demo Customer / Demo Driver chips that populate the fields.
```kotlin
Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    AssistChip(onClick = { onFillDemo("01000000001", "123456") },
               label = { Text(stringResource(R.string.demo_customer)) })
    AssistChip(onClick = { onFillDemo("01000000002", "123456") },
               label = { Text(stringResource(R.string.demo_driver)) })
}
```

### 17. [Polish] Customer Home hero uses generic Person icon & lacks active summary
- **File:** `app/src/main/java/com/tajalhowah/myapplication/ui/home/CustomerHomeScreen.kt` (Lines 52–82)
- **Problem:** The welcome card displays Icons.Filled.Person next to plain text, followed by only two 140dp squares and open blank space below.
- **Required change:** Place the isometric illu_home_bridge.jpg banner inside the hero card and surface a compact active-shipment strip (Active · Bids · Delivered).
```kotlin
Image(
    painter = painterResource(R.drawable.illu_home_bridge),
    contentDescription = null,
    contentScale = ContentScale.Crop,
    modifier = Modifier.fillMaxWidth().height(152.dp).clip(RoundedCornerShape(18.dp)),
)
```

### 18. [Medium] Create Shipment dumps 15+ fields on one scroll with text-only vehicle list
- **File:** `app/src/main/java/com/tajalhowah/myapplication/ui/create/CreateShipmentScreen.kt` (Lines 90–320)
- **Problem:** Cargo, route, contacts, vehicle, budget, urgency, and extra services all live on a single scroll. VehicleTypeDropdown (lines 279–320) shows plain text with no icons, and line 266 renders a full-size CircularProgressIndicator inside the 54dp Submit button.
- **Required change:** Split into a 3-step wizard (Cargo → Route → Vehicle & Budget), attach ic_vehicle_*.xml leading icons via VehicleIconMapper.kt, and size the button spinner to 18dp.
```kotlin
// Step header + compact submit spinner
LinearProgressIndicator(
    progress = { (currentStep + 1) / 3f },
    modifier = Modifier.fillMaxWidth(),
    color = MaterialTheme.colorScheme.tertiary,
)
// Inside VehicleTypeDropdown
DropdownMenuItem(
    leadingIcon = { Icon(painterResource(type.iconRes()), contentDescription = null) },
    text = { Text(type.label) },
    onClick = { onSelect(type); expanded = false },
)
// Inside Submit Button
CircularProgressIndicator(
    modifier = Modifier.size(18.dp),
    strokeWidth = 2.dp,
    color = MaterialTheme.colorScheme.onPrimary,
)
```

### 19. [High] CreateShipmentViewModel hardcodes demo customerId, Arabic defaults & shared contact
- **File:** `app/src/main/java/com/tajalhowah/myapplication/ui/create/CreateShipmentViewModel.kt` (Lines 30–33, 101–171)
- **Problem:** Line 111 hardcodes customerId = "cust-demo" instead of reading the authenticated session. Lines 30–33 prefill Arabic Cairo/Alexandria addresses, lines 101 & 152–170 emit hardcoded Arabic validation errors, and lines 123–130 copy the same contactName/contactPhone to both pickup and dropoff.
- **Required change:** Inject AuthRepository to read current session userId, replace hardcoded error strings with @StringRes IDs, and split pickup vs. dropoff contact fields.
```kotlin
val customerId = authRepository.session.value?.userId
    ?: run {
        _state.update { it.copy(errorRes = R.string.error_not_signed_in) }
        return
    }
pickupLocation = ShipmentLocation(
    id = "pickup-${UUID.randomUUID()}",
    point = current.pickupPoint.copy(addressLabel = current.pickupAddress.trim()),
    contactName = current.pickupContactName.trim().ifBlank { null },
    contactPhone = current.pickupContactPhone.trim().ifBlank { null },
),
```

### 20. [Medium] LocationPicker hides search spinner, lacks clear/empty states & uses dead overlay
- **File:** `app/src/main/java/com/tajalhowah/myapplication/ui/map/LocationPicker.kt` (Lines 65–75, 111–158)
- **Problem:** isSearching is toggled on lines 71 & 74 but never rendered in the UI. There is no clear (X) button or "No results found" state, confirmation is buried in the top-right TextButton, and line 153 draws an invisible Box overlay that does nothing.
- **Required change:** Add a trailing spinner/clear icon inside the search field, show an empty-results hint, remove the dead Box overlay, and dock a Confirm Location bottom sheet showing the selected address.
```kotlin
OutlinedTextField(
    value = query,
    onValueChange = { query = it },
    label = { Text(stringResource(R.string.search_place_placeholder)) },
    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
    trailingIcon = {
        when {
            isSearching -> CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
            query.isNotEmpty() -> IconButton(onClick = { query = ""; suggestions = emptyList() }) {
                Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.clear))
            }
        }
    },
    modifier = Modifier.fillMaxWidth().padding(16.dp),
    singleLine = true,
)
```

### 21. [High] MapView uses bright tiles in dark mode, Canvas pins & Arabic marker titles
- **File:** `app/src/main/java/com/tajalhowah/myapplication/ui/map/MapView.kt` (Lines 132–134, 159, 178–181, 237–285)
- **Problem:** Marker titles ("الاستلام", "التسليم", "السائق الآن", "الموقع المحدد") are hardcoded in Arabic. Pins are hand-drawn Canvas circles instead of vector drawables, TileSourceFactory.MAPNIK blasts blinding white tiles in dark mode, and apply() resets zoom & center on every emission (lines 249–250).
- **Required change:** Load ic_pin_pickup / ic_pin_dropoff / ic_marker_truck vector drawables, localize marker titles via stringResource(), apply a dark ColorMatrixColorFilter when isSystemInDarkTheme(), and only recenter when center hasn't been manually panned.
```kotlin
val isDark = isSystemInDarkTheme()
if (isDark) {
    val invert = floatArrayOf(
        -0.9f, 0f, 0f, 0f, 240f,
         0f, -0.9f, 0f, 0f, 240f,
         0f, 0f, -0.9f, 0f, 245f,
         0f, 0f, 0f, 1f, 0f,
    )
    mapView.overlayManager.tilesOverlay.setColorFilter(ColorMatrixColorFilter(invert))
} else {
    mapView.overlayManager.tilesOverlay.setColorFilter(null)
}
// Use exported vector marker instead of manual Canvas bitmap
marker.icon = ContextCompat.getDrawable(mapView.context, R.drawable.ic_marker_truck)
```

### 22. [High] Driver Available cards lack filters, vehicle icons, weight/distance & bid action
- **File:** `app/src/main/java/com/tajalhowah/myapplication/ui/driver/DriverAvailableScreen.kt` (Lines 59–125)
- **Problem:** Available loads show only cargo title, status chip, route, budget, and time ago—no vehicle type icon, no weight/distance, no filter chips, and no Place Bid cue. DriverAvailableViewModel.kt line 41 also hardcodes an Arabic error fallback.
- **Required change:** Add VehicleType filter chips above the LazyColumn, show the matching ic_vehicle_*.xml icon plus weight/distance pills, and add a compact "View & Bid" footer row.
```kotlin
Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
) {
    shipment.requiredVehicleTypes.firstOrNull()?.let { type ->
        Icon(painterResource(type.iconRes()), contentDescription = type.label, modifier = Modifier.size(20.dp))
    }
    Text(Formatters.money(shipment.maxBudget), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.tertiary)
    Text(stringResource(R.string.place_bid_cta), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
}
```

### 23. [Medium] DriverMyShipmentsScreen ignores onOpenTracking & uses hardcoded fallback ID
- **File:** `app/src/main/java/com/tajalhowah/myapplication/ui/driver/DriverMyShipmentsScreen.kt` (Lines 23, 58 · VM Lines 42, 45)
- **Problem:** DriverMyShipmentsScreen declares onOpenTracking: (String) -> Unit on line 23 but never wires it up inside the card. DriverMyShipmentsViewModel.kt line 42 falls back to "driver-demo-1" and line 45 hardcodes English "Failed to load shipments".
- **Required change:** Surface a "Track Live" action button on IN_TRANSIT / OUT_FOR_DELIVERY driver cards invoking onOpenTracking(shipment.id), and localize the ViewModel error via @StringRes.
```kotlin
DriverShipmentCard(
    shipment = shipment,
    onClick = { onOpenDetails(shipment.id) },
    onTrackClick = if (shipment.status in listOf(ShipmentStatus.IN_TRANSIT, ShipmentStatus.OUT_FOR_DELIVERY)) {
        { onOpenTracking(shipment.id) }
    } else null,
)
```

### 24. [Medium] My Shipments ignores showCounts, dumps raw status tabs & hardcodes customerId
- **File:** `app/src/main/java/com/tajalhowah/myapplication/ui/shipments/ShipmentsScreen.kt` (Lines 53, 62–84 · VM Lines 26, 50, 55, 72)
- **Problem:** ShipmentsViewModel.kt defines val showCounts on line 26 but the UI never shows counts per status. ScrollableTabRow renders every single ShipmentStatus enum, filtered empty tabs say "Create your first shipment", line 53 hardcodes Arabic "إضافة شحنة", and the ViewModel hardcodes DEMO_CUSTOMER_ID = "cust-demo".
- **Required change:** Group tabs into meaningful buckets (All · Active · Delivered · Cancelled) with tabular counts, show contextual empty copy per tab, localize the FAB, and read userId from AuthRepository.
```kotlin
// Contextual count badge inside each filter tab
val count = if (filter == null) state.shipments.size else state.countFor(filter)
Tab(
    selected = state.selectedFilter == filter,
    onClick = { viewModel.onFilterSelected(filter) },
    text = { Text(if (state.showCounts) "${label} ($count)" else label) },
)
```


---

## 4. Verification
After applying changes:
1. Run `./gradlew :app:testDebugUnitTest` and `./gradlew :app:assembleDebug`.
2. Confirm English (LTR) and Arabic (RTL) strings switch cleanly with no hardcoded Arabic or English labels remaining.
3. Verify light and dark mode status bar colors and adaptive launcher icon mask safety.
