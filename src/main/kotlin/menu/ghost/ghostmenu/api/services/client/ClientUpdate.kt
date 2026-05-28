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

import com.vdurmont.semver4j.Semver
import kotlinx.coroutines.async
import menu.ghost.ghostmenu.GhostMenu
import menu.ghost.ghostmenu.api.core.ioScope
import menu.ghost.ghostmenu.utils.client.GitInfo
import menu.ghost.ghostmenu.utils.client.logger
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter

object ClientUpdate {

    val update = ioScope.async {
        runCatching {
            val newestBuild = runCatching {
                ClientApi.requestNewestBuildEndpoint(
                    branch = GhostMenu.clientBranch,
                    release = !GhostMenu.IN_DEVELOPMENT
                )
            }.onFailure { exception ->
                logger.error("Unable to receive update information", exception)
            }.getOrNull() ?: return@async null

            val newestSemVersion = Semver(newestBuild.lbVersion, Semver.SemverType.LOOSE)

            val isNewer = if (GhostMenu.IN_DEVELOPMENT) { // check if new build is newer than current build
                val newestVersionDate = newestBuild.date
                val currentVersionDate = OffsetDateTime.parse(
                    GitInfo.get("git.commit.time"),
                    DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssZ")
                )

                newestVersionDate > currentVersionDate
            } else {
                // check if version number is higher than current version number (on release builds only!)
                val clientSemVersion = Semver(GhostMenu.clientVersion, Semver.SemverType.LOOSE)

                newestBuild.release && newestSemVersion.isGreaterThan(clientSemVersion)
            }

            if (isNewer) {
                newestBuild
            } else {
                null
            }
        }.onFailure { exception ->
            logger.error("Failed to check for update", exception)
        }.getOrNull()
    }

}
