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

import com.google.common.base.Predicates
import menu.ghost.ghostmenu.config.types.group.ToggleableValueGroup
import menu.ghost.ghostmenu.event.EventListener
import menu.ghost.ghostmenu.event.events.PacketEvent
import menu.ghost.ghostmenu.event.handler
import menu.ghost.ghostmenu.utils.block.stateOrEmpty
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket
import net.minecraft.world.item.ItemUseAnimation
import java.util.function.Predicate

/**
 * Cancels block interactions allowing to bypass certain anti-cheats
 *
 * Tested on Watchdog-AntiCheat (hypixel.net)
 * Confirmed to be working on 25th of May 2024
 */
internal class NoSlowNoBlockInteract(
    parent: EventListener? = null,
    actionFilter: Predicate<ItemUseAnimation> = Predicates.alwaysTrue(),
) : ToggleableValueGroup(parent, "NoBlockInteract", true) {

    val packetHandler = handler<PacketEvent> { event ->
        val packet = event.packet

        if (packet is ServerboundUseItemOnPacket) {
            val useAction =
                player.getItemInHand(packet.hand).useAnimation
            val blockPos = packet.hitResult.blockPos

            // Check if we might click a block that is not air
            if (!blockPos.stateOrEmpty.isAir) {
                return@handler
            }

            if (actionFilter.test(useAction)) {
                event.cancelEvent()
            }
        }
    }

}
