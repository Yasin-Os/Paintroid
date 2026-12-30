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
package com.yasin.mypainter.test

import androidx.test.espresso.IdlingRegistry
import androidx.test.espresso.IdlingResource
import com.yasin.mypainter.util.CountingIdlingResource
import java.util.IdentityHashMap

private class EspressoCountingIdlingResourceAdapter(
    private val delegate: CountingIdlingResource
) : IdlingResource {
    override fun getName(): String = delegate.name

    override fun isIdleNow(): Boolean = delegate.isIdleNow

    override fun registerIdleTransitionCallback(callback: IdlingResource.ResourceCallback?) {
        delegate.setIdleTransitionCallback(
            if (callback != null) {
                { callback.onTransitionToIdle() }
            } else {
                null
            }
        )
    }
}

private val adapterRegistry = IdentityHashMap<CountingIdlingResource, IdlingResource>()

@Synchronized
fun IdlingRegistry.register(resource: CountingIdlingResource?): Boolean {
    resource ?: return false
    val adapter = adapterRegistry.getOrPut(resource) {
        EspressoCountingIdlingResourceAdapter(resource)
    }
    return register(adapter)
}

@Synchronized
fun IdlingRegistry.unregister(resource: CountingIdlingResource?): Boolean {
    resource ?: return false
    val adapter = adapterRegistry.remove(resource) ?: return false
    return unregister(adapter)
}
