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

import com.yasin.mypainter.inspiration.InspirationSource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class HomeModelsTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun testCanvasPresetDimensionsValidation() {
        assertTrue(CanvasPreset.isValidDimension(64))
        assertTrue(CanvasPreset.isValidDimension(1080))
        assertTrue(CanvasPreset.isValidDimension(4096))
        assertFalse(CanvasPreset.isValidDimension(63))
        assertFalse(CanvasPreset.isValidDimension(0))
        assertFalse(CanvasPreset.isValidDimension(-100))
        assertFalse(CanvasPreset.isValidDimension(4097))
        assertTrue(CanvasPreset.ALL.any { it.isCustom })
        assertTrue(CanvasPreset.ALL.any { it.width == 1080 && it.height == 1080 })
        assertTrue(CanvasPreset.ALL.any { it.width == 1080 && it.height == 1920 })
    }

    @Test
    fun testStarterTemplateFilteringSupportsBengaliAndEnglishQueries() {
        val islamic = StarterTemplate.filter(TemplateCategory.ISLAMIC, "") { it.headlineEn }
        assertTrue(islamic.isNotEmpty())
        assertTrue(islamic.all { it.category == TemplateCategory.ISLAMIC })

        val eidByBn = StarterTemplate.filter(TemplateCategory.ALL, "ঈদ") { it.headlineBn }
        assertEquals(1, eidByBn.size)
        assertEquals("eid_emerald", eidByBn.first().id)

        val ytByEn = StarterTemplate.filter(TemplateCategory.ALL, "youtube") { it.headlineEn }
        assertEquals(1, ytByEn.size)
        assertEquals("yt_thumb", ytByEn.first().id)
    }

    @Test
    fun testRecentDesignStoreCrudAndSafeIdValidation() {
        assertTrue(RecentDesignStore.isSafeId("prj_abc123_XYZ-9"))
        assertFalse(RecentDesignStore.isSafeId("../secret"))
        assertFalse(RecentDesignStore.isSafeId("a/b"))
        assertFalse(RecentDesignStore.isSafeId(""))

        val store = RecentDesignStore(tempFolder.newFolder("projects"))
        assertTrue(store.listProjects().isEmpty())

        val first = store.createBlankProject("ঈদ পোস্টার", 1080, 1350, nowMs = 1000L)
        val second = store.createBlankProject("YouTube Thumb", 1280, 720, nowMs = 2000L)

        val listed = store.listProjects()
        assertEquals(2, listed.size)
        assertEquals(second.id, listed[0].id)
        assertEquals(first.id, listed[1].id)

        assertTrue(store.renameProject(first.id, "রমজান পোস্টার", nowMs = 3000L))
        val afterRename = store.listProjects()
        assertEquals(first.id, afterRename[0].id)
        assertEquals("রমজান পোস্টার", afterRename[0].title)

        val copy = store.duplicateProject(first.id, "কপি", nowMs = 4000L)
        assertNotNull(copy)
        assertEquals("রমজান পোস্টার (কপি)", copy!!.title)
        assertEquals(3, store.listProjects().size)

        assertTrue(store.deleteProject(second.id))
        assertEquals(2, store.listProjects().size)
        assertFalse(store.deleteProject("../invalid"))
    }

    @Test
    fun testInspirationSourceUrlSafetyAndSearchBuilder() {
        assertTrue(InspirationSource.CURATED.isNotEmpty())
        assertTrue(InspirationSource.CURATED.all { InspirationSource.isAllowedWebUrl(it.url) })

        assertTrue(InspirationSource.isAllowedWebUrl("https://www.pinterest.com/ideas/"))
        assertTrue(InspirationSource.isAllowedWebUrl("http://example.com"))
        assertFalse(InspirationSource.isAllowedWebUrl("javascript:alert(1)"))
        assertFalse(InspirationSource.isAllowedWebUrl("file:///etc/passwd"))
        assertFalse(InspirationSource.isAllowedWebUrl("intent://foo#Intent;end"))
        assertFalse(InspirationSource.isAllowedWebUrl(""))
        assertFalse(InspirationSource.isAllowedWebUrl(null))

        val searchUrl = InspirationSource.buildPinterestSearchUrl("Eid poster design")
        assertTrue(searchUrl.startsWith("https://www.pinterest.com/search/pins/?q="))
        assertTrue(searchUrl.contains("Eid"))
    }
}
