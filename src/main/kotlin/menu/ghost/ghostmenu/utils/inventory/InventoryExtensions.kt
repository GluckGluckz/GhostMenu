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
package menu.ghost.ghostmenu.utils.inventory

import menu.ghost.ghostmenu.utils.client.mc
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
import net.minecraft.client.gui.screens.inventory.ContainerScreen
import net.minecraft.client.gui.screens.inventory.InventoryScreen
import net.minecraft.world.inventory.AbstractContainerMenu

val AbstractContainerMenu.isPlayerInventory: Boolean
    get() = this.containerId == 0

val isInInventoryScreen
    get() = mc.screen is InventoryScreen

val isInContainerScreen
    get() = mc.screen is ContainerScreen

val canCloseMainInventory
    get() = !isInInventoryScreen && mc.player?.containerMenu?.isPlayerInventory == true
        && InventoryManager.isInventoryOpen

val AbstractContainerScreen<*>?.syncId
    get() = this?.menu?.containerId ?: 0
