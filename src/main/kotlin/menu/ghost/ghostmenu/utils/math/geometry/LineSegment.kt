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
package menu.ghost.ghostmenu.utils.math.geometry

import menu.ghost.ghostmenu.utils.math.isLikelyZero
import net.minecraft.world.phys.Vec3

data class LineSegment(
    val start: Vec3,
    val end: Vec3,
) : LinearGeometry3 {

    init {
        require(!end.subtract(start).isLikelyZero) {
            "Line segment must not have zero length, actual: $start -> $end"
        }
    }

    override val anchor: Vec3
        get() = start

    override val direction: Vec3
        get() = end.subtract(start)

    val length: Double
        get() = direction.length()

}
