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

package menu.ghost.ghostmenu.integration.theme

import com.mojang.blaze3d.platform.NativeImage
import io.netty.handler.codec.http.HttpHeaderNames
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import menu.ghost.ghostmenu.api.core.BaseApi
import menu.ghost.ghostmenu.config.types.Value
import menu.ghost.ghostmenu.config.types.group.ValueGroup
import menu.ghost.ghostmenu.config.types.list.Tagged
import menu.ghost.ghostmenu.event.EventManager
import menu.ghost.ghostmenu.event.events.ThemeColorChangeEvent
import menu.ghost.ghostmenu.integration.interop.ClientInteropServer
import menu.ghost.ghostmenu.integration.interop.middleware.AuthMiddleware
import menu.ghost.ghostmenu.integration.theme.component.HudComponent
import menu.ghost.ghostmenu.integration.theme.component.HudComponentFactory.JsonHudComponentFactory
import menu.ghost.ghostmenu.render.FontManager
import menu.ghost.ghostmenu.render.engine.type.Color4b
import menu.ghost.ghostmenu.utils.client.clientLogger
import menu.ghost.ghostmenu.utils.text.capitalize
import menu.ghost.ghostmenu.utils.kotlin.Minecraft
import net.minecraft.server.packs.resources.ResourceManager
import net.minecraft.server.packs.resources.ResourceManagerReloadListener
import okhttp3.Headers.Companion.headersOf
import java.io.Closeable
import java.io.File
import java.io.InputStream
import java.util.Locale

/**
 * A web-based theme loaded from the provided URL.
 *
 * Can be local from [ClientInteropServer] or remote from the internet.
 */
@Suppress("TooManyFunctions")
class Theme private constructor(val origin: Origin, url: String) :
    BaseApi(
        url.removeSuffix("/"),
        defaultHeaders = headersOf(
            HttpHeaderNames.COOKIE.toString(),
            "${AuthMiddleware.AUTH_COOKIE_NAME}=${ClientInteropServer.AUTH_CODE}",
        )
    ), Closeable, ResourceManagerReloadListener {

    enum class Origin(override val tag: String, val external: Boolean) : Tagged {
        RESOURCE("resource", false),
        LOCAL("local", false),
        MARKETPLACE("marketplace", false),
        REMOTE("remote", true)
    }

    private var _metadata: ThemeMetadata? = null
    val metadata: ThemeMetadata
        get() = requireNotNull(_metadata) { "metadata not loaded" }

    private suspend fun loadMetadata() {
        try {
            _metadata = get<ThemeMetadata>("/metadata.json").apply { checkNotNull() }
        } catch (e: Exception) {
            logger.error("Failed to load theme metadata", e)
            throw IllegalStateException("Failed to load theme metadata", e)
        }
    }

    private var _components: List<HudComponent>? = null
    val components: List<HudComponent>
        get() = requireNotNull(_components) { "components not loaded" }

    private var _settings: ValueGroup? = null
    val settings: ValueGroup
        get() = requireNotNull(_settings) { "settings not loaded" }

    private var _colors: ValueGroup? = null
    val colors: ValueGroup
        get() = requireNotNull(_colors) { "colors not loaded" }

    private suspend fun loadComponents() {
        _components = metadata.components.mapNotNull { name ->
            val componentFactory = runCatching {
                get<JsonHudComponentFactory>("/components/${name.lowercase(Locale.US)}.json")
            }.onFailure {
                logger.warn("Failed to load component $name", it)
            }.getOrNull() ?: return@mapNotNull null

            runCatching {
                componentFactory.createComponent()
            }.onFailure {
                logger.warn("Failed to create component $name", it)
            }.getOrNull()
        }

        // Check for duplicated component names
        components.groupingBy { component -> component.name }.eachCount().forEach { (name, count) ->
            check(count == 1) { "Found duplicated component name '$name'" }
        }

        _settings = ValueGroup(metadata.id.capitalize()).apply {
            _colors = ValueGroup("Colors")
            metadata.colors?.let { values ->
                for ((name, value) in values) {
                    val color4b = Color4b.fromHex(value)
                    colors.color(name, color4b).apply {
                        onChanged { color ->
                            EventManager.callEvent(ThemeColorChangeEvent(metadata.id, name, color))
                        }
                    }
                }
            }
            tree(colors)

            metadata.values?.let { values ->
                for (value in values) {
                    json(value)
                }
            }

            @Suppress("UNCHECKED_CAST")
            val componentSettings = ValueGroup("Components", components as MutableList<Value<*>>)
            tree(componentSettings)
        }
    }

    private suspend fun loadFonts() {
        for (font in metadata.fonts) {
            runCatching {
                get<InputStream>("/fonts/$font").use { stream ->
                    FontManager.queueFontFromStream(stream)
                }

                logger.info("Loaded font $font for theme ${metadata.name}")
            }.onFailure {
                logger.warn("Failed to load font $font for theme ${metadata.name}", it)
            }
        }
    }

    private suspend fun loadAll() = apply {
        loadMetadata()
        loadComponents()
        loadFonts()
    }

    var backgroundShader: ThemeBackground? = null
        private set
    private val shaderMutex = Mutex()
    var backgroundImage: ThemeBackground? = null
        private set
    private val imageMutex = Mutex()

    suspend fun compileShader(): Boolean = shaderMutex.withLock {
        if (backgroundShader != null) {
            return true
        }

        // todo: allow multiple backgrounds later on
        val background = metadata.backgrounds.firstOrNull() ?: return false
        if ("frag" !in background.types) {
            // not supported
            return false
        }

        val fragmentShader = runCatching {
            get<String>("/backgrounds/${background.name.lowercase(Locale.US)}.frag")
        }.getOrNull() ?: return false

        withContext(Dispatchers.Minecraft) {
            backgroundShader = ThemeBackground.Shader.build(
                metadata,
                background,
                fragmentShader,
            ).also {
                it.onResourceReload()
            }
        }

        logger.info("Compiled shader background for theme ${metadata.name}")
        return true
    }

    suspend fun loadBackgroundImage(): Boolean = imageMutex.withLock {
        if (backgroundImage != null) {
            return true
        }

        // todo: allow multiple backgrounds later on
        val background = metadata.backgrounds.firstOrNull() ?: return false
        if ("png" !in background.types) {
            // not supported
            return false
        }

        val image = runCatching {
            get<NativeImage>("/backgrounds/${background.name}.png")
        }.getOrNull() ?: return false

        withContext(Dispatchers.Minecraft) {
            backgroundImage = ThemeBackground.Image(metadata, image).also {
                it.onResourceReload()
            }
        }
        logger.info("Loaded background image for theme ${metadata.name}")
        return true
    }

    /**
     * Get the URL to the given page name in the theme.
     */
    fun getUrl(name: String? = null, markAsStatic: Boolean = false): String {
        val baseUrlWithFragment = "$baseUrl/?${AuthMiddleware.AUTH_CODE_PARAM}=" +
            "${ClientInteropServer.AUTH_CODE}#/${name.orEmpty()}"
        val params = buildList {
            if (origin.external) add("port=${ClientInteropServer.PORT}")
            if (markAsStatic) add("static")
        }.joinToString("&")

        return if (params.isNotEmpty()) "$baseUrlWithFragment?$params" else baseUrlWithFragment
    }

    fun isSupported(name: String?) = isScreenSupported(name) || isOverlaySupported(name)

    fun isScreenSupported(name: String?) = name != null && metadata.screens.contains(name)

    fun isOverlaySupported(name: String?) = name != null && metadata.overlays.contains(name)

    override fun onResourceManagerReload(manager: ResourceManager) {
        backgroundShader?.onResourceReload()
        backgroundImage?.onResourceReload()
        logger.info("Reloaded theme '${metadata.name}'.")
    }

    override fun close() {
        backgroundShader?.close()
        backgroundImage?.close()
        _components?.forEach { EventManager.unregisterEventHandler(it) }
    }

    override fun toString() = "Theme(name=${metadata.name}, origin=${origin.tag}, url=$baseUrl)"

    companion object {

        private val logger = clientLogger("Theme")

        @JvmStatic
        suspend fun load(url: String) = Theme(Origin.REMOTE, url).loadAll()

        @JvmStatic
        suspend fun load(origin: Origin, file: File) = Theme(
            origin,
            url = "${ClientInteropServer.url}/${origin.tag}/${file.invariantSeparatorsPath}/"
        ).loadAll()
    }

}
