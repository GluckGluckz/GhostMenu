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

import net.ccbluex.fastutil.enumSetOf
import menu.ghost.ghostmenu.event.events.ChatReceiveEvent
import menu.ghost.ghostmenu.event.handler

/**
 * Can be used for different server that use paper to join a game
 */
object AutoQueueTriggerMessage : AutoQueueTrigger("Message") {

    override var isTriggered: Boolean = false
        get() = field.apply { field = false }

    private val keywords by textList("Keywords",
        mutableListOf("Новая игра", "游戏结束")
    )

    private val chatTypes by multiEnumChoice(
        "ChatTypes",
        enumSetOf(ChatReceiveEvent.ChatType.GAME_MESSAGE),
        canBeNone = false,
    )

    @Suppress("unused")
    private val chatReceive = handler<ChatReceiveEvent> { event ->
        val message = event.message

        if (event.type !in chatTypes) {
            return@handler
        }

        if (keywords.any { message.contains(it) }) {
            isTriggered = true
        }
    }

}
