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
import menu.ghost.ghostmenu.features.command.builder.block
import menu.ghost.ghostmenu.features.command.preset.pagedQuery
import menu.ghost.ghostmenu.features.module.modules.render.ModuleXRay
import menu.ghost.ghostmenu.utils.client.MessageMetadata
import menu.ghost.ghostmenu.utils.client.bold
import menu.ghost.ghostmenu.utils.client.chat
import menu.ghost.ghostmenu.utils.client.copyable
import menu.ghost.ghostmenu.utils.client.regular
import menu.ghost.ghostmenu.utils.client.variable
import menu.ghost.ghostmenu.utils.client.withColor
import net.minecraft.ChatFormatting
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.level.block.Block

/**
 * XRay Command
 *
 * Allows you to add, remove, list, clear, and reset blocks for the XRay module.
 *
 * Module: [ModuleXRay]
 */
object CommandXRay : Command.Factory {

    override fun createCommand(): Command {
        return CommandBuilder
            .begin("xray")
            .hub()
            .subcommand(andSubcommand())
            .subcommand(removeSubcommand())
            .subcommand(listSubcommand())
            .subcommand(clearSubcommand())
            .subcommand(resetSubcommand())
            .build()
    }

    private fun resetSubcommand() = CommandBuilder
        .begin("reset")
        .handler {
            ModuleXRay.applyDefaults()
            chat(
                regular(command.result("Reset the blocks to the default values")),
                metadata = MessageMetadata(id = "CXRay#global")
            )
        }
        .build()

    private fun clearSubcommand() = CommandBuilder
        .begin("clear")
        .handler {
            ModuleXRay.blocks.clear()
            chat(
                regular(command.result("blocksCleared")),
                metadata = MessageMetadata(id = "CXRay#global")
            )
        }
        .build()

    private fun listSubcommand() = CommandBuilder
        .begin("list")
        .pagedQuery(
            pageSize = 8,
            header = { result("list").withColor(ChatFormatting.RED).bold(true) },
            items = {
                ModuleXRay.blocks.sortedBy { it.descriptionId }
            },
            eachRow = { _, block ->
                regular("\u2B25 ")
                    .append(variable(block.name).copyable())
                    .append(regular(" ("))
                    .append(variable(BuiltInRegistries.BLOCK.getKey(block).toString()).copyable())
                    .append(regular(")"))
            }
        )

    private fun removeSubcommand() = CommandBuilder
        .begin("remove")
        .parameter(
            ParameterBuilder.block()
                .required()
                .build()
        )
        .handler {
            val block = args[0] as Block
            if (!ModuleXRay.blocks.remove(block)) {
                throw CommandException(command.result("blockNotFound", block.name))
            }

            chat(
                regular(command.result("blockRemoved", block.name)),
                metadata = MessageMetadata(id = "CXRay#info")
            )
        }
        .build()

    private fun andSubcommand() = CommandBuilder
        .begin("add")
        .parameter(
            ParameterBuilder.block()
                .required()
                .build()
        )
        .handler {
            val block = args[0] as Block
            if (!ModuleXRay.blocks.add(block)) {
                throw CommandException(command.result("blockIsPresent", block.name))
            }

            chat(
                regular(command.result("blockAdded", block.name)),
                metadata = MessageMetadata(id = "CXRay#info")
            )
        }
        .build()

}
