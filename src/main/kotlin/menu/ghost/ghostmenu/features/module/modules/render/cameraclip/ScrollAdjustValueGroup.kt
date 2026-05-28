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
package menu.ghost.ghostmenu.features.module.modules.render.cameraclip

import com.mojang.blaze3d.platform.InputConstants
import it.unimi.dsi.fastutil.floats.FloatConsumer
import menu.ghost.ghostmenu.config.types.group.ToggleableValueGroup
import menu.ghost.ghostmenu.event.EventListener
import menu.ghost.ghostmenu.event.events.MouseScrollEvent
import menu.ghost.ghostmenu.event.events.MouseScrollInHotbarEvent
import menu.ghost.ghostmenu.event.handler
import menu.ghost.ghostmenu.utils.input.isPressed
import org.lwjgl.glfw.GLFW

/**
 * A configurable for scroll-adjusting values.
 */
data class ScrollAdjustOptions(
    val modifierKeyDefault: Int = GLFW.GLFW_KEY_LEFT_ALT,
    val sensitivityDefault: Float = 0.5f,
    val sensitivityRange: ClosedFloatingPointRange<Float> = 0.1f..1.0f
)

open class ScrollAdjustValueGroup(
    parent: EventListener?,
    name: String,
    enabled: Boolean,
    private val adjustFunction: FloatConsumer,
    options: ScrollAdjustOptions = ScrollAdjustOptions()
) : ToggleableValueGroup(parent, name, enabled) {

    val modifierKey by key("Modifier", options.modifierKeyDefault)
    val sensitivity by float("Sensitivity", options.sensitivityDefault, options.sensitivityRange)

    open fun canPerformScroll(): Boolean = modifierKey == InputConstants.UNKNOWN || modifierKey.isPressed

    @Suppress("unused")
    private val mouseScrollHandler = handler<MouseScrollEvent> { event ->
        if (!running || !canPerformScroll()) {
            return@handler
        }

        val delta = event.vertical.toFloat() * sensitivity
        adjustFunction.accept(delta)
    }

    @Suppress("unused")
    private val scrollInHotbarHandler = handler<MouseScrollInHotbarEvent> { event ->
        if (running && canPerformScroll()) {
            event.cancelEvent()
        }
    }

}
