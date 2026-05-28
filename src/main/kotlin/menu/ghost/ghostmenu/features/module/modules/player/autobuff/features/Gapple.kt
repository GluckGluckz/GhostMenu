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

package menu.ghost.ghostmenu.features.module.modules.player.autobuff.features

import menu.ghost.ghostmenu.event.events.KeybindIsPressedEvent
import menu.ghost.ghostmenu.event.handler
import menu.ghost.ghostmenu.event.tickUntil
import menu.ghost.ghostmenu.features.module.modules.player.autobuff.HealthBasedBuff
import menu.ghost.ghostmenu.utils.inventory.HotbarItemSlot
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items

internal object Gapple : HealthBasedBuff("Gapple") {

    private val enchanted by boolean("Enchanted", true)

    private var forceUseKey = false

    override fun isValidItem(stack: ItemStack, forUse: Boolean): Boolean {
        return stack.`is`(Items.GOLDEN_APPLE) || (enchanted && stack.`is`(Items.ENCHANTED_GOLDEN_APPLE))
    }

    override suspend fun execute(slot: HotbarItemSlot) {
        forceUseKey = true
        tickUntil { !passesRequirements }
        forceUseKey = false
    }

    override fun onDisabled() {
        forceUseKey = false
        super.onDisabled()
    }

    @Suppress("unused")
    private val keyBindIsPressedHandler = handler<KeybindIsPressedEvent> { event ->
        if (event.keyBinding == mc.options.keyUse && forceUseKey) {
            event.isPressed = true
        }
    }

}
