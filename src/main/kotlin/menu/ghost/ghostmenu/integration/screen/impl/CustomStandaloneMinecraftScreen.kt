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

import menu.ghost.ghostmenu.additions.setPosition
import menu.ghost.ghostmenu.integration.screen.CustomScreenType
import menu.ghost.ghostmenu.integration.screen.ScreenManager
import menu.ghost.ghostmenu.integration.theme.ThemeManager
import menu.ghost.ghostmenu.utils.text.asPlainText
import menu.ghost.ghostmenu.utils.client.mc
import net.minecraft.client.gui.screens.Screen

class CustomStandaloneMinecraftScreen(
    val screenType: CustomScreenType
) : Screen("VS-${screenType.routeName.uppercase()}".asPlainText()), AutoCloseable {

    val browser = ThemeManager.openInputAwareImmediate(
        screenType,
        true,
        priority = 20,
        settings = ScreenManager.browserSettings
    ) {
        mc.screen == this@CustomStandaloneMinecraftScreen
    }

    init {
        browser.visible = false
    }

    var mouseX = 0.0
    var mouseY = 0.0

    override fun init() {
        browser.visible = true
        mc.mouseHandler.setPosition(mouseX, mouseY)
    }

    fun sync() {
        browser.reload()
    }

    override fun onClose() {
        browser.visible = false

        mouseX = mc.mouseHandler.xpos()
        mouseY = mc.mouseHandler.ypos()
        mc.mouseHandler.grabMouse()
        super.onClose()
    }

    override fun isPauseScreen() = false

    override fun close() {
        browser.close()
    }

}
