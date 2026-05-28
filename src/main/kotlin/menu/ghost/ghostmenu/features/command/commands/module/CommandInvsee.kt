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
package menu.ghost.ghostmenu.features.command.commands.module

import menu.ghost.ghostmenu.features.command.Command
import menu.ghost.ghostmenu.features.command.CommandException
import menu.ghost.ghostmenu.features.command.builder.CommandBuilder
import menu.ghost.ghostmenu.features.command.builder.ParameterBuilder
import menu.ghost.ghostmenu.features.command.builder.playerName
import menu.ghost.ghostmenu.features.module.modules.misc.ModuleInventoryTracker
import menu.ghost.ghostmenu.utils.client.mc
import menu.ghost.ghostmenu.utils.client.network
import menu.ghost.ghostmenu.utils.client.world
import menu.ghost.ghostmenu.utils.inventory.ViewedInventoryScreen
import java.util.UUID

/**
 * Command Invsee
 *
 * ???
 *
 * Module: [ModuleInventoryTracker]
 */
object CommandInvsee : Command.Factory {

    var viewedPlayer: UUID? = null

    override fun createCommand(): Command {
        return CommandBuilder
            .begin("invsee")
            .requiresIngame()
            .parameter(
                ParameterBuilder.playerName()
                    .required()
                    .build()
            )
            .handler {
                val inputName = args[0] as String
                val playerID = network.onlinePlayers.find { it.profile.name.equals(inputName, true) }?.profile?.id
                val player = { playerID?.let(world::getPlayerByUUID) ?: ModuleInventoryTracker.playerMap[playerID] }

                if (playerID == null || player() == null) {
                    throw CommandException(command.result("playerNotFound", inputName))
                }

                mc.schedule {
                    mc.setScreen(ViewedInventoryScreen(player))
                }

                viewedPlayer = playerID
            }
            .build()
    }
}
