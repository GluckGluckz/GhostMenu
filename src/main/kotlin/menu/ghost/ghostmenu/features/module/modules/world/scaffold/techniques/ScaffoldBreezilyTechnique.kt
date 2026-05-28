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
package menu.ghost.ghostmenu.features.module.modules.world.scaffold.techniques

import menu.ghost.ghostmenu.event.events.MovementInputEvent
import menu.ghost.ghostmenu.event.handler
import menu.ghost.ghostmenu.features.module.modules.world.scaffold.ModuleScaffold.getTargetedPosition
import menu.ghost.ghostmenu.features.module.modules.world.scaffold.ModuleScaffold.rawInput
import menu.ghost.ghostmenu.utils.aiming.data.Rotation
import menu.ghost.ghostmenu.utils.block.getState
import menu.ghost.ghostmenu.utils.block.targetfinding.BlockOffsetOptions
import menu.ghost.ghostmenu.utils.block.targetfinding.BlockPlacementTarget
import menu.ghost.ghostmenu.utils.block.targetfinding.BlockPlacementTargetFindingOptions
import menu.ghost.ghostmenu.utils.block.targetfinding.BlockPosOffsets
import menu.ghost.ghostmenu.utils.block.targetfinding.CenterTargetPositionFactory
import menu.ghost.ghostmenu.utils.block.targetfinding.FaceHandlingOptions
import menu.ghost.ghostmenu.utils.block.targetfinding.PlayerLocationOnPlacement
import menu.ghost.ghostmenu.utils.block.targetfinding.findBestBlockPlacementTarget
import menu.ghost.ghostmenu.utils.entity.getMovementDirectionOfInput
import menu.ghost.ghostmenu.utils.kotlin.EventPriorityConvention
import menu.ghost.ghostmenu.utils.kotlin.random
import menu.ghost.ghostmenu.utils.math.geometry.Line
import menu.ghost.ghostmenu.utils.math.toBlockPos
import menu.ghost.ghostmenu.utils.movement.DirectionalInput
import net.minecraft.core.Direction
import net.minecraft.world.entity.Pose
import net.minecraft.world.item.ItemStack
import net.minecraft.world.phys.Vec3
import kotlin.math.floor
import kotlin.math.round

object ScaffoldBreezilyTechnique : ScaffoldTechnique("Breezily") {

    private var lastSideways = 0f
    private var lastAirTime = 0L
    private var currentEdgeDistanceRandom = 0.45

    private val edgeDistance by floatRange(
        "EdgeDistance", 0.45f..0.5f, 0.25f..0.5f, "blocks"
    )

    override fun findPlacementTarget(
        predictedPos: Vec3,
        predictedPose: Pose,
        optimalLine: Line?,
        bestStack: ItemStack
    ): BlockPlacementTarget? {
        val searchOptions = BlockPlacementTargetFindingOptions(
            BlockOffsetOptions(
                BlockPosOffsets.NORMAL.offsets,
                BlockPlacementTargetFindingOptions.leastBlockDistanceToPos(predictedPos),
            ),
            FaceHandlingOptions(CenterTargetPositionFactory),
            stackToPlaceWith = bestStack,
            PlayerLocationOnPlacement(position = predictedPos, pose = predictedPose),
        )

        return findBestBlockPlacementTarget(getTargetedPosition(predictedPos.toBlockPos()), searchOptions)
    }

    @Suppress("unused")
    private val handleMovementInput = handler<MovementInputEvent>(
        priority = EventPriorityConvention.SAFETY_FEATURE
    ) { event ->
        if (!event.directionalInput.forwards || player.isShiftKeyDown) {
            return@handler
        }

        if (player.blockPosition().below().getState()!!.isAir) {
            lastAirTime = System.currentTimeMillis()
        } else if (System.currentTimeMillis() - lastAirTime > 500) {
            return@handler
        }

        val modX = player.x - floor(player.x)
        val modZ = player.z - floor(player.z)

        val ma = 1 - currentEdgeDistanceRandom
        var currentSideways = 0f
        when (Direction.fromYRot(player.yRot.toDouble())) {
            Direction.SOUTH -> {
                if (modX > ma) currentSideways = 1f
                if (modX < currentEdgeDistanceRandom) currentSideways = -1f
            }

            Direction.NORTH -> {
                if (modX > ma) currentSideways = -1f
                if (modX < currentEdgeDistanceRandom) currentSideways = 1f
            }

            Direction.EAST -> {
                if (modZ > ma) currentSideways = -1f
                if (modZ < currentEdgeDistanceRandom) currentSideways = 1f
            }

            Direction.WEST -> {
                if (modZ > ma) currentSideways = 1f
                if (modZ < currentEdgeDistanceRandom) currentSideways = -1f
            }
            else -> {
                // do nothing
            }
        }

        if (lastSideways != currentSideways && currentSideways != 0f) {
            lastSideways = currentSideways
            currentEdgeDistanceRandom = edgeDistance.random().toDouble()
        }

        event.directionalInput = DirectionalInput(
            event.directionalInput.forwards,
            event.directionalInput.backwards,
            lastSideways == -1f,
            lastSideways == 1f
        )
    }

    override fun getRotations(target: BlockPlacementTarget?): Rotation? {
        if (rawInput == DirectionalInput.NONE) {
            target ?: return null

            return getRotationForNoInput(target)
        }

        val direction = player.getMovementDirectionOfInput(rawInput) + 180

        // Round to 45°-steps (NORTH, NORTH_EAST, etc.)
        val movingYaw = round(direction / 45) * 45
        val isMovingStraight = movingYaw % 90 == 0f

        return if (isMovingStraight) {
            getRotationForStraightInput(movingYaw)
        } else {
            getRotationForDiagonalInput(movingYaw)
        }

    }

    private fun getRotationForStraightInput(movingYaw: Float) = Rotation(movingYaw, 80f)

    private fun getRotationForDiagonalInput(movingYaw: Float) = Rotation(movingYaw, 75.6f)

    private fun getRotationForNoInput(target: BlockPlacementTarget): Rotation {
        val axisMovement = floor(target.rotation.yaw / 90) * 90

        val yaw = axisMovement + 45
        val pitch = 75f

        return Rotation(yaw, pitch)
    }

}
