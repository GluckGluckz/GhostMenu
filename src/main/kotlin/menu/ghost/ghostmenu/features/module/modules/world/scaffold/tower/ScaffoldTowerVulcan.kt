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

import menu.ghost.ghostmenu.event.events.PacketEvent
import menu.ghost.ghostmenu.event.handler
import menu.ghost.ghostmenu.event.tickHandler
import menu.ghost.ghostmenu.features.module.modules.world.scaffold.ModuleScaffold
import menu.ghost.ghostmenu.features.module.modules.world.scaffold.ModuleScaffold.isBlockBelow
import menu.ghost.ghostmenu.utils.entity.moving
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket
import net.minecraft.stats.Stats

object ScaffoldTowerVulcan : ScaffoldTower("Vulcan") {

    @Suppress("unused")
    private val tickHandler = tickHandler {
        if (!mc.options.keyJump.isDown || ModuleScaffold.blockCount <= 0 || !isBlockBelow) {
            return@tickHandler
        }

        if (player.tickCount % 2 == 0) {
            player.deltaMovement.y = 0.7
        } else {
            player.deltaMovement.y = if(player.moving) 0.42f.toDouble() else 0.6
            player.awardStat(Stats.JUMP)
        }
    }

    @Suppress("unused")
    private val packetHandler = handler<PacketEvent> { event ->
        val packet = event.packet

        if(packet is ServerboundMovePlayerPacket && !player.moving) {
            if (player.tickCount % 2 == 0) {
                packet.x += 0.1
                packet.z += 0.1
            }
        }
    }
}
