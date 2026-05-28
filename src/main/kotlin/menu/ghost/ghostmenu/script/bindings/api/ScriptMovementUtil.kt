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
package menu.ghost.ghostmenu.script.bindings.api

import menu.ghost.ghostmenu.utils.client.player
import menu.ghost.ghostmenu.utils.entity.horizontalSpeed
import menu.ghost.ghostmenu.utils.entity.moving
import menu.ghost.ghostmenu.utils.entity.withStrafe

@Suppress("unused")
object ScriptMovementUtil {

    @JvmName("getSpeed")
    fun getSpeed(): Double = player.horizontalSpeed

    @JvmName("isMoving")
    fun isMoving(): Boolean = player.moving

    @JvmName("strafe")
    fun strafe() {
        player.deltaMovement = player.deltaMovement.withStrafe()
    }

    @JvmName("strafeWithSpeed")
    fun strafeWithSpeed(speed: Double) {
        player.deltaMovement = player.deltaMovement.withStrafe(speed = speed)
    }

    @JvmName("strafeWithStrength")
    fun strafeWithStrength(strength: Double) {
        player.deltaMovement = player.deltaMovement.withStrafe(strength = strength)
    }

    @JvmName("strafeWithSpeedAndStrength")
    fun strafeWithSpeedAndStrength(speed: Double, strength: Double) {
        player.deltaMovement = player.deltaMovement.withStrafe(speed = speed, strength = strength)
    }

}
