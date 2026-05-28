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

package menu.ghost.ghostmenu.integration.interop.protocol.rest.v1

import net.ccbluex.netty.http.application.ApplicationCall
import java.io.InputStream

/**
 * Write all data from [inputStream] and close it
 */
suspend fun ApplicationCall.respondInputStream(
    inputStream: InputStream,
    contentType: String?,
) = respondOutputStream(contentType) {
    inputStream.use {
        it.transferTo(this)
    }
}
