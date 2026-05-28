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

package menu.ghost.ghostmenu.features.module.modules.movement.longjump.modes.nocheatplus

import menu.ghost.ghostmenu.config.types.group.Mode
import menu.ghost.ghostmenu.config.types.group.ModeValueGroup
import menu.ghost.ghostmenu.event.events.PlayerMoveEvent
import menu.ghost.ghostmenu.event.handler
import menu.ghost.ghostmenu.event.tickHandler
import menu.ghost.ghostmenu.features.module.modules.movement.longjump.ModuleLongJump
import menu.ghost.ghostmenu.utils.entity.moving
import menu.ghost.ghostmenu.utils.math.multiply
import menu.ghost.ghostmenu.utils.movement.stopXZVelocity

/**
 * @anticheat NoCheatPlus
 * @anticheatVersion 3.16.1-SNAPSHOT-sMD5NET-b115s
 * @testedOn eu.loyisa.cn
 */
internal object NoCheatPlusBoost : Mode("NoCheatPlusBoost") {
    override val parent: ModeValueGroup<*>
        get() = ModuleLongJump.mode

    val ncpBoost by float("NCPBoost", 4.25f, 1f..10f)

    val repeatable = tickHandler {
        if (ModuleLongJump.canBoost) {
            player.deltaMovement =
                player.deltaMovement.multiply(factorX = ncpBoost, factorZ = ncpBoost)
            ModuleLongJump.boosted = true
        }
        ModuleLongJump.canBoost = false
    }

    val moveHandler = handler<PlayerMoveEvent> {
        if (!player.moving && ModuleLongJump.jumped) {
            player.stopXZVelocity()
        }
    }
}
