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

import menu.ghost.ghostmenu.config.types.toTextureProperty
import menu.ghost.ghostmenu.features.module.modules.render.hats.HatsMode
import menu.ghost.ghostmenu.render.WorldRenderEnvironment
import menu.ghost.ghostmenu.render.drawTexQuad
import menu.ghost.ghostmenu.render.engine.type.Color4b
import menu.ghost.ghostmenu.render.withPush
import net.minecraft.util.Mth
import org.joml.Quaternionf
import org.joml.Vector2f

internal object HatsImage : HatsMode("Image") {

    private val image by file("Image").toTextureProperty(this, printErrorToChat = true)
    private val colorModulator by color("ColorModulator", Color4b.WHITE)
    private val scale by vec2f("Scale", Vector2f(1f, 1f))
    private val spinSpeed by float("SpinSpeed", 1f, -10f..10f)

    private val ROTATION = Quaternionf()

    override fun WorldRenderEnvironment.drawHat(isHurt: Boolean) {
        val texture = image ?: return

        poseStack.withPush {
            mulPose(
                ROTATION.scaling(1f)
                    .rotateX(Mth.HALF_PI)
                    .rotateZ(getRotationAngle(spinSpeed))
            )
            scale(scale.x(), scale.y(), 1f)

            drawTexQuad(texture, colorModulator.argb)
        }
    }
}
