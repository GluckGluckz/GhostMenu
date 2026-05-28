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
package menu.ghost.ghostmenu.features.module.modules.movement.spider

import menu.ghost.ghostmenu.features.module.ClientModule
import menu.ghost.ghostmenu.features.module.ModuleCategories
import menu.ghost.ghostmenu.features.module.modules.movement.spider.modes.SpiderPolar29thMarch2025
import menu.ghost.ghostmenu.features.module.modules.movement.spider.modes.SpiderVanilla
import menu.ghost.ghostmenu.features.module.modules.movement.spider.modes.SpiderVulcan288

object ModuleSpider : ClientModule("Spider", ModuleCategories.MOVEMENT, aliases = listOf("WallClimb")) {

    internal val modes = choices("Mode", SpiderVanilla, arrayOf(
        SpiderVanilla,
        SpiderPolar29thMarch2025,
        SpiderVulcan288
    ))
}

