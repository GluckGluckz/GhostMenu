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

package menu.ghost.ghostmenu.features.module.modules.movement.fly.modes

import menu.ghost.ghostmenu.config.types.group.Mode
import menu.ghost.ghostmenu.config.types.group.ModeValueGroup
import menu.ghost.ghostmenu.event.events.PacketEvent
import menu.ghost.ghostmenu.event.events.TransferOrigin
import menu.ghost.ghostmenu.event.handler
import menu.ghost.ghostmenu.event.tickHandler
import menu.ghost.ghostmenu.event.waitTicks
import menu.ghost.ghostmenu.features.module.modules.movement.fly.ModuleFly
import menu.ghost.ghostmenu.features.module.modules.player.ModuleFastUse
import menu.ghost.ghostmenu.utils.aiming.RotationManager
import menu.ghost.ghostmenu.utils.aiming.RotationsValueGroup
import menu.ghost.ghostmenu.utils.aiming.data.Rotation
import menu.ghost.ghostmenu.utils.block.isBlockAtPosition
import menu.ghost.ghostmenu.utils.client.SilentHotbar
import menu.ghost.ghostmenu.utils.entity.box
import menu.ghost.ghostmenu.utils.entity.withStrafe
import menu.ghost.ghostmenu.utils.inventory.Slots
import menu.ghost.ghostmenu.utils.kotlin.Priority
import menu.ghost.ghostmenu.utils.kotlin.random
import net.minecraft.network.protocol.game.ServerboundAcceptTeleportationPacket
import net.minecraft.network.protocol.game.ServerboundUseItemPacket
import net.minecraft.world.item.Items
import net.minecraft.world.level.block.Block

internal object FlyEnderpearl : Mode("Enderpearl") {

    override val parent: ModeValueGroup<*>
        get() = ModuleFly.modes

    private val speed by float("Speed", 1f, 0.5f..2f)

    private var threwPearl = false
    private var shouldFly = false

    private val rotations = tree(RotationsValueGroup(this))

    override fun enable() {
        threwPearl = false
        shouldFly = false
    }

    override fun disable() {
        SilentHotbar.resetSlot(this)
        threwPearl = false
        shouldFly = false
    }

    val repeatable = tickHandler {
        if (player.isDeadOrDying || player.isSpectator || player.abilities.instabuild) {
            return@tickHandler
        }

        if (shouldFly) { // Fly after setback/pearl land
            player.deltaMovement = player.deltaMovement.withStrafe(speed = speed.toDouble())

            player.deltaMovement.y = when {
                mc.options.keyJump.isDown -> speed.toDouble()
                mc.options.keyShift.isDown -> -speed.toDouble()
                else -> 0.0
            }

            return@tickHandler
        }

        if (threwPearl) return@tickHandler // Already threw pearl, nothing to do

        // If there isn't a pearl, return
        val slot = Slots.OffhandWithHotbar.findSlot(Items.ENDER_PEARL) ?: return@tickHandler

        if (player.xRot <= 80) {
            RotationManager.setRotationTarget(
                Rotation(player.yRot, (80f..90f).random()),
                valueGroup = rotations,
                provider = ModuleFastUse,
                priority = Priority.IMPORTANT_FOR_USAGE_2
            )
        }

        waitTicks(2)
        SilentHotbar.selectSlotSilently(this, slot, 1)
        interaction.startPrediction(world) { sequence ->
            ServerboundUseItemPacket(slot.useHand, sequence, player.yRot, player.xRot)
        }

        threwPearl = true
    }

    val packetHandler = handler<PacketEvent> { event ->
        if (event.origin == TransferOrigin.OUTGOING && event.packet is ServerboundAcceptTeleportationPacket
            && isABitAboveGround() && threwPearl) { // Pearl landed, accepting teleport -> should fly
            shouldFly = true
        }
    }

    fun isABitAboveGround(): Boolean {
        for (y in 0..5) {
            val boundingBox = player.box
            val detectionBox = boundingBox.setMinY(boundingBox.minY - y)

            if (detectionBox.isBlockAtPosition { it is Block }) return true
        }
        return false
    }
}
