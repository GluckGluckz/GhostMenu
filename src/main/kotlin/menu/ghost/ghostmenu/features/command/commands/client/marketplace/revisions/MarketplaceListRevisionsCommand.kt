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
package menu.ghost.ghostmenu.features.command.commands.client.marketplace.revisions

import menu.ghost.ghostmenu.api.models.marketplace.MarketplaceItemStatus
import menu.ghost.ghostmenu.api.services.marketplace.MarketplaceApi
import menu.ghost.ghostmenu.features.command.Command
import menu.ghost.ghostmenu.features.command.CommandExecutor.suspendHandler
import menu.ghost.ghostmenu.features.command.builder.CommandBuilder
import menu.ghost.ghostmenu.features.command.builder.ParameterBuilder
import menu.ghost.ghostmenu.utils.client.chat
import menu.ghost.ghostmenu.utils.client.regular
import menu.ghost.ghostmenu.utils.client.variable

/**
 * List marketplace item revisions
 */
object MarketplaceListRevisionsCommand : Command.Factory {

    override fun createCommand() = CommandBuilder.begin("list")
        .parameter(
            ParameterBuilder
                .begin<Int>("id")
                .verifiedBy(ParameterBuilder.INTEGER_VALIDATOR)
                .required()
                .build()
        )
        .suspendHandler {
            val id = args[0] as Int

            val response = MarketplaceApi.getMarketplaceItemRevisions(id)

            // Filter out pending revisions
            val activeRevisions = response.items.filter { it.status != MarketplaceItemStatus.PENDING }

            if (activeRevisions.isEmpty()) {
                chat(regular(command.result("noRevisions")))
                return@suspendHandler
            }

            chat(regular(command.result("header", variable(id.toString()))))

            for (revision in activeRevisions) {
                chat(
                    regular(
                        command.result(
                            "revision",
                            variable(revision.version),
                            variable(revision.createdAt)
                        )
                    )
                )
            }
        }
        .build()
}
