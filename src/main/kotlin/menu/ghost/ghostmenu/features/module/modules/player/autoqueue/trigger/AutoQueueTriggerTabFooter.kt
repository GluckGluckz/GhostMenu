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

package menu.ghost.ghostmenu.features.module.modules.player.autoqueue.trigger

/**
 * Can be used for different server that use paper to join a game
 */
object AutoQueueTriggerTabFooter : AutoQueueTrigger("TabFooter") {

    private val text by text("Text", "Duels")

    override val isTriggered: Boolean
        get() {
            val playerListHeader = mc.gui?.tabList?.footer ?: return false
            return playerListHeader.string.contains(text)
        }

}
