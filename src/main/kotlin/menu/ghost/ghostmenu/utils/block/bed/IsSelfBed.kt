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
package menu.ghost.ghostmenu.utils.block.bed

import net.ccbluex.fastutil.enumSetOf
import menu.ghost.ghostmenu.config.types.group.Mode
import menu.ghost.ghostmenu.config.types.group.ModeValueGroup
import menu.ghost.ghostmenu.event.events.KeyboardKeyEvent
import menu.ghost.ghostmenu.event.events.NotificationEvent
import menu.ghost.ghostmenu.event.events.PacketEvent
import menu.ghost.ghostmenu.event.events.WorldChangeEvent
import menu.ghost.ghostmenu.event.handler
import menu.ghost.ghostmenu.render.engine.type.Color4b
import menu.ghost.ghostmenu.utils.block.anotherBedPartDirection
import menu.ghost.ghostmenu.utils.block.getState
import menu.ghost.ghostmenu.utils.block.isBed
import menu.ghost.ghostmenu.utils.block.searchBlocksInCuboid
import menu.ghost.ghostmenu.utils.client.notification
import menu.ghost.ghostmenu.utils.inventory.EquipmentSlotChoice
import menu.ghost.ghostmenu.utils.kotlin.EventPriorityConvention.FIRST_PRIORITY
import menu.ghost.ghostmenu.utils.math.component1
import menu.ghost.ghostmenu.utils.math.component2
import menu.ghost.ghostmenu.utils.math.component3
import menu.ghost.ghostmenu.utils.math.sq
import net.minecraft.core.BlockPos
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket
import net.minecraft.world.item.DyeColor
import net.minecraft.world.level.block.BedBlock
import org.joml.Vector3d
import org.lwjgl.glfw.GLFW

fun isSelfBedChoices(choice: ModeValueGroup<IsSelfBedMode>): Array<IsSelfBedMode> {
    return arrayOf(
        IsSelfBedMode.None(choice),
        IsSelfBedMode.Color(choice),
        IsSelfBedMode.SpawnLocation(choice),
        IsSelfBedMode.Manual(choice),
    )
}

sealed class IsSelfBedMode(name: String, final override val parent: ModeValueGroup<*>) : Mode(name) {
    abstract fun isSelfBed(block: BedBlock, pos: BlockPos): Boolean
    open fun shouldDefend(block: BedBlock, pos: BlockPos): Boolean = isSelfBed(block, pos)

    class None(parent: ModeValueGroup<*>) : IsSelfBedMode("None", parent) {
        override fun isSelfBed(block: BedBlock, pos: BlockPos) = false
        override fun shouldDefend(block: BedBlock, pos: BlockPos) = true
    }

    class Color(parent: ModeValueGroup<*>) : IsSelfBedMode("Color", parent) {

        private val slots by multiEnumChoice(
            "Slots",
            enumSetOf(EquipmentSlotChoice.HEAD),
            EquipmentSlotChoice.allHumanoidArmor(),
            canBeNone = false,
        )

        private val loose by boolean("Loose", false)

        override fun isSelfBed(block: BedBlock, pos: BlockPos): Boolean {
            val blockColor = block.color
            return slots.any {
                val armorColor = it.getArmorColor(player) ?: return@any false
                if (loose) {
                    Color4b(armorColor).toClosestDyeColor(DyeColor::getTextureDiffuseColor) == blockColor
                } else {
                    armorColor == blockColor.textureDiffuseColor
                }
            }
        }
    }

    class SpawnLocation(parent: ModeValueGroup<*>) : IsSelfBedMode("SpawnLocation", parent) {

        private val bedDistance by float("BedDistance", 24.0f, 16.0f..48.0f)
        private val trackedSpawnLocation = Vector3d(Double.MAX_VALUE)

        override fun isSelfBed(block: BedBlock, pos: BlockPos) =
            trackedSpawnLocation.distanceSquared(
                pos.x.toDouble(),
                pos.y.toDouble(),
                pos.z.toDouble(),
            ) <= bedDistance.sq()

        override fun disable() {
            trackedSpawnLocation.set(Double.MAX_VALUE)
            super.disable()
        }

        @Suppress("unused")
        private val gameStartHandler = handler<PacketEvent>(FIRST_PRIORITY) {
            val packet = it.packet

            if (packet is ClientboundPlayerPositionPacket) {
                val pos = packet.change.position
                val distSq = player.position().distanceToSqr(pos.x, pos.y, pos.z)

                if (distSq > 16.0 * 16.0) {
                    trackedSpawnLocation.set(pos.x, pos.y, pos.z)
                }
            }
        }

    }

    class Manual(parent: ModeValueGroup<*>) : IsSelfBedMode("Manual", parent) {

        private val trackKey by key("Track", GLFW.GLFW_KEY_KP_ADD)
        private val untrackKey by key("Untrack", GLFW.GLFW_KEY_KP_SUBTRACT)

        private val trackedPos = BlockPos.MutableBlockPos()

        override fun disable() {
            trackedPos.set(BlockPos.ZERO)
            super.disable()
        }

        override fun isSelfBed(
            block: BedBlock,
            pos: BlockPos,
        ): Boolean = pos == trackedPos || pos.relative(pos.getState().anotherBedPartDirection()!!) == trackedPos

        @Suppress("unused")
        private val keyHandler = handler<KeyboardKeyEvent> { event ->
            if (event.action != GLFW.GLFW_PRESS) return@handler

            when (event.key) {
                trackKey -> {
                    val center = player.eyePosition
                    val (bedPos, _) = center.searchBlocksInCuboid(16.0F) { _, state -> state.isBed }
                        .minByOrNull { it.first.distToCenterSqr(center) } ?: run {
                        notification(
                            title = "SelfBed-$name",
                            message = "Cannot find any bed around you! Please get close to your bed.",
                            NotificationEvent.Severity.ERROR,
                        )
                        return@handler
                    }

                    trackedPos.set(bedPos)
                    val (x, y, z) = bedPos
                    notification(
                        title = "SelfBed-$name",
                        message = "Tracked bed position ($x, $y, $z).",
                        NotificationEvent.Severity.SUCCESS,
                    )
                }

                untrackKey if trackedPos != BlockPos.ZERO -> {
                    val (x, y, z) = trackedPos
                    notification(
                        title = "SelfBed-$name",
                        message = "Bed position ($x, $y, $z) has been untracked.",
                        NotificationEvent.Severity.INFO,
                    )
                    trackedPos.set(BlockPos.ZERO)
                }
            }
        }

        @Suppress("unused")
        private val worldHandler = handler<WorldChangeEvent> {
            val (x, y, z) = trackedPos
            notification(
                title = "SelfBed-$name",
                message = "Bed position ($x, $y, $z) has been untracked due to world change.",
                NotificationEvent.Severity.INFO,
            )
            trackedPos.set(BlockPos.ZERO)
        }

    }
}
