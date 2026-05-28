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
package menu.ghost.ghostmenu.features.command.commands.client.marketplace.item

import menu.ghost.ghostmenu.api.models.marketplace.MarketplaceItemType
import menu.ghost.ghostmenu.api.services.marketplace.MarketplaceApi
import menu.ghost.ghostmenu.features.command.CommandExecutor.suspendHandler
import menu.ghost.ghostmenu.features.command.builder.ParameterBuilder
import menu.ghost.ghostmenu.features.command.builder.enumChoice
import menu.ghost.ghostmenu.features.command.dsl.addParam
import menu.ghost.ghostmenu.features.command.dsl.buildCommand
import menu.ghost.ghostmenu.features.command.dsl.cast
import menu.ghost.ghostmenu.features.command.dsl.castVararg
import menu.ghost.ghostmenu.features.command.preset.accountOrException
import menu.ghost.ghostmenu.features.cosmetic.ClientAccountManager
import menu.ghost.ghostmenu.utils.client.chat
import menu.ghost.ghostmenu.utils.client.regular
import menu.ghost.ghostmenu.utils.client.variable

/**
 * Create marketplace item
 */
fun marketplaceCreateItemCommand() = buildCommand("create") {

    val name = addParam("name") {
        verifiedBy(ParameterBuilder.STRING_VALIDATOR)
            .required()
    }

    val type = addParam {
        enumChoice<MarketplaceItemType>("type")
            .required()
    }

    val description = addParam("description") {
        verifiedBy(ParameterBuilder.STRING_VALIDATOR)
            .vararg()
            .required()
    }

    suspendHandler {
        val clientAccount = ClientAccountManager.accountOrException()

        val name = name.cast()
        val type = type.cast()
        val description = description.castVararg().joinToString(" ")

        val response = MarketplaceApi.createMarketplaceItem(
            clientAccount.takeSession(),
            name,
            type,
            description
        )

        chat(
            regular(
                command.result(
                    "success",
                    variable(response.id.toString()),
                    variable(response.name)
                )
            )
        )
    }

}
