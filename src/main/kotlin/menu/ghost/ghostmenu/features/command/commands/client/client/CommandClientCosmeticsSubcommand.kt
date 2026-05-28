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
package menu.ghost.ghostmenu.features.command.commands.client.client

import kotlinx.coroutines.suspendCancellableCoroutine
import menu.ghost.ghostmenu.features.command.CommandExecutor.suspendHandler
import menu.ghost.ghostmenu.features.command.builder.CommandBuilder
import menu.ghost.ghostmenu.features.cosmetic.ClientAccountManager
import menu.ghost.ghostmenu.features.cosmetic.CosmeticService
import menu.ghost.ghostmenu.utils.client.browseUrl
import menu.ghost.ghostmenu.utils.client.chat
import menu.ghost.ghostmenu.utils.client.regular
import kotlin.coroutines.resume

object CommandClientCosmeticsSubcommand {
    fun cosmeticsCommand() = CommandBuilder
        .begin("cosmetics")
        .hub()
        .subcommand(refreshSubcommand())
        .subcommand(manageSubcommand())
        .build()

    private fun manageSubcommand() = CommandBuilder.begin("manage")
        .handler {
            browseUrl("https://user.ghost.menu/cosmetics")
        }
        .build()

    private fun refreshSubcommand() = CommandBuilder.begin("refresh")
        .suspendHandler {
            chat(
                regular(
                    "Refreshing cosmetics..."
                )
            )
            CosmeticService.carriersCosmetics.clear()
            ClientAccountManager.clientAccount.cosmetics = null

            suspendCancellableCoroutine { continuation ->
                CosmeticService.refreshCarriers(true) {
                    chat(
                        regular(
                            "Cosmetic System has been refreshed."
                        )
                    )
                    continuation.resume(Unit)
                }
            }
        }
        .build()
}
