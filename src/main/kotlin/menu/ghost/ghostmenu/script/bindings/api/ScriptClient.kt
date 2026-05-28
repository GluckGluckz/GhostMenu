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
package menu.ghost.ghostmenu.script.bindings.api

import menu.ghost.ghostmenu.config.ConfigSystem
import menu.ghost.ghostmenu.event.EventManager
import menu.ghost.ghostmenu.features.command.CommandManager
import menu.ghost.ghostmenu.features.module.ModuleManager
import menu.ghost.ghostmenu.script.ScriptManager
import menu.ghost.ghostmenu.utils.client.chat
import menu.ghost.ghostmenu.utils.combat.CombatManager

/**
 * The main hub of the ScriptAPI client that provides access to a useful set of members.
 *
 * Access variables using `client` in the script
 * client.getEventManager()...
 * client.getConfigSystem()...
 * client.getModuleManager()...
 *
 * @since 1.0
 */
@Suppress("unused")
object ScriptClient {

    val eventManager = EventManager
    val configSystem = ConfigSystem
    val moduleManager = ModuleManager
    val commandManager = CommandManager
    val scriptManager = ScriptManager
    val combatManager = CombatManager

    /**
     * Shows [message] in the client-chat
     */
    @Suppress("unused")
    @JvmName("displayChatMessage")
    fun displayChatMessage(message: String) = chat(message)

}
