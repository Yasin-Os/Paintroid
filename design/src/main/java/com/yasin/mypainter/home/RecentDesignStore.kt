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

import android.content.Context
import android.graphics.Bitmap
import android.os.Build
import com.yasin.mypainter.editor.EditorLaunchContract
import com.yasin.mypainter.editor.ProjectIndexCodec
import com.yasin.mypainter.editor.ProjectIndexEntry
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import kotlin.math.max
import kotlin.math.roundToInt

data class RecentDesign(
    val id: String,
    val title: String,
    val width: Int,
    val height: Int,
    val updatedAt: Long,
    val imageFileName: String,
    val thumbFileName: String
) {
    fun dimensionsLabel(): String = "${width}×${height}"
}

class RecentDesignStore(private val rootDir: File) {

    constructor(context: Context) : this(File(context.filesDir, PROJECTS_DIR_NAME))

    private val indexFile: File
        get() = File(rootDir, EditorLaunchContract.INDEX_FILE_NAME)

    fun listProjects(): List<RecentDesign> {
        if (!indexFile.exists()) return emptyList()
        return runCatching {
            ProjectIndexCodec.decode(indexFile.readText(Charsets.UTF_8))
                .map { it.toRecentDesign() }
                .sortedByDescending { it.updatedAt }
        }.getOrDefault(emptyList())
    }

    fun getImageFile(design: RecentDesign): File = File(rootDir, design.imageFileName)

    fun getThumbFile(design: RecentDesign): File = File(rootDir, design.thumbFileName)

    fun createBlankProject(
        title: String,
        width: Int,
        height: Int,
        nowMs: Long = System.currentTimeMillis()
    ): RecentDesign {
        ensureDir()
        val id = generateId()
        val design = RecentDesign(
            id = id,
            title = title.ifBlank { "Design" },
            width = width,
            height = height,
            updatedAt = nowMs,
            imageFileName = "$id.png",
            thumbFileName = "${id}_thumb.webp"
        )
        upsertMetadata(design)
        return design
    }

    fun saveProjectBitmap(
        id: String,
        title: String,
        bitmap: Bitmap,
        nowMs: Long = System.currentTimeMillis()
    ): RecentDesign {
        require(isSafeId(id)) { "Invalid project id" }
        ensureDir()
        val imageFile = File(rootDir, "$id.png")
        FileOutputStream(imageFile).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        val thumbFile = File(rootDir, "${id}_thumb.webp")
        writeThumbnail(bitmap, thumbFile)

        val existing = listProjects().firstOrNull { it.id == id }
        val design = RecentDesign(
            id = id,
            title = title.ifBlank { existing?.title ?: "Design" },
            width = bitmap.width,
            height = bitmap.height,
            updatedAt = nowMs,
            imageFileName = imageFile.name,
            thumbFileName = thumbFile.name
        )
        upsertMetadata(design)
        return design
    }

    fun renameProject(id: String, newTitle: String, nowMs: Long = System.currentTimeMillis()): Boolean {
        val clean = newTitle.trim()
        if (clean.isEmpty() || !isSafeId(id)) return false
        val list = listProjects().toMutableList()
        val idx = list.indexOfFirst { it.id == id }
        if (idx < 0) return false
        list[idx] = list[idx].copy(title = clean, updatedAt = nowMs)
        writeIndex(list)
        return true
    }

    fun duplicateProject(
        id: String,
        copySuffix: String,
        nowMs: Long = System.currentTimeMillis()
    ): RecentDesign? {
        if (!isSafeId(id)) return null
        val source = listProjects().firstOrNull { it.id == id } ?: return null
        ensureDir()
        val newId = generateId()
        val newImageName = "$newId.png"
        val newThumbName = "${newId}_thumb.webp"

        val srcImg = getImageFile(source)
        if (srcImg.exists()) {
            srcImg.copyTo(File(rootDir, newImageName), overwrite = true)
        }
        val srcThumb = getThumbFile(source)
        if (srcThumb.exists()) {
            srcThumb.copyTo(File(rootDir, newThumbName), overwrite = true)
        }

        val copy = RecentDesign(
            id = newId,
            title = "${source.title} ($copySuffix)",
            width = source.width,
            height = source.height,
            updatedAt = nowMs,
            imageFileName = newImageName,
            thumbFileName = newThumbName
        )
        upsertMetadata(copy)
        return copy
    }

    fun deleteProject(id: String): Boolean {
        if (!isSafeId(id)) return false
        val list = listProjects().toMutableList()
        val target = list.firstOrNull { it.id == id } ?: return false
        list.remove(target)
        getImageFile(target).delete()
        getThumbFile(target).delete()
        writeIndex(list)
        return true
    }

    private fun upsertMetadata(design: RecentDesign) {
        val list = listProjects().filterNot { it.id == design.id }.toMutableList()
        list.add(0, design)
        writeIndex(list)
    }

    private fun writeIndex(designs: List<RecentDesign>) {
        ensureDir()
        val encoded = ProjectIndexCodec.encode(
            designs.sortedByDescending { it.updatedAt }.map { it.toEntry() }
        )
        val tmp = File(rootDir, "${EditorLaunchContract.INDEX_FILE_NAME}.tmp")
        tmp.writeText(encoded, Charsets.UTF_8)
        if (!tmp.renameTo(indexFile)) {
            indexFile.writeText(encoded, Charsets.UTF_8)
            tmp.delete()
        }
    }

    @Suppress("DEPRECATION")
    private fun writeThumbnail(source: Bitmap, target: File) {
        val maxSide = max(source.width, source.height).coerceAtLeast(1)
        val scale = (THUMB_MAX_PX.toFloat() / maxSide.toFloat()).coerceAtMost(1f)
        val tw = (source.width * scale).roundToInt().coerceAtLeast(1)
        val th = (source.height * scale).roundToInt().coerceAtLeast(1)
        val scaled = if (scale < 1f) Bitmap.createScaledBitmap(source, tw, th, true) else source
        val format = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Bitmap.CompressFormat.WEBP_LOSSY
        } else {
            Bitmap.CompressFormat.WEBP
        }
        FileOutputStream(target).use { out ->
            scaled.compress(format, 80, out)
        }
        if (scaled !== source) {
            scaled.recycle()
        }
    }

    private fun ensureDir() {
        if (!rootDir.exists()) {
            rootDir.mkdirs()
        }
    }

    private fun ProjectIndexEntry.toRecentDesign() = RecentDesign(
        id = id,
        title = title,
        width = width,
        height = height,
        updatedAt = updatedAt,
        imageFileName = imageFileName,
        thumbFileName = thumbFileName
    )

    private fun RecentDesign.toEntry() = ProjectIndexEntry(
        id = id,
        title = title,
        width = width,
        height = height,
        updatedAt = updatedAt,
        imageFileName = imageFileName,
        thumbFileName = thumbFileName
    )

    companion object {
        const val PROJECTS_DIR_NAME = EditorLaunchContract.PROJECTS_DIR_NAME
        private const val THUMB_MAX_PX = 360

        fun isSafeId(id: String): Boolean = ProjectIndexCodec.isSafeId(id)

        fun generateId(): String = "prj_${UUID.randomUUID().toString().replace("-", "").take(12)}"
    }
}
