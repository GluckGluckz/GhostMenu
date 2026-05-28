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
package menu.ghost.ghostmenu.features.module.modules.movement.inventorymove.features

import menu.ghost.ghostmenu.config.types.group.ToggleableValueGroup
import menu.ghost.ghostmenu.config.types.list.Tagged
import menu.ghost.ghostmenu.event.events.MovementInputEvent
import menu.ghost.ghostmenu.event.handler
import menu.ghost.ghostmenu.features.module.modules.movement.inventorymove.ModuleInventoryMove
import menu.ghost.ghostmenu.utils.inventory.InventoryManager
import menu.ghost.ghostmenu.utils.kotlin.EventPriorityConvention

object InventoryMoveSneakControlFeature : ToggleableValueGroup(ModuleInventoryMove, "SneakControl", false) {

    private val clientMode by enumChoice("Client", SneakMode.DO_NOT_CHANGE)

    private enum class SneakMode(override val tag: String) : Tagged {

        /**
         * This can be used to not change the sprint state.
         */
        DO_NOT_CHANGE("DoNotChange"),

        /**
         * This can be used to force sneaking on Scaffold,
         * while not allowing to sprint omnidirectional
         * when Scaffold is not active.
         */
        FORCE_SNEAK("ForceSneak"),

        /**
         * This can be used to disable sneaking on Scaffold,
         * while still allowing to sprint omnidirectional
         * when Scaffold is not active.
         */
        FORCE_NO_SNEAK("ForceNoSneak"),

    }

    override val running: Boolean
        get() = super.running && InventoryManager.isHandledScreenOpen

    @Suppress("unused")
    private val sneakInputHandler = handler<MovementInputEvent>(
        priority = EventPriorityConvention.MODEL_STATE
    ) { event ->
        when (clientMode) {
            SneakMode.FORCE_SNEAK -> {
                event.sneak = true
            }
            SneakMode.FORCE_NO_SNEAK -> {
                event.sneak = false
            }
            SneakMode.DO_NOT_CHANGE -> { }
        }
    }

}
