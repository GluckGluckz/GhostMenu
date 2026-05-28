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

package menu.ghost.ghostmenu.features.module.modules.render.crosshair

import menu.ghost.ghostmenu.config.types.group.Mode
import menu.ghost.ghostmenu.config.types.group.ModeValueGroup
import menu.ghost.ghostmenu.event.events.OverlayRenderEvent
import menu.ghost.ghostmenu.event.handler
import menu.ghost.ghostmenu.features.module.modules.render.crosshair.ModuleCrosshair.modes
import menu.ghost.ghostmenu.render.withPush
import menu.ghost.ghostmenu.utils.inventory.isInContainerScreen
import menu.ghost.ghostmenu.utils.inventory.isInInventoryScreen

abstract class CrosshairMode(name: String) : Mode(name) {
    final override val parent: ModeValueGroup<*>
        get() = modes

    protected val showInThirdPerson by boolean("ShowInThirdPerson", true)

    protected abstract fun OverlayRenderEvent.drawCrosshair()

    @Suppress("unused")
    private val cursorHandler =
        handler<OverlayRenderEvent> {
            if (!mc.options.cameraType.isFirstPerson && !showInThirdPerson) return@handler
            if (isInInventoryScreen || isInContainerScreen) return@handler

            val centerX = (it.context.guiWidth() / 2.002f)
            val centerY = (it.context.guiHeight() / 2.0025f)

            it.context.pose().withPush {
                translate(centerX, centerY)
                it.drawCrosshair()
            }
        }
}
