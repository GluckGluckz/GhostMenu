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

import menu.ghost.ghostmenu.config.autoconfig.AutoConfig
import menu.ghost.ghostmenu.features.command.Command
import menu.ghost.ghostmenu.features.command.CommandException
import menu.ghost.ghostmenu.features.command.builder.CommandBuilder
import menu.ghost.ghostmenu.features.command.builder.ParameterBuilder
import menu.ghost.ghostmenu.features.module.ModuleCategories
import menu.ghost.ghostmenu.features.module.ModuleManager
import menu.ghost.ghostmenu.utils.client.chat
import menu.ghost.ghostmenu.utils.client.regular
import net.minecraft.network.chat.MutableComponent

/**
 * Panic Command
 *
 * Allows you to disable all modules or modules in a specific category.
 */
object CommandPanic : Command.Factory {

    override fun createCommand(): Command {
        return CommandBuilder
            .begin("panic")
            .parameter(
                ParameterBuilder
                    .begin<String>("category")
                    .verifiedBy(ParameterBuilder.STRING_VALIDATOR)
                    .optional()
                    .build()
            )
            .handler {
                var modules = ModuleManager.filter { it.running }
                val msg: MutableComponent

                when (val type = args.getOrNull(0) as String? ?: "nonrender") {
                    "all" -> msg = command.result("disabledAllModules")
                    "nonrender" -> {
                        modules = modules.filter {
                            it.category != ModuleCategories.RENDER
                        }
                        msg = command.result("disabledAllCategoryModules", command.result("nonRender"))
                    }

                    else -> {
                        val category = ModuleCategories.byName(type)
                            ?: throw CommandException(command.result("categoryNotFound", type))
                        modules = modules.filter { it.category == category }
                        msg = command.result("disabledAllCategoryModules", category.tag)
                    }
                }

                runCatching {
                    AutoConfig.withLoading {
                        for (module in modules) {
                            module.enabled = false
                        }
                    }
                }.onSuccess {
                    chat(regular(msg), command)
                }.onFailure {
                    throw CommandException(command.result("panicFailed"))
                }
            }
            .build()
    }

}
