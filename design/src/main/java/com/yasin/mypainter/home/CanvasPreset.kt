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

import androidx.annotation.StringRes
import com.yasin.mypainter.design.R

data class CanvasPreset(
    val id: String,
    @StringRes val labelRes: Int,
    val width: Int,
    val height: Int,
    val isCustom: Boolean = false
) {
    fun dimensionsLabel(): String = "${width}×${height}"

    companion object {
        const val MIN_CANVAS_PX = 64
        const val MAX_CANVAS_PX = 4096

        fun isValidDimension(value: Int): Boolean = value in MIN_CANVAS_PX..MAX_CANVAS_PX

        val ALL: List<CanvasPreset> = listOf(
            CanvasPreset("square_post", R.string.mypainter_preset_square, 1080, 1080),
            CanvasPreset("portrait_post", R.string.mypainter_preset_portrait, 1080, 1350),
            CanvasPreset("story", R.string.mypainter_preset_story, 1080, 1920),
            CanvasPreset("fb_cover", R.string.mypainter_preset_fb_cover, 1640, 624),
            CanvasPreset("yt_thumb", R.string.mypainter_preset_yt_thumb, 1280, 720),
            CanvasPreset("a4_150dpi", R.string.mypainter_preset_a4, 1240, 1754),
            CanvasPreset("custom", R.string.mypainter_preset_custom, 0, 0, isCustom = true)
        )
    }
}
