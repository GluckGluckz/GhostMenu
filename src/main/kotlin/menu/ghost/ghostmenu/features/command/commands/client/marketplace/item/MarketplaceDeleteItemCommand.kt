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

import menu.ghost.ghostmenu.api.services.marketplace.MarketplaceApi
import menu.ghost.ghostmenu.features.command.CommandExecutor.suspendHandler
import menu.ghost.ghostmenu.features.command.builder.ParameterBuilder
import menu.ghost.ghostmenu.features.command.dsl.addParam
import menu.ghost.ghostmenu.features.command.dsl.buildCommand
import menu.ghost.ghostmenu.features.command.dsl.cast
import menu.ghost.ghostmenu.features.command.preset.accountOrException
import menu.ghost.ghostmenu.features.cosmetic.ClientAccountManager
import menu.ghost.ghostmenu.utils.client.chat
import menu.ghost.ghostmenu.utils.client.regular
import menu.ghost.ghostmenu.utils.client.variable

/**
 * Delete marketplace item
 */
fun marketplaceDeleteItemCommand() = buildCommand("delete") {

    val id = addParam("id") {
        verifiedBy(ParameterBuilder.INTEGER_VALIDATOR)
        required()
    }

    suspendHandler {
        val clientAccount = ClientAccountManager.accountOrException()

        val id = id.cast()
        MarketplaceApi.deleteMarketplaceItem(clientAccount.takeSession(), id)
        chat(regular(command.result("success", variable(id.toString()))))
    }
}
