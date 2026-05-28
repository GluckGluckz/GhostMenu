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
package menu.ghost.ghostmenu.api.services.cdn

import menu.ghost.ghostmenu.api.core.ApiConfig.Companion.CLIENT_CDN
import menu.ghost.ghostmenu.api.core.BaseApi
import menu.ghost.ghostmenu.api.core.utf8Lines
import okio.BufferedSource

object ClientCdn : BaseApi(CLIENT_CDN) {
    suspend fun requestStaffList(address: String): Set<String> =
        get<BufferedSource>("/staffs/$address").utf8Lines().asSequence().toHashSet()
}
