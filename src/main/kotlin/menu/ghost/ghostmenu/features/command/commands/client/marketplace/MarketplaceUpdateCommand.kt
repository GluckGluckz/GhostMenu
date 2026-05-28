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
package menu.ghost.ghostmenu.features.command.commands.client.marketplace

import menu.ghost.ghostmenu.features.command.Command
import menu.ghost.ghostmenu.features.command.CommandException
import menu.ghost.ghostmenu.features.command.CommandExecutor.suspendHandler
import menu.ghost.ghostmenu.features.command.builder.CommandBuilder
import menu.ghost.ghostmenu.features.command.builder.ParameterBuilder
import menu.ghost.ghostmenu.features.marketplace.MarketplaceManager
import menu.ghost.ghostmenu.lang.translation
import menu.ghost.ghostmenu.utils.client.chat
import menu.ghost.ghostmenu.utils.client.regular
import menu.ghost.ghostmenu.utils.client.variable

/**
 * Subscribe to marketplace item
 */
object MarketplaceUpdateCommand : Command.Factory {

    override fun createCommand() = CommandBuilder.begin("update")
        .parameter(
            ParameterBuilder
                .begin<Int>("id")
                .verifiedBy(ParameterBuilder.INTEGER_VALIDATOR)
                .autocompletedFrom {
                    MarketplaceManager.subscribedItems.map { item ->
                        item.id.toString()
                    }
                }
                .optional()
                .build()
        )
        .suspendHandler {
            val id = args.getOrNull(0) as Int?

            if (id != null) {
                val item = MarketplaceManager.getItem(id)
                    ?: throw CommandException(
                        translation(
                            "command.marketplace.error.itemNotFound",
                            variable(id.toString())
                        )
                    )

                MarketplaceManager.update(item, command = command)
            } else {
                if (MarketplaceManager.subscribedItems.isEmpty()) {
                    throw CommandException(command.result("noSubscribedItems"))
                }

                chat(regular(command.result("updatingAll")))
                MarketplaceManager.updateAll(command = command)
                chat(regular(command.result("updatedAll")))
            }
        }
        .build()

}
