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
package menu.ghost.ghostmenu.features.module.modules.misc

import menu.ghost.ghostmenu.features.module.ClientModule
import menu.ghost.ghostmenu.features.module.ModuleCategories
import menu.ghost.ghostmenu.utils.client.ServerObserver
import menu.ghost.ghostmenu.utils.client.chat
import menu.ghost.ghostmenu.utils.client.regular
import menu.ghost.ghostmenu.utils.client.variable

/**
 * Module Anti Cheat Detect
 *
 * Attempts to detect the anti-cheat used by the server.
 */
object ModuleAntiCheatDetect : ClientModule("AntiCheatDetect", ModuleCategories.MISC) {

    init {
        doNotIncludeAlways()
    }

    override fun onEnabled() {
        alertAboutAntiCheat()
        super.onEnabled()
    }

    /**
     * Called by [ServerObserver] when enough transactions have been received.
     */
    fun completed() {
        if (enabled) {
            alertAboutAntiCheat()
        }
    }

    private fun alertAboutAntiCheat() {
        val antiCheat = ServerObserver.guessAntiCheat(mc.currentServer?.ip) ?: return
        chat(regular(message("detected", variable(antiCheat))))
    }

}
