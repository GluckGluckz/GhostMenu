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
package menu.ghost.ghostmenu.integration.interop.persistant

import menu.ghost.ghostmenu.config.ConfigSystem
import menu.ghost.ghostmenu.config.types.Config
import java.util.concurrent.ConcurrentHashMap

object PersistentLocalStorage : Config("storage") {

    val map by value("map", ConcurrentHashMap<String, String>())

    init {
        ConfigSystem.root(this)
    }

    operator fun set(name: String, value: Boolean) {
        map[name] = value.toString()
    }

    operator fun set(name: String, value: Int) {
        map[name] = value.toString()
    }

}
