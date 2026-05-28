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

import menu.ghost.ghostmenu.event.events.PerspectiveEvent
import menu.ghost.ghostmenu.event.handler
import menu.ghost.ghostmenu.features.module.ClientModule
import menu.ghost.ghostmenu.features.module.ModuleCategories
import menu.ghost.ghostmenu.utils.inventory.CheckScreenHandlerTypeValueGroup
import menu.ghost.ghostmenu.utils.inventory.CheckScreenTitleValueGroup
import net.minecraft.client.CameraType
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen

/**
 * Automatically goes into F5 mode when opening the inventory
 */
object ModuleAutoF5 : ClientModule("AutoF5", ModuleCategories.RENDER) {

    private val checkScreenHandlerType = tree(CheckScreenHandlerTypeValueGroup(this))
    private val checkScreenTitle = tree(CheckScreenTitleValueGroup(this))

    @Suppress("unused")
    private val perspectiveHandler = handler<PerspectiveEvent> { event ->
        val screen = mc.screen

        if (screen is AbstractContainerScreen<*>
            && checkScreenHandlerType.isValid(screen) && checkScreenTitle.isValid(screen)
        ) {
            event.perspective = CameraType.THIRD_PERSON_BACK
        }
    }

}
