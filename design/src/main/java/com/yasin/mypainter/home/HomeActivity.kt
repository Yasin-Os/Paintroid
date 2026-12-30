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
package com.yasin.mypainter.home

import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.ImageButton
import android.widget.PopupMenu
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import com.yasin.mypainter.design.R
import com.yasin.mypainter.dialog.LicencesDialog
import com.yasin.mypainter.editor.EditorLaunchContract
import com.yasin.mypainter.inspiration.InspirationSource
import com.yasin.mypainter.inspiration.InspirationWebViewActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.catrobat.paintroid.LanguageHelper
import org.catrobat.paintroid.LanguageHelper.AppLanguage
import org.catrobat.paintroid.LanguageHelper.ThemeMode
import org.catrobat.paintroid.MainActivity

class HomeActivity : AppCompatActivity() {

    private val uiScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private lateinit var store: RecentDesignStore
    private lateinit var templateAdapter: TemplateAdapter
    private lateinit var recentAdapter: RecentDesignAdapter

    private lateinit var searchInput: EditText
    private lateinit var searchClearBtn: ImageButton
    private lateinit var templatesSection: View
    private lateinit var recentGrid: RecyclerView
    private lateinit var recentEmptyCard: View
    private lateinit var recentEmptyTitle: TextView
    private lateinit var recentEmptySubtitle: TextView
    private lateinit var recentEmptyCta: View

    private var allRecentDesigns: List<RecentDesign> = emptyList()
    private var currentSearchQuery: String = ""

    private val photoPickerLauncher = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            openUriInEditor(uri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        LanguageHelper.applySavedTheme(this)
        LanguageHelper.ensureDefaultBengaliIfUnset(this)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mypainter_home)
        setupEdgeToEdge()

        store = RecentDesignStore(this)
        val useBengali = LanguageHelper.isBengaliActive(this)

        searchInput = findViewById(R.id.mypainter_home_search_input)
        searchClearBtn = findViewById(R.id.mypainter_home_search_clear)
        templatesSection = findViewById(R.id.mypainter_home_templates_section)
        recentGrid = findViewById(R.id.mypainter_home_recent_grid)
        recentEmptyCard = findViewById(R.id.mypainter_home_recent_empty)
        recentEmptyTitle = findViewById(R.id.mypainter_home_recent_empty_title)
        recentEmptySubtitle = findViewById(R.id.mypainter_home_recent_empty_sub)
        recentEmptyCta = findViewById(R.id.mypainter_home_recent_empty_cta)

        setupHeaderControls(useBengali)
        setupSearch()
        setupPresetsList()
        setupTemplatesList(useBengali)
        setupInspirationList()
        setupRecentGrid()
    }

    override fun onResume() {
        super.onResume()
        refreshRecentDesigns()
    }

    override fun onDestroy() {
        uiScope.cancel()
        super.onDestroy()
    }

    @Suppress("DEPRECATION")
    private fun setupEdgeToEdge() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.TRANSPARENT
        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
        }
        val scroll = findViewById<View>(R.id.mypainter_home_scroll)
        val header = findViewById<View>(R.id.mypainter_home_header)
        val baseTop = header.paddingTop
        val baseLeft = header.paddingLeft
        val baseRight = header.paddingRight
        val baseBottom = header.paddingBottom
        ViewCompat.setOnApplyWindowInsetsListener(scroll) { view, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            header.setPadding(baseLeft + bars.left, baseTop + bars.top, baseRight + bars.right, baseBottom)
            view.setPadding(0, 0, 0, bars.bottom)
            insets
        }
    }

    private fun setupHeaderControls(useBengali: Boolean) {
        val langToggle = findViewById<MaterialButton>(R.id.mypainter_home_lang_toggle)
        langToggle.setText(
            if (useBengali) R.string.mypainter_home_lang_toggle_to_en
            else R.string.mypainter_home_lang_toggle_to_bn
        )
        langToggle.setOnClickListener {
            val target = if (LanguageHelper.isBengaliActive(this)) {
                AppLanguage.ENGLISH
            } else {
                AppLanguage.BENGALI
            }
            LanguageHelper.setLanguage(this, target)
        }

        findViewById<ImageButton>(R.id.mypainter_home_settings_btn).setOnClickListener {
            showSettingsSheet()
        }

        findViewById<MaterialButton>(R.id.mypainter_home_new_design_btn).setOnClickListener {
            showNewDesignSizeSheet()
        }

        findViewById<MaterialButton>(R.id.mypainter_home_open_photo_btn).setOnClickListener {
            photoPickerLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        }

        recentEmptyCta.setOnClickListener {
            showNewDesignSizeSheet()
        }
    }

    private fun setupSearch() {
        searchClearBtn.setOnClickListener {
            searchInput.setText("")
        }
        searchInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                currentSearchQuery = s?.toString().orEmpty()
                searchClearBtn.visibility = if (currentSearchQuery.isNotEmpty()) View.VISIBLE else View.GONE
                applySearchFilter()
            }

            override fun afterTextChanged(s: Editable?) = Unit
        })
    }

    private fun setupPresetsList() {
        val presetsList = findViewById<RecyclerView>(R.id.mypainter_home_presets_list)
        presetsList.layoutManager = LinearLayoutManager(this, RecyclerView.HORIZONTAL, false)
        presetsList.adapter = PresetAdapter(CanvasPreset.ALL) { preset ->
            onPresetSelected(preset)
        }
    }

    private fun setupTemplatesList(useBengali: Boolean) {
        val templatesList = findViewById<RecyclerView>(R.id.mypainter_home_templates_list)
        templatesList.layoutManager = LinearLayoutManager(this, RecyclerView.HORIZONTAL, false)
        templateAdapter = TemplateAdapter(uiScope, useBengali, gridMode = false) { template ->
            openTemplateInEditor(template)
        }
        templatesList.adapter = templateAdapter
        templateAdapter.submitList(StarterTemplate.ALL)

        findViewById<MaterialButton>(R.id.mypainter_home_templates_see_all).setOnClickListener {
            showAllTemplatesSheet(useBengali)
        }
    }

    private fun setupInspirationList() {
        val inspirationList = findViewById<RecyclerView>(R.id.mypainter_home_inspiration_list)
        inspirationList.layoutManager = LinearLayoutManager(this, RecyclerView.HORIZONTAL, false)
        inspirationList.adapter = InspirationAdapter(InspirationSource.CURATED) { source ->
            openInspirationWebView(source.url, getString(source.titleRes))
        }

        findViewById<MaterialButton>(R.id.mypainter_home_inspiration_search_btn).setOnClickListener {
            showInspirationSearchDialog()
        }
    }

    private fun setupRecentGrid() {
        recentGrid.layoutManager = GridLayoutManager(this, 2)
        recentAdapter = RecentDesignAdapter(
            store = store,
            scope = uiScope,
            onOpen = { design -> openRecentInEditor(design) },
            onMore = { design, anchor -> showRecentOptionsMenu(design, anchor) }
        )
        recentGrid.adapter = recentAdapter
    }

    private fun refreshRecentDesigns() {
        uiScope.launch(Dispatchers.IO) {
            val loaded = store.listProjects()
            withContext(Dispatchers.Main) {
                allRecentDesigns = loaded
                applySearchFilter()
            }
        }
    }

    private fun applySearchFilter() {
        val query = currentSearchQuery.trim()
        val filteredTemplates = StarterTemplate.filter(TemplateCategory.ALL, query) { tpl ->
            getString(tpl.titleRes)
        }
        templateAdapter.submitList(filteredTemplates)
        templatesSection.visibility = if (filteredTemplates.isEmpty() && query.isNotEmpty()) {
            View.GONE
        } else {
            View.VISIBLE
        }

        val filteredRecent = if (query.isEmpty()) {
            allRecentDesigns
        } else {
            val lower = query.lowercase()
            allRecentDesigns.filter {
                it.title.lowercase().contains(lower) || it.dimensionsLabel().contains(lower)
            }
        }
        recentAdapter.submitList(filteredRecent)

        if (filteredRecent.isEmpty()) {
            recentGrid.visibility = View.GONE
            recentEmptyCard.visibility = View.VISIBLE
            if (query.isNotEmpty()) {
                recentEmptyTitle.setText(R.string.mypainter_home_no_matches)
                recentEmptySubtitle.visibility = View.GONE
                recentEmptyCta.visibility = View.GONE
            } else {
                recentEmptyTitle.setText(R.string.mypainter_home_recent_empty_title)
                recentEmptySubtitle.visibility = View.VISIBLE
                recentEmptySubtitle.setText(R.string.mypainter_home_recent_empty_subtitle)
                recentEmptyCta.visibility = View.VISIBLE
            }
        } else {
            recentGrid.visibility = View.VISIBLE
            recentEmptyCard.visibility = View.GONE
        }
    }

    private fun onPresetSelected(preset: CanvasPreset) {
        if (preset.isCustom) {
            showCustomSizeDialog()
            return
        }
        createBlankAndOpenEditor(
            title = getString(preset.labelRes),
            width = preset.width,
            height = preset.height
        )
    }

    private fun createBlankAndOpenEditor(title: String, width: Int, height: Int) {
        val cleanTitle = title.ifBlank { getString(R.string.mypainter_project_default_name) }
        val design = store.createBlankProject(cleanTitle, width, height)
        val intent = EditorLaunchContract.createNewCanvasIntent(
            context = this,
            projectId = design.id,
            title = design.title,
            width = design.width,
            height = design.height
        )
        startActivity(intent)
    }

    private fun openTemplateInEditor(template: StarterTemplate) {
        val useBengali = LanguageHelper.isBengaliActive(this)
        val projectTitle = getString(template.titleRes)
        uiScope.launch(Dispatchers.Default) {
            val bitmap = TemplateBitmapRenderer.render(
                template = template,
                useBengali = useBengali,
                targetWidth = template.width,
                targetHeight = template.height
            )
            val id = RecentDesignStore.generateId()
            val saved = store.saveProjectBitmap(id, projectTitle, bitmap)
            bitmap.recycle()
            val imageFile = store.getImageFile(saved)
            withContext(Dispatchers.Main) {
                val intent = EditorLaunchContract.createOpenProjectIntent(
                    context = this@HomeActivity,
                    projectId = saved.id,
                    title = saved.title,
                    imageFilePath = imageFile.absolutePath,
                    width = saved.width,
                    height = saved.height
                )
                startActivity(intent)
            }
        }
    }

    private fun openRecentInEditor(design: RecentDesign) {
        val imageFile = store.getImageFile(design)
        val intent = if (imageFile.exists()) {
            EditorLaunchContract.createOpenProjectIntent(
                context = this,
                projectId = design.id,
                title = design.title,
                imageFilePath = imageFile.absolutePath,
                width = design.width,
                height = design.height
            )
        } else {
            EditorLaunchContract.createNewCanvasIntent(
                context = this,
                projectId = design.id,
                title = design.title,
                width = design.width,
                height = design.height
            )
        }
        startActivity(intent)
    }

    private fun openUriInEditor(uri: Uri) {
        val intent = Intent(this, MainActivity::class.java).apply {
            action = Intent.ACTION_EDIT
            setDataAndType(uri, contentResolver.getType(uri) ?: "image/*")
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(EditorLaunchContract.EXTRA_OPENED_FROM_HOME, true)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivity(intent)
    }

    private fun openInspirationWebView(url: String, title: String) {
        startActivity(InspirationWebViewActivity.createIntent(this, url, title))
    }

    private fun showNewDesignSizeSheet() {
        val labels = CanvasPreset.ALL.map { preset ->
            if (preset.isCustom) {
                getString(preset.labelRes)
            } else {
                "${getString(preset.labelRes)}  (${preset.dimensionsLabel()})"
            }
        }.toTypedArray()

        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.mypainter_new_design_sheet_title)
            .setItems(labels) { _, which ->
                onPresetSelected(CanvasPreset.ALL[which])
            }
            .setNegativeButton(R.string.mypainter_action_cancel, null)
            .show()
    }

    private fun showCustomSizeDialog() {
        val content = layoutInflater.inflate(R.layout.dialog_mypainter_custom_size, null)
        val titleInput = content.findViewById<TextInputEditText>(R.id.mypainter_custom_title_input)
        val widthInput = content.findViewById<TextInputEditText>(R.id.mypainter_custom_width_input)
        val heightInput = content.findViewById<TextInputEditText>(R.id.mypainter_custom_height_input)

        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.mypainter_custom_size_title)
            .setView(content)
            .setPositiveButton(R.string.mypainter_custom_size_create) { _, _ ->
                val w = widthInput.text?.toString()?.trim()?.toIntOrNull() ?: 0
                val h = heightInput.text?.toString()?.trim()?.toIntOrNull() ?: 0
                if (!CanvasPreset.isValidDimension(w) || !CanvasPreset.isValidDimension(h)) {
                    Toast.makeText(this, R.string.mypainter_custom_size_invalid, Toast.LENGTH_SHORT).show()
                } else {
                    val customTitle = titleInput.text?.toString()?.trim()
                        .takeUnless { it.isNullOrBlank() }
                        ?: "${getString(R.string.mypainter_preset_custom)} ${w}×${h}"
                    createBlankAndOpenEditor(customTitle, w, h)
                }
            }
            .setNegativeButton(R.string.mypainter_action_cancel, null)
            .show()
    }

    private fun showAllTemplatesSheet(useBengali: Boolean) {
        val sheet = BottomSheetDialog(this)
        val view = layoutInflater.inflate(R.layout.sheet_mypainter_templates, null)
        sheet.setContentView(view)

        view.findViewById<ImageButton>(R.id.mypainter_tpl_sheet_close).setOnClickListener {
            sheet.dismiss()
        }

        val grid = view.findViewById<RecyclerView>(R.id.mypainter_tpl_sheet_grid)
        grid.layoutManager = GridLayoutManager(this, 2)
        val adapter = TemplateAdapter(uiScope, useBengali, gridMode = true) { template ->
            sheet.dismiss()
            openTemplateInEditor(template)
        }
        grid.adapter = adapter
        adapter.submitList(StarterTemplate.ALL)

        val chipGroup = view.findViewById<ChipGroup>(R.id.mypainter_tpl_category_chips)
        TemplateCategory.values().forEachIndexed { idx, category ->
            val chip = Chip(this).apply {
                id = View.generateViewId()
                text = getString(category.labelRes)
                isCheckable = true
                isChecked = idx == 0
                setOnClickListener {
                    val filtered = StarterTemplate.filter(category, "") { getString(it.titleRes) }
                    adapter.submitList(filtered)
                }
            }
            chipGroup.addView(chip)
        }

        sheet.show()
    }

    private fun showInspirationSearchDialog() {
        val input = EditText(this).apply {
            setHint(R.string.mypainter_insp_search_dialog_hint)
            setSingleLine(true)
            val pad = (20 * resources.displayMetrics.density).toInt()
            setPadding(pad, pad, pad, pad)
        }
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.mypainter_insp_search_dialog_title)
            .setView(input)
            .setPositiveButton(R.string.mypainter_insp_search_go) { _, _ ->
                val query = input.text?.toString().orEmpty().trim()
                val url = InspirationSource.buildPinterestSearchUrl(query)
                val title = query.ifBlank { getString(R.string.mypainter_webview_title) }
                openInspirationWebView(url, title)
            }
            .setNegativeButton(R.string.mypainter_action_cancel, null)
            .show()
    }

    private fun showRecentOptionsMenu(design: RecentDesign, anchor: View) {
        val popup = PopupMenu(this, anchor)
        popup.menu.add(0, MENU_OPEN, 0, R.string.mypainter_project_open)
        popup.menu.add(0, MENU_RENAME, 1, R.string.mypainter_project_rename)
        popup.menu.add(0, MENU_DUPLICATE, 2, R.string.mypainter_project_duplicate)
        popup.menu.add(0, MENU_DELETE, 3, R.string.mypainter_project_delete)
        popup.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                MENU_OPEN -> openRecentInEditor(design)
                MENU_RENAME -> showRenameDialog(design)
                MENU_DUPLICATE -> {
                    uiScope.launch(Dispatchers.IO) {
                        store.duplicateProject(design.id, getString(R.string.mypainter_project_copy_suffix))
                        withContext(Dispatchers.Main) {
                            Toast.makeText(this@HomeActivity, R.string.mypainter_project_duplicated, Toast.LENGTH_SHORT).show()
                            refreshRecentDesigns()
                        }
                    }
                }
                MENU_DELETE -> showDeleteConfirmDialog(design)
            }
            true
        }
        popup.show()
    }

    private fun showRenameDialog(design: RecentDesign) {
        val input = EditText(this).apply {
            setText(design.title)
            setSelection(text.length)
            setSingleLine(true)
            val pad = (20 * resources.displayMetrics.density).toInt()
            setPadding(pad, pad, pad, pad)
        }
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.mypainter_project_rename_title)
            .setView(input)
            .setPositiveButton(R.string.mypainter_action_save) { _, _ ->
                val newTitle = input.text?.toString().orEmpty().trim()
                if (newTitle.isNotEmpty()) {
                    uiScope.launch(Dispatchers.IO) {
                        store.renameProject(design.id, newTitle)
                        withContext(Dispatchers.Main) {
                            refreshRecentDesigns()
                        }
                    }
                }
            }
            .setNegativeButton(R.string.mypainter_action_cancel, null)
            .show()
    }

    private fun showDeleteConfirmDialog(design: RecentDesign) {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.mypainter_project_delete_title)
            .setMessage(getString(R.string.mypainter_project_delete_message, design.title))
            .setPositiveButton(R.string.mypainter_project_delete) { _, _ ->
                uiScope.launch(Dispatchers.IO) {
                    store.deleteProject(design.id)
                    withContext(Dispatchers.Main) {
                        Toast.makeText(this@HomeActivity, R.string.mypainter_project_deleted, Toast.LENGTH_SHORT).show()
                        refreshRecentDesigns()
                    }
                }
            }
            .setNegativeButton(R.string.mypainter_action_cancel, null)
            .show()
    }

    private fun showSettingsSheet() {
        val sheet = BottomSheetDialog(this)
        val view = layoutInflater.inflate(R.layout.sheet_mypainter_settings, null)
        sheet.setContentView(view)

        val langGroup = view.findViewById<ChipGroup>(R.id.mypainter_settings_lang_group)
        when (LanguageHelper.getCurrentLanguage()) {
            AppLanguage.BENGALI -> langGroup.check(R.id.mypainter_lang_bn)
            AppLanguage.ENGLISH -> langGroup.check(R.id.mypainter_lang_en)
            AppLanguage.SYSTEM -> langGroup.check(R.id.mypainter_lang_system)
        }
        view.findViewById<Chip>(R.id.mypainter_lang_bn).setOnClickListener {
            sheet.dismiss()
            LanguageHelper.setLanguage(this, AppLanguage.BENGALI)
        }
        view.findViewById<Chip>(R.id.mypainter_lang_en).setOnClickListener {
            sheet.dismiss()
            LanguageHelper.setLanguage(this, AppLanguage.ENGLISH)
        }
        view.findViewById<Chip>(R.id.mypainter_lang_system).setOnClickListener {
            sheet.dismiss()
            LanguageHelper.setLanguage(this, AppLanguage.SYSTEM)
        }

        val themeGroup = view.findViewById<ChipGroup>(R.id.mypainter_settings_theme_group)
        when (LanguageHelper.getThemeMode(this)) {
            ThemeMode.LIGHT -> themeGroup.check(R.id.mypainter_theme_light)
            ThemeMode.DARK -> themeGroup.check(R.id.mypainter_theme_dark)
            ThemeMode.SYSTEM -> themeGroup.check(R.id.mypainter_theme_system)
        }
        view.findViewById<Chip>(R.id.mypainter_theme_light).setOnClickListener {
            sheet.dismiss()
            LanguageHelper.setThemeMode(this, ThemeMode.LIGHT)
        }
        view.findViewById<Chip>(R.id.mypainter_theme_dark).setOnClickListener {
            sheet.dismiss()
            LanguageHelper.setThemeMode(this, ThemeMode.DARK)
        }
        view.findViewById<Chip>(R.id.mypainter_theme_system).setOnClickListener {
            sheet.dismiss()
            LanguageHelper.setThemeMode(this, ThemeMode.SYSTEM)
        }

        view.findViewById<View>(R.id.mypainter_settings_open_editor).setOnClickListener {
            sheet.dismiss()
            val intent = Intent(this, MainActivity::class.java).apply {
                putExtra(EditorLaunchContract.EXTRA_OPENED_FROM_HOME, true)
            }
            startActivity(intent)
        }

        view.findViewById<View>(R.id.mypainter_settings_about).setOnClickListener {
            sheet.dismiss()
            showAboutDialog()
        }

        view.findViewById<View>(R.id.mypainter_settings_licences).setOnClickListener {
            sheet.dismiss()
            if (!supportFragmentManager.isStateSaved) {
                LicencesDialog().show(supportFragmentManager, TAG_LICENCES)
            }
        }

        sheet.show()
    }

    private fun showAboutDialog() {
        val versionName = runCatching {
            val info = if (Build.VERSION.SDK_INT >= 33) {
                packageManager.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                packageManager.getPackageInfo(packageName, 0)
            }
            info.versionName.orEmpty()
        }.getOrDefault("")

        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.mypainter_settings_about)
            .setMessage(getString(R.string.mypainter_about_summary, versionName))
            .setNeutralButton(R.string.mypainter_settings_licences) { _, _ ->
                if (!supportFragmentManager.isStateSaved) {
                    LicencesDialog().show(supportFragmentManager, TAG_LICENCES)
                }
            }
            .setPositiveButton(R.string.mypainter_action_ok, null)
            .show()
    }

    companion object {
        private const val MENU_OPEN = 1
        private const val MENU_RENAME = 2
        private const val MENU_DUPLICATE = 3
        private const val MENU_DELETE = 4
        private const val TAG_LICENCES = "mypainter_home_licences"
    }
}
