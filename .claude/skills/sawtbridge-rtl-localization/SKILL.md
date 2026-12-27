---
name: sawtbridge-rtl-localization
description: English/Arabic string parity, RTL-safe Compose layout, locale handling, and Western-digit currency rules for SawtBridge. Use when editing strings or locale-sensitive UI.
---

# SawtBridge localization and RTL

- Keep resource names and format signatures in `res/values/strings.xml` and `res/values-ar/strings.xml` in parity. Add a complete English and Arabic string together; include plural forms and markup consistently.
- Use `stringResource()` for UI copy and positional placeholders for values. Do not concatenate translated fragments or replace localized content with hardcoded Kotlin strings.
- Use `LocaleHelper.isArabicLocale()` for app locale checks. Do not assume `Locale.getDefault()` alone reflects the app-selected locale.
- Compose mirrors layout direction for Arabic. Prefer `start`/`end`, avoid hardcoded left/right alignment, and verify dialogs, bid cards, timelines, buttons, and navigation affordances in both directions. Mirror directional arrows only, not maps, brand marks, or non-directional icons.
- Ensure text expands/wraps safely with longer Arabic translations; do not clip or shrink text to hide layout issues. Keep accessibility labels localized and meaningful.
- Amounts and receipts that require Western digits must render `0-9` even in Arabic. Keep EGP code, decimal precision, and sign placement unambiguous.
- Check string parity mechanically or by comparing resource names and placeholders, then visually inspect both locales for directionality and overflow. Use `check-strings-parity.prompt.md` for a dedicated audit.
