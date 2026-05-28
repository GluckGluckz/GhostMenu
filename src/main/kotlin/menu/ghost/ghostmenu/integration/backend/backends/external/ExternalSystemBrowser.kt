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

import menu.ghost.ghostmenu.features.module.MinecraftShortcuts
import menu.ghost.ghostmenu.integration.backend.BrowserTexture
import menu.ghost.ghostmenu.integration.backend.browser.Browser
import menu.ghost.ghostmenu.integration.backend.browser.BrowserSettings
import menu.ghost.ghostmenu.integration.backend.browser.BrowserState
import menu.ghost.ghostmenu.integration.backend.browser.BrowserViewport
import menu.ghost.ghostmenu.utils.client.browseUrl

@Suppress("TooManyFunctions")
class ExternalSystemBrowser(
    private val backend: ExternalSystemBrowserBackend,
    url: String,
    viewport: BrowserViewport,
    val settings: BrowserSettings,
    override var priority: Short = 0
) : Browser, MinecraftShortcuts {

    override val isInitialized = true
    override val state: BrowserState = BrowserState.Stateless
    override var viewport: BrowserViewport = viewport
    override var visible = true

    init {
        browseUrl(url)
    }

    override var url: String = url
        set(value) {
            field = value
            browseUrl(value)
        }

    override val texture: BrowserTexture? = null

    @Suppress("EmptyFunctionBlock")
    override fun forceReload() {
    }

    @Suppress("EmptyFunctionBlock")
    override fun reload() {
    }

    @Suppress("EmptyFunctionBlock")
    override fun goForward() {
    }

    @Suppress("EmptyFunctionBlock")
    override fun goBack() {
    }

    override fun close() {
        backend.removeBrowser(this)
    }

    override fun update(width: Int, height: Int) {
        if (!viewport.fullScreen) {
            return
        }

        viewport = viewport.copy(width = width, height = height)
    }

    @Suppress("EmptyFunctionBlock")
    override fun invalidate() {
    }

    override fun toString() = "ExternalBrowser(url='$url', viewport=$viewport, visible=$visible, priority=$priority)"

}
