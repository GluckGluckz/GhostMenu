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

package menu.ghost.ghostmenu.integration.theme.component

import menu.ghost.ghostmenu.event.EventManager
import menu.ghost.ghostmenu.event.events.ComponentsUpdateEvent
import menu.ghost.ghostmenu.features.misc.HideAppearance
import menu.ghost.ghostmenu.features.module.modules.render.ModuleHud
import menu.ghost.ghostmenu.integration.theme.ThemeManager
import menu.ghost.ghostmenu.integration.theme.component.components.minimap.MinimapHudComponent

object HudComponentManager {

    val nativeComponents = listOf(MinimapHudComponent)

    val components: List<HudComponent>
        get() = nativeComponents + (ThemeManager.theme?.components ?: emptyList())

    @JvmStatic
    fun isTweakEnabled(tweak: HudComponentTweak) = ModuleHud.running && !HideAppearance.isHidingNow &&
        components.any { component ->
            component.enabled && component.tweaks.contains(tweak)
        }

    @JvmStatic
    fun getComponentWithTweak(tweak: HudComponentTweak): HudComponent? {
        if (!ModuleHud.running || HideAppearance.isHidingNow) {
            return null
        }

        return components.find { component ->
            component.enabled && component.tweaks.contains(tweak)
        }
    }

    fun getComponents(id: String?): List<HudComponent> {
        if (id == null) {
            return components
        }

        val theme = ThemeManager.themes.find { it.metadata.id == id } ?: return emptyList()
        return theme.components
    }

    fun updateComponents() {
        // Might be necessary later on.
        // EventManager.callEvent(ComponentsUpdate(null, components))
        val theme = ThemeManager.theme ?: return
        EventManager.callEvent(ComponentsUpdateEvent(theme.metadata.id, theme.components))
    }

}
