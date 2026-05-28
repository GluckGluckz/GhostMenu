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

package menu.ghost.ghostmenu.config.utils

import menu.ghost.ghostmenu.config.types.group.Mode
import menu.ghost.ghostmenu.config.types.group.ModeValueGroup
import menu.ghost.ghostmenu.config.types.list.Tagged
import menu.ghost.ghostmenu.config.types.toTextureProperty
import net.minecraft.client.renderer.texture.DynamicTexture

sealed class TextureMode(name: String) : Mode(name) {

    abstract val texture: DynamicTexture?

    class Custom(override val parent: ModeValueGroup<*>) : TextureMode("Custom") {
        override val texture by file("File").toTextureProperty(this)
    }

    class Builtin<T : Builtin.Preset>(
        override val parent: ModeValueGroup<*>,
        default: T,
        choices: Set<T>,
    ) : TextureMode("Builtin") {

        private val mode = enumChoice("Preset", default, choices)

        override val texture get() = mode.get().texture

        interface Preset : Tagged {
            val texture: DynamicTexture?
        }
    }

}
