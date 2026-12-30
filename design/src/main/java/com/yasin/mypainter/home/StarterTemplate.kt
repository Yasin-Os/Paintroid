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

enum class TemplateCategory(@StringRes val labelRes: Int) {
    ALL(R.string.mypainter_tpl_cat_all),
    ISLAMIC(R.string.mypainter_tpl_cat_islamic),
    SOCIAL(R.string.mypainter_tpl_cat_social),
    BUSINESS(R.string.mypainter_tpl_cat_business)
}

enum class TemplateStyle {
    EID_ARCH,
    RAMADAN_LANTERN,
    JUMUAH_IVORY,
    GREETING_RIBBON,
    SALE_POSTER,
    YOUTUBE_THUMB,
    MINIMAL_QUOTE,
    EVENT_BANNER
}

data class StarterTemplate(
    val id: String,
    @StringRes val titleRes: Int,
    val category: TemplateCategory,
    val width: Int,
    val height: Int,
    val style: TemplateStyle,
    val headlineBn: String,
    val headlineEn: String,
    val subtitleBn: String,
    val subtitleEn: String,
    val keywords: List<String>
) {
    fun matchesQuery(query: String, localizedTitle: String): Boolean {
        val trimmed = query.trim().lowercase()
        if (trimmed.isEmpty()) return true
        if (localizedTitle.lowercase().contains(trimmed)) return true
        if (headlineBn.lowercase().contains(trimmed)) return true
        if (headlineEn.lowercase().contains(trimmed)) return true
        return keywords.any { it.lowercase().contains(trimmed) }
    }

    fun dimensionsLabel(): String = "${width}×${height}"

    companion object {
        val ALL: List<StarterTemplate> = listOf(
            StarterTemplate(
                id = "eid_emerald",
                titleRes = R.string.mypainter_tpl_eid,
                category = TemplateCategory.ISLAMIC,
                width = 1080,
                height = 1350,
                style = TemplateStyle.EID_ARCH,
                headlineBn = "ঈদ মোবারক",
                headlineEn = "Eid Mubarak",
                subtitleBn = "আনন্দ ও শান্তির শুভেচ্ছা",
                subtitleEn = "Wishing you joy and peace",
                keywords = listOf("eid", "ঈদ", "islamic", "ইসলামিক", "mubarak", "মোবারক", "poster")
            ),
            StarterTemplate(
                id = "ramadan_gold",
                titleRes = R.string.mypainter_tpl_ramadan,
                category = TemplateCategory.ISLAMIC,
                width = 1080,
                height = 1080,
                style = TemplateStyle.RAMADAN_LANTERN,
                headlineBn = "রমজান মোবারক",
                headlineEn = "Ramadan Mubarak",
                subtitleBn = "বরকতময় মাহে রমজান",
                subtitleEn = "A blessed month of peace",
                keywords = listOf("ramadan", "রমজান", "islamic", "ইসলামিক", "lantern", "post")
            ),
            StarterTemplate(
                id = "jumuah_classic",
                titleRes = R.string.mypainter_tpl_jumuah,
                category = TemplateCategory.ISLAMIC,
                width = 1080,
                height = 1080,
                style = TemplateStyle.JUMUAH_IVORY,
                headlineBn = "জুম্মা মোবারক",
                headlineEn = "Jumu'ah Mubarak",
                subtitleBn = "শুভ জুম্মার শুভেচ্ছা",
                subtitleEn = "Blessed Friday wishes",
                keywords = listOf("jumuah", "jumma", "জুম্মা", "friday", "islamic", "ইসলামিক")
            ),
            StarterTemplate(
                id = "greeting_card",
                titleRes = R.string.mypainter_tpl_greeting,
                category = TemplateCategory.SOCIAL,
                width = 1080,
                height = 1350,
                style = TemplateStyle.GREETING_RIBBON,
                headlineBn = "আন্তরিক শুভেচ্ছা",
                headlineEn = "Warm Wishes",
                subtitleBn = "আপনার নাম বা বার্তা যোগ করুন",
                subtitleEn = "Add your name or message",
                keywords = listOf("greeting", "শুভেচ্ছা", "card", "কার্ড", "social", "wishes")
            ),
            StarterTemplate(
                id = "sale_poster",
                titleRes = R.string.mypainter_tpl_sale,
                category = TemplateCategory.BUSINESS,
                width = 1080,
                height = 1080,
                style = TemplateStyle.SALE_POSTER,
                headlineBn = "বিশেষ ছাড়",
                headlineEn = "Special Offer",
                subtitleBn = "সীমিত সময়ের জন্য ৫০% পর্যন্ত",
                subtitleEn = "Up to 50% off for a limited time",
                keywords = listOf("sale", "offer", "ছাড়", "বিশেষ", "business", "ব্যবসা", "shop", "poster")
            ),
            StarterTemplate(
                id = "yt_thumb",
                titleRes = R.string.mypainter_tpl_youtube,
                category = TemplateCategory.SOCIAL,
                width = 1280,
                height = 720,
                style = TemplateStyle.YOUTUBE_THUMB,
                headlineBn = "নতুন ভিডিও",
                headlineEn = "NEW VIDEO",
                subtitleBn = "এখানে শিরোনাম লিখুন",
                subtitleEn = "Add your headline here",
                keywords = listOf("youtube", "ইউটিউব", "thumbnail", "থাম্বনেইল", "video", "social")
            ),
            StarterTemplate(
                id = "quote_minimal",
                titleRes = R.string.mypainter_tpl_quote,
                category = TemplateCategory.SOCIAL,
                width = 1080,
                height = 1080,
                style = TemplateStyle.MINIMAL_QUOTE,
                headlineBn = "আজকের ভাবনা",
                headlineEn = "Thought of the Day",
                subtitleBn = "আপনার সুন্দর কথাটি এখানে লিখুন",
                subtitleEn = "Write your favorite quote here",
                keywords = listOf("quote", "ভাবনা", "minimal", "social", "post", "text")
            ),
            StarterTemplate(
                id = "event_banner",
                titleRes = R.string.mypainter_tpl_event,
                category = TemplateCategory.BUSINESS,
                width = 1640,
                height = 624,
                style = TemplateStyle.EVENT_BANNER,
                headlineBn = "অনুষ্ঠান আমন্ত্রণ",
                headlineEn = "Event Invitation",
                subtitleBn = "তারিখ • সময় • স্থান",
                subtitleEn = "Date • Time • Venue",
                keywords = listOf("event", "অনুষ্ঠান", "banner", "ব্যানার", "facebook", "cover", "business")
            )
        )

        fun filter(
            category: TemplateCategory,
            query: String,
            titleResolver: (StarterTemplate) -> String
        ): List<StarterTemplate> = ALL.filter { tpl ->
            val categoryMatch = category == TemplateCategory.ALL || tpl.category == category
            categoryMatch && tpl.matchesQuery(query, titleResolver(tpl))
        }
    }
}
