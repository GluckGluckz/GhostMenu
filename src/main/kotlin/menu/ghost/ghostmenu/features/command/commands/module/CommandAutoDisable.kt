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
import menu.ghost.ghostmenu.features.command.builder.modules
import menu.ghost.ghostmenu.features.command.preset.pagedQuery
import menu.ghost.ghostmenu.features.module.ClientModule
import menu.ghost.ghostmenu.features.module.modules.world.ModuleAutoDisable
import menu.ghost.ghostmenu.utils.client.MessageMetadata
import menu.ghost.ghostmenu.utils.text.asText
import menu.ghost.ghostmenu.utils.client.bold
import menu.ghost.ghostmenu.utils.client.chat
import menu.ghost.ghostmenu.utils.client.copyable
import menu.ghost.ghostmenu.utils.client.regular
import menu.ghost.ghostmenu.utils.client.variable
import menu.ghost.ghostmenu.utils.client.withColor
import net.minecraft.ChatFormatting

/**
 * AutoDisable Command
 *
 * Allows you to manage the list of modules that are automatically disabled.
 * It provides subcommands to add, remove, list and clear modules from the auto-disable list.
 *
 * Module: [ModuleAutoDisable]
 */
object CommandAutoDisable : Command.Factory {

    override fun createCommand(): Command {
        return CommandBuilder
            .begin("autodisable")
            .hub()
            .subcommand(addSubcommand())
            .subcommand(removeSubcommand())
            .subcommand(listSubcommand())
            .subcommand(clearSubcommand())
            .build()
    }

    private fun clearSubcommand() = CommandBuilder
        .begin("clear")
        .handler {
            ModuleAutoDisable.clear()
            chat(
                command.result("modulesCleared"),
                metadata = MessageMetadata(id = "CAutoDisable#global")
            )
        }
        .build()

    private fun listSubcommand() = CommandBuilder
        .begin("list")
        .pagedQuery(
            pageSize = 8,
            header = {
                result("modules").withColor(ChatFormatting.RED).bold(true)
            },
            items = {
                ModuleAutoDisable.modules
            },
            eachRow = { _, module ->
                "\u2B25 ".asText()
                    .withStyle(ChatFormatting.BLUE)
                    .append(variable(module.name).copyable())
                    .append(regular(" ("))
                    .append(variable(module.bind.keyName).copyable())
                    .append(regular(")"))
            }
        )

    private fun removeSubcommand() = CommandBuilder
        .begin("remove")
        .parameter(
            ParameterBuilder.modules(all = ModuleAutoDisable.modules)
                .required()
                .build()
        )
        .handler {
            val modules = args[0] as Set<ClientModule>

            modules.forEach { module ->
                if (!ModuleAutoDisable.remove(module)) {
                    throw CommandException(command.result("moduleNotPresent", module.name))
                }

                chat(
                    regular(
                        command.result(
                            "moduleRemoved",
                            variable(module.name)
                        )
                    ),
                    command
                )
            }
        }
        .build()

    private fun addSubcommand() = CommandBuilder
        .begin("add")
        .parameter(
            ParameterBuilder.modules()
                .required()
                .build()
        )
        .handler {
            val modules = args[0] as Set<ClientModule>

            modules.forEach { module ->
                if (!ModuleAutoDisable.add(module)) {
                    throw CommandException(command.result("moduleIsPresent", module.name))
                }

                chat(regular(command.result("moduleAdded", variable(module.name))), command)
            }
        }
        .build()

}
