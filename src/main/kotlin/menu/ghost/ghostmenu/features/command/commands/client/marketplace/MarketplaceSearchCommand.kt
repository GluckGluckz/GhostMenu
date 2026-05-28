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

import menu.ghost.ghostmenu.api.services.marketplace.MarketplaceApi
import menu.ghost.ghostmenu.features.command.Command
import menu.ghost.ghostmenu.features.command.CommandExecutor.suspendHandler
import menu.ghost.ghostmenu.features.command.builder.CommandBuilder
import menu.ghost.ghostmenu.features.command.builder.ParameterBuilder
import menu.ghost.ghostmenu.features.marketplace.MarketplaceManager
import menu.ghost.ghostmenu.utils.client.chat
import menu.ghost.ghostmenu.utils.client.onClick
import menu.ghost.ghostmenu.utils.client.onHover
import menu.ghost.ghostmenu.utils.client.regular
import menu.ghost.ghostmenu.utils.client.variable
import net.minecraft.network.chat.ClickEvent
import net.minecraft.network.chat.HoverEvent

/**
 * Search marketplace items
 */
@Suppress("LongMethod", "CognitiveComplexMethod")
object MarketplaceSearchCommand : Command.Factory {

    override fun createCommand() = CommandBuilder.begin("search")
        .parameter(
            ParameterBuilder
                .begin<String>("query")
                .verifiedBy(ParameterBuilder.STRING_VALIDATOR)
                .vararg()
                .required()
                .build()
        )
        .parameter(
            ParameterBuilder
                .begin<Int>("page")
                .verifiedBy(ParameterBuilder.INTEGER_VALIDATOR)
                .optional()
                .build()
        )
        .suspendHandler {
            val query = (args[0] as Array<*>).joinToString(" ")
            val page = args.getOrNull(1) as? Int ?: 1

            chat(regular(command.result("searching")))

            val response = MarketplaceApi.getMarketplaceItems(
                page = page,
                limit = 10,
                query = query
            )

            if (response.items.isEmpty()) {
                chat(regular(command.result("noResults")))
                return@suspendHandler
            }

            chat(regular(command.result("header",
                variable(page.toString()),
                variable(response.pagination.pages.toString())
            )))

            for (item in response.items) {
                val isSubscribed = MarketplaceManager.isSubscribed(item.id)
                val action = if (isSubscribed) "unsubscribe" else "subscribe"
                chat(
                    regular(
                        command.result(
                            "item",
                            variable(item.id.toString()),
                            variable("${item.name}${if (isSubscribed) "*" else ""}"),
                            variable(item.type.toString().lowercase()),
                            variable(if (item.featured) "★" else "")
                        ).onClick(
                            ClickEvent.SuggestCommand(
                                ".marketplace $action ${item.id}"
                            )
                        ).onHover(
                            HoverEvent.ShowText(
                                variable(command.result("hover", variable(action), item.id))
                            )
                        )
                    )
                )
            }
        }
        .build()
}
