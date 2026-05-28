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
package menu.ghost.ghostmenu.features.module.modules.player.antivoid.mode

import menu.ghost.ghostmenu.config.types.group.ModeValueGroup
import menu.ghost.ghostmenu.event.EventState
import menu.ghost.ghostmenu.event.events.PlayerNetworkMovementTickEvent
import menu.ghost.ghostmenu.event.until
import menu.ghost.ghostmenu.features.module.modules.player.antivoid.ModuleAntiVoid

object AntiVoidFlagMode : AntiVoidMode("Flag") {

    private val fallDistance by float("FallDistance", 0.5f, 0.0f..6.0f)
    private val height by float("Height", 0.42f, 0.01f..10.0f)
    private val silent by boolean("Silent", false)

    override val parent: ModeValueGroup<*>
        get() = ModuleAntiVoid.mode

    override fun rescue(): Boolean {
        if (player.fallDistance >= fallDistance) {
            if (silent) {
                until<PlayerNetworkMovementTickEvent> { event ->
                    event.y += height

                    // The code above does nothing on POST
                    event.state == EventState.PRE
                }
            } else {
                player.setPos(player.position().add(0.0, height.toDouble(), 0.0))
            }
            return true
        }

        return false
    }

}
