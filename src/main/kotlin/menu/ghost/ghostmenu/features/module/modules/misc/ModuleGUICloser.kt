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

import menu.ghost.ghostmenu.config.ConfigSystem
import menu.ghost.ghostmenu.config.types.list.Tagged
import menu.ghost.ghostmenu.event.events.ScreenEvent
import menu.ghost.ghostmenu.event.handler
import menu.ghost.ghostmenu.features.module.ClientModule
import menu.ghost.ghostmenu.features.module.ModuleCategories
import menu.ghost.ghostmenu.utils.client.chat
import menu.ghost.ghostmenu.utils.client.copyable
import menu.ghost.ghostmenu.utils.client.highlight
import menu.ghost.ghostmenu.utils.client.regular
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
import net.minecraft.network.chat.Component
import java.util.function.BiPredicate

/**
 * Closes HandledScreen with its title contains specified words
 */
object ModuleGUICloser : ClientModule(
    "GUICloser",
    ModuleCategories.MISC,
    aliases = listOf("AutoClose", "ContainerCloser")
) {

    override val baseKey: String
        get() = "${ConfigSystem.KEY_PREFIX}.module.guiCloser"

    private val mode by enumChoice("Mode", Mode.MATCHES)
    private val filters by regexList("Filter", mutableSetOf(Regex("^Vote$")))

    private enum class Mode(override val tag: String) : Tagged, BiPredicate<Regex, Component> {
        MATCHES("Matches"),
        CONTAINS("Contains");

        override fun test(regex: Regex, text: Component): Boolean = when (this) {
            MATCHES -> regex.matches(text.string)
            CONTAINS -> regex.containsMatchIn(text.string)
        }
    }

    private val printScreenTitle by boolean("PrintScreenTitle", false).doNotIncludeAlways()

    private fun isInFilter(entry: Component) = filters.any { regex ->
        mode.test(regex, entry)
    }

    @Suppress("unused")
    private val openScreenHandler = handler<ScreenEvent> {
        val screen = it.screen as? AbstractContainerScreen<*> ?: return@handler

        if (isInFilter(screen.title)) {
            it.cancelEvent()
        } else if (printScreenTitle) {
            chat(regular("GUICloser: container screen title: "), highlight(screen.title.string).copyable())
        }
    }
}
