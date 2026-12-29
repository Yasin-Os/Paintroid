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
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.catrobat.paintroid.ui

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.appcompat.app.AppCompatDialogFragment
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.Fragment
import com.yasin.mypainter.dialog.LicencesDialog
import org.catrobat.paintroid.FileIO
import org.catrobat.paintroid.MainActivity
import org.catrobat.paintroid.R
import org.catrobat.paintroid.UserPreferences
import org.catrobat.paintroid.colorpicker.ColorPickerDialog
import org.catrobat.paintroid.colorpicker.OnColorPickedListener
import org.catrobat.paintroid.command.CommandFactory
import org.catrobat.paintroid.command.implementation.DefaultCommandFactory
import org.catrobat.paintroid.common.ABOUT_DIALOG_FRAGMENT_TAG
import org.catrobat.paintroid.common.ADVANCED_SETTINGS_DIALOG_FRAGMENT_TAG
import org.catrobat.paintroid.common.COLOR_PICKER_DIALOG_TAG
import org.catrobat.paintroid.common.INDETERMINATE_PROGRESS_DIALOG_TAG
import org.catrobat.paintroid.common.JPG_INFORMATION_DIALOG_TAG
import org.catrobat.paintroid.common.LICENCES_DIALOG_FRAGMENT_TAG
import org.catrobat.paintroid.common.LOAD_DIALOG_FRAGMENT_TAG
import org.catrobat.paintroid.common.MainActivityConstants.ActivityRequestCode
import org.catrobat.paintroid.common.ORA_INFORMATION_DIALOG_TAG
import org.catrobat.paintroid.common.OVERWRITE_INFORMATION_DIALOG_TAG
import org.catrobat.paintroid.common.PAINTROID_PICTURE_PATH
import org.catrobat.paintroid.common.PERMISSION_DIALOG_FRAGMENT_TAG
import org.catrobat.paintroid.common.PERMISSION_EXTERNAL_STORAGE_SAVE_COPY
import org.catrobat.paintroid.common.PNG_INFORMATION_DIALOG_TAG
import org.catrobat.paintroid.common.SAVE_DIALOG_FRAGMENT_TAG
import org.catrobat.paintroid.common.SAVE_INFORMATION_DIALOG_TAG
import org.catrobat.paintroid.common.SAVE_QUESTION_FRAGMENT_TAG
import org.catrobat.paintroid.common.SCALE_IMAGE_FRAGMENT_TAG
import org.catrobat.paintroid.common.ZOOM_WINDOW_SETTINGS_DIALOG_FRAGMENT_TAG
import org.catrobat.paintroid.contract.MainActivityContracts
import org.catrobat.paintroid.dialog.AboutDialog
import org.catrobat.paintroid.dialog.AdvancedSettingsDialog
import org.catrobat.paintroid.dialog.IndeterminateProgressDialog
import org.catrobat.paintroid.dialog.InfoDialog
import org.catrobat.paintroid.dialog.JpgInfoDialog
import org.catrobat.paintroid.dialog.OraInfoDialog
import org.catrobat.paintroid.dialog.OverwriteDialog
import org.catrobat.paintroid.dialog.PermanentDenialPermissionInfoDialog
import org.catrobat.paintroid.dialog.PermissionInfoDialog
import org.catrobat.paintroid.dialog.PermissionInfoDialog.PermissionType
import org.catrobat.paintroid.dialog.PngInfoDialog
import org.catrobat.paintroid.dialog.SaveBeforeFinishDialog
import org.catrobat.paintroid.dialog.SaveBeforeLoadImageDialog
import org.catrobat.paintroid.dialog.SaveBeforeNewImageDialog
import org.catrobat.paintroid.dialog.SaveInformationDialog
import org.catrobat.paintroid.dialog.ScaleImageOnLoadDialog
import org.catrobat.paintroid.dialog.ZoomWindowSettingsDialog
import org.catrobat.paintroid.tools.ToolReference
import org.catrobat.paintroid.tools.ToolType

class MainActivityNavigator(
    private val mainActivity: MainActivity,
    private val toolReference: ToolReference
) : MainActivityContracts.Navigator {
    override val isSdkAboveOrEqualM: Boolean
        @SuppressLint("AnnotateVersionCheck")
        get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.M
    override val isSdkAboveOrEqualQ: Boolean
        @SuppressLint("AnnotateVersionCheck")
        get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q

    override val isSdkAboveOrEqualT: Boolean
        @SuppressLint("AnnotateVersionCheck")
        get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

    private var commandFactory: CommandFactory = DefaultCommandFactory()

    private fun showDialogFragmentSafely(dialog: DialogFragment, tag: String) {
        val fragmentManager = mainActivity.supportFragmentManager
        if (!fragmentManager.isStateSaved) {
            dialog.show(fragmentManager, tag)
        }
    }

    private fun findFragmentByTag(tag: String): Fragment? =
        mainActivity.supportFragmentManager.findFragmentByTag(tag)

    private fun setupColorPickerDialogListeners(dialog: ColorPickerDialog) {
        dialog.addOnColorPickedListener(object : OnColorPickedListener {
            override fun colorChanged(color: Int) {
                val command = commandFactory.createColorChangedCommand(toolReference.tool, mainActivity, color)
                mainActivity.model.colorHistory.addColor(color)

                if (toolReference.tool?.toolType != ToolType.CLIP) {
                    mainActivity.commandManager.addCommand(command)
                } else {
                    mainActivity.commandManager.addCommandWithoutUndo(command)
                }
            }
        })

        mainActivity.presenter.bitmap?.let { dialog.setBitmap(it) }
    }

    private fun getFileName(uri: Uri?): String? {
        uri ?: return null
        var result: String? = null
        if (uri.scheme == "content") {
            val queryCursor = mainActivity.contentResolver.query(uri, null, null, null, null)
            queryCursor.use { cursor ->
                if (cursor != null && cursor.moveToFirst()) {
                    result = cursor.getString(cursor.getColumnIndexOrThrow(OpenableColumns.DISPLAY_NAME))
                }
            }
        }
        if (result == null) {
            result = uri.path
            val cut = result?.lastIndexOf('/')
            if (cut != null && cut != -1) {
                result = result?.substring(cut + 1)
            }
        }
        return result
    }

    override fun showColorPickerDialog() {
        if (findFragmentByTag(COLOR_PICKER_DIALOG_TAG) == null) {
            toolReference.tool?.let {
                val dialog = ColorPickerDialog.newInstance(
                    it.drawPaint.color,
                    mainActivity.model.isOpenedFromCatroid,
                    mainActivity.model.isOpenedFromFormulaEditorInCatroid,
                    mainActivity.model.colorHistory
                )
                setupColorPickerDialogListeners(dialog)
                showDialogFragmentSafely(dialog, COLOR_PICKER_DIALOG_TAG)
            }
        }
    }

    override fun startLoadImageActivity(@ActivityRequestCode requestCode: Int) {
        val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
            type = "*/*"
            flags = Intent.FLAG_ACTIVITY_NEW_DOCUMENT
        }
        mainActivity.startActivityForResult(intent, requestCode)
    }

    override fun startImportImageActivity(@ActivityRequestCode requestCode: Int) {
        val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
            type = "image/*"
            flags = Intent.FLAG_ACTIVITY_NEW_DOCUMENT
        }
        mainActivity.startActivityForResult(intent, requestCode)
    }

    override fun startShareImageActivity(bitmap: Bitmap?) {
        val uri = FileIO.saveBitmapToCache(bitmap, mainActivity, "image") ?: return
        val shareIntent = Intent().apply {
            putExtra(Intent.EXTRA_STREAM, uri)
            setDataAndType(uri, mainActivity.contentResolver.getType(uri))
            flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
            action = Intent.ACTION_SEND
        }
        val chooserTitle = mainActivity.resources.getString(R.string.share_image_via_text)
        mainActivity.startActivity(Intent.createChooser(shareIntent, chooserTitle))
    }

    override fun showAboutDialog() {
        showDialogFragmentSafely(AboutDialog(), ABOUT_DIALOG_FRAGMENT_TAG)
    }

    override fun showLicencesDialog() {
        showDialogFragmentSafely(LicencesDialog(), LICENCES_DIALOG_FRAGMENT_TAG)
    }

    override fun showZoomWindowSettingsDialog(sharedPreferences: UserPreferences) {
        val zoomWindowSettingsDialog = ZoomWindowSettingsDialog(sharedPreferences)
        showDialogFragmentSafely(zoomWindowSettingsDialog, ZOOM_WINDOW_SETTINGS_DIALOG_FRAGMENT_TAG)
    }

    override fun showAdvancedSettingsDialog() {
        val advancedSettingsDialog = AdvancedSettingsDialog()
        showDialogFragmentSafely(advancedSettingsDialog, ADVANCED_SETTINGS_DIALOG_FRAGMENT_TAG)
    }

    override fun showOverwriteDialog(permissionCode: Int, isExport: Boolean) {
        mainActivity.idlingResource.increment()
        val overwriteDialog = OverwriteDialog.newInstance(permissionCode, isExport)
        showDialogFragmentSafely(overwriteDialog, OVERWRITE_INFORMATION_DIALOG_TAG)
        mainActivity.idlingResource.decrement()
    }

    override fun showPngInformationDialog() {
        showDialogFragmentSafely(PngInfoDialog(), PNG_INFORMATION_DIALOG_TAG)
    }

    override fun showJpgInformationDialog() {
        showDialogFragmentSafely(JpgInfoDialog(), JPG_INFORMATION_DIALOG_TAG)
    }

    override fun showOraInformationDialog() {
        showDialogFragmentSafely(OraInfoDialog(), ORA_INFORMATION_DIALOG_TAG)
    }

    override fun showIndeterminateProgressDialog() {
        val progressDialogFragment = IndeterminateProgressDialog()
        showDialogFragmentSafely(progressDialogFragment, INDETERMINATE_PROGRESS_DIALOG_TAG)
    }

    override fun dismissIndeterminateProgressDialog() {
        val progressDialogFragment =
            findFragmentByTag(INDETERMINATE_PROGRESS_DIALOG_TAG) as DialogFragment?
        progressDialogFragment?.dismiss()
    }

    override fun returnToPocketCode(path: String?) {
        val resultIntent = Intent()
        resultIntent.putExtra(PAINTROID_PICTURE_PATH, path)
        mainActivity.setResult(Activity.RESULT_OK, resultIntent)
        mainActivity.finish()
    }

    override fun showToast(resId: Int, duration: Int) {
        ToastFactory.makeText(mainActivity, resId, duration).show()
    }

    override fun showToast(msg: String, duration: Int) {
        ToastFactory.makeText(mainActivity, msg, duration).show()
    }

    override fun showSaveErrorDialog() {
        val dialog: AppCompatDialogFragment = InfoDialog.newInstance(
            InfoDialog.DialogType.WARNING,
            R.string.dialog_error_sdcard_text,
            R.string.dialog_error_save_title
        )
        showDialogFragmentSafely(dialog, SAVE_DIALOG_FRAGMENT_TAG)
    }

    override fun showLoadErrorDialog() {
        val dialog: AppCompatDialogFragment = InfoDialog.newInstance(
            InfoDialog.DialogType.WARNING,
            R.string.dialog_loading_image_failed_title,
            R.string.dialog_loading_image_failed_text
        )
        showDialogFragmentSafely(dialog, LOAD_DIALOG_FRAGMENT_TAG)
    }

    override fun showRequestPermissionRationaleDialog(
        permissionType: PermissionType,
        permissions: Array<String>,
        requestCode: Int
    ) {
        val dialog: AppCompatDialogFragment =
            PermissionInfoDialog.newInstance(permissionType, permissions, requestCode)
        showDialogFragmentSafely(dialog, PERMISSION_DIALOG_FRAGMENT_TAG)
    }

    override fun showRequestPermanentlyDeniedPermissionRationaleDialog() {
        val dialog: AppCompatDialogFragment = PermanentDenialPermissionInfoDialog.newInstance(
            mainActivity.packageName
        )
        showDialogFragmentSafely(dialog, PERMISSION_DIALOG_FRAGMENT_TAG)
    }

    override fun askForPermission(permissions: Array<String>, requestCode: Int) {
        ActivityCompat.requestPermissions(mainActivity, permissions, requestCode)
    }

    override fun doIHavePermission(permission: String): Boolean =
        ContextCompat.checkSelfPermission(
            mainActivity,
            permission
        ) == PackageManager.PERMISSION_GRANTED

    override fun isPermissionPermanentlyDenied(permissions: Array<String>): Boolean =
        !ActivityCompat.shouldShowRequestPermissionRationale(mainActivity, permissions[0])

    override fun finishActivity() {
        mainActivity.finish()
    }

    override fun showSaveBeforeFinishDialog() {
        val dialog: AppCompatDialogFragment = SaveBeforeFinishDialog()
        showDialogFragmentSafely(dialog, SAVE_QUESTION_FRAGMENT_TAG)
    }

    override fun showSaveBeforeNewImageDialog() {
        val dialog: AppCompatDialogFragment = SaveBeforeNewImageDialog()
        showDialogFragmentSafely(dialog, SAVE_QUESTION_FRAGMENT_TAG)
    }

    override fun showSaveBeforeLoadImageDialog() {
        val dialog: AppCompatDialogFragment = SaveBeforeLoadImageDialog()
        showDialogFragmentSafely(dialog, SAVE_QUESTION_FRAGMENT_TAG)
    }

    override fun showScaleImageRequestDialog(uri: Uri?, requestCode: Int) {
        uri ?: return
        val dialog: AppCompatDialogFragment = ScaleImageOnLoadDialog.newInstance(uri, requestCode)
        showDialogFragmentSafely(dialog, SCALE_IMAGE_FRAGMENT_TAG)
    }

    @SuppressLint("VisibleForTests")
    override fun showSaveImageInformationDialogWhenStandalone(
        permissionCode: Int,
        imageNumber: Int,
        isExport: Boolean
    ) {
        val uri = mainActivity.model.savedPictureUri
        if (uri != null && permissionCode != PERMISSION_EXTERNAL_STORAGE_SAVE_COPY) {
            FileIO.parseFileName(uri, mainActivity.contentResolver)
        }
        if (!isExport && mainActivity.model.isOpenedFromCatroid) {
            val name = getFileName(uri)
            if (name != null && (name.endsWith(FileIO.FileType.JPG.value) || name.endsWith("jpeg"))) {
                FileIO.compressFormat = Bitmap.CompressFormat.JPEG
                FileIO.fileType = FileIO.FileType.JPG
            } else {
                FileIO.compressFormat = Bitmap.CompressFormat.PNG
                FileIO.fileType = FileIO.FileType.PNG
            }
            FileIO.filename = "image$imageNumber"
            FileIO.catroidFlag = true
            mainActivity.presenter.switchBetweenVersions(permissionCode, isExport)
            return
        }
        var isStandard = false
        if (permissionCode == PERMISSION_EXTERNAL_STORAGE_SAVE_COPY) {
            isStandard = true
        }
        val saveInfoDialog =
            SaveInformationDialog.newInstance(permissionCode, imageNumber, isStandard, isExport)
        showDialogFragmentSafely(saveInfoDialog, SAVE_INFORMATION_DIALOG_TAG)
    }

    override fun showToolChangeToast(offset: Int, idRes: Int) {
        var currentOffset = offset
        val toolNameToast = ToastFactory.makeText(mainActivity, idRes, Toast.LENGTH_SHORT)
        if (mainActivity.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) {
            currentOffset = 0
        }
        if (currentOffset >= 0) {
            toolNameToast.show()
        } else {
            toolNameToast.show()
        }
    }

    override fun broadcastAddPictureToGallery(uri: Uri) {
        val mediaScanIntent = Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE)
        mediaScanIntent.data = uri
        mainActivity.sendBroadcast(mediaScanIntent)
    }

    override fun restoreFragmentListeners() {
        val fragment = findFragmentByTag(COLOR_PICKER_DIALOG_TAG)
        if (fragment != null) {
            setupColorPickerDialogListeners(fragment as ColorPickerDialog)
        }
    }

    override fun setAntialiasingOnToolPaint() {
        mainActivity.toolPaint.setAntialiasing()
    }

    override fun setMaskFilterToNull() {
        mainActivity.toolPaint.paint.maskFilter = null
        mainActivity.toolPaint.previewPaint.maskFilter = null
        toolReference.tool?.let {
            mainActivity.toolPaint.paint.alpha = it.drawPaint.alpha
            mainActivity.toolPaint.previewPaint.alpha = it.drawPaint.alpha
        }
    }
}
