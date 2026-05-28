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

package menu.ghost.ghostmenu.utils.aiming.point.features

import menu.ghost.ghostmenu.event.EventListener
import menu.ghost.ghostmenu.features.module.modules.render.ModuleDebug.debugParameter
import menu.ghost.ghostmenu.utils.aiming.point.PointInsideBox

/**
 * Lazy Point allows you to set a threshold when the point is going to be updated.
 * If the new point is below this threshold, we return the current point instead
 */
internal class PointProcessorDelay(parent: EventListener) : PointProcessor(parent, "Delay", false) {

    private val delay by intRange(
        "Delay",
        2..4,
        0..5,
        "ticks"
    ).onChanged { range ->
        currentDelay = range.random()
    }

    private var currentDelay: Int = delay.random()
    private var currentPoint: PointInsideBox? = null

    override fun process(point: PointInsideBox): PointInsideBox {
        if (point == currentPoint) {
            return point
        }

        val currentPoint = currentPoint ?: run {
            this.currentPoint = point
            return point
        }

        debugParameter("Delay") { currentDelay }

        // Check if the current delay has not expired yet
        currentDelay--
        if (currentDelay > 0) {
            return currentPoint
        }

        this.currentPoint = point
        this.currentDelay = delay.random()
        return currentPoint
    }


}
