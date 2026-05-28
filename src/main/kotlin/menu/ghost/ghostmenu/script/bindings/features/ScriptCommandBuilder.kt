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

package menu.ghost.ghostmenu.script.bindings.features

import menu.ghost.ghostmenu.features.command.Command
import menu.ghost.ghostmenu.features.command.Parameter
import menu.ghost.ghostmenu.features.command.Parameter.Verificator.Result
import menu.ghost.ghostmenu.features.command.builder.CommandBuilder
import menu.ghost.ghostmenu.features.command.builder.ParameterBuilder
import menu.ghost.ghostmenu.features.command.builder.ParameterBuilder.Companion.STRING_VALIDATOR
import menu.ghost.ghostmenu.script.asArray
import menu.ghost.ghostmenu.utils.kotlin.unmodifiable
import org.graalvm.polyglot.Value

class ScriptCommandBuilder(private val commandObject: Value) {

    private fun createCommand(commandObject: Value): Command {
        val aliases = if (commandObject.hasMember("aliases")) {
            commandObject.getMember("aliases").asArray<String>()
        } else {
            emptyArray()
        }

        val commandBuilder = CommandBuilder
            .begin(commandObject.getMember("name").asString())
            .alias(aliases = aliases)

        if (commandObject.hasMember("subcommands")) {
            val subcommands = commandObject.getMember("subcommands").asArray<Value>()

            for (subcommand in subcommands) {
                commandBuilder.subcommand(createCommand(subcommand))
            }
        }

        if (commandObject.hasMember("parameters")) {
            val parameters = commandObject.getMember("parameters").asArray<Value>()

            for (parameter in parameters) {
                commandBuilder.parameter(createParameter(parameter))
            }
        }

        if (commandObject.hasMember("onExecute")) {
            val handler = commandObject.getMember("onExecute")

            @Suppress("SpreadOperator")
            commandBuilder.handler {
                handler.execute(*args)
            }
        }

        if (commandObject.hasMember("hub") && commandObject.getMember("hub").asBoolean()) {
            commandBuilder.hub()
        }

        return commandBuilder.build()
    }

    private fun createParameter(parameterObject: Value): Parameter<*> {
        val parameterBuilder =
            ParameterBuilder.begin<String>(parameterObject.getMember("name").asString())

        if (parameterObject.hasMember("required") && parameterObject.getMember("required").asBoolean()) {
            parameterBuilder.required()
        } else {
            parameterBuilder.optional()
        }

        if (parameterObject.hasMember("vararg") && parameterObject.getMember("vararg").asBoolean()) {
            parameterBuilder.vararg()
        }

        if (parameterObject.hasMember("getCompletions")) {
            val completions = parameterObject.getMember("getCompletions")

            parameterBuilder.autocompletedWith { begin, args ->
                completions.execute(begin, args).asArray<String>().unmodifiable()
            }
        }

        if (parameterObject.hasMember("validate")) {
            val validator = parameterObject.getMember("validate")

            parameterBuilder.verifiedBy { param ->
                val result = validator.execute(param)

                if (result.getMember("accept").asBoolean()) {
                    Result.Ok(toObject(result.getMember("value")))
                } else {
                    Result.Error(result.getMember("error").asString())
                }
            }
        } else {
            parameterBuilder.verifiedBy(STRING_VALIDATOR)
        }


        return parameterBuilder.build()
    }

    private fun <T> toObject(v: Value): T {
        return if (v.isHostObject) {
            v.asHostObject()
        } else {
            v as T
        }
    }

    fun build(): Command {
        return createCommand(commandObject)
    }

}
