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

package menu.ghost.ghostmenu.integration.backend

import menu.ghost.ghostmenu.integration.backend.browser.Browser
import menu.ghost.ghostmenu.integration.backend.browser.BrowserSettings
import menu.ghost.ghostmenu.integration.backend.browser.BrowserViewport
import menu.ghost.ghostmenu.integration.backend.input.InputAcceptor
import menu.ghost.ghostmenu.integration.screen.ScreenManager
import menu.ghost.ghostmenu.integration.task.TaskManager

/**
 * The browser interface which is used to create tabs and manage the browser backend.
 * Due to different possible browser backends, this interface is used to abstract the browser backend.
 */
interface BrowserBackend {

    val isInitialized: Boolean
    var accelerationFlags: BrowserAccelerationFlags
    val browsers: List<Browser>

    fun makeDependenciesAvailable(taskManager: TaskManager, whenAvailable: () -> Unit)

    /**
     * Starts the browser backend and initializes it.
     */
    fun start()

    /**
     * Stops the browser backend and cleans up resources.
     */
    fun stop()

    /**
     * Usually does a global render update of the browser.
     */
    fun update()

    fun createBrowser(
        url: String,
        position: BrowserViewport = BrowserViewport.FULLSCREEN,
        settings: BrowserSettings = ScreenManager.browserSettings,
        priority: Short = 0,
        inputAcceptor: InputAcceptor? = null
    ): Browser

}
