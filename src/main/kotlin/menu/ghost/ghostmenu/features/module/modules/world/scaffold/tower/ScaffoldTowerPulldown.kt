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
package menu.ghost.ghostmenu.features.module.modules.world.scaffold.tower

import menu.ghost.ghostmenu.event.events.PlayerJumpEvent
import menu.ghost.ghostmenu.event.sequenceHandler
import menu.ghost.ghostmenu.event.tickUntil
import menu.ghost.ghostmenu.features.module.modules.world.scaffold.ModuleScaffold.isBlockBelow
import menu.ghost.ghostmenu.utils.kotlin.EventPriorityConvention.READ_FINAL_STATE

object ScaffoldTowerPulldown : ScaffoldTower("Pulldown") {

    private val triggerMotion by float("Trigger", 0.1f, 0.0f..0.2f, "Y/v")

    @Suppress("unused")
    private val jumpHandler = sequenceHandler<PlayerJumpEvent>(priority = READ_FINAL_STATE) { event ->
        if (event.motion == 0f || event.isCancelled) {
            return@sequenceHandler
        }

        // Wait until we can proceed with our tower
        tickUntil { player.deltaMovement.y < triggerMotion && !player.onGround() }
        if (!isBlockBelow) return@sequenceHandler

        player.deltaMovement.y = -1.0
    }

}
