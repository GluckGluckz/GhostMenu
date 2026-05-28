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

import menu.ghost.ghostmenu.features.module.modules.combat.crystalaura.place.SubmoduleCrystalPlacer
import menu.ghost.ghostmenu.features.module.modules.combat.crystalaura.trigger.CrystalAuraTriggerer.player
import menu.ghost.ghostmenu.features.module.modules.combat.crystalaura.trigger.CrystalAuraTriggerer.runPlace
import menu.ghost.ghostmenu.features.module.modules.combat.crystalaura.trigger.CrystalAuraTriggerer.world
import menu.ghost.ghostmenu.features.module.modules.combat.crystalaura.trigger.PostPacketTrigger
import menu.ghost.ghostmenu.utils.math.sq
import net.minecraft.network.protocol.game.ClientboundSoundEntityPacket
import net.minecraft.sounds.SoundEvents

/**
 * Runs placing when an explosion sound is received.
 */
object ExplodeSoundTrigger : PostPacketTrigger<ClientboundSoundEntityPacket>("ExplodeSound", true) {

    override fun postPacketHandler(packet: ClientboundSoundEntityPacket) {
        if (packet.sound != SoundEvents.GENERIC_EXPLODE) {
            return
        }

        world.getEntity(packet.id)?.let {
            // don't place if the sound is too far away
            val maxRangeSq = SubmoduleCrystalPlacer.getMaxRange().sq()
            if (it.position().distanceToSqr(player.position()) > maxRangeSq) {
                return
            }
        }

        runPlace { SubmoduleCrystalPlacer.tick() }
    }

}
