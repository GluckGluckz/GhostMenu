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
package menu.ghost.ghostmenu.features.command.commands.module.teleport

import menu.ghost.ghostmenu.features.command.Command
import menu.ghost.ghostmenu.features.command.CommandException
import menu.ghost.ghostmenu.features.command.builder.CommandBuilder
import menu.ghost.ghostmenu.features.command.builder.ParameterBuilder
import menu.ghost.ghostmenu.features.module.MinecraftShortcuts
import menu.ghost.ghostmenu.features.module.modules.movement.ModuleTeleport
import java.awt.Toolkit
import java.awt.datatransfer.StringSelection

/**
 * Teleport Command
 *
 * Allows you to teleport.
 *
 * Module: [ModuleTeleport]
 */
object CommandPlayerTeleport : Command.Factory, MinecraftShortcuts {

    override fun createCommand(): Command {
        return CommandBuilder
            .begin("playerteleport")
            .alias("playertp", "ptp")
            .requiresIngame()
            .parameter(
                ParameterBuilder
                    .begin<String>("player")
                    .required()
                    .build(),
            )
            .parameter(
                ParameterBuilder
                    .begin<String>("copy")
                    .optional()
                    .build()
            )
            .handler {
                val player = world.players().find { it.gameProfile.name.equals(args[0] as String, true) }
                    ?: throw CommandException(command.result("playerNotFound"))

                val y = if (ModuleTeleport.highTp) {
                        ModuleTeleport.highTpAmount
                    } else {
                        player.y
                    }

                if (args.size > 1 && args[1] == "copy") {
                    val clipboard = ".teleport ${player.x.toInt()} ${y.toInt()} ${player.z.toInt()}"

                    Toolkit.getDefaultToolkit().systemClipboard.setContents(StringSelection(clipboard), null)
                    return@handler
                }

                ModuleTeleport.indicateTeleport(player.x, y.toDouble(), player.z)
            }
            .build()
    }
}
