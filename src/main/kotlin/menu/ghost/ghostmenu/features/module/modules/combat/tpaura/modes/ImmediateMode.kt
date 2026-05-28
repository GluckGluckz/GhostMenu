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

package menu.ghost.ghostmenu.features.module.modules.combat.tpaura.modes

import menu.ghost.ghostmenu.event.events.PacketEvent
import menu.ghost.ghostmenu.event.events.WorldRenderEvent
import menu.ghost.ghostmenu.event.handler
import menu.ghost.ghostmenu.event.tickHandler
import menu.ghost.ghostmenu.event.waitTicks
import menu.ghost.ghostmenu.features.module.modules.combat.tpaura.ModuleTpAura.clicker
import menu.ghost.ghostmenu.features.module.modules.combat.tpaura.ModuleTpAura.desyncPlayerPosition
import menu.ghost.ghostmenu.features.module.modules.combat.tpaura.ModuleTpAura.stuckChronometer
import menu.ghost.ghostmenu.features.module.modules.combat.tpaura.ModuleTpAura.targetSelector
import menu.ghost.ghostmenu.features.module.modules.combat.tpaura.TpAuraMode
import menu.ghost.ghostmenu.render.drawLine
import menu.ghost.ghostmenu.render.engine.type.Color4b
import menu.ghost.ghostmenu.render.renderEnvironmentForWorld
import menu.ghost.ghostmenu.utils.network.MovePacketType
import menu.ghost.ghostmenu.utils.client.chat
import menu.ghost.ghostmenu.utils.client.markAsError
import menu.ghost.ghostmenu.utils.entity.squaredBoxedDistanceTo
import menu.ghost.ghostmenu.utils.math.toVec3f
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket
import net.minecraft.world.phys.Vec3
import kotlin.math.abs
import kotlin.math.floor

object ImmediateMode : TpAuraMode("Immediate") {

    val repeatable = tickHandler {
        if (!clicker.isClickTick) {
            return@tickHandler
        }

        val playerPosition = player.position()
        val enemyPosition = targetSelector.targets()
            .minByOrNull { it.squaredBoxedDistanceTo(playerPosition) }
            ?.position()
            ?: return@tickHandler

        travel(enemyPosition)
        waitTicks(20)
        travel(playerPosition)
        desyncPlayerPosition = null
    }

    val renderHandler = handler<WorldRenderEvent> { event ->
        val matrixStack = event.matrixStack

        renderEnvironmentForWorld(matrixStack) {
            desyncPlayerPosition?.let { playerPosition ->
                drawLine(
                    relativeToCamera(player.position().add(0.0, 1.0, 0.0)).toVec3f(),
                    relativeToCamera(playerPosition.add(0.0, 1.0, 0.0)).toVec3f(),
                    Color4b.WHITE.argb,
                )
            }
        }
    }

    val packetHandler = handler<PacketEvent> {
        val packet = it.packet

        if (packet is ServerboundMovePlayerPacket) {
            val position = desyncPlayerPosition ?: return@handler

            // Set the packet position to the player position
            packet.x = position.x
            packet.y = position.y
            packet.z = position.z
            packet.hasPos = true
        } else if (packet is ClientboundPlayerPositionPacket) {
            chat(markAsError("Server setback detected - teleport failed!"))
            stuckChronometer.reset()
            desyncPlayerPosition = null
        }
    }

    private fun travel(position: Vec3) {
        val x = position.x
        val y = position.y
        val z = position.z

        val deltaX = x - player.x
        val deltaY = y - player.y
        val deltaZ = z - player.z

        val times = (floor((abs(deltaX) + abs(deltaY) + abs(deltaZ)) / 10) - 1).toInt()
        val packetToSend = MovePacketType.FULL
        repeat(times) {
            network.send(packetToSend.generatePacket().apply {
                this.x = player.x
                this.y = player.y
                this.z = player.z
                this.yRot = player.yRot
                this.xRot = player.xRot
                this.onGround = player.onGround()
            })
        }

        network.send(packetToSend.generatePacket().apply {
            this.x = x
            this.y = y
            this.z = z
            this.yRot = player.yRot
            this.xRot = player.xRot
            this.onGround = player.onGround()
        })

        desyncPlayerPosition = position
    }

}
