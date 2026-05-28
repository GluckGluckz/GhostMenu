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

import com.mojang.blaze3d.systems.RenderSystem
import menu.ghost.ghostmenu.event.EventListener
import menu.ghost.ghostmenu.event.EventManager
import menu.ghost.ghostmenu.event.events.BrowserReadyEvent
import menu.ghost.ghostmenu.event.events.GameRenderEvent
import menu.ghost.ghostmenu.event.handler
import menu.ghost.ghostmenu.integration.backend.backends.cef.CefBrowserBackend
import menu.ghost.ghostmenu.integration.backend.backends.external.ExternalSystemBrowserBackend
import menu.ghost.ghostmenu.integration.backend.browser.GlobalBrowserSettings
import menu.ghost.ghostmenu.integration.interop.persistant.PersistentLocalStorage
import menu.ghost.ghostmenu.integration.task.TaskManager
import menu.ghost.ghostmenu.utils.client.clientLogger
import menu.ghost.ghostmenu.utils.client.env
import menu.ghost.ghostmenu.utils.client.mc
import menu.ghost.ghostmenu.utils.kotlin.EventPriorityConvention.FIRST_PRIORITY

val browserBackend = env("GM_BROWSER_BACKEND", "menu.ghost.ghostmenu.browser.backend") ?: "cef"
var isBrowserDisabled = env("GM_BROWSER_SKIP", "menu.ghost.ghostmenu.browser.skip")?.toBoolean()
    ?: false
val isBrowserAccelerationDisabled = env("GM_BROWSER_DISABLE_ACCELERATION",
    "menu.ghost.ghostmenu.browser.disableAcceleration")?.toBoolean() ?: false

object BrowserBackendManager : EventListener {

    private val logger = clientLogger("BrowserBackendManager")

    val isInitialized: Boolean
        get() = backend?.isInitialized ?: false
    var backend: BrowserBackend? = null

    fun init() {
        PersistentLocalStorage
    }

    /**
     * Makes the browser dependencies available and initializes the browser
     * when the dependencies are available.
     */
    fun makeDependenciesAvailable(taskManager: TaskManager) {
        if (isBrowserDisabled) {
            logger.warn("Environment variable 'GM_BROWSER_SKIP' is set to 'true'.")
            return
        }

        val browserBackend = when (browserBackend) {
            "none" -> {
                logger.warn("Environment variable 'GM_BROWSER_BACKEND' is set to 'none'.")
                isBrowserDisabled = true
                return
            }
            "cef" -> CefBrowserBackend()
            "external" -> ExternalSystemBrowserBackend()
            else -> error("Unknown browser backend: $browserBackend")
        }
        this.backend = browserBackend
        browserBackend.makeDependenciesAvailable(taskManager, ::start)
    }

    /**
     * Initializes the browser.
     */
    fun start() {
        // Ensure that the browser is available
        logger.info("Initializing browser...")

        // Ensure that the browser is started on the render thread
        RenderSystem.assertOnRenderThread()

        val browserBackend = backend ?: return
        browserBackend.start()

        if (isBrowserAccelerationDisabled) {
            logger.warn("Environment variable 'GM_BROWSER_DISABLE_ACCELERATION' is set to 'true'.")
        }
        GlobalBrowserSettings
        EventManager.callEvent(BrowserReadyEvent)
        logger.info("Successfully initialized browser.")
    }

    /**
     * Shuts down the browser.
     */
    fun stop() = runCatching {
        backend?.stop()
    }.onFailure {
        logger.error("Failed to shutdown browser.", it)
    }.onSuccess {
        logger.info("Successfully shutdown browser.")
    }

    /**
     * Causes an update of every browser by re-setting their viewport.
     */
    fun forceUpdate() = mc.execute {
        val browserBackend = backend ?: return@execute

        for (browser in browserBackend.browsers) {
            try {
                browser.viewport = browser.viewport
            } catch (e: Exception) {
                logger.error("Failed to update tab of '${browser.url}'", e)
            }
        }
    }

    @Suppress("unused")
    private val gameRenderHandler = handler<GameRenderEvent>(priority = FIRST_PRIORITY) {
        val browserBackend = backend ?: return@handler
        if (!browserBackend.isInitialized) {
            return@handler
        }

        browserBackend.update()
    }

}
