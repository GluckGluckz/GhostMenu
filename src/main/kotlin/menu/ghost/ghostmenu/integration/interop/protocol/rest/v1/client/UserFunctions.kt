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
@file:Suppress("TooManyFunctions")

package menu.ghost.ghostmenu.integration.interop.protocol.rest.v1.client

import menu.ghost.ghostmenu.api.models.auth.ClientAccount
import menu.ghost.ghostmenu.api.services.auth.OAuthClient.startAuth
import menu.ghost.ghostmenu.config.ConfigSystem
import menu.ghost.ghostmenu.config.gson.interopGson
import menu.ghost.ghostmenu.event.EventManager
import menu.ghost.ghostmenu.event.events.UserLoggedInEvent
import menu.ghost.ghostmenu.event.events.UserLoggedOutEvent
import menu.ghost.ghostmenu.features.cosmetic.ClientAccountManager
import menu.ghost.ghostmenu.utils.client.browseUrl
import net.ccbluex.netty.http.routing.Routing

// GET /api/v1/client/user
private fun Routing.getUser() = get {
    val clientAccount = ClientAccountManager.clientAccount
    if (clientAccount == ClientAccount.EMPTY_ACCOUNT) {
        call.unauthorized("Not logged in")
    }

    val userInformation = clientAccount.userInformation ?: run {
        clientAccount.updateInfo()
        clientAccount.userInformation
    }

    call.respond(interopGson.toJsonTree(userInformation))
}

// POST /api/v2/client/user/login
private fun Routing.loginUser() = post("/login") {
    val clientAccount = ClientAccountManager.clientAccount
    if (clientAccount != ClientAccount.EMPTY_ACCOUNT) {
        call.badRequest("Already logged in")
    }

    val account = startAuth(::browseUrl).apply {
        updateInfo()
    }
    ClientAccountManager.clientAccount = account
    ConfigSystem.store(ClientAccountManager)
    EventManager.callEvent(UserLoggedInEvent)

    call.respond(interopGson.toJsonTree(account.userInformation))
}

// POST /api/v2/client/user/logout
private fun Routing.logoutUser() = post("/logout") {
    val clientAccount = ClientAccountManager.clientAccount
    if (clientAccount == ClientAccount.EMPTY_ACCOUNT) {
        call.badRequest("Not logged in")
    }

    ClientAccountManager.clientAccount = ClientAccount.EMPTY_ACCOUNT
    ConfigSystem.store(ClientAccountManager)
    EventManager.callEvent(UserLoggedOutEvent)
    call.respondNoContent()
}

internal fun Routing.userRoutes() = route("/user") {
    getUser()
    loginUser()
    logoutUser()
}
