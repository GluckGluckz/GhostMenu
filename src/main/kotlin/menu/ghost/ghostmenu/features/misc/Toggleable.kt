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

package menu.ghost.ghostmenu.features.misc

interface Toggleable {

    var enabled: Boolean

    /**
     * The listener that will be called when the state is toggled. By default, it will
     * simply call [onEnabled] or [onDisabled] depending on the state.
     */
    fun onToggled(state: Boolean): Boolean {
        if (state) {
            onEnabled()
        } else {
            onDisabled()
        }

        return state
    }

    /**
     * Will be called when the state is toggled on.
     */
    fun onEnabled() { }

    /**
     * Will be called when the state is toggled off.
     */
    fun onDisabled() { }

}
