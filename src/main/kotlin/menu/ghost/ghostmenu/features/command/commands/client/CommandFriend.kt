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
import menu.ghost.ghostmenu.features.command.CommandException
import menu.ghost.ghostmenu.features.command.builder.CommandBuilder
import menu.ghost.ghostmenu.features.command.builder.ParameterBuilder
import menu.ghost.ghostmenu.features.command.builder.playerName
import menu.ghost.ghostmenu.features.misc.FriendManager
import menu.ghost.ghostmenu.utils.client.MessageMetadata
import menu.ghost.ghostmenu.utils.client.bold
import menu.ghost.ghostmenu.utils.client.bypassNameProtection
import menu.ghost.ghostmenu.utils.client.chat
import menu.ghost.ghostmenu.utils.client.copyable
import menu.ghost.ghostmenu.utils.client.italic
import menu.ghost.ghostmenu.utils.client.mc
import menu.ghost.ghostmenu.utils.client.onClick
import menu.ghost.ghostmenu.utils.client.onHover
import menu.ghost.ghostmenu.utils.client.regular
import menu.ghost.ghostmenu.utils.client.removeMessage
import menu.ghost.ghostmenu.utils.client.variable
import net.minecraft.ChatFormatting
import net.minecraft.network.chat.ClickEvent
import net.minecraft.network.chat.HoverEvent

private const val MSG_NO_FRIENDS = "noFriends"
private const val MSG_SUCCESS = "success"
private const val MESSAGE_ID = "CFriend#info"

/**
 * Friend Command
 *
 * Provides subcommands related to managing friends, such as adding, removing, aliasing, listing, and clearing friends.
 */
object CommandFriend : Command.Factory {

    override fun createCommand(): Command {
        return CommandBuilder
            .begin("friend")
            .hub()
            .subcommand(createAddSubcommand())
            .subcommand(createRemoveSubcommand())
            .subcommand(createAliasSubcommand())
            .subcommand(createListSubcommand())
            .subcommand(createClearSubcommand())
            .build()
    }

    private fun createClearSubcommand(): Command {
        return CommandBuilder
            .begin("clear")
            .handler {
                if (FriendManager.friends.isEmpty()) {
                    throw CommandException(command.result(MSG_NO_FRIENDS))
                } else {
                    FriendManager.friends.clear()

                    chat(
                        regular(command.result(MSG_SUCCESS)),
                        metadata = MessageMetadata(id = MESSAGE_ID)
                    )
                }
            }
            .build()
    }

    private fun createListSubcommand(): Command {
        return CommandBuilder
            .begin("list")
            .handler {
                if (FriendManager.friends.isEmpty()) {
                    chat(
                        command.result(MSG_NO_FRIENDS),
                        metadata = MessageMetadata(id = MESSAGE_ID)
                    )
                } else {
                    mc.gui.chat.removeMessage(MESSAGE_ID)
                    val data = MessageMetadata(id = MESSAGE_ID, remove = false)

                    FriendManager.friends.forEachIndexed { index, friend ->
                        val alias = friend.alias ?: friend.getDefaultName(index)

                        val friendTextWithEvent = variable(friend.name)
                            .bypassNameProtection()
                            .copyable(copyContent = friend.name)
                            .italic(true)

                        val removeCommand = ".friend remove ${friend.name}"
                        val removeText = regular("Remove ${friend.name}")

                        val removeButton = regular("[X]")
                            .withStyle(ChatFormatting.RED)
                            .bold(true)
                            .onHover(HoverEvent.ShowText(removeText))
                            .onClick(ClickEvent.SuggestCommand(removeCommand))

                        chat(
                            regular("- "),
                            friendTextWithEvent,
                            regular(" ("),
                            variable(alias),
                            regular(") "),
                            removeButton,
                            metadata = data
                        )
                    }
                }
            }
            .build()
    }

    private fun createAliasSubcommand(): Command {
        return CommandBuilder
            .begin("alias")
            .parameter(
                ParameterBuilder
                    .begin<String>("name")
                    .verifiedBy(ParameterBuilder.STRING_VALIDATOR)
                    .autocompletedFrom { FriendManager.friends.map { it.name } }
                    .required()
                    .build()
            )
            .parameter(
                ParameterBuilder
                    .begin<String>("alias")
                    .verifiedBy(ParameterBuilder.STRING_VALIDATOR)
                    .required()
                    .build()
            )
            .handler {
                val name = args[0] as String
                val friend = FriendManager.friends.firstOrNull { it.name == name }

                if (friend != null) {
                    friend.alias = args[1] as String

                    chat(
                        regular(command.result(MSG_SUCCESS, variable(name), variable(args[1] as String))),
                        metadata = MessageMetadata(id = MESSAGE_ID)
                    )
                } else {
                    throw CommandException(command.result("notFriends", variable(name)))
                }
            }
            .build()
    }

    private fun createRemoveSubcommand(): Command {
        return CommandBuilder
            .begin("remove")
            .parameter(
                ParameterBuilder
                    .begin<String>("name")
                    .verifiedBy(ParameterBuilder.STRING_VALIDATOR)
                    .required()
                    .build()
            )
            .handler {
                val friend = FriendManager.Friend(args[0] as String, null)

                if (FriendManager.friends.remove(friend)) {
                    chat(
                        regular(command.result(MSG_SUCCESS, variable(friend.name))),
                        metadata = MessageMetadata(id = MESSAGE_ID)
                    )
                } else {
                    throw CommandException(command.result("notFriends", variable(friend.name)))
                }
            }
            .build()
    }

    private fun createAddSubcommand(): Command {
        return CommandBuilder
            .begin("add")
            .parameter(
                ParameterBuilder.playerName()
                    .required()
                    .build()
            )
            .parameter(
                ParameterBuilder
                    .begin<String>("alias")
                    .verifiedBy(ParameterBuilder.STRING_VALIDATOR)
                    .optional()
                    .build()
            )
            .handler {
                val friend = FriendManager.Friend(args[0] as String, args.getOrNull(1) as String?)

                if (FriendManager.friends.add(friend)) {
                    if (friend.alias == null) {
                        chat(
                            regular(command.result(MSG_SUCCESS, variable(friend.name))),
                            metadata = MessageMetadata(id = MESSAGE_ID)
                        )
                    } else {
                        chat(
                            regular(
                                command.result(
                                    "successAlias",
                                    variable(friend.name),
                                    variable(friend.alias!!)
                                )
                            ),
                            metadata = MessageMetadata(id = MESSAGE_ID)
                        )
                    }
                } else {
                    throw CommandException(command.result("alreadyFriends", variable(friend.name)))
                }

            }
            .build()
    }
}
