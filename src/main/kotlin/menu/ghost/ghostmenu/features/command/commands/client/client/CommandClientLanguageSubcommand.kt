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

import net.ccbluex.fastutil.mapToArray
import menu.ghost.ghostmenu.config.ConfigSystem
import menu.ghost.ghostmenu.features.command.builder.CommandBuilder
import menu.ghost.ghostmenu.features.command.builder.ParameterBuilder
import menu.ghost.ghostmenu.features.global.GlobalManager
import menu.ghost.ghostmenu.lang.LanguageManager
import menu.ghost.ghostmenu.utils.client.chat
import menu.ghost.ghostmenu.utils.client.regular

object CommandClientLanguageSubcommand {
    fun languageCommand() = CommandBuilder.begin("language")
        .hub()
        .subcommand(listSubcommand())
        .subcommand(setSubcommand())
        .subcommand(unsetSubcommand())
        .build()

    private fun unsetSubcommand() = CommandBuilder.begin("unset")
        .handler {
            chat(regular("Unset override language..."))
            LanguageManager.clientLanguage = LanguageManager.ClientLanguage.AUTO
            ConfigSystem.store(GlobalManager)
        }.build()

    private fun setSubcommand() = CommandBuilder.begin("set")
        .parameter(
            ParameterBuilder.begin<String>("language")
                .autocompletedFrom { LanguageManager.languageCodes }
                .verifiedBy(ParameterBuilder.STRING_VALIDATOR).required()
                .build()
        ).handler {
            val language = args[0] as String
            val choice = LanguageManager.languageChoiceFromCode(language)
            if (choice == null) {
                chat(regular("Language not found."))
                return@handler
            }

            chat(regular("Setting language to ${choice.tag}..."))
            LanguageManager.clientLanguage = choice

            ConfigSystem.store(GlobalManager)
        }.build()

    private fun listSubcommand() = CommandBuilder.begin("list")
        .handler {
            chat(regular("Available languages:"))
            chat(texts = LanguageManager.languageCodes.mapToArray { regular("-> $it") })
        }.build()
}
