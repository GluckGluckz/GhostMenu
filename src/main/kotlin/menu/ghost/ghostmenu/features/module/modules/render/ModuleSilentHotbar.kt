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

import menu.ghost.ghostmenu.features.module.ClientModule
import menu.ghost.ghostmenu.features.module.ModuleCategories
import menu.ghost.ghostmenu.injection.mixins.minecraft.item.MixinItemInHandRenderer
import menu.ghost.ghostmenu.utils.client.SilentHotbar

/**
 * Module SilentHotbar
 *
 * Disables showing the item selected in [SilentHotbar] in the player's hand.
 *
 * Handled in [MixinItemInHandRenderer].
 */
object ModuleSilentHotbar : ClientModule("SilentHotbar", ModuleCategories.RENDER) {
    val noCooldownProgress by boolean("NoCooldownProgress", true)
}
