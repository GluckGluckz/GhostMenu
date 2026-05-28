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

package menu.ghost.ghostmenu.features.module.modules.render.hats.modes

import menu.ghost.ghostmenu.config.types.group.ValueGroup
import menu.ghost.ghostmenu.features.module.modules.render.hats.HatsColorSettings
import menu.ghost.ghostmenu.features.module.modules.render.hats.HatsMode
import menu.ghost.ghostmenu.render.ClientRenderPipelines
import menu.ghost.ghostmenu.render.WorldRenderEnvironment
import menu.ghost.ghostmenu.render.drawCustomMesh
import menu.ghost.ghostmenu.render.engine.type.Color4b

/**
 * @author minecrrrr
 */
internal object HatsHalo : HatsMode("Halo") {

    private val colors = HatsColorSettings()

    private object HatHaloSettings : ValueGroup("HatSettings") {
        val outerRadius by float("Radius", 0.3f, 0.1f..2f)
        val innerRadius by float("Thickness", 0.05f, 0.01f..1f)
    }

    init {
        tree(HatHaloSettings)
        tree(colors)
    }

    override fun WorldRenderEnvironment.drawHat(isHurt: Boolean) {
        drawCustomMesh(ClientRenderPipelines.Triangles) { matrix ->
            val outerSegments = 144
            val innerSegments = 12

            // Main loop for creating the torus (donut) using segments.
            for (outerI in 0 until outerSegments) {

                val outerCurAngleTorus = getAngle(outerI, outerSegments)
                val outerNextAngleTorus = getNextAngle(outerI, outerSegments)

                val color = if (!isHurt) {
                    colors
                        .getCurrentStepColor(outerCurAngleTorus)
                } else {
                    Color4b(255, 0, 0, colors.firstColor.a)
                }

                for (innerI in 0 until innerSegments) {
                    addTorusQuad(
                        matrix,
                        innerSegments,
                        outerCurAngleTorus,
                        outerNextAngleTorus,
                        HatHaloSettings.outerRadius,
                        HatHaloSettings.outerRadius,
                        HatHaloSettings.innerRadius,
                        innerI,
                        color,
                    )
                }
            }
        }
    }
}
