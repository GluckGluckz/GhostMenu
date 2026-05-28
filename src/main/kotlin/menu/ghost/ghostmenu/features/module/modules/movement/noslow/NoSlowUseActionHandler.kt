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
package menu.ghost.ghostmenu.features.module.modules.movement.noslow

import menu.ghost.ghostmenu.config.types.group.ToggleableValueGroup
import menu.ghost.ghostmenu.features.module.modules.movement.noslow.modes.shared.NoSlowSharedGrim2371
import net.minecraft.world.item.component.UseEffects
import net.minecraft.world.phys.Vec2

/**
 * @see UseEffects
 */
abstract class NoSlowUseActionHandler(name: String) : ToggleableValueGroup(ModuleNoSlow, name, true) {

    private val forwardMultiplier by float("Forward", 1f, 0f..1f)
    private val sidewaysMultiplier by float("Sideways", 1f, 0f..1f)

    open fun getMultiplier(forward: Float, sideways: Float): Vec2 {
        if (!this.enabled || NoSlowSharedGrim2371.shouldPreventNoSlow) {
            return Vec2(forward, sideways)
        }

        return Vec2(forwardMultiplier, sidewaysMultiplier)
    }

}
