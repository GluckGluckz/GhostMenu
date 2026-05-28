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
package menu.ghost.ghostmenu.features.module.modules.render

import menu.ghost.ghostmenu.config.types.group.ToggleableValueGroup
import menu.ghost.ghostmenu.event.events.WorldChangeEvent
import menu.ghost.ghostmenu.event.events.WorldRenderEvent
import menu.ghost.ghostmenu.event.handler
import menu.ghost.ghostmenu.features.module.ClientModule
import menu.ghost.ghostmenu.features.module.ModuleCategories
import menu.ghost.ghostmenu.injection.mixins.minecraft.render.MixinLevelRenderer
import menu.ghost.ghostmenu.render.drawBox
import menu.ghost.ghostmenu.render.drawBoxSide
import menu.ghost.ghostmenu.render.drawShape
import menu.ghost.ghostmenu.render.drawShapeSide
import menu.ghost.ghostmenu.render.engine.type.Color4b
import menu.ghost.ghostmenu.render.renderEnvironmentForWorld
import menu.ghost.ghostmenu.render.withPositionRelativeToCamera
import menu.ghost.ghostmenu.utils.math.Easing
import menu.ghost.ghostmenu.utils.math.minus
import net.minecraft.core.Direction
import net.minecraft.util.Mth
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.HitResult
import net.minecraft.world.phys.shapes.CollisionContext

/**
 * Block Outline module
 *
 * Changes the way Minecraft highlights blocks.
 *
 * TODO: Implement GUI Information Panel
 *
 * @see MixinLevelRenderer.cancelBlockOutline
 */
object ModuleBlockOutline : ClientModule("BlockOutline", ModuleCategories.RENDER, aliases = listOf("BlockOverlay")) {

    private val sideOnly by boolean("SideOnly", true)
    private val color by color("Color", Color4b(68, 117, 255, 70))
    private val outlineColor by color("Outline", Color4b(68, 117, 255, 150))

    private object Slide : ToggleableValueGroup(this, "Slide", true) {
        val time by int("Time", 150, 1..1000, "ms")
        val easing by easing("Easing", Easing.LINEAR)
    }

    init {
        tree(Slide)
    }

    private var currentPosition: AABB? = null
    private var previousPosition: AABB? = null
    private var lastChange = 0L

    @Suppress("unused")
    private val renderHandler = handler<WorldRenderEvent> { event ->
        val target = mc.hitResult
        if (target !is BlockHitResult || target.type == HitResult.Type.MISS) {
            resetPositions()
            return@handler
        }

        val blockPos = target.blockPos
        val blockState = world.getBlockState(blockPos)
        if (blockState.isAir || !world.worldBorder.isWithinBounds(blockPos)) {
            resetPositions()
            return@handler
        }

        val side = target.direction
        val shape = blockState.getShape(this.world, blockPos, CollisionContext.of(mc.cameraEntity!!))
        if (shape.isEmpty) {
            resetPositions()
            return@handler
        }

        val singleBox = shape.toAabbs().singleOrNull()
        if (singleBox == null) {
            resetPositions()

            val localHitPos = target.location - blockPos

            renderEnvironmentForWorld(event.matrixStack) {
                withPositionRelativeToCamera(blockPos) {
                    if (sideOnly) {
                        drawShapeSide(shape, side, localHitPos, color, outlineColor)
                    } else {
                        drawShape(shape, color, outlineColor)
                    }
                }
            }
            return@handler
        }

        val finalPosition = (if (sideOnly) flatBox(singleBox, side) else singleBox).move(blockPos)
        if (currentPosition != finalPosition) {
            previousPosition = currentPosition
            currentPosition = finalPosition
            lastChange = System.currentTimeMillis()
        }

        val renderPosition = if (previousPosition != null && Slide.running) {
            val factor = Slide.easing.getFactor(lastChange, System.currentTimeMillis(), Slide.time.toFloat()).toDouble()

            val previousPosition = previousPosition!!
            AABB(
                Mth.lerp(factor, previousPosition.minX, finalPosition.minX),
                Mth.lerp(factor, previousPosition.minY, finalPosition.minY),
                Mth.lerp(factor, previousPosition.minZ, finalPosition.minZ),
                Mth.lerp(factor, previousPosition.maxX, finalPosition.maxX),
                Mth.lerp(factor, previousPosition.maxY, finalPosition.maxY),
                Mth.lerp(factor, previousPosition.maxZ, finalPosition.maxZ)
            )
        } else {
            finalPosition
        }

        val translatedPosition = renderPosition - event.camera.position()

        renderEnvironmentForWorld(event.matrixStack) {
            if (sideOnly) {
                drawBoxSide(
                    translatedPosition,
                    side,
                    color,
                    outlineColor,
                )
            } else {
                drawBox(
                    translatedPosition,
                    color,
                    outlineColor,
                )
            }
        }
    }

    private fun flatBox(box: AABB, side: Direction) = when (side) {
        Direction.UP -> boxWithBoundsY(box, box.maxY)
        Direction.DOWN -> boxWithBoundsY(box, box.minY)
        Direction.NORTH -> boxWithBoundsZ(box, box.minZ)
        Direction.SOUTH -> boxWithBoundsZ(box, box.maxZ)
        Direction.WEST -> boxWithBoundsX(box, box.minX)
        Direction.EAST -> boxWithBoundsX(box, box.maxX)
    }

    private fun boxWithBoundsX(box: AABB, x: Double) = AABB(
        x,
        box.minY,
        box.minZ,
        x,
        box.maxY,
        box.maxZ
    )

    private fun boxWithBoundsY(box: AABB, y: Double) = AABB(
        box.minX,
        y,
        box.minZ,
        box.maxX,
        y,
        box.maxZ
    )

    private fun boxWithBoundsZ(box: AABB, z: Double) = AABB(
        box.minX,
        box.minY,
        z,
        box.maxX,
        box.maxY,
        z
    )

    @Suppress("unused")
    private val worldChangeHandler = handler<WorldChangeEvent> {
        resetPositions()
        lastChange = System.currentTimeMillis()
    }

    private fun resetPositions() {
        currentPosition = null
        previousPosition = null
    }

}
