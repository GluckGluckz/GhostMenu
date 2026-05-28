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

import menu.ghost.ghostmenu.config.types.list.MultiChoiceListValue
import menu.ghost.ghostmenu.features.command.Command
import menu.ghost.ghostmenu.features.command.builder.CommandBuilder
import menu.ghost.ghostmenu.features.command.builder.ParameterBuilder
import menu.ghost.ghostmenu.features.command.builder.enumChoice
import menu.ghost.ghostmenu.features.global.GlobalSettingsTarget
import menu.ghost.ghostmenu.features.module.modules.render.ModuleClickGui
import menu.ghost.ghostmenu.utils.client.MessageMetadata
import menu.ghost.ghostmenu.utils.client.chat
import menu.ghost.ghostmenu.utils.client.regular
import menu.ghost.ghostmenu.utils.combat.Targets

/**
 * Enemy Command
 *
 * Provides subcommands for enemy configuration.
 */
object CommandTargets : Command.Factory {

    override fun createCommand() = CommandBuilder
        .begin("targets")
        .alias("target", "enemies", "enemy")
        .subcommand(
            CommandBuilder
                .begin("combat")
                .fromTargets(GlobalSettingsTarget.combatChoices)
                .build()
        )
        .subcommand(
            CommandBuilder
                .begin("visual")
                .fromTargets(GlobalSettingsTarget.visualChoices)
                .build()
        )
        .hub()
        .build()

    private fun CommandBuilder.fromTargets(targets: MultiChoiceListValue<Targets>): CommandBuilder {
        this.parameter(
            ParameterBuilder
                .enumChoice<Targets>("category") { it in targets.choices }
                .required()
                .build()
        ).handler {
            val entry = args[0] as Targets

            val state = targets.toggle(entry)
            val localizedState = if (state) {
                "enabled"
            } else {
                "disabled"
            }
            chat(
                regular(command.result(localizedState,
                    entry.name.lowercase().replaceFirstChar { it.uppercase() })
                ),
                metadata = MessageMetadata(id = "CTargets#info")
            )

            ModuleClickGui.sync()
        }

        return this
    }

}
