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
package menu.ghost.ghostmenu.integration.screen.impl

import menu.ghost.ghostmenu.event.EventManager
import menu.ghost.ghostmenu.event.events.BrowserUrlChangeEvent
import menu.ghost.ghostmenu.integration.backend.BrowserBackendManager
import menu.ghost.ghostmenu.integration.backend.browser.Browser
import menu.ghost.ghostmenu.integration.backend.browser.BrowserViewport
import menu.ghost.ghostmenu.utils.client.mc
import menu.ghost.ghostmenu.utils.text.PlainText
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.Component

val browserBrowsers = mutableListOf<Browser>()

class InternetExplorerScreen(val url: String, title: Component = PlainText.EMPTY) : Screen(title) {

    // todo: implement multi-tab support and tab switching
    var selectedIndex = 0
    private var recentUrl = url

    val browserBrowser: Browser?
        get() = browserBrowsers.getOrNull(selectedIndex)

    override fun init() {
        val viewport = BrowserViewport(
            20,
            20,
            (width - 20) * mc.window.guiScale,
            (height - 50) * mc.window.guiScale
        )

        if (browserBrowsers.isEmpty()) {
            val browser = BrowserBackendManager.backend ?: return
            browser.createBrowser(url, viewport, priority = 20) { mc.screen == this }
                .also { browserBrowsers.add(it) }
            return
        }

        // Update the position of all tabs
        browserBrowsers.forEach { browser -> browser.viewport = viewport }
    }

    override fun extractRenderState(context: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, delta: Float) {
        browserBrowser?.let { browser ->
            val currentUrl = browser.url

            if (recentUrl != currentUrl) {
                EventManager.callEvent(BrowserUrlChangeEvent(selectedIndex, currentUrl))
                recentUrl = currentUrl
            }
        }

        // render nothing
    }

    override fun isPauseScreen() = false

    override fun onClose() {
        // Close all tabs
        browserBrowsers.removeIf {
            it.close()
            true
        }

        super.onClose()
    }

    override fun shouldCloseOnEsc() = true

}
