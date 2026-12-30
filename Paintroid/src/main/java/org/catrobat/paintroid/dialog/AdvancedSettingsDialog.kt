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
package org.catrobat.paintroid.dialog

import android.annotation.SuppressLint
import android.app.Dialog
import android.content.DialogInterface
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Spinner
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.SwitchCompat
import org.catrobat.paintroid.LanguageHelper
import org.catrobat.paintroid.LanguageHelper.AppLanguage
import org.catrobat.paintroid.LanguageHelper.ThemeMode
import org.catrobat.paintroid.R
import org.catrobat.paintroid.tools.helper.AdvancedSettingsAlgorithms.smoothing
import org.catrobat.paintroid.tools.implementation.DefaultToolPaint.Companion.antialiasing

class AdvancedSettingsDialog : MainActivityDialogFragment() {
    private var initValueAntialiasing: Boolean = antialiasing
    private var initValueSmoothing: Boolean = smoothing
    private var languageSpinner: Spinner? = null
    private var themeSpinner: Spinner? = null

    private val languageOptions = listOf(
        AppLanguage.SYSTEM,
        AppLanguage.ENGLISH,
        AppLanguage.BENGALI
    )

    private val themeOptions = listOf(
        ThemeMode.SYSTEM,
        ThemeMode.LIGHT,
        ThemeMode.DARK
    )

    @SuppressLint("UseSwitchCompatOrMaterialCode")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val antialiasingSwitch = view.findViewById<SwitchCompat>(R.id.pocketpaint_antialiasing)
        val smoothSwitch = view.findViewById<SwitchCompat>(R.id.pocketpaint_smoothing)

        antialiasingSwitch.isChecked = antialiasing
        smoothSwitch.isChecked = smoothing

        antialiasingSwitch.setOnCheckedChangeListener { _, isChecked ->
            antialiasing = isChecked
        }

        smoothSwitch?.setOnCheckedChangeListener { _, isChecked ->
            smoothing = isChecked
        }

        val ctx = requireContext()
        languageSpinner = view.findViewById<Spinner>(R.id.mypainter_language_spinner)?.apply {
            val labels = listOf(
                ctx.getString(R.string.mypainter_settings_language_system),
                ctx.getString(R.string.mypainter_settings_language_en),
                ctx.getString(R.string.mypainter_settings_language_bn)
            )
            adapter = ArrayAdapter(ctx, android.R.layout.simple_spinner_dropdown_item, labels)
            val currentIdx = languageOptions.indexOf(LanguageHelper.getCurrentLanguage()).coerceAtLeast(0)
            setSelection(currentIdx)
        }

        themeSpinner = view.findViewById<Spinner>(R.id.mypainter_theme_spinner)?.apply {
            val labels = listOf(
                ctx.getString(R.string.mypainter_settings_theme_system),
                ctx.getString(R.string.mypainter_settings_theme_light),
                ctx.getString(R.string.mypainter_settings_theme_dark)
            )
            adapter = ArrayAdapter(ctx, android.R.layout.simple_spinner_dropdown_item, labels)
            val currentIdx = themeOptions.indexOf(LanguageHelper.getThemeMode(ctx)).coerceAtLeast(0)
            setSelection(currentIdx)
        }
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val inflater = requireActivity().layoutInflater
        val layout = inflater.inflate(R.layout.dialog_pocketpaint_advanced_settings, null)
        onViewCreated(layout, savedInstanceState)

        return AlertDialog.Builder(requireContext(), R.style.PocketPaintAlertDialog)
            .setTitle(R.string.menu_advanced)
            .setView(layout)
            .setPositiveButton(R.string.pocketpaint_ok) { _, _ ->
                presenter.setAntialiasingOnOkClicked()
                val selectedTheme = themeOptions.getOrElse(themeSpinner?.selectedItemPosition ?: 0) {
                    ThemeMode.SYSTEM
                }
                val selectedLanguage = languageOptions.getOrElse(languageSpinner?.selectedItemPosition ?: 0) {
                    AppLanguage.SYSTEM
                }
                LanguageHelper.setThemeMode(requireContext(), selectedTheme)
                LanguageHelper.setLanguage(requireContext(), selectedLanguage)
                dismiss()
            }
            .setNegativeButton(R.string.cancel_button_text) { _, _ ->
                antialiasing = initValueAntialiasing
                smoothing = initValueSmoothing
                dismiss()
            }
            .create()
    }

    override fun onCancel(dialog: DialogInterface) {
        antialiasing = initValueAntialiasing
        smoothing = initValueSmoothing
        super.onCancel(dialog)
    }
}
