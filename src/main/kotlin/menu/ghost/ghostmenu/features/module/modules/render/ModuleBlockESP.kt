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

import kotlinx.atomicfu.atomic
import menu.ghost.ghostmenu.event.events.DrawOutlinesEvent
import menu.ghost.ghostmenu.event.events.GameTickEvent
import menu.ghost.ghostmenu.event.events.WorldRenderEvent
import menu.ghost.ghostmenu.event.handler
import menu.ghost.ghostmenu.features.module.ClientModule
import menu.ghost.ghostmenu.features.module.ModuleCategories
import menu.ghost.ghostmenu.render.ClientRenderPipelines
import menu.ghost.ghostmenu.render.GenericRainbowColorMode
import menu.ghost.ghostmenu.render.GenericStaticColorMode
import menu.ghost.ghostmenu.render.MapColorMode
import menu.ghost.ghostmenu.render.StaticMeshStorage
import menu.ghost.ghostmenu.render.addShapeFaces
import menu.ghost.ghostmenu.render.addShapeOutlines
import menu.ghost.ghostmenu.render.buildMesh
import menu.ghost.ghostmenu.render.drawGenericBlockESP
import menu.ghost.ghostmenu.render.engine.type.Color4b
import menu.ghost.ghostmenu.render.getDynamicTransformsUniform
import menu.ghost.ghostmenu.render.translate
import menu.ghost.ghostmenu.render.utils.DistanceFadeUniformValueGroup
import menu.ghost.ghostmenu.render.withPush
import menu.ghost.ghostmenu.utils.block.AbstractBlockLocationTracker
import menu.ghost.ghostmenu.utils.block.ChunkScanner
import menu.ghost.ghostmenu.utils.inventory.findBlocksEndingWith
import menu.ghost.ghostmenu.utils.math.PositionedVoxelShape
import menu.ghost.ghostmenu.utils.math.mergeAdjacentVoxelShapes
import net.minecraft.core.BlockPos
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.shapes.VoxelShape
import org.joml.Matrix4fc
import java.util.concurrent.ConcurrentSkipListSet

/**
 * BlockESP module
 *
 * Allows you to see selected blocks through walls.
 */

object ModuleBlockESP : ClientModule("BlockESP", ModuleCategories.RENDER) {

    private val modes = choices("Mode", 0) {
        arrayOf(
            BoxMode,
            OutlineMode("Glow", DrawOutlinesEvent.OutlineType.MINECRAFT_GLOW),
            OutlineMode("Outline", DrawOutlinesEvent.OutlineType.INBUILT_OUTLINE),
        )
    }
    private val targets by blocks(
        "Targets",
        ConcurrentSkipListSet(findBlocksEndingWith("_BED", "DRAGON_EGG"))
    ).onChange {
        if (running) {
            onDisabled()
            onEnabled()
        }
        it
    }

    private val colorMode = choices("ColorMode", 0) {
        arrayOf(
            MapColorMode(it),
            GenericStaticColorMode(it, Color4b(255, 179, 72, 50)),
            GenericRainbowColorMode(it)
        )
    }

    private val distanceFade = tree(DistanceFadeUniformValueGroup())
    private val mergeAdjacent by boolean("MergeAdjacent", false).onChanged {
        markDirtyForModes()
    }

    private sealed class Mode(name: String) : menu.ghost.ghostmenu.config.types.group.Mode(name) {
        final override val parent get() = modes

        protected var useColor = false
        protected val dirtyFlag = atomic(true)

        fun markDirty() {
            if (this.running) {
                dirtyFlag.value = true
            }
        }

        final override fun enable() {
            dirtyFlag.value = true
            super.enable()
        }

        protected fun getDynamicTransformsUniform(
            modelView: Matrix4fc? = null,
            colorModulatorAlpha: Int = -1,
        ) = getDynamicTransformsUniform(
            modelView = modelView,
            colorModulator = if (useColor) {
                Color4b.WHITE
            } else {
                val color = colorMode.activeMode.getColor(BlockPos.ZERO to Blocks.AIR.defaultBlockState())
                if (colorModulatorAlpha == -1) color else color.alpha(colorModulatorAlpha)
            },
        )
    }

    private object BoxMode : Mode("Box") {
        private val outline by boolean("Outline", true).onChanged {
            if (!it && running) {
                outlinesRenderState.clearStates()
            }
        }
        private val facesRenderState = StaticMeshStorage("${ModuleBlockESP.name} $name Faces")
        private val outlinesRenderState = StaticMeshStorage("${ModuleBlockESP.name} $name Outlines")

        override fun disable() {
            facesRenderState.clearStates()
            facesRenderState.clearBuffers()
            outlinesRenderState.clearStates()
            outlinesRenderState.clearBuffers()
            super.disable()
        }

        @Suppress("unused")
        private val renderHandler = handler<WorldRenderEvent> { event ->
            if (outline) {
                mc.mainRenderTarget.drawGenericBlockESP(
                    outlinesRenderState,
                    ClientRenderPipelines.relativeLines(useColor),
                    distanceFade,
                ) {
                    getDynamicTransformsUniform(
                        modelView = event.matrixStack.last().pose(),
                        colorModulatorAlpha = 150,
                    )
                }
            }

            mc.mainRenderTarget.drawGenericBlockESP(
                facesRenderState,
                ClientRenderPipelines.relativeQuads(useColor),
                distanceFade,
            ) {
                getDynamicTransformsUniform(
                    modelView = event.matrixStack.last().pose(),
                )
            }
        }

        @Suppress("unused")
        private val tickHandler = handler<GameTickEvent> {
            if (BlockTracker.isEmpty()) {
                facesRenderState.clearStates()
                outlinesRenderState.clearStates()
                return@handler
            }

            if (!dirtyFlag.compareAndSet(expect = true, update = false)) {
                return@handler
            }

            val colorMode = colorMode.activeMode
            useColor = colorMode.isParamSensitive
            val mergedShapes = collectBlockShapes(colorMode, useColor)

            facesRenderState.buildMesh(
                pipeline = ClientRenderPipelines.relativeQuads(useColor),
                origin = player.blockPosition(),
            ) { pose, origin ->
                for (mergedShape in mergedShapes) {
                    pose.withPush {
                        translate(mergedShape.blockPos, origin)
                        addShapeFaces(last().pose(), mergedShape.shape, mergedShape.key.color)
                    }
                }
            }

            if (outline) {
                outlinesRenderState.buildMesh(
                    pipeline = ClientRenderPipelines.relativeLines(useColor),
                    origin = player.blockPosition(),
                ) { pose, meshOrigin ->
                    for (mergedShape in mergedShapes) {
                        pose.withPush {
                            translate(mergedShape.blockPos, meshOrigin)
                            addShapeOutlines(last().pose(), mergedShape.shape, mergedShape.key.color)
                        }
                    }
                }
            }
        }

    }

    private class OutlineMode(name: String, type: DrawOutlinesEvent.OutlineType) : Mode(name) {
        private val renderState = StaticMeshStorage("${ModuleBlockESP.name} $name")

        override fun disable() {
            renderState.clearStates()
            renderState.clearBuffers()
            super.disable()
        }

        @Suppress("unused")
        private val renderHandler = handler<DrawOutlinesEvent> { event ->
            if (event.type != type) {
                return@handler
            }

            val dirty = event.renderTarget.drawGenericBlockESP(
                renderState,
                ClientRenderPipelines.outlineQuads(useColor),
                distanceFade,
            ) {
                getDynamicTransformsUniform(
                    colorModulatorAlpha = 255,
                )
            }

            if (dirty) {
                event.markDirty()
            }
        }

        @Suppress("unused")
        private val tickHandler = handler<GameTickEvent> {
            if (BlockTracker.isEmpty()) {
                renderState.clearStates()
                return@handler
            }

            if (!dirtyFlag.compareAndSet(expect = true, update = false)) {
                return@handler
            }

            val colorMode = colorMode.activeMode
            useColor = colorMode.isParamSensitive
            val origin = player.blockPosition()

            renderState.buildMesh(
                pipeline = ClientRenderPipelines.outlineQuads(useColor),
                origin = origin,
            ) { pose, meshOrigin ->
                for (mergedShape in collectBlockShapes(colorMode, useColor)) {
                    pose.withPush {
                        translate(mergedShape.blockPos, meshOrigin)
                        addShapeFaces(last().pose(), mergedShape.shape, mergedShape.key.color?.alpha(255))
                    }
                }
            }
        }

    }

    override fun onEnabled() {
        ChunkScanner.subscribe(BlockTracker)
    }

    override fun onDisabled() {
        ChunkScanner.unsubscribe(BlockTracker)
        markDirtyForModes()
    }

    private fun markDirtyForModes() {
        modes.modes.forEach { it.markDirty() }
    }

    private inline fun forEachTrackedBlocks(
        block: (blockPos: BlockPos, blockState: BlockState, outlineShape: VoxelShape) -> Unit,
    ) {
        for ((blockPos, t) in BlockTracker.iterate()) {
            val blockState = t.state
            val outlineShape = t.shape
            block(blockPos, blockState, outlineShape)
        }
    }

    private fun collectBlockShapes(
        colorMode: menu.ghost.ghostmenu.render.GenericColorMode<Pair<BlockPos, BlockState>>,
        useColor: Boolean,
    ): List<PositionedVoxelShape<BlockMergeKey>> {
        val shapes = buildList {
            forEachTrackedBlocks { blockPos, blockState, outlineShape ->
                val color = if (useColor) colorMode.getColor(blockPos to blockState) else null
                add(
                    PositionedVoxelShape(
                        blockPos = blockPos.asLong(),
                        key = BlockMergeKey(blockState.block, color),
                        shape = outlineShape,
                    )
                )
            }
        }

        return if (mergeAdjacent) shapes.mergeAdjacentVoxelShapes() else shapes
    }

    private data class BlockMergeKey(val block: Block, val color: Color4b?)

    private class TrackedState(@JvmField val state: BlockState, @JvmField val shape: VoxelShape)

    private object BlockTracker : AbstractBlockLocationTracker.BlockPos2State<TrackedState>() {
        override fun getStateFor(pos: BlockPos, state: BlockState): TrackedState? {
            return if (!state.isAir && state.block in targets) {
                TrackedState(state, state.getShape(world, pos))
            } else {
                null
            }
        }

        override fun onUpdated() {
            markDirtyForModes()
        }
    }

}
