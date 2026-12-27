---
applyTo: "app/src/main/res/values*/**/*.xml,app/src/main/java/**/*.kt"
---

# English/Arabic and RTL

- Keep user-facing string resource names and formatted argument signatures aligned between `res/values/strings.xml` and `res/values-ar/strings.xml`. Add or update both translations together; do not hardcode visible copy in Kotlin.
- Preserve Arabic translations and punctuation as natural Arabic. Use `LocaleHelper.isArabicLocale()` for locale-sensitive app decisions rather than checking the device locale directly.
- Use logical `start`/`end` layout and padding APIs. Let Compose's layout direction handle row order; explicitly mirror only directional affordances, never logos or map imagery.
- Avoid concatenating translated fragments. Use complete resource strings with positional placeholders; preserve placeholder count/order and markup when editing XML.
- Format money and trip prices with Western digits `0-9` where the workflow requires it, regardless of Arabic UI locale. Keep currency code and numeric formatting deliberate and consistent.
- Check long Arabic labels, bid cards, route/status labels, dialogs, snackbars, and accessibility descriptions for clipping, overlap, or reversed meaning.
- For string changes, run the `check-strings-parity` prompt and inspect both resource files before completion.
