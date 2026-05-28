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

package menu.ghost.ghostmenu.features.command.commands.client.client

import menu.ghost.ghostmenu.features.command.Command
import menu.ghost.ghostmenu.features.command.builder.CommandBuilder

/**
 * Client Command
 *
 * Provides subcommands for client management.
 */
object CommandClient : Command.Factory {

    /**
     * Creates client command with a variety of subcommands.
     */
    override fun createCommand(): Command {
        return CommandBuilder.begin("client")
            .hub()
            .subcommand(CommandClientInfoSubcommand.infoCommand())
            .subcommand(CommandClientBrowserSubcommand.browserCommand())
            .subcommand(CommandClientIntegrationSubcommand.integrationCommand())
            .subcommand(CommandClientLanguageSubcommand.languageCommand())
            .subcommand(CommandClientThemeSubcommand.themeCommand())
            .subcommand(CommandClientAppearanceSubcommand.appearanceCommand())
            .subcommand(CommandClientPrefixSubcommand.prefixCommand())
            .subcommand(CommandClientDestructSubcommand.destructCommand())
            .subcommand(CommandClientAccountSubcommand.accountCommand())
            .subcommand(CommandClientCosmeticsSubcommand.cosmeticsCommand())
            .subcommand(CommandClientConfigSubcommand.configCommand())
            .build()
    }

}
