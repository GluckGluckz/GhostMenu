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
package menu.ghost.ghostmenu.api.models.marketplace

import com.google.gson.annotations.SerializedName
import menu.ghost.ghostmenu.config.types.list.Tagged
import menu.ghost.ghostmenu.integration.theme.ThemeManager
import menu.ghost.ghostmenu.script.ScriptManager

enum class MarketplaceItemType(
    override val tag: String,
    val isListable: Boolean,
    val isSubscribable: Boolean
) : Tagged {
    @SerializedName("Config")
    CONFIG("Config", false, false),
    @SerializedName("Script")
    SCRIPT("Script", true, true),
    @SerializedName("Theme")
    THEME("Theme", true, true),
    @SerializedName("Other")
    OTHER("Other", false, false);

    suspend fun reload() = when (this) {
        THEME -> ThemeManager.load()
        SCRIPT -> ScriptManager.reload()
        else -> { }
    }
}
