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
package menu.ghost.ghostmenu.features.module.modules.movement.speed.modes.hylex

import menu.ghost.ghostmenu.config.types.group.ModeValueGroup
import menu.ghost.ghostmenu.event.events.PlayerJumpEvent
import menu.ghost.ghostmenu.event.handler
import menu.ghost.ghostmenu.event.tickHandler
import menu.ghost.ghostmenu.features.module.modules.movement.speed.modes.SpeedBHopBase
import menu.ghost.ghostmenu.utils.entity.horizontalSpeed
import menu.ghost.ghostmenu.utils.entity.moving

/**
 * Hylex LowHop
 *
 * Works because of a silly exemption from Hylex
 * @author @liquidsquid1
 */
class SpeedHylexLowHop(parent: ModeValueGroup<*>) : SpeedBHopBase("HylexLowHop", parent) {

    private var airTicks = 0

    @Suppress("unused")
    private val tickHandler = tickHandler {
        if (player.onGround()) {
            airTicks = 0
            if (player.moving && player.horizontalSpeed < 0.32) {

                player.deltaMovement = player.deltaMovement.multiply(
                    1.1,
                    1.0,
                    1.1
                )
            }
            return@tickHandler
        }
        airTicks++

        if (airTicks == 9 && player.horizontalSpeed < 0.29) {
            player.deltaMovement = player.deltaMovement.multiply(
                1.007,
                1.0,
                1.007
            )
        }

        if (airTicks == 1 && player.horizontalSpeed < 0.20) {
            player.deltaMovement = player.deltaMovement.multiply(
                1.01,
                1.0,
                1.01
            )
        }

        if (player.deltaMovement.y > 0 && airTicks <= 2 && player.horizontalSpeed < 0.2) {
            player.deltaMovement = player.deltaMovement.multiply(
                1.02,
                1.0,
                1.02
            )
        }

    }

    override fun enable() {
        airTicks = 0
        super.enable()
    }

    @Suppress("unused")
    private val jumpHandler = handler<PlayerJumpEvent> { event ->
        event.motion = 0.33f
    }

}
