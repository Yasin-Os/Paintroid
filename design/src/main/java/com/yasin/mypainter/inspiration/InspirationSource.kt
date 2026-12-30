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
package com.yasin.mypainter.inspiration

import androidx.annotation.ColorInt
import androidx.annotation.StringRes
import com.yasin.mypainter.design.R
import java.net.URLEncoder
import java.util.Locale

data class InspirationSource(
    val id: String,
    @StringRes val titleRes: Int,
    @StringRes val subtitleRes: Int,
    val url: String,
    val badgeLabel: String,
    @ColorInt val cardColor: Int
) {
    companion object {
        const val DEFAULT_URL = "https://www.pinterest.com/search/pins/?q=graphic+design+poster+inspiration"

        val CURATED: List<InspirationSource> = listOf(
            InspirationSource(
                id = "pinterest_posters",
                titleRes = R.string.mypainter_insp_pinterest_posters,
                subtitleRes = R.string.mypainter_insp_pinterest_posters_sub,
                url = "https://www.pinterest.com/search/pins/?q=graphic+design+poster+inspiration",
                badgeLabel = "Pinterest",
                cardColor = 0xFF0F6B5C.toInt()
            ),
            InspirationSource(
                id = "islamic_art",
                titleRes = R.string.mypainter_insp_islamic_art,
                subtitleRes = R.string.mypainter_insp_islamic_art_sub,
                url = "https://www.pinterest.com/search/pins/?q=islamic+poster+calligraphy+design",
                badgeLabel = "Pinterest",
                cardColor = 0xFF0A4D42.toInt()
            ),
            InspirationSource(
                id = "bangla_typography",
                titleRes = R.string.mypainter_insp_bangla_type,
                subtitleRes = R.string.mypainter_insp_bangla_type_sub,
                url = "https://www.pinterest.com/search/pins/?q=bengali+typography+poster+design",
                badgeLabel = "Pinterest",
                cardColor = 0xFF1A5E53.toInt()
            ),
            InspirationSource(
                id = "behance",
                titleRes = R.string.mypainter_insp_behance,
                subtitleRes = R.string.mypainter_insp_behance_sub,
                url = "https://www.behance.net/galleries/graphic-design",
                badgeLabel = "Behance",
                cardColor = 0xFF134B5F.toInt()
            ),
            InspirationSource(
                id = "dribbble",
                titleRes = R.string.mypainter_insp_dribbble,
                subtitleRes = R.string.mypainter_insp_dribbble_sub,
                url = "https://dribbble.com/shots/popular/illustration",
                badgeLabel = "Dribbble",
                cardColor = 0xFF28574A.toInt()
            )
        )

        fun buildPinterestSearchUrl(query: String): String {
            val clean = query.trim()
            if (clean.isEmpty()) return DEFAULT_URL
            val encoded = URLEncoder.encode(clean, "UTF-8")
            return "https://www.pinterest.com/search/pins/?q=$encoded"
        }

        fun isAllowedWebUrl(url: String?): Boolean {
            if (url.isNullOrBlank()) return false
            val lower = url.trim().lowercase(Locale.US)
            return lower.startsWith("https://") || lower.startsWith("http://")
        }
    }
}
