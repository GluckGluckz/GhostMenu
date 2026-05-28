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
package menu.ghost.ghostmenu.features.module.modules.combat.velocity.mode

import menu.ghost.ghostmenu.event.events.AttackEntityEvent
import menu.ghost.ghostmenu.event.handler
import menu.ghost.ghostmenu.event.tickHandler
import menu.ghost.ghostmenu.utils.entity.moving

/**
 * Hylex Velocity
 *
 * Works because of a silly exemption from Hylex
 * @author @liquidsquid1
 */
object VelocityHylex : VelocityMode("Hylex") {

    @Suppress("unused")
    private val attackHandler = handler<AttackEntityEvent> { event ->
        if (!player.moving || !player.isSprinting) {
            return@handler
        }

        when (player.hurtTime) {
            9 -> {
                player.deltaMovement = player.deltaMovement.multiply(
                    0.8,
                    1.0,
                    0.8
                )
            }
            8 -> {
                player.deltaMovement = player.deltaMovement.multiply(
                    0.11,
                    1.0,
                    0.11
                )
            }
            7 -> player.deltaMovement = player.deltaMovement.multiply(
                0.4,
                1.0,
                0.4
            )
            4 -> player.deltaMovement = player.deltaMovement.multiply(
                0.37,
                1.0,
                0.37
            )
        }
    }

    @Suppress("unused")
    private val repeatable = tickHandler {
        val shouldJump = player.hurtTime > 5
        val canJump = player.onGround()

        if (shouldJump && canJump) {
            player.jumpFromGround()
        }
    }
}
