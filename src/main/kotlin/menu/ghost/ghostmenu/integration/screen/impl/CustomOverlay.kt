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

import menu.ghost.ghostmenu.GhostMenu.logger
import menu.ghost.ghostmenu.integration.backend.BrowserBackendManager
import menu.ghost.ghostmenu.integration.backend.browser.Browser
import menu.ghost.ghostmenu.integration.backend.browser.BrowserSettings
import menu.ghost.ghostmenu.integration.backend.isBrowserDisabled
import menu.ghost.ghostmenu.integration.screen.CustomScreenType
import menu.ghost.ghostmenu.integration.screen.ScreenManager
import menu.ghost.ghostmenu.integration.theme.ThemeManager

class CustomOverlay(
    private val screenType: CustomScreenType,
    var browserSettings: BrowserSettings = ScreenManager.browserSettings
) {

    /**
     * This [browser] might be null.
     */
    var browser: Browser? = null
        private set

    var visible: Boolean
        set(value) {
            if (value && browser == null) {
                open()
            }

            browser?.visible = value
        }
        get() = browser?.visible ?: false

    fun open() {
        if (browser != null) {
            return
        }

        if (!BrowserBackendManager.isInitialized) {
            if (!isBrowserDisabled) {
                logger.error("Could not open custom overlay because the browser backend is not initialized.")
            }
            return
        }

        browser = ThemeManager.openImmediate(
            screenType,
            true,
            browserSettings
        )
    }

    fun close() {
        browser?.close()
        browser = null
    }

}
