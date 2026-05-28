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

package menu.ghost.ghostmenu.utils.aiming.point

import menu.ghost.ghostmenu.utils.math.getNearestPoint
import menu.ghost.ghostmenu.utils.math.minus
import menu.ghost.ghostmenu.utils.math.plus
import net.minecraft.core.Position
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3

@ConsistentCopyVisibility
@JvmRecord
data class PointInsideBox private constructor(val pos: Vec3, val box: AABB) : Position {

    fun distanceTo(point: PointInsideBox) = pos.distanceTo(point.pos)

    fun distanceTo(point: Vec3) = pos.distanceTo(point)

    fun distanceToSqr(point: PointInsideBox) = pos.distanceToSqr(point.pos)

    fun distanceToSqr(point: Vec3) = pos.distanceToSqr(point)

    operator fun plus(other: Position) = Companion(pos + other, box + other)

    operator fun minus(other: Position) = Companion(pos - other, box - other)

    // Delegation
    override fun x(): Double = pos.x()
    override fun y(): Double = pos.y()
    override fun z(): Double = pos.z()

    companion object {
        @JvmStatic
        @JvmName("of")
        operator fun invoke(pos: Vec3, box: AABB) = PointInsideBox(box.getNearestPoint(pos), box)
    }

}
