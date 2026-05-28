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
import net.minecraft.util.Mth
import kotlin.math.abs

/**
 * @author minecrrrr
 */
internal object HatsFlower : HatsMode("Flower") {

    private val colors = HatsColorSettings()

    private object HatFlowerSettings : ValueGroup("HatSettings") {
        val outerRadius by float("Radius", 0.3f, 0.1f..2f)
        val innerRadius by float("Thickness", 0.05f, 0.01f..1f)
        val sharpness by float("Sharpness", 0.6f, 0.1f..0.9f)
        val petalCount by int("PetalCount", 5, 5..15)
        val spinSpeed by float("SpinSpeed", 1f, -10f..10f)
    }

    init {
        tree(HatFlowerSettings)
        tree(colors)
    }

    override fun WorldRenderEnvironment.drawHat(isHurt: Boolean) {
        val rotAngle = getRotationAngle(HatFlowerSettings.spinSpeed)
        withHatRotation(rotAngle) {
            drawCustomMesh(ClientRenderPipelines.Triangles) { matrix ->
                val petals = HatFlowerSettings.petalCount
                val outerSegments = petals * 32
                val innerSegments = 12


                for (outerI in 0 until outerSegments) {
                    // Outer
                    val outerCurAngleFlower = getAngle(outerI, outerSegments)
                    val outerNextAngleFlower = getNextAngle(outerI, outerSegments)

                    val curRadius = getFlowerRadius(
                        outerCurAngleFlower,
                        HatFlowerSettings.outerRadius,
                        petals,
                        HatFlowerSettings.sharpness
                    )
                    val nextRadius = getFlowerRadius(
                        outerNextAngleFlower,
                        HatFlowerSettings.outerRadius,
                        petals,
                        HatFlowerSettings.sharpness
                    )

                    val color = if (!isHurt) {
                        colors
                            .getCurrentStepColor(outerCurAngleFlower)
                    } else {
                        Color4b(255, 0, 0, colors.firstColor.a)
                    }

                    // Inner
                    for (innerI in 0 until innerSegments) {
                        addTorusQuad(
                            matrix,
                            innerSegments,
                            outerCurAngleFlower,
                            outerNextAngleFlower,
                            curRadius,
                            nextRadius,
                            HatFlowerSettings.innerRadius,
                            innerI,
                            color,
                        )
                    }
                }
            }
        }
    }

    private fun getFlowerRadius(angle: Float, baseRadius: Float, points: Int, sharpness: Float): Float {
        val innerRadius = baseRadius * sharpness
        val f = Mth.PI / points
        val r = abs(angle % (f * 2) - f) / f

        return innerRadius + (baseRadius - innerRadius) * (1f - r)
    }

}
