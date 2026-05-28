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

import menu.ghost.ghostmenu.integration.interop.protocol.rest.v1.client.accountRoutes
import menu.ghost.ghostmenu.integration.interop.protocol.rest.v1.client.clientRoutes
import menu.ghost.ghostmenu.integration.interop.protocol.rest.v1.client.componentRoutes
import menu.ghost.ghostmenu.integration.interop.protocol.rest.v1.client.globalRoutes
import menu.ghost.ghostmenu.integration.interop.protocol.rest.v1.client.localStorageRoutes
import menu.ghost.ghostmenu.integration.interop.protocol.rest.v1.client.marketplaceRoutes
import menu.ghost.ghostmenu.integration.interop.protocol.rest.v1.client.moduleRoutes
import menu.ghost.ghostmenu.integration.interop.protocol.rest.v1.client.proxyRoutes
import menu.ghost.ghostmenu.integration.interop.protocol.rest.v1.client.screenRoutes
import menu.ghost.ghostmenu.integration.interop.protocol.rest.v1.client.sessionRoutes
import menu.ghost.ghostmenu.integration.interop.protocol.rest.v1.client.spooferRoutes
import menu.ghost.ghostmenu.integration.interop.protocol.rest.v1.client.themeRoutes
import menu.ghost.ghostmenu.integration.interop.protocol.rest.v1.client.userRoutes
import menu.ghost.ghostmenu.integration.interop.protocol.rest.v1.features.browserRoutes
import menu.ghost.ghostmenu.integration.interop.protocol.rest.v1.features.protocolRoutes
import menu.ghost.ghostmenu.integration.interop.protocol.rest.v1.features.reconnectRoutes
import menu.ghost.ghostmenu.integration.interop.protocol.rest.v1.game.inputRoutes
import menu.ghost.ghostmenu.integration.interop.protocol.rest.v1.game.playerRoutes
import menu.ghost.ghostmenu.integration.interop.protocol.rest.v1.game.registryRoutes
import menu.ghost.ghostmenu.integration.interop.protocol.rest.v1.game.serverListRoutes
import menu.ghost.ghostmenu.integration.interop.protocol.rest.v1.game.textureRoutes
import menu.ghost.ghostmenu.integration.interop.protocol.rest.v1.game.worldListRoutes
import net.ccbluex.netty.http.routing.Routing

internal fun Routing.registerInteropFunctions() = route("/api/v1/client") {
    clientRoutes()
    userRoutes()
    localStorageRoutes()
    themeRoutes()
    screenRoutes()
    moduleRoutes()
    componentRoutes()
    sessionRoutes()
    accountRoutes()
    proxyRoutes()
    browserRoutes()
    protocolRoutes()
    reconnectRoutes()
    spooferRoutes()
    globalRoutes()
    inputRoutes()
    playerRoutes()
    registryRoutes()
    serverListRoutes()
    textureRoutes()
    worldListRoutes()
    marketplaceRoutes()
}
