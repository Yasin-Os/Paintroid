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
package com.yasin.mypainter.util

import java.util.concurrent.atomic.AtomicInteger

class CountingIdlingResource(val name: String) {
    private val counter = AtomicInteger(0)

    @Volatile
    private var idleTransitionCallback: (() -> Unit)? = null

    val isIdleNow: Boolean
        get() = counter.get() == 0

    fun increment() {
        counter.getAndIncrement()
    }

    fun decrement() {
        val counterVal = counter.decrementAndGet()
        if (counterVal == 0) {
            idleTransitionCallback?.invoke()
        }
        require(counterVal >= 0) { "Counter has been corrupted! counterVal=$counterVal" }
    }

    fun setIdleTransitionCallback(callback: (() -> Unit)?) {
        idleTransitionCallback = callback
    }
}
