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
package menu.ghost.ghostmenu.features.module.modules.movement.elytrafly.modes

import menu.ghost.ghostmenu.features.module.modules.movement.elytrafly.ModuleElytraFly
import menu.ghost.ghostmenu.utils.entity.moving
import menu.ghost.ghostmenu.utils.entity.withStrafe

internal object ElytraFlyModeVanilla : ElytraFlyMode("Vanilla") {

    override fun onTick() {
        if (player.moving) {
            player.deltaMovement = player.deltaMovement.withStrafe(
                speed = ModuleElytraFly.Speed.horizontal.toDouble()
            )
        }

        player.deltaMovement.y = when {
            mc.options.keyJump.isDown -> ModuleElytraFly.Speed.vertical.toDouble()
            mc.options.keyShift.isDown -> -ModuleElytraFly.Speed.vertical.toDouble()
            else -> return
        }
    }

}
