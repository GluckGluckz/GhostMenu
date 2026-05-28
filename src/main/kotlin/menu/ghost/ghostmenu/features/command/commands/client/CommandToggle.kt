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
package menu.ghost.ghostmenu.features.command.commands.client

import menu.ghost.ghostmenu.features.command.Command
import menu.ghost.ghostmenu.features.command.builder.CommandBuilder
import menu.ghost.ghostmenu.features.command.builder.ParameterBuilder
import menu.ghost.ghostmenu.features.command.builder.module
import menu.ghost.ghostmenu.features.module.ClientModule
import menu.ghost.ghostmenu.utils.client.MessageMetadata
import menu.ghost.ghostmenu.utils.client.chat
import menu.ghost.ghostmenu.utils.client.regular
import menu.ghost.ghostmenu.utils.client.variable

/**
 * Toggle Command
 *
 * Allows you to enable or disable a specific module.
 */
object CommandToggle : Command.Factory {

    override fun createCommand(): Command {
        return CommandBuilder
            .begin("toggle")
            .alias("t")
            .parameter(
                ParameterBuilder.module()
                    .required()
                    .build()
            )
            .handler {
                val module = args[0] as ClientModule

                val isEnabled = !module.enabled
                module.enabled = isEnabled
                chat(
                    regular(
                        command.result(
                            "moduleToggled",
                            variable(module.name),
                            variable(if (isEnabled) command.result("enabled") else command.result("disabled"))
                        )
                    ),
                    metadata = MessageMetadata(id = "CToggle#success${module.name}")
                )
            }
            .build()
    }

}
