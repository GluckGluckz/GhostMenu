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
package menu.ghost.ghostmenu.api.services.auth

import menu.ghost.ghostmenu.api.core.ApiConfig.Companion.AUTH_BASE_URL
import menu.ghost.ghostmenu.api.core.BaseApi
import menu.ghost.ghostmenu.api.core.asForm
import menu.ghost.ghostmenu.api.models.auth.TokenResponse

/**
 * API for OAuth authentication
 */
object AuthenticationApi : BaseApi(AUTH_BASE_URL) {
    suspend fun exchangeToken(
        clientId: String,
        code: String,
        codeVerifier: String,
        redirectUri: String
    ) = post<TokenResponse>(
        "/token/",
        ("client_id=$clientId&code=$code&code_verifier=$codeVerifier&" +
            "grant_type=authorization_code&redirect_uri=$redirectUri").asForm()
    )

    suspend fun refreshToken(
        clientId: String,
        refreshToken: String
    ) = post<TokenResponse>(
        "/token/",
        "client_id=$clientId&refresh_token=$refreshToken&grant_type=refresh_token".asForm()
    )
}
