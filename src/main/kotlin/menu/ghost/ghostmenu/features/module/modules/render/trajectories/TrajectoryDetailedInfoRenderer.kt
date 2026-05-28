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

package menu.ghost.ghostmenu.features.module.modules.render.trajectories

import menu.ghost.ghostmenu.config.types.group.ToggleableValueGroup
import menu.ghost.ghostmenu.config.types.list.Tagged
import menu.ghost.ghostmenu.event.events.OverlayRenderEvent
import menu.ghost.ghostmenu.event.handler
import menu.ghost.ghostmenu.render.FontManager
import menu.ghost.ghostmenu.render.engine.font.HorizontalAnchor
import menu.ghost.ghostmenu.render.engine.type.Color4b
import menu.ghost.ghostmenu.render.engine.type.Vec3f
import menu.ghost.ghostmenu.utils.text.asPlainText
import menu.ghost.ghostmenu.utils.text.textOf
import menu.ghost.ghostmenu.utils.math.toFixed
import menu.ghost.ghostmenu.utils.render.WorldToScreen
import menu.ghost.ghostmenu.utils.render.trajectory.TrajectoryInfoRenderer
import net.minecraft.world.phys.Vec3
import java.text.DecimalFormat
import java.util.function.BiFunction

object TrajectoryDetailedInfoRenderer : ToggleableValueGroup(ModuleTrajectories, "ShowDetailedInfo", false) {
    private val showAt by enumChoice("ShowAt", ShowAt.ENTITY)

    private enum class ShowAt(
        override val tag: String,
    ) : Tagged, BiFunction<TrajectoryInfoRenderer, TrajectoryInfoRenderer.SimulationResult, Vec3> {
        OWNER("Owner"),
        ENTITY("Entity"),
        LANDING("Landing");

        override fun apply(
            renderer: TrajectoryInfoRenderer,
            result: TrajectoryInfoRenderer.SimulationResult,
        ): Vec3 = when (this) {
            OWNER -> renderer.owner.position()
            ENTITY -> result.positions.firstOrNull()
            LANDING -> result.positions.lastOrNull()
        } ?: renderer.owner.position()
    }

    private val item by boolean("Item", true)
    private val ownerName by boolean("OwnerName", true)
    private val distance by boolean("Distance", true)
    private val durationUnit by enumChoice("DurationUnit", DurationUnit.TICKS)
    private val color by color("Color", Color4b.WHITE)

    private enum class DurationUnit(
        override val tag: String,
    ) : Tagged {
        TICKS("Ticks") {
            override fun format(ticks: Int): String = ticks.toString()
        },
        SECONDS("Seconds") {
            private val formatter = DecimalFormat("0.#s")
            override fun format(ticks: Int): String = formatter.format(ticks * 0.05)
        };

        abstract fun format(ticks: Int): String
    }

    private val scale by float("Scale", 1F, 0.25F..4F)
    private val renderOffset by vec3d("RenderOffset", useLocateButton = false)
    private fun Vec3.calcScreenPosWithOffset(): Vec3f? {
        return WorldToScreen.calculateScreenPos(add(renderOffset))
    }

    private val fontRenderer get() = FontManager.FONT_RENDERER

    val renderHandler = handler<OverlayRenderEvent> { event ->
        with(event.context) {
            ModuleTrajectories.simulationResults.forEachIndexed { index, (renderer, result) ->
                val screenPos =
                    when {
                        showAt === ShowAt.OWNER && renderer.owner === player -> when (renderer.type) {
                            // If this renderer is created by player holding items and showAt is OWNER,
                            // then show at the landing position
                            TrajectoryInfoRenderer.Type.HYPOTHETICAL ->
                                ShowAt.LANDING.apply(renderer, result).calcScreenPosWithOffset()

                            else -> {
                                val centerX = mc.window.guiScaledWidth * 0.5F
                                val centerY = mc.window.guiScaledHeight * 0.5F
                                Vec3f(centerX + 50F, centerY + index * (mc.font.lineHeight + 1), 0F)
                            }
                        }

                        else -> showAt.apply(renderer, result).calcScreenPosWithOffset()
                    } ?: return@forEachIndexed

                pose().pushMatrix()
                pose().translate(screenPos.x, screenPos.y)
                pose().scale(scale)

                val texts = buildList {
                    add(durationUnit.format(result.positions.size).asPlainText())
                    if (distance && result.positions.isNotEmpty()) {
                        add("Dist: ${player.position().distanceTo(result.positions.last()).toFixed(1)}m".asPlainText())
                    }
                    if (ownerName && renderer.owner !== player) {
                        add(textOf("Owner: ".asPlainText(), renderer.owner.displayName))
                    }
                }

                if (item) {
                    item(renderer.icon, -8, 0)

                    pose().pushMatrix()
                    pose().translate(0F, 16F)
                }
                val fontRenderer = fontRenderer
                pose().scale(fontRenderer.scaleToVanillaFont)
                var y = 0F

                for (text in texts) {
                    val processedText = fontRenderer.process(text, color)

                    fontRenderer.draw(processedText) {
                        this.y = y
                        horizontalAnchor = HorizontalAnchor.CENTER
                        shadow = true
                    }

                    y += fontRenderer.height + 1f
                }
                if (item) {
                    pose().popMatrix()
                }

                pose().popMatrix()
            }
        }
    }
}
