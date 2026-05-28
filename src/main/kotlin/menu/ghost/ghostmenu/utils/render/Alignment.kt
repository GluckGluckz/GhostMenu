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
package menu.ghost.ghostmenu.utils.render

import menu.ghost.ghostmenu.config.types.group.ValueGroup
import menu.ghost.ghostmenu.config.types.list.Tagged
import menu.ghost.ghostmenu.render.engine.type.BoundingBox2f
import menu.ghost.ghostmenu.utils.client.mc

class Alignment(
    horizontalAlignment: ScreenAxisX,
    horizontalOffset: Int,
    verticalAlignment: ScreenAxisY,
    verticalOffset: Int,
) : ValueGroup("Alignment") {

    companion object {
        @JvmStatic
        fun center() = Alignment(ScreenAxisX.CENTER, 0, ScreenAxisY.CENTER, 0)
    }

    val horizontalAlignment by enumChoice("Horizontal", horizontalAlignment)
    val horizontalOffset by int("HorizontalOffset", horizontalOffset, -1000..1000)
    val verticalAlignment by enumChoice("Vertical", verticalAlignment)
    val verticalOffset by int("VerticalOffset", verticalOffset, -1000..1000)

    fun getBounds(
        width: Float,
        height: Float,
    ): BoundingBox2f {
        val screenWidth = mc.window.guiScaledWidth.toFloat()
        val screenHeight = mc.window.guiScaledHeight.toFloat()

        val x = when (horizontalAlignment) {
            ScreenAxisX.LEFT -> horizontalOffset.toFloat()
            ScreenAxisX.CENTER_TRANSLATED -> screenWidth / 2f - width / 2f + horizontalOffset.toFloat()
            ScreenAxisX.RIGHT -> screenWidth - width - horizontalOffset.toFloat()
            ScreenAxisX.CENTER -> screenWidth / 2f - width / 2f + horizontalOffset.toFloat()
        }

        val y = when (verticalAlignment) {
            ScreenAxisY.TOP -> verticalOffset.toFloat()
            ScreenAxisY.CENTER_TRANSLATED -> screenHeight / 2f - height / 2f + verticalOffset.toFloat()
            ScreenAxisY.BOTTOM -> screenHeight - height - verticalOffset.toFloat()
            ScreenAxisY.CENTER -> screenWidth / 2f - height / 2f + verticalOffset.toFloat()
        }

        return BoundingBox2f(x, y, x + width, y + height)
    }

    enum class ScreenAxisX(override val tag: String) : Tagged {
        LEFT("Left"),
        CENTER("Center"),
        CENTER_TRANSLATED("CenterTranslated"),
        RIGHT("Right"),
    }

    enum class ScreenAxisY(override val tag: String) : Tagged {
        TOP("Top"),
        CENTER("Center"),
        CENTER_TRANSLATED("CenterTranslated"),
        BOTTOM("Bottom"),
    }

}
