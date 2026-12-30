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
package com.yasin.mypainter.editor

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.os.Build
import android.util.Log
import org.catrobat.paintroid.MainActivity
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max
import kotlin.math.roundToInt

data class ProjectIndexEntry(
    val id: String,
    val title: String,
    val width: Int,
    val height: Int,
    val updatedAt: Long,
    val imageFileName: String,
    val thumbFileName: String
)

object ProjectIndexCodec {
    private val SAFE_ID_REGEX = Regex("^[a-zA-Z0-9_-]{1,64}$")

    fun isSafeId(id: String): Boolean = SAFE_ID_REGEX.matches(id)

    fun encode(entries: List<ProjectIndexEntry>): String {
        val sb = StringBuilder()
        sb.append('[')
        entries.forEachIndexed { idx, e ->
            if (idx > 0) sb.append(',')
            sb.append('{')
            sb.append("\"id\":\"").append(escape(e.id)).append("\",")
            sb.append("\"title\":\"").append(escape(e.title)).append("\",")
            sb.append("\"width\":").append(e.width).append(',')
            sb.append("\"height\":").append(e.height).append(',')
            sb.append("\"updatedAt\":").append(e.updatedAt).append(',')
            sb.append("\"imageFileName\":\"").append(escape(e.imageFileName)).append("\",")
            sb.append("\"thumbFileName\":\"").append(escape(e.thumbFileName)).append("\"")
            sb.append('}')
        }
        sb.append(']')
        return sb.toString()
    }

    fun decode(json: String): List<ProjectIndexEntry> {
        val result = mutableListOf<ProjectIndexEntry>()
        var i = 0
        val n = json.length
        while (i < n) {
            val objStart = json.indexOf('{', i)
            if (objStart < 0) break
            val objEnd = findObjectEnd(json, objStart)
            if (objEnd < 0) break
            parseObject(json.substring(objStart + 1, objEnd))?.let { result.add(it) }
            i = objEnd + 1
        }
        return result
    }

    private fun findObjectEnd(s: String, start: Int): Int {
        var inStr = false
        var escaped = false
        for (i in start + 1 until s.length) {
            val ch = s[i]
            if (escaped) {
                escaped = false
                continue
            }
            if (ch == '\\' && inStr) {
                escaped = true
            } else if (ch == '"') {
                inStr = !inStr
            } else if (ch == '}' && !inStr) {
                return i
            }
        }
        return -1
    }

    private fun parseObject(body: String): ProjectIndexEntry? {
        val fields = mutableMapOf<String, String>()
        var i = 0
        val n = body.length
        while (i < n) {
            val keyStart = body.indexOf('"', i)
            if (keyStart < 0) break
            val (key, afterKey) = readString(body, keyStart) ?: break
            val colon = body.indexOf(':', afterKey)
            if (colon < 0) break
            var vStart = colon + 1
            while (vStart < n && body[vStart].isWhitespace()) vStart++
            if (vStart >= n) break
            if (body[vStart] == '"') {
                val (v, afterV) = readString(body, vStart) ?: break
                fields[key] = v
                i = afterV
            } else {
                var vEnd = vStart
                while (vEnd < n && body[vEnd] != ',' && body[vEnd] != '}') vEnd++
                fields[key] = body.substring(vStart, vEnd).trim()
                i = vEnd + 1
            }
        }
        val id = fields["id"] ?: return null
        if (!isSafeId(id)) return null
        return ProjectIndexEntry(
            id = id,
            title = fields["title"].orEmpty().ifBlank { "Design" },
            width = fields["width"]?.toIntOrNull() ?: 1080,
            height = fields["height"]?.toIntOrNull() ?: 1080,
            updatedAt = fields["updatedAt"]?.toLongOrNull() ?: 0L,
            imageFileName = fields["imageFileName"].orEmpty().ifBlank { "$id.png" },
            thumbFileName = fields["thumbFileName"].orEmpty().ifBlank { "${id}_thumb.webp" }
        )
    }

    private fun readString(s: String, openQuote: Int): Pair<String, Int>? {
        val sb = StringBuilder()
        var i = openQuote + 1
        while (i < s.length) {
            val ch = s[i]
            if (ch == '\\' && i + 1 < s.length) {
                when (val next = s[i + 1]) {
                    '"' -> sb.append('"')
                    '\\' -> sb.append('\\')
                    'n' -> sb.append('\n')
                    'r' -> sb.append('\r')
                    't' -> sb.append('\t')
                    'u' -> {
                        if (i + 5 < s.length) {
                            val code = s.substring(i + 2, i + 6).toIntOrNull(16)
                            if (code != null) {
                                sb.append(code.toChar())
                                i += 4
                            }
                        }
                    }
                    else -> sb.append(next)
                }
                i += 2
            } else if (ch == '"') {
                return sb.toString() to (i + 1)
            } else {
                sb.append(ch)
                i++
            }
        }
        return null
    }

    private fun escape(value: String): String {
        val sb = StringBuilder(value.length + 8)
        for (ch in value) {
            when (ch) {
                '"' -> sb.append("\\\"")
                '\\' -> sb.append("\\\\")
                '\n' -> sb.append("\\n")
                '\r' -> sb.append("\\r")
                '\t' -> sb.append("\\t")
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }
}

object EditorLaunchContract {
    const val EXTRA_OPENED_FROM_HOME = "com.yasin.mypainter.extra.OPENED_FROM_HOME"
    const val EXTRA_PROJECT_ID = "com.yasin.mypainter.extra.PROJECT_ID"
    const val EXTRA_PROJECT_TITLE = "com.yasin.mypainter.extra.PROJECT_TITLE"
    const val EXTRA_PROJECT_FILE = "com.yasin.mypainter.extra.PROJECT_FILE"
    const val EXTRA_CANVAS_WIDTH = "com.yasin.mypainter.extra.CANVAS_WIDTH"
    const val EXTRA_CANVAS_HEIGHT = "com.yasin.mypainter.extra.CANVAS_HEIGHT"

    const val MIN_CANVAS_PX = 64
    const val MAX_CANVAS_PX = 4096

    const val PROJECTS_DIR_NAME = "mypainter_projects"
    const val INDEX_FILE_NAME = "index.json"

    private const val TAG = "EditorLaunchContract"
    private const val THUMB_MAX_PX = 360

    fun createNewCanvasIntent(
        context: Context,
        projectId: String,
        title: String,
        width: Int,
        height: Int
    ): Intent = Intent(context, MainActivity::class.java).apply {
        putExtra(EXTRA_OPENED_FROM_HOME, true)
        putExtra(EXTRA_PROJECT_ID, projectId)
        putExtra(EXTRA_PROJECT_TITLE, title)
        putExtra(EXTRA_CANVAS_WIDTH, width.coerceIn(MIN_CANVAS_PX, MAX_CANVAS_PX))
        putExtra(EXTRA_CANVAS_HEIGHT, height.coerceIn(MIN_CANVAS_PX, MAX_CANVAS_PX))
    }

    fun createOpenProjectIntent(
        context: Context,
        projectId: String,
        title: String,
        imageFilePath: String,
        width: Int,
        height: Int
    ): Intent = Intent(context, MainActivity::class.java).apply {
        putExtra(EXTRA_OPENED_FROM_HOME, true)
        putExtra(EXTRA_PROJECT_ID, projectId)
        putExtra(EXTRA_PROJECT_TITLE, title)
        putExtra(EXTRA_PROJECT_FILE, imageFilePath)
        putExtra(EXTRA_CANVAS_WIDTH, width.coerceIn(MIN_CANVAS_PX, MAX_CANVAS_PX))
        putExtra(EXTRA_CANVAS_HEIGHT, height.coerceIn(MIN_CANVAS_PX, MAX_CANVAS_PX))
    }

    @Suppress("DEPRECATION")
    fun persistProjectSnapshot(
        context: Context,
        projectId: String,
        title: String,
        bitmap: Bitmap
    ) {
        if (!ProjectIndexCodec.isSafeId(projectId) || bitmap.isRecycled) return
        try {
            val dir = File(context.filesDir, PROJECTS_DIR_NAME).apply { mkdirs() }
            val imageFile = File(dir, "$projectId.png")
            FileOutputStream(imageFile).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }

            val thumbFile = File(dir, "${projectId}_thumb.webp")
            val maxSide = max(bitmap.width, bitmap.height).coerceAtLeast(1)
            val scale = (THUMB_MAX_PX.toFloat() / maxSide.toFloat()).coerceAtMost(1f)
            val tw = (bitmap.width * scale).roundToInt().coerceAtLeast(1)
            val th = (bitmap.height * scale).roundToInt().coerceAtLeast(1)
            val scaled = if (scale < 1f) Bitmap.createScaledBitmap(bitmap, tw, th, true) else bitmap
            val format = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                Bitmap.CompressFormat.WEBP_LOSSY
            } else {
                Bitmap.CompressFormat.WEBP
            }
            FileOutputStream(thumbFile).use { out ->
                scaled.compress(format, 80, out)
            }
            if (scaled !== bitmap) {
                scaled.recycle()
            }

            val indexFile = File(dir, INDEX_FILE_NAME)
            val existing = if (indexFile.exists()) {
                runCatching { ProjectIndexCodec.decode(indexFile.readText(Charsets.UTF_8)) }
                    .getOrDefault(emptyList())
            } else {
                emptyList()
            }
            val updatedEntry = ProjectIndexEntry(
                id = projectId,
                title = title.ifBlank { "Design" },
                width = bitmap.width,
                height = bitmap.height,
                updatedAt = System.currentTimeMillis(),
                imageFileName = imageFile.name,
                thumbFileName = thumbFile.name
            )
            val merged = listOf(updatedEntry) + existing.filterNot { it.id == projectId }
            val tmp = File(dir, "$INDEX_FILE_NAME.tmp")
            tmp.writeText(ProjectIndexCodec.encode(merged), Charsets.UTF_8)
            if (!tmp.renameTo(indexFile)) {
                indexFile.writeText(ProjectIndexCodec.encode(merged), Charsets.UTF_8)
                tmp.delete()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to persist project snapshot for $projectId", e)
        }
    }
}
