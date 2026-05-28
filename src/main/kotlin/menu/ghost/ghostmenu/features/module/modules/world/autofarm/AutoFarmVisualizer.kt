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
package menu.ghost.ghostmenu.features.module.modules.world.autofarm

import menu.ghost.ghostmenu.config.types.group.ToggleableValueGroup
import menu.ghost.ghostmenu.event.events.WorldRenderEvent
import menu.ghost.ghostmenu.event.handler
import menu.ghost.ghostmenu.render.FULL_BOX
import menu.ghost.ghostmenu.render.WorldRenderEnvironment
import menu.ghost.ghostmenu.render.drawBox
import menu.ghost.ghostmenu.render.drawBoxSides
import menu.ghost.ghostmenu.render.drawLine
import menu.ghost.ghostmenu.render.engine.type.Color4b
import menu.ghost.ghostmenu.render.renderEnvironmentForWorld
import menu.ghost.ghostmenu.render.utils.rainbow
import menu.ghost.ghostmenu.render.withPositionRelativeToCamera
import menu.ghost.ghostmenu.utils.entity.interpolateCurrentPosition
import menu.ghost.ghostmenu.utils.math.toVec3f
import kotlin.math.hypot

object AutoFarmVisualizer : ToggleableValueGroup(ModuleAutoFarm, "Visualize", true) {
    private object Path : ToggleableValueGroup(this, "Path", true) {
        val color by color("PathColor", Color4b(36, 237, 0, 255))

        override val running: Boolean
            get() = super.running && AutoFarmAutoWalk.running

        @Suppress("unused")
        private val renderHandler = handler<WorldRenderEvent> { event ->
            renderEnvironmentForWorld(event.matrixStack) {
                AutoFarmAutoWalk.walkTarget?.let { target ->
                    drawLine(
                        relativeToCamera(player.interpolateCurrentPosition(event.partialTicks)).toVec3f(),
                        relativeToCamera(target).toVec3f(),
                        color.argb,
                    )
                }
            }
        }
    }

    private object Blocks : ToggleableValueGroup(this, "Blocks", true) {
        val outline by boolean("Outline", true)

        private val readyColor by color("ReadyColor", Color4b(36, 237, 0, 255))
        private val placeColor by color("PlaceColor", Color4b(191, 245, 66, 100))
        private val range by int("Range", 50, 10..128)

        private val colorRainbow by boolean("Rainbow", false)

        private val placeTargets by multiEnumChoice("PlaceTargets", AutoFarmTrackedState.Plantable.entries)

        private object CurrentTarget : ToggleableValueGroup(this.parent, "CurrentTarget", true) {
            private val color by color("Color", Color4b(66, 120, 245, 255))
            private val colorRainbow by boolean("Rainbow", false)

            fun render(renderEnvironment: WorldRenderEnvironment) {
                if (!this.enabled) return
                val target = ModuleAutoFarm.currentTarget ?: return
                with(renderEnvironment) {
                    withPositionRelativeToCamera(target) {
                        drawBox(FULL_BOX, if (colorRainbow) rainbow(alpha = 0.2f) else color.with(a = 50))
                    }
                }
            }
        }

        @Suppress("unused")
        private val renderHandler = handler<WorldRenderEvent> { event ->
            val matrixStack = event.matrixStack
            val baseColor = if (colorRainbow) rainbow() else readyColor

            val fillColor = baseColor.with(a = 50)

            renderEnvironmentForWorld(matrixStack) {
                CurrentTarget.render(this)
                for ((pos, type) in AutoFarmBlockTracker.iterate()) {
                    if (hypot(pos.x - player.x, pos.z - player.z) > range) continue

                    withPositionRelativeToCamera(pos) {
                        when (type) {
                            AutoFarmTrackedState.ReadyForHarvest -> {
                                drawBox(
                                    FULL_BOX,
                                    fillColor,
                                    if (outline) baseColor.with(a = 100) else null,
                                )
                            }

                            is AutoFarmTrackedState.Plantable -> if (type in placeTargets) {
                                val availableSides = type.findPlantableSides(pos, world.getBlockState(pos))
                                drawBoxSides(
                                    FULL_BOX,
                                    sides = availableSides,
                                    faceColor = placeColor,
                                    outlineColor = if (outline) baseColor.with(a = 100) else null,
                                )
                            }

                            AutoFarmTrackedState.Bonemealable -> {
                                // NOOP
                            }
                        }
                    }
                }
            }
        }
    }

    init {
        tree(Path)
        tree(Blocks)
    }
}
