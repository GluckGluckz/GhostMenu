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
package menu.ghost.ghostmenu.integration.interop

import com.google.gson.JsonObject
import menu.ghost.ghostmenu.GhostMenu
import menu.ghost.ghostmenu.features.marketplace.MarketplaceManager
import menu.ghost.ghostmenu.integration.interop.middleware.AuthMiddleware
import menu.ghost.ghostmenu.integration.interop.protocol.event.SocketEventListener
import menu.ghost.ghostmenu.integration.interop.protocol.rest.v1.registerInteropFunctions
import menu.ghost.ghostmenu.integration.theme.ThemeManager
import menu.ghost.ghostmenu.utils.client.env
import menu.ghost.ghostmenu.utils.client.error.ErrorHandler
import menu.ghost.ghostmenu.utils.client.logger
import net.ccbluex.netty.http.HttpServer
import net.ccbluex.netty.http.middleware.CorsMiddleware
import net.ccbluex.netty.http.model.RequestObject
import net.ccbluex.netty.http.util.httpOk
import org.apache.commons.lang3.RandomStringUtils
import java.net.BindException
import java.net.ServerSocket

/**
 * A client server implementation.
 *
 * Allows the browser to communicate with the client. (e.g. for UIs)
 */
object ClientInteropServer {

    internal val httpServer = HttpServer()

    val isSkipping = env("GM_INTEROP_SKIP", "menu.ghost.ghostmenu.interop.skip")?.toBoolean()
        ?: false

    var PORT = env("LB_INTEROP_PORT", "menu.ghost.ghostmenu.interop.port")?.toIntOrNull()
        ?: ServerSocket(0).use { socket -> socket.localPort }
    val AUTH_CODE: String = env("GM_INTEROP_AUTH_CODE", "menu.ghost.ghostmenu.interop.authCode")
        ?: RandomStringUtils.secure().nextAlphanumeric(16)

    val url get() = "http://127.0.0.1:$PORT"

    suspend fun start() {
        if (isSkipping) {
            logger.warn("Environment variable 'GM_INTEROP_SKIP' is set to 'true'.")
            return
        }

        runCatching {
            // RestAPI
            httpServer.apply {
                routing {
                    get("/", ::getRootResponse)
                    registerInteropFunctions()

                    GhostMenu.resource("themes/ghostmenu.zip").use { stream ->
                        zip("/resource/ghostmenu", stream)
                    }
                    file("/local", ThemeManager.themesFolder)
                    file("/marketplace", MarketplaceManager.marketplaceRoot)
                }

                // Add CORS and auth middleware
                middleware(CorsMiddleware())
                middleware(AuthMiddleware())
            }
        }.onFailure {
            ErrorHandler.fatal(it, additionalMessage = "Register endpoints")
        }

        // Start the HTTP server
        this.PORT = startServer(this.PORT)
    }

    private var attempt = 0

    private suspend fun startServer(port: Int): Int {
        return try {
            val actualPort = httpServer.start(port)

            // Register events with @WebSocketEvent annotation
            SocketEventListener.registerAll()

            actualPort
        } catch (bindException: BindException) {
            if (attempt >= 5) {
                ErrorHandler.fatal(bindException, additionalMessage = "Bind interop server")
            }

            // Retry with random port
            attempt++
            logger.error("Failed to bind to port $port. Falling back to random port.")
            startServer((15001..17000).random())
        } catch (exception: Exception) {
            ErrorHandler.fatal(exception, additionalMessage = "Start interop server")
        }
    }

    @Suppress("UNUSED_PARAMETER")
    private fun getRootResponse(requestObject: RequestObject) = httpOk(JsonObject().apply {
        addProperty("name", GhostMenu.CLIENT_NAME)
        addProperty("version", GhostMenu.clientVersion)
        addProperty("author", GhostMenu.CLIENT_AUTHOR)
    })

}
