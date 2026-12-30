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
package org.catrobat.paintroid.test.ui

import android.content.Context
import android.content.pm.ActivityInfo
import android.graphics.Color
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.nhaarman.mockitokotlin2.mock
import com.nhaarman.mockitokotlin2.verify
import com.nhaarman.mockitokotlin2.whenever
import org.catrobat.paintroid.R
import org.catrobat.paintroid.ui.viewholder.BottomNavigationViewHolder
import org.junit.Assert.assertSame
import org.junit.Test

class BottomNavigationViewHolderTest {

    @Test
    fun testResolvesMaterial112IconIdWhenLegacyIconIdIsNull() {
        val layout = mock<View>()
        val bottomNav = mock<BottomNavigationView>()
        val colorItemView = mock<ViewGroup>()
        val iconView = mock<ImageView>()
        val context = mock<Context>()

        whenever(layout.findViewById<BottomNavigationView>(R.id.pocketpaint_bottom_navigation))
            .thenReturn(bottomNav)
        whenever(bottomNav.findViewById<View>(R.id.action_color_picker))
            .thenReturn(colorItemView)
        whenever(
            colorItemView.findViewById<ImageView>(
                com.google.android.material.R.id.navigation_bar_item_icon_view
            )
        ).thenReturn(iconView)
        whenever(colorItemView.findViewById<ImageView>(R.id.icon)).thenReturn(null)

        val holder = BottomNavigationViewHolder(
            layout,
            ActivityInfo.SCREEN_ORIENTATION_PORTRAIT,
            context
        )
        holder.setColorButtonColor(Color.GREEN)
        holder.enableColorItemView(true)

        verify(iconView).setColorFilter(Color.GREEN)
        verify(colorItemView).isClickable = true
    }

    @Test
    fun testFallsBackToLegacyIconIdAndNestedImageView() {
        val legacyItem = mock<ViewGroup>()
        val legacyIcon = mock<ImageView>()
        whenever(
            legacyItem.findViewById<ImageView>(
                com.google.android.material.R.id.navigation_bar_item_icon_view
            )
        ).thenReturn(null)
        whenever(legacyItem.findViewById<ImageView>(R.id.icon)).thenReturn(legacyIcon)
        assertSame(legacyIcon, BottomNavigationViewHolder.resolveColorButton(legacyItem))

        val nestedContainer = mock<ViewGroup>()
        val nestedIcon = mock<ImageView>()
        whenever(
            nestedContainer.findViewById<ImageView>(
                com.google.android.material.R.id.navigation_bar_item_icon_view
            )
        ).thenReturn(null)
        whenever(nestedContainer.findViewById<ImageView>(R.id.icon)).thenReturn(null)
        whenever(nestedContainer.childCount).thenReturn(1)
        whenever(nestedContainer.getChildAt(0)).thenReturn(nestedIcon)
        assertSame(nestedIcon, BottomNavigationViewHolder.resolveColorButton(nestedContainer))
    }

    @Test
    fun testDoesNotCrashWhenColorItemOrIconMissing() {
        val layout = mock<View>()
        val bottomNav = mock<BottomNavigationView>()
        val context = mock<Context>()

        whenever(layout.findViewById<BottomNavigationView>(R.id.pocketpaint_bottom_navigation))
            .thenReturn(bottomNav)

        val holder = BottomNavigationViewHolder(
            layout,
            ActivityInfo.SCREEN_ORIENTATION_PORTRAIT,
            context
        )
        holder.setColorButtonColor(Color.RED)
        holder.enableColorItemView(false)
    }
}
