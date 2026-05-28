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

/**
 * This is used by [menu.ghost.ghostmenu.utils.aiming.features.processors.anglesmooth.impl.AiAngleSmooth]
 * to define an angle smooth mode that does not affect the current rotation.
 *
 * It essentially does nothing.
 */
class NoneAngleSmooth(parent: ModeValueGroup<*>) : AngleSmooth("None", parent) {

    override fun calculateTicks(
        currentRotation: Rotation,
        targetRotation: Rotation
    ): Int = 0

    override fun process(
        rotationTarget: RotationTarget,
        currentRotation: Rotation,
        targetRotation: Rotation
    ): Rotation = currentRotation

}
