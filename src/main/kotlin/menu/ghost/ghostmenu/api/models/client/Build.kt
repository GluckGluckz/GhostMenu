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
package menu.ghost.ghostmenu.api.models.client

import com.google.gson.annotations.SerializedName

import java.time.OffsetDateTime

data class Build(
    @SerializedName("build_id") val buildId: Int,
    @SerializedName("commit_id") val commitId: String,
    val branch: String,
    @SerializedName("lb_version") val lbVersion: String,
    @SerializedName("mc_version") val mcVersion: String,
    val release: Boolean,
    val date: OffsetDateTime,
    val message: String,
    val url: String
)
