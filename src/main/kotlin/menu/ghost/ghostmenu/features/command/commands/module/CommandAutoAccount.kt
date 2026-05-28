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
import menu.ghost.ghostmenu.features.command.builder.CommandBuilder
import menu.ghost.ghostmenu.features.module.modules.misc.ModuleAutoAccount

/**
 * AutoAccount Command
 *
 * Allows you to manually trigger the actions of [ModuleAutoAccount].
 *
 * Module: [ModuleAutoAccount]
 */
object CommandAutoAccount : Command.Factory {

    @Suppress("SpellCheckingInspection")
    override fun createCommand(): Command {
        return CommandBuilder
            .begin("autoaccount")
            .requiresIngame()
            .hub()
            .subcommand(
                CommandBuilder
                    .begin("register")
                    .handler {
                        ModuleAutoAccount.register()
                    }
                    .build()
            )
            .subcommand(
                CommandBuilder
                    .begin("login")
                    .handler {
                        ModuleAutoAccount.login()
                    }
                    .build()
            )
            .build()
    }

}
