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
package menu.ghost.ghostmenu.api.services.client

import menu.ghost.ghostmenu.api.core.ApiConfig.Companion.API_BRANCH
import menu.ghost.ghostmenu.api.core.ApiConfig.Companion.config
import menu.ghost.ghostmenu.api.core.BaseApi
import menu.ghost.ghostmenu.api.models.client.AutoSettings
import menu.ghost.ghostmenu.api.models.client.Build
import menu.ghost.ghostmenu.api.models.client.MessageOfTheDay
import java.io.Reader

object ClientApi : BaseApi(config.apiEndpointV1) {

    suspend fun requestNewestBuildEndpoint(branch: String = API_BRANCH, release: Boolean = false) =
        get<Build>("/version/newest/$branch${if (release) "/release" else ""}")

    suspend fun requestMessageOfTheDayEndpoint(branch: String = API_BRANCH) =
        get<MessageOfTheDay>("/client/$branch/motd")

    suspend fun requestSettingsList(branch: String = API_BRANCH) =
        get<Array<AutoSettings>>("/client/$branch/settings")

    suspend fun requestSettingsScript(settingId: String, branch: String = API_BRANCH) =
        get<Reader>("/client/$branch/settings/$settingId")

}
