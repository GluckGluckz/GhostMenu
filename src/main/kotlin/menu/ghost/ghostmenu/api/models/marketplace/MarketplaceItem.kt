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

data class MarketplaceItem(
    val id: Int,
    val uid: String,
    val type: MarketplaceItemType,
    val name: String,
    val branch: String,
    val description: String,
    @SerializedName("thumbnail_pid")
    val thumbnailPid: String?,
    val featured: Boolean,
    @SerializedName("created_at")
    val createdAt: String,
    val status: MarketplaceItemStatus
)
