/*
 * My Painter: A graphic design and image manipulation application for Android.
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
package org.catrobat.paintroid.test

import androidx.appcompat.app.AppCompatDelegate
import org.catrobat.paintroid.LanguageHelper.AppLanguage
import org.catrobat.paintroid.LanguageHelper.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Test

class LanguageHelperTest {

    @Test
    fun testAppLanguageFromTagRecognizesEnglishAndBengali() {
        assertEquals(AppLanguage.BENGALI, AppLanguage.fromTag("bn"))
        assertEquals(AppLanguage.BENGALI, AppLanguage.fromTag("bn-BD"))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromTag("en"))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromTag("en-US"))
        assertEquals(AppLanguage.SYSTEM, AppLanguage.fromTag(""))
        assertEquals(AppLanguage.SYSTEM, AppLanguage.fromTag(null))
    }

    @Test
    fun testThemeModeFromKeyMapsToAppCompatNightModes() {
        assertEquals(ThemeMode.LIGHT, ThemeMode.fromKey("light"))
        assertEquals(AppCompatDelegate.MODE_NIGHT_NO, ThemeMode.LIGHT.nightMode)
        assertEquals(ThemeMode.DARK, ThemeMode.fromKey("dark"))
        assertEquals(AppCompatDelegate.MODE_NIGHT_YES, ThemeMode.DARK.nightMode)
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromKey("system"))
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromKey(null))
        assertEquals(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM, ThemeMode.SYSTEM.nightMode)
    }
}
