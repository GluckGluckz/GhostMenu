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

package menu.ghost.ghostmenu.integration.theme.component.components

import com.google.gson.JsonObject
import menu.ghost.ghostmenu.integration.theme.component.HudComponent
import menu.ghost.ghostmenu.integration.theme.component.HudComponentTweak
import menu.ghost.ghostmenu.utils.render.Alignment

class WebHudComponent(
    name: String,
    enabled: Boolean,
    alignment: Alignment,
    tweaks: Array<HudComponentTweak> = emptyArray(),
    val values: Array<JsonObject> = emptyArray()
) : HudComponent(name, enabled, alignment, tweaks) {

    override fun walkInit() {
        for (value in values) {
            json(value)
        }
        registerComponentListen(this)
        super.walkInit()
    }

}

