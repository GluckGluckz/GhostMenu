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

package menu.ghost.ghostmenu.utils.aiming.features.processors.anglesmooth

import menu.ghost.ghostmenu.config.types.group.ModeValueGroup
import menu.ghost.ghostmenu.utils.aiming.RotationTarget
import menu.ghost.ghostmenu.utils.aiming.data.Rotation
import menu.ghost.ghostmenu.utils.math.component1
import menu.ghost.ghostmenu.utils.math.component2
import net.minecraft.world.phys.Vec2

abstract class FactorAngleSmooth(name: String, parent: ModeValueGroup<*>) : AngleSmooth(name, parent) {

    /**
     * Calculate the factors for the rotation towards the target rotation.
     *
     * @param currentRotation The current rotation
     * @param targetRotation The target rotation
     * @return horizontal speed, vertical speed
     */
    abstract fun calculateFactors(
        rotationTarget: RotationTarget?,
        currentRotation: Rotation,
        targetRotation: Rotation
    ): Vec2

    override fun process(
        rotationTarget: RotationTarget,
        currentRotation: Rotation,
        targetRotation: Rotation
    ): Rotation {
        val (horizontalFactor, verticalFactor) = calculateFactors(rotationTarget, currentRotation, targetRotation)
        return currentRotation.towardsLinear(targetRotation, horizontalFactor, verticalFactor)
    }

    override fun calculateTicks(currentRotation: Rotation, targetRotation: Rotation): Int {
        var currentRotation = currentRotation
        var ticks = -1

        do {
            val (horizontalFactor, verticalFactor) = calculateFactors(null, currentRotation, targetRotation)

            currentRotation = currentRotation.towardsLinear(targetRotation, horizontalFactor, verticalFactor)
            ticks++
        } while (!currentRotation.approximatelyEquals(targetRotation) && ticks < 80)

        return ticks
    }

}
