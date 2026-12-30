/*
 * Paintroid: An image manipulation application for Android.
 * Copyright (C) 2010-2022 The Catrobat Team
 * (<http://developer.catrobat.org/credits>)
 * Copyright (C) 2026 Yasin Adnan
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as
 * published by the Free Software Foundation, either version 3 of the
 * License, or (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */
package org.catrobat.paintroid

import android.content.Context
import android.text.TextUtils
import android.view.View
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import java.util.Locale

object LanguageHelper {
    private const val PREFS_NAME = "mypainter_ui_preferences"
    private const val KEY_THEME_MODE = "theme_mode"
    private const val KEY_LANGUAGE_INITIALIZED = "language_initialized"

    enum class AppLanguage(val tag: String) {
        SYSTEM(""),
        ENGLISH("en"),
        BENGALI("bn");

        companion object {
            fun fromTag(tag: String?): AppLanguage {
                val normalized = tag?.trim()?.lowercase(Locale.US).orEmpty()
                return when {
                    normalized.startsWith("bn") -> BENGALI
                    normalized.startsWith("en") -> ENGLISH
                    else -> SYSTEM
                }
            }
        }
    }

    enum class ThemeMode(val key: String, val nightMode: Int) {
        SYSTEM("system", AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM),
        LIGHT("light", AppCompatDelegate.MODE_NIGHT_NO),
        DARK("dark", AppCompatDelegate.MODE_NIGHT_YES);

        companion object {
            fun fromKey(key: String?): ThemeMode =
                values().firstOrNull { it.key == key } ?: SYSTEM
        }
    }

    fun isCurrentLanguageRTL(locale: Locale = Locale.getDefault()): Boolean {
        val layoutDirection = TextUtils.getLayoutDirectionFromLocale(locale)
        return layoutDirection == View.LAYOUT_DIRECTION_RTL
    }

    fun getCurrentLanguage(): AppLanguage {
        val locales = AppCompatDelegate.getApplicationLocales()
        if (locales.isEmpty) {
            return AppLanguage.SYSTEM
        }
        return AppLanguage.fromTag(locales.toLanguageTags())
    }

    fun isBengaliActive(context: Context): Boolean {
        return when (getCurrentLanguage()) {
            AppLanguage.BENGALI -> true
            AppLanguage.ENGLISH -> false
            AppLanguage.SYSTEM -> {
                val locale = context.resources.configuration.locales[0]
                locale?.language?.lowercase(Locale.US)?.startsWith("bn") == true
            }
        }
    }

    fun applyLanguage(language: AppLanguage) {
        val localeList = if (language == AppLanguage.SYSTEM) {
            LocaleListCompat.getEmptyLocaleList()
        } else {
            LocaleListCompat.forLanguageTags(language.tag)
        }
        if (AppCompatDelegate.getApplicationLocales() != localeList) {
            AppCompatDelegate.setApplicationLocales(localeList)
        }
    }

    fun setLanguage(context: Context, language: AppLanguage) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_LANGUAGE_INITIALIZED, true)
            .apply()
        applyLanguage(language)
    }

    fun ensureDefaultBengaliIfUnset(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (!prefs.getBoolean(KEY_LANGUAGE_INITIALIZED, false)) {
            prefs.edit().putBoolean(KEY_LANGUAGE_INITIALIZED, true).apply()
            if (AppCompatDelegate.getApplicationLocales().isEmpty) {
                applyLanguage(AppLanguage.BENGALI)
            }
        }
    }

    fun getThemeMode(context: Context): ThemeMode {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return ThemeMode.fromKey(prefs.getString(KEY_THEME_MODE, ThemeMode.SYSTEM.key))
    }

    fun setThemeMode(context: Context, mode: ThemeMode) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_THEME_MODE, mode.key)
            .apply()
        if (AppCompatDelegate.getDefaultNightMode() != mode.nightMode) {
            AppCompatDelegate.setDefaultNightMode(mode.nightMode)
        }
    }

    fun applySavedTheme(context: Context) {
        val mode = getThemeMode(context)
        if (AppCompatDelegate.getDefaultNightMode() != mode.nightMode) {
            AppCompatDelegate.setDefaultNightMode(mode.nightMode)
        }
    }
}
