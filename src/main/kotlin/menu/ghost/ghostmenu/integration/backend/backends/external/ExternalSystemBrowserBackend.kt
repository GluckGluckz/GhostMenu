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
package menu.ghost.ghostmenu.integration.backend.backends.external

import menu.ghost.ghostmenu.event.EventListener
import menu.ghost.ghostmenu.integration.backend.BrowserAccelerationFlags
import menu.ghost.ghostmenu.integration.backend.BrowserBackend
import menu.ghost.ghostmenu.integration.backend.browser.BrowserSettings
import menu.ghost.ghostmenu.integration.backend.browser.BrowserViewport
import menu.ghost.ghostmenu.integration.backend.input.InputAcceptor
import menu.ghost.ghostmenu.integration.task.TaskManager
import menu.ghost.ghostmenu.utils.kotlin.sortedInsert

/**
 * Opens an external browser window.
 *
 * Funnily, this is surprisingly usable, even though
 * it just opens an URL.
 *
 * TODO: Use a webdriver to control an external browser window.
 *
 * @author Izuna
 */
@Suppress("TooManyFunctions")
class ExternalSystemBrowserBackend : BrowserBackend, EventListener {

    override val isInitialized = true
    override var browsers = mutableListOf<ExternalSystemBrowser>()
    override var accelerationFlags = BrowserAccelerationFlags.UNSUPPORTED

    @Suppress("ThrowingExceptionsWithoutMessageOrCause")
    override fun makeDependenciesAvailable(taskManager: TaskManager, whenAvailable: () -> Unit) {
        whenAvailable()
    }

    @Suppress("EmptyFunctionBlock")
    override fun start() { }

    @Suppress("EmptyFunctionBlock")
    override fun stop() { }

    @Suppress("EmptyFunctionBlock")
    override fun update() { }

    override fun createBrowser(
        url: String,
        position: BrowserViewport,
        settings: BrowserSettings,
        priority: Short,
        inputAcceptor: InputAcceptor?
    ) = ExternalSystemBrowser(this, url, position, settings, priority)
        .apply(::addBrowser)

    private fun addBrowser(browser: ExternalSystemBrowser) {
        browsers.sortedInsert(browser, ExternalSystemBrowser::priority)
    }

    internal fun removeBrowser(browser: ExternalSystemBrowser) {
        browsers.remove(browser)
    }

}
