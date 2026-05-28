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
package menu.ghost.ghostmenu.features.command.commands.translate

import menu.ghost.ghostmenu.config.types.group.ValueGroup
import menu.ghost.ghostmenu.features.command.Command
import menu.ghost.ghostmenu.features.command.CommandException
import menu.ghost.ghostmenu.features.command.builder.CommandBuilder
import menu.ghost.ghostmenu.features.command.builder.ParameterBuilder
import menu.ghost.ghostmenu.utils.client.chat

object CommandAutoTranslate : ValueGroup("AutoTranslate"), Command.Factory {

    var languageCode by text("LanguageCode", "en")
        private set

    override fun createCommand() = CommandBuilder.begin("autotranslate")
        .hub()
        .subcommand(languageCommand())
        .build()

    private fun languageCommand() = CommandBuilder.begin("language")
        .handler {
            chat(command.result("code", languageCode, languageCodes[languageCode]?.displayName ?: "Unknown"), command)
        }
        .subcommand(setLanguageCommand())
        .build()

    private fun setLanguageCommand() = CommandBuilder.begin("set")
        .parameter(
            ParameterBuilder.begin<String>("languageCode")
                .verifiedBy(ParameterBuilder.STRING_VALIDATOR)
                .autocompletedFrom { languageCodes.keys }
                .required()
                .build()
        )
        .handler {
            val code = args[0] as String
            val name = languageCodes[code]?.displayName ?: throw CommandException(command.result("unrecognized", code))
            languageCode = code
            chat(command.result("set", code, name), command)
        }
        .build()

}
