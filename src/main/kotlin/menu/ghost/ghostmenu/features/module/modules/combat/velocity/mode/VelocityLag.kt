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

package menu.ghost.ghostmenu.features.module.modules.combat.velocity.mode

import menu.ghost.ghostmenu.event.events.BlinkPacketEvent
import menu.ghost.ghostmenu.event.events.GameTickEvent
import menu.ghost.ghostmenu.event.events.MovementInputEvent
import menu.ghost.ghostmenu.event.events.PacketEvent
import menu.ghost.ghostmenu.event.events.TickPacketProcessEvent
import menu.ghost.ghostmenu.event.events.TransferOrigin
import menu.ghost.ghostmenu.event.handler
import menu.ghost.ghostmenu.event.sequenceHandler
import menu.ghost.ghostmenu.event.waitTicks
import menu.ghost.ghostmenu.features.blink.BlinkManager
import menu.ghost.ghostmenu.features.blink.BlinkManager.Action
import menu.ghost.ghostmenu.utils.network.isLocalPlayerVelocity
import net.minecraft.network.protocol.common.ClientboundKeepAlivePacket

/**
 * Lag mode. It delays some ticks of knockback.
 * It is equals to "delay velocity".
 */
internal object VelocityLag : VelocityMode("Lag") {

    private val lagTime by intRange("LagTime", 5..5, 1..20, "ticks")
    private val jumpReset by boolean("JumpReset", false)
    private val considerExplosion by boolean("ConsiderExplosion", true)

    private var shouldLag = false
    private var lagTicks = 0
    private var shouldJump = false

    @Suppress("unused")
    private val packetHandler = handler<PacketEvent> { event ->
        val packet = event.packet

        if (packet.isLocalPlayerVelocity(considerExplosion)) {
            shouldLag = true
            lagTicks = lagTime.random()
        }
    }

    @Suppress("unused")
    private val queuePacketHandler = handler<BlinkPacketEvent> { event ->
        if (!shouldLag || event.origin != TransferOrigin.INCOMING || event.packet is ClientboundKeepAlivePacket) {
            return@handler
        }

        event.action = Action.QUEUE
    }

    @Suppress("unused")
    private val tickHandler = handler<GameTickEvent> {
        if (shouldLag) {
            lagTicks--
        }
    }

    @Suppress("unused")
    private val tickPacketProcessHandler = sequenceHandler<TickPacketProcessEvent> {
        if (shouldLag && lagTicks == 0) {
            shouldLag = false
            lagTicks = 0
            BlinkManager.flush(TransferOrigin.INCOMING)
            shouldJump = true
            waitTicks(2)
            shouldJump = false
        }
    }

    @Suppress("unused")
    private val movementInputHandler = handler<MovementInputEvent> { event ->
        // To be able to alter velocity when receiving knockback, player must be sprinting.
        if (jumpReset && shouldJump && player.onGround() && player.isSprinting) {
            event.jump = true
            shouldJump = false
        }
    }

    override fun disable() {
        shouldLag = false
        lagTicks = 0
    }

}
