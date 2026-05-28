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
package menu.ghost.ghostmenu.features.module.modules.player

import menu.ghost.ghostmenu.event.events.ScreenEvent
import menu.ghost.ghostmenu.event.sequenceHandler
import menu.ghost.ghostmenu.event.waitTicks
import menu.ghost.ghostmenu.features.module.ClientModule
import menu.ghost.ghostmenu.features.module.ModuleCategories
import net.minecraft.client.gui.screens.DeathScreen

/**
 * AutoRespawn module
 *
 * Automatically respawns the player after dying.
 */
object ModuleAutoRespawn : ClientModule("AutoRespawn", ModuleCategories.PLAYER) {

    // There is a delay until the button is clickable on the death screen (20 ticks)
    private val delay by int("Delay", 0, 0..20, "ticks")

    val screenHandler = sequenceHandler<ScreenEvent> {
        if (it.screen is DeathScreen) {
            if (delay > 0) {
                waitTicks(delay)
            }

            player.respawn()
            mc.setScreen(null)
        }
    }

}
