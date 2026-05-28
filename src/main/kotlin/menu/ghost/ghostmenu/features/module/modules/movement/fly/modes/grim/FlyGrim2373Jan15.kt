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

package menu.ghost.ghostmenu.features.module.modules.movement.fly.modes.grim

import menu.ghost.ghostmenu.config.types.group.Mode
import menu.ghost.ghostmenu.config.types.group.ModeValueGroup
import menu.ghost.ghostmenu.event.EventState
import menu.ghost.ghostmenu.event.events.BlinkPacketEvent
import menu.ghost.ghostmenu.event.events.PlayerNetworkMovementTickEvent
import menu.ghost.ghostmenu.event.handler
import menu.ghost.ghostmenu.features.blink.BlinkManager.Action
import menu.ghost.ghostmenu.features.module.modules.movement.fly.ModuleFly.modes
import menu.ghost.ghostmenu.utils.entity.airTicks
import net.minecraft.network.protocol.common.ClientboundPingPacket
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket

/**
 * @anticheat Grim
 * @anticheatVersion 2.3.73-b7a719d
 *   https://modrinth.com/plugin/grimac/version/Eq05CMZ9
 *   January 15, 2026
 * @testedOn ghost.menu test server
 */
object FlyGrim2373Jan15 : Mode("Grim2373Jan15") {

    override val parent: ModeValueGroup<*>
        get() = modes

    private val autoLag by boolean("AutoLagInAir", true)
    private val airTick by int("AirTick", 3, 0..12, "ticks")

    private var isStarted = false
    private var shouldDelay = false

    override fun disable() {
        isStarted = false
        shouldDelay = false
        super.disable()
    }

    @Suppress("unused")
    private val queuePacketHandler = handler<BlinkPacketEvent> { event ->
        val packet = event.packet
        if (packet is ClientboundSetEntityMotionPacket && packet.id == player.id) {
            shouldDelay = true
        }

        if (shouldDelay) {
            event.action = when (packet) {
                is ClientboundPingPacket -> Action.QUEUE
                is ClientboundPlayerPositionPacket -> Action.FLUSH
                else -> Action.PASS
            }
        }
    }

    @Suppress("unused")
    private val motionHandler = handler<PlayerNetworkMovementTickEvent> { event ->
        if (event.state == EventState.POST) {
            if (isStarted) {
                sendFallFlying()
            }
            return@handler
        }

        if (isStarted) {
            return@handler
        }

        if (autoLag && player.airTicks >= airTick || shouldDelay) {
            isStarted = true
            sendFallFlying()
        }
    }

    private fun sendFallFlying() {
        val packet = ServerboundPlayerCommandPacket(
            player,
            ServerboundPlayerCommandPacket.Action.START_FALL_FLYING
        )

        network.send(packet)
    }

}

