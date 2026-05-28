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
package menu.ghost.ghostmenu.features.module.modules.movement.noslow.modes.shared

import menu.ghost.ghostmenu.config.types.group.Mode
import menu.ghost.ghostmenu.config.types.group.ModeValueGroup
import menu.ghost.ghostmenu.event.EventState
import menu.ghost.ghostmenu.event.events.PlayerNetworkMovementTickEvent
import menu.ghost.ghostmenu.event.handler
import menu.ghost.ghostmenu.utils.client.InteractionTracker.untracked
import menu.ghost.ghostmenu.utils.network.sendHeldItemChange

/**
 * @anticheat Grim
 * @anticheatVersion 2.3.64
 */
internal class NoSlowSharedGrim2364MC18(override val parent: ModeValueGroup<*>) : Mode("Grim2364-1.8") {

    @Suppress("unused")
    private val onNetworkTick = handler<PlayerNetworkMovementTickEvent> { event ->
        if (player.isUsingItem && event.state == EventState.PRE) {
            // Switch slots so grim exempts noslow...
            // Introduced with https://github.com/GrimAnticheat/Grim/issues/874
            untracked {
                val slot = player.inventory.selectedSlot
                network.sendHeldItemChange(slot % 8 + 1)
                network.sendHeldItemChange(slot % 7 + 2)
                network.sendHeldItemChange(slot)
            }
        }
    }

}
