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

package menu.ghost.ghostmenu.integration.theme.component

import menu.ghost.ghostmenu.config.types.group.ToggleableValueGroup
import menu.ghost.ghostmenu.config.types.group.ValueGroup
import menu.ghost.ghostmenu.features.module.modules.render.ModuleHud
import menu.ghost.ghostmenu.utils.render.Alignment
import java.util.UUID

/**
 * Represents a HUD component
 */
abstract class HudComponent(
    name: String,
    enabled: Boolean,
    alignment: Alignment = Alignment.center(),
    val tweaks: Array<HudComponentTweak> = emptyArray()
) : ToggleableValueGroup(parent = ModuleHud, name = name, enabled = enabled) {

    val id: UUID = UUID.randomUUID()
    val alignment = tree(alignment)

    protected fun registerComponentListen(valueGroup: ValueGroup) {
        for (v in valueGroup.inner) {
            if (v is ValueGroup) {
                registerComponentListen(v)
            } else {
                v.onChanged {
                    HudComponentManager.updateComponents()
                }
            }
        }
    }

}
