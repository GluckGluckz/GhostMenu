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

import net.ccbluex.fastutil.toEnumSet
import menu.ghost.ghostmenu.features.command.Command
import menu.ghost.ghostmenu.features.command.builder.ParameterBuilder
import menu.ghost.ghostmenu.features.command.builder.enumChoice
import menu.ghost.ghostmenu.features.command.builder.module
import menu.ghost.ghostmenu.features.command.dsl.addParam
import menu.ghost.ghostmenu.features.command.dsl.buildCommand
import menu.ghost.ghostmenu.features.command.dsl.cast
import menu.ghost.ghostmenu.features.command.dsl.castNotRequired
import menu.ghost.ghostmenu.features.command.dsl.castVarargNotRequired
import menu.ghost.ghostmenu.features.module.modules.render.ModuleClickGui
import menu.ghost.ghostmenu.utils.client.MessageMetadata
import menu.ghost.ghostmenu.utils.client.chat
import menu.ghost.ghostmenu.utils.client.markAsError
import menu.ghost.ghostmenu.utils.client.regular
import menu.ghost.ghostmenu.utils.client.variable
import menu.ghost.ghostmenu.utils.input.InputBind
import menu.ghost.ghostmenu.utils.input.availableInputKeys
import menu.ghost.ghostmenu.utils.input.bind
import menu.ghost.ghostmenu.utils.input.inputByName
import menu.ghost.ghostmenu.utils.input.renderText
import menu.ghost.ghostmenu.utils.input.unbind

/**
 * Bind Command
 *
 * Allows you to bind a key to a module, which means that the module will be activated when the key is pressed.
 */
object CommandBind : Command.Factory {

    override fun createCommand() = buildCommand("bind") {
        val module = addParam {
            module().required()
        }

        val key = addParam("key") {
            verifiedBy(ParameterBuilder.STRING_VALIDATOR)
                .autocompletedFrom { availableInputKeys }
                .required()
        }

        val action = addParam {
            enumChoice<InputBind.BindAction>("action")
                .optional()
        }

        val modifiers = addParam {
            enumChoice<InputBind.Modifier>("modifiers")
                .optional()
                .vararg()
        }

        handler {
            val module = module.cast()
            val keyName = key.cast()
            val action = action.castNotRequired() ?: module.bindValue.get().action
            val modifiers = modifiers.castVarargNotRequired()?.toEnumSet() ?: module.bindValue.get().modifiers

            if (keyName.equals("none", true)) {
                module.bindValue.unbind()
                ModuleClickGui.sync()
                chat(
                    regular(command.result("moduleUnbound", variable(module.name))),
                    metadata = MessageMetadata(id = "Bind#${module.name}")
                )
                return@handler
            }

            runCatching {
                module.bindValue.bind(inputByName(keyName), action, modifiers)
                ModuleClickGui.sync()
            }.onSuccess {
                chat(
                    regular(command.result("moduleBound", variable(module.name), module.bind.renderText())),
                    metadata = MessageMetadata(id = "Bind#${module.name}")
                )
            }.onFailure {
                chat(
                    markAsError(command.result("keyNotFound", variable(keyName))),
                    metadata = MessageMetadata(id = "Bind#${module.name}")
                )
            }

        }
    }

}
