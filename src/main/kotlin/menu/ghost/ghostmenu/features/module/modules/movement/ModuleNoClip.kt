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
package menu.ghost.ghostmenu.features.module.modules.movement

import menu.ghost.ghostmenu.event.events.PacketEvent
import menu.ghost.ghostmenu.event.handler
import menu.ghost.ghostmenu.event.tickHandler
import menu.ghost.ghostmenu.features.module.ClientModule
import menu.ghost.ghostmenu.features.module.ModuleCategories
import menu.ghost.ghostmenu.utils.client.chat
import menu.ghost.ghostmenu.utils.client.markAsError
import menu.ghost.ghostmenu.utils.entity.withStrafe
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket

/**
 * NoClip module
 *
 * Allows you to fly through blocks.
 */
object ModuleNoClip : ClientModule("NoClip", ModuleCategories.MOVEMENT) {

    val speed by float("Speed", 0.32f, 0.1f..0.4f)
    private val onlyInVehicle by boolean("OnlyInVehicle", false)
    private val disableOnSetback by boolean("DisableOnSetback", true)

    private var noClipSet = false

    @Suppress("unused")
    private val handleGameTick = tickHandler {
        if (paused()) {
            if (noClipSet) {
                onDisabled()
            }

            return@tickHandler
        }

        noClipSet = true
        player.noPhysics = true
        player.fallDistance = 0.0
        player.setOnGround(false)

        val speed = speed.toDouble()
        player.controlledVehicle?.let {
            it.noPhysics = true

            if (!ModuleVehicleControl.running) {
                it.deltaMovement = it.deltaMovement.withStrafe(speed = speed)
                it.deltaMovement.y = when {
                    mc.options.keyJump.isDown -> speed
                    mc.options.keyShift.isDown -> -speed
                    else -> 0.0
                }
            }
        } ?: run {
            player.deltaMovement = player.deltaMovement.withStrafe(speed = speed)

            player.deltaMovement.y = when {
                mc.options.keyJump.isDown -> speed
                mc.options.keyShift.isDown -> -speed
                else -> 0.0
            }
        }
    }

    val packetHandler = handler<PacketEvent> { event ->
        // Setback detection
        if (event.packet is ClientboundPlayerPositionPacket && disableOnSetback && !paused()) {
            chat(markAsError(this.message("setbackDetected")))
            enabled = false
        }
    }

    override fun onDisabled() {
        noClipSet = false
        player.noPhysics = false
        player.controlledVehicle?.let { it.noPhysics = false }
    }

    fun paused() = onlyInVehicle && mc.player?.controlledVehicle == null

}
