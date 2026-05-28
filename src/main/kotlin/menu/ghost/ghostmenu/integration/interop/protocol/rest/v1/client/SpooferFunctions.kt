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

package menu.ghost.ghostmenu.integration.interop.protocol.rest.v1.client

import menu.ghost.ghostmenu.config.ConfigSystem
import menu.ghost.ghostmenu.config.gson.interopGson
import menu.ghost.ghostmenu.features.spoofer.SpooferManager
import net.ccbluex.netty.http.routing.Routing

private fun Routing.getSpooferConfig() = get {
    // Serialize MultiplayerConfigurable to JSON
    call.respond(ConfigSystem.serializeValueGroup(SpooferManager, gson = interopGson))
}

private fun Routing.putSpooferConfig() = put {
    ConfigSystem.deserializeValueGroup(SpooferManager, call.body.reader())
    ConfigSystem.store(SpooferManager)
    call.respondNoContent()
}

internal fun Routing.spooferRoutes() = route("/spoofer") {
    getSpooferConfig()
    putSpooferConfig()
}
