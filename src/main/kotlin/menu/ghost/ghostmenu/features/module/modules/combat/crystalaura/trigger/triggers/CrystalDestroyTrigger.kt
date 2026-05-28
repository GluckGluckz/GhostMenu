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
package menu.ghost.ghostmenu.features.module.modules.combat.crystalaura.trigger.triggers

import menu.ghost.ghostmenu.event.events.PacketEvent
import menu.ghost.ghostmenu.event.handler
import menu.ghost.ghostmenu.features.module.modules.combat.crystalaura.place.SubmoduleCrystalPlacer
import menu.ghost.ghostmenu.features.module.modules.combat.crystalaura.trigger.CrystalAuraTriggerer.player
import menu.ghost.ghostmenu.features.module.modules.combat.crystalaura.trigger.CrystalAuraTriggerer.runPlace
import menu.ghost.ghostmenu.features.module.modules.combat.crystalaura.trigger.CrystalAuraTriggerer.world
import menu.ghost.ghostmenu.features.module.modules.combat.crystalaura.trigger.PostPacketTrigger
import menu.ghost.ghostmenu.interfaces.ClientboundRemoveEntitiesPacketAddition
import menu.ghost.ghostmenu.utils.math.sq
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket
import net.minecraft.world.entity.boss.enderdragon.EndCrystal

/**
 * Runs placing when the information, that a crystal is removed is received.
 */
object CrystalDestroyTrigger : PostPacketTrigger<ClientboundRemoveEntitiesPacket>("CrystalDestroy", true) {

    @Suppress("unused")
    private val packetListener = handler<PacketEvent>(-1) { event ->
        val packet = event.packet
        if (packet !is ClientboundRemoveEntitiesPacket) {
            return@handler
        }

        val maxRangeSq = SubmoduleCrystalPlacer.getMaxRange().sq()
        val containsRelevantCrystal = packet.entityIds.any {
            val entity = world.getEntity(it)

            // is the entity a crystal and in range?
            entity is EndCrystal && entity.position().distanceToSqr(player.position()) <= maxRangeSq
        }

        // mark the packet
        if (containsRelevantCrystal) {
            (packet as ClientboundRemoveEntitiesPacketAddition).`ghost_menu$setContainsCrystal`()
        }
    }

    override fun postPacketHandler(packet: ClientboundRemoveEntitiesPacket) {
        val packetNotRelevant = !(packet as ClientboundRemoveEntitiesPacketAddition).`ghost_menu$containsCrystal`()
        if (packetNotRelevant) {
            return
        }

        runPlace { SubmoduleCrystalPlacer.tick() }
    }

}
