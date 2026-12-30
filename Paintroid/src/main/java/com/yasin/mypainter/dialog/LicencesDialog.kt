/*
 * My Painter: A graphic design and paint application for Android.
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
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */
package com.yasin.mypainter.dialog

import android.annotation.SuppressLint
import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatDialogFragment
import org.catrobat.paintroid.R

class LicencesDialog : AppCompatDialogFragment() {
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = if (showsDialog) {
        super.onCreateView(inflater, container, savedInstanceState)
    } else {
        inflater.inflate(R.layout.dialog_mypainter_licences, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val attributionView = view.findViewById<TextView>(R.id.mypainter_licences_attribution)
        val fullTextView = view.findViewById<TextView>(R.id.mypainter_licences_full_text)
        attributionView.text = getString(R.string.mypainter_licences_attribution)
        fullTextView.text = resources.openRawResource(R.raw.agpl_3_0)
            .bufferedReader(Charsets.UTF_8)
            .use { reader -> reader.readText() }
    }

    @SuppressLint("InflateParams")
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val inflater = requireActivity().layoutInflater
        val layout = inflater.inflate(R.layout.dialog_mypainter_licences, null)
        onViewCreated(layout, savedInstanceState)
        return AlertDialog.Builder(requireContext(), R.style.PocketPaintAlertDialog)
            .setTitle(R.string.mypainter_licences_title)
            .setView(layout)
            .setPositiveButton(R.string.done) { _, _ -> dismiss() }
            .create()
    }
}
