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
package menu.ghost.ghostmenu.features.command.commands.ingame

import menu.ghost.ghostmenu.features.command.Command
import menu.ghost.ghostmenu.features.command.builder.CommandBuilder
import menu.ghost.ghostmenu.utils.client.chat
import menu.ghost.ghostmenu.utils.client.player
import menu.ghost.ghostmenu.utils.client.regular
import menu.ghost.ghostmenu.utils.client.variable

/**
 * Ping Command
 *
 * Verifies the latency of the current player.
 */
object CommandPing : Command.Factory {

    override fun createCommand(): Command {
        return CommandBuilder
            .begin("ping")
            .requiresIngame()
            .handler {
                val ping = requireNotNull(player.playerInfo?.latency) { "Player Info Is Null" }
                chat(regular(command.result("pingCheck", variable(ping.toString()))), command)
            }
            .build()
    }

}
