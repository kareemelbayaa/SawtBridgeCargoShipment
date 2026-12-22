# Smart Egypt Address Search & Geocoding Enhancement

## Problem
The current location search relies solely on Android's native `Geocoder` (`getFromLocationName`), which can be restrictive, fail on partial keywords, or miss specific streets, landmarks, and neighborhoods across Egypt. The user wants robust keyword searching that can guess and suggest every address in Egypt accurately.

## Proposed Changes

### [Geocoding Service]
#### [MODIFY] [Geocoding.kt](file:///D:/Code/Android%20Projects/sawtbridge/app/src/main/java/com/tajalhowah/myapplication/data/location/Geocoding.kt)
- Integrate a robust search strategy combining:
  1. OpenStreetMap Nominatim API (`https://nominatim.openstreetmap.org/search`) restricted to Egypt (`countrycodes=eg`), which indexes every street, neighborhood, city, and landmark in Egypt in both Arabic and English.
  2. Fallback to Android's built-in `Geocoder` if network or Nominatim results are empty.
- This ensures every possible address and keyword match in Egypt is accurately suggested.

## Verification Plan

### Automated Tests
- Build verification via `./gradlew :app:compileDebugKotlin` and `./gradlew :app:assembleDebug`.

### Manual Verification
- Test location picker search with various Egyptian keywords (e.g., "مدينة نصر", "سموحة", "الدقي", "October", "Zamalek", "مجمع المحاكم", etc.) to verify instant, accurate suggestions.
