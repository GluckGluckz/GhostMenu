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
package menu.ghost.ghostmenu.features.spoofer

import menu.ghost.ghostmenu.config.types.group.ToggleableValueGroup
import menu.ghost.ghostmenu.event.events.PacketEvent
import menu.ghost.ghostmenu.event.handler
import net.minecraft.network.protocol.common.ClientboundResourcePackPushPacket
import net.minecraft.network.protocol.common.ServerboundResourcePackPacket
import net.minecraft.network.protocol.common.ServerboundResourcePackPacket.Action.ACCEPTED
import net.minecraft.network.protocol.common.ServerboundResourcePackPacket.Action.DECLINED
import net.minecraft.network.protocol.common.ServerboundResourcePackPacket.Action.FAILED_DOWNLOAD
import net.minecraft.network.protocol.common.ServerboundResourcePackPacket.Action.SUCCESSFULLY_LOADED

/**
 * ResourcePack Spoof
 *
 * Prevents servers from forcing you to download their resource pack.
 */
object SpooferResourcePack : ToggleableValueGroup(name = "ResourceSpoofer", enabled = false) {

    @Suppress("unused")
    private val packetHandler = handler<PacketEvent> { event ->
        val packet = event.packet
        val network = mc.connection ?: return@handler

        if (packet is ClientboundResourcePackPushPacket) {
            val id = packet.id
            network.send(ServerboundResourcePackPacket(id, ACCEPTED))
            network.send(ServerboundResourcePackPacket(id, SUCCESSFULLY_LOADED))
            event.cancelEvent()
        } else if (packet is ServerboundResourcePackPacket && (packet.action == DECLINED ||
                packet.action == FAILED_DOWNLOAD)) {
            event.cancelEvent()
        }
    }

}
