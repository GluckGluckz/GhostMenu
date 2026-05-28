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
package menu.ghost.ghostmenu.features.module.modules.player.nofall.modes

import menu.ghost.ghostmenu.event.events.PacketEvent
import menu.ghost.ghostmenu.event.handler
import menu.ghost.ghostmenu.event.tickHandler
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket

internal object NoFallBlocksMC : NoFallMode("BlocksMC") {

    private var shouldClip = false
    private var fallMotion = 0.0

    // Prevents this from running during AntiBot verification
    const val MIN_AGE = 20 * 5

    override val running: Boolean
        get() = super.running && player.tickCount > MIN_AGE

    @Suppress("unused")
    private val tickHandler = tickHandler {
        if (player.deltaMovement.y < -0.7) {
            shouldClip = true
            fallMotion = player.deltaMovement.y
        }
    }

    @Suppress("unused")
    private val packetHandler = handler<PacketEvent> { event ->
        when (val packet = event.packet) {
            is ServerboundMovePlayerPacket -> {
                if (player.onGround() && shouldClip) {
                    packet.y -= 0.1
                }
            }
            is ClientboundPlayerPositionPacket -> shouldClip = false
        }
    }

}
