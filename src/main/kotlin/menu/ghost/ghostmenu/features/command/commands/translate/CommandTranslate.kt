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

import menu.ghost.ghostmenu.api.thirdparty.translator.TranslateLanguage
import menu.ghost.ghostmenu.api.thirdparty.translator.TranslationResult
import menu.ghost.ghostmenu.features.command.Command
import menu.ghost.ghostmenu.features.command.CommandException
import menu.ghost.ghostmenu.features.command.CommandExecutor.suspendHandler
import menu.ghost.ghostmenu.features.command.builder.CommandBuilder
import menu.ghost.ghostmenu.features.command.builder.ParameterBuilder
import menu.ghost.ghostmenu.features.global.GlobalSettingsAutoTranslate
import menu.ghost.ghostmenu.utils.client.chat
import menu.ghost.ghostmenu.utils.client.copyable
import menu.ghost.ghostmenu.utils.client.regular
import menu.ghost.ghostmenu.utils.client.variable

object CommandTranslate : Command.Factory {

    @Suppress("LongMethod")
    override fun createCommand() = CommandBuilder.begin("translate")
        .alias("tr")
        .parameter(
            ParameterBuilder.begin<String>("sourceLanguage")
                .verifiedBy(ParameterBuilder.STRING_VALIDATOR)
                .autocompletedFrom { listOf("auto") + languageCodes.keys }
                .required()
                .build()
        )
        .parameter(
            ParameterBuilder.begin<String>("targetLanguage")
                .verifiedBy(ParameterBuilder.STRING_VALIDATOR)
                .autocompletedFrom {
                    languageCodes.keys
                }
                .required()
                .build()
        )
        .parameter(
            ParameterBuilder.begin<String>("text")
                .verifiedBy(ParameterBuilder.STRING_VALIDATOR)
                .required()
                .vararg()
                .build()
        )
        .suspendHandler {
            val (sourceLanguage, targetLanguage, texts) = args
            sourceLanguage as String
            targetLanguage as String
            texts as Array<*>

            if (sourceLanguage.equals(targetLanguage, ignoreCase = true)) {
                throw CommandException(command.result("sameLanguage"))
            }

            val text = texts.joinToString(" ")
            val result = GlobalSettingsAutoTranslate.translate(
                TranslateLanguage.of(sourceLanguage),
                TranslateLanguage.of(targetLanguage),
                text,
            )

            if (result is TranslationResult.Success) {
                if (result.translation == result.origin) {
                    throw CommandException(command.result("sameText"))
                } else {
                    chat(
                        regular("("),
                        variable(result.fromLanguage.literal),
                        regular(") "),
                        regular(result.origin)
                            .copyable(copyContent = result.origin),
                    )
                    chat(
                        regular("("),
                        variable(result.toLanguage.literal),
                        regular(") "),
                        regular(result.translation)
                            .copyable(copyContent = result.translation),
                    )
                }
            } else {
                chat(result.toResultText())
            }
        }
        .build()

}
