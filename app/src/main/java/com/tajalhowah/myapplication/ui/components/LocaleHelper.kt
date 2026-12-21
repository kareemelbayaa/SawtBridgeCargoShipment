package com.tajalhowah.myapplication.ui.components

import androidx.appcompat.app.AppCompatDelegate
import java.util.Locale

object LocaleHelper {
    fun isArabicLocale(): Boolean {
        val appLocales = AppCompatDelegate.getApplicationLocales()
        val lang = if (!appLocales.isEmpty) appLocales[0]?.language else Locale.getDefault().language
        return lang.equals("ar", ignoreCase = true)
    }
}
