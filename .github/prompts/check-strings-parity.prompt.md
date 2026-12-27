---
name: check-strings-parity
description: Compare English and Arabic Android string resources for key and formatting parity and RTL risks.
---

Audit SawtBridge string resources for English/Arabic parity. Do not edit files unless explicitly requested.

1. Compare string and plural resource names in `app/src/main/res/values/strings.xml` and `app/src/main/res/values-ar/strings.xml`; report missing or extra keys.
2. Compare printf placeholders (including positional indexes and format types), escaped characters, markup tags, and plural quantities for each matching resource.
3. Flag user-facing text hardcoded in Kotlin only when it is clearly localized UI copy. Do not flag technical identifiers, logs, or test data as missing translations.
4. Review relevant Compose usages for `LocaleHelper.isArabicLocale()`, logical start/end layout, clipping risks, and required Western-digit money display.
5. Return concise findings grouped by missing keys, formatting mismatches, and RTL/formatting risks. Do not change unrelated Kotlin, XML, Gradle, or asset files.
