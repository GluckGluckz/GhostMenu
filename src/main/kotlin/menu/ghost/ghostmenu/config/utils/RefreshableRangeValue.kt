/*
 * This file is part of Ghost Menu (https://github.com/GluckGluckz/GhostMenu)
 *
 * Copyright (c) 2015 - 2026 Ghost Menu Team
 *
 * Ghost Menu is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Ghost Menu is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with Ghost Menu. If not, see <https://www.gnu.org/licenses/>.
 */

package menu.ghost.ghostmenu.config.utils

import menu.ghost.ghostmenu.config.types.Value
import menu.ghost.ghostmenu.utils.kotlin.random

interface RefreshableIntState {
    val current: Int
    fun refresh()
}

interface RefreshableFloatState {
    val current: Float
    fun refresh()
}

fun Value<IntRange>.asRefreshable(): RefreshableIntState = object : RefreshableIntState {
    init {
        onChanged { refresh() }
    }

    override var current = get().random()
        private set

    override fun refresh() {
        current = get().random()
    }
}

fun Value<ClosedFloatingPointRange<Float>>.asRefreshable(): RefreshableFloatState = object : RefreshableFloatState {
    init {
        onChanged { refresh() }
    }

    override var current = get().random()
        private set

    override fun refresh() {
        current = get().random()
    }
}
