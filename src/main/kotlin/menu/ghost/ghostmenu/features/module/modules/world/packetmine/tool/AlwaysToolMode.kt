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
package menu.ghost.ghostmenu.features.module.modules.world.packetmine.tool

import menu.ghost.ghostmenu.event.events.PacketEvent
import menu.ghost.ghostmenu.event.events.SelectHotbarSlotSilentlyEvent
import menu.ghost.ghostmenu.event.handler
import menu.ghost.ghostmenu.features.module.modules.world.ModuleAutoTool
import menu.ghost.ghostmenu.features.module.modules.world.packetmine.MineTarget
import menu.ghost.ghostmenu.features.module.modules.world.packetmine.ModulePacketMine
import net.minecraft.network.protocol.game.ClientboundSetHeldSlotPacket
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket

object AlwaysToolMode : MineToolMode("Always", syncOnStart = true) {

    private val abortOnSwitch by boolean("AbortOnSwitch", true)
    private val cancelAutomaticSwitching by boolean("CancelAutomaticSwitching", true)

    @Suppress("unused")
    private val packetHandler = handler<PacketEvent> { event ->
        mc.execute {
            val target = ModulePacketMine._target ?: return@execute
            if (!abortOnSwitch || !target.started) {
                return@execute
            }

            val packet = event.packet
            val serverInitiatedSwitch = packet is ClientboundSetHeldSlotPacket &&
                    packet.slot == getSlot(target.blockState)?.inventorySlot
            val clientInitiatedSwitch = packet is ServerboundSetCarriedItemPacket &&
                    packet.slot == getSlot(target.blockState)?.inventorySlot
            if (serverInitiatedSwitch || clientInitiatedSwitch) {
                ModulePacketMine._resetTarget()
            }
        }
    }

    @Suppress("unused")
    private val silentSwitchHandler = handler<SelectHotbarSlotSilentlyEvent> { event ->
        val target = ModulePacketMine._target ?: return@handler

        val requester = event.requester
        val fromPacketMine = requester === ModulePacketMine
        val fromAutoTool = requester === ModuleAutoTool && event.slot == getSlot(target.blockState)?.inventorySlot
        if (cancelAutomaticSwitching && target.started && !fromPacketMine && !fromAutoTool) {
            event.cancelEvent()
        }
    }

    override fun shouldSwitch(mineTarget: MineTarget) = true

}
