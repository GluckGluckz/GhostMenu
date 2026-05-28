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
package menu.ghost.ghostmenu.integration.backend.browser

import menu.ghost.ghostmenu.event.EventListener
import menu.ghost.ghostmenu.event.EventManager
import menu.ghost.ghostmenu.event.events.FramebufferResizeEvent
import menu.ghost.ghostmenu.event.events.GameRenderEvent
import menu.ghost.ghostmenu.event.events.OverlayRenderEvent
import menu.ghost.ghostmenu.event.events.ResourceReloadEvent
import menu.ghost.ghostmenu.event.events.ScreenEvent
import menu.ghost.ghostmenu.event.events.ScreenRenderEvent
import menu.ghost.ghostmenu.event.handler
import menu.ghost.ghostmenu.integration.backend.BrowserTexture
import menu.ghost.ghostmenu.render.ClientRenderPipelines
import menu.ghost.ghostmenu.render.drawTexQuad
import menu.ghost.ghostmenu.utils.client.mc
import menu.ghost.ghostmenu.utils.kotlin.EventPriorityConvention.MODEL_STATE
import menu.ghost.ghostmenu.utils.kotlin.EventPriorityConvention.READ_FINAL_STATE
import net.minecraft.client.gui.GuiGraphicsExtractor
import java.lang.AutoCloseable

/**
 * Renders the browser tab on the screen.
 *
 * This [EventListener] needs to be unregistered when the browser is closed.
 */
class BrowserRenderer(val browser: Browser) : EventListener, AutoCloseable {

    private var rendered = false

    @Suppress("unused")
    private val gameRenderHandler = handler<GameRenderEvent>(priority = MODEL_STATE) {
        rendered = false
    }

    @Suppress("unused")
    private val windowResizeHandler = handler<FramebufferResizeEvent> { event ->
        browser.update(event.width, event.height)
    }

    @Suppress("unused")
    private val screenHandler = handler<ScreenEvent>(priority = READ_FINAL_STATE) {
        browser.invalidate()
    }

    @Suppress("unused")
    private val overlayRenderHandler = handler<OverlayRenderEvent>(browser.priority) { event ->
        if (this.shouldReload) {
            browser.forceReload()
            this.shouldReload = false
        }

        if (!browser.visible || rendered || browser.priority > 0 && mc.screen != null) {
            return@handler
        }

        render(event.context)
    }

    @Suppress("unused")
    private val screenRenderHandler = handler<ScreenRenderEvent>(browser.priority) { event ->
        if (!browser.visible || rendered) {
            return@handler
        }

        render(event.context)
    }

    private var shouldReload = false

    @Suppress("unused")
    private val resourceReloadHandler = handler<ResourceReloadEvent> {
        shouldReload = true
    }

    /**
     * Renders a browser tab with proper scaling
     */
    private fun render(context: GuiGraphicsExtractor) {
        val texture = browser.texture ?: return
        val scaleFactor = mc.window.guiScale.toFloat()

        val viewport = browser.viewport
        val x = viewport.x.toFloat() / scaleFactor
        val y = viewport.y.toFloat() / scaleFactor
        val w = viewport.width.toFloat() / scaleFactor
        val h = viewport.height.toFloat() / scaleFactor

        renderTexture(context, texture, x, y, w, h)
        rendered = true
    }

    @Suppress("LongParameterList")
    private fun renderTexture(
        context: GuiGraphicsExtractor,
        texture: BrowserTexture,
        x: Float,
        y: Float,
        width: Float,
        height: Float
    ) {
        val pipeline = if (texture.bgra) {
            ClientRenderPipelines.JCEF.BGRA_BLURRED_TEXTURE
        } else {
            ClientRenderPipelines.JCEF.BLURRED_TEXTURE
        }

        context.drawTexQuad(
            texture.textureSetup,
            x0 = x, y0 = y, x1 = x + width, y1 = y + height,
            pipeline = pipeline,
        )
    }

    override fun close() {
        EventManager.unregisterEventHandler(this)
    }

}
