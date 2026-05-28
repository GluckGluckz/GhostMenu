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
package menu.ghost.ghostmenu.features.module.modules.combat.killaura

import menu.ghost.ghostmenu.config.types.list.Tagged
import menu.ghost.ghostmenu.utils.client.isOlderThanOrEqual1_8
import menu.ghost.ghostmenu.utils.client.mc
import menu.ghost.ghostmenu.utils.client.player
import menu.ghost.ghostmenu.utils.input.InputTracker.isPressedOnAny
import menu.ghost.ghostmenu.utils.input.InputTracker.wasPressedRecently
import menu.ghost.ghostmenu.utils.item.getEnchantment
import menu.ghost.ghostmenu.utils.item.isAxe
import menu.ghost.ghostmenu.utils.item.isSword
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.MaceItem
import net.minecraft.world.item.enchantment.Enchantments
import java.util.function.BooleanSupplier

@Suppress("unused")
enum class KillAuraRequirements(
    override val tag: String,
) : Tagged, BooleanSupplier {
    CLICK("Click"),
    WEAPON("Weapon"),
    EMPTY_HAND("EmptyHand"),
    VANILLA_NAME("VanillaName"),
    NOT_BREAKING("NotBreaking");

    override fun getAsBoolean(): Boolean =
        when (this) {
            CLICK -> mc.options.keyAttack.isPressedOnAny || mc.options.keyAttack.wasPressedRecently(250)
            WEAPON -> player.mainHandItem.isWeapon()
            EMPTY_HAND -> player.mainHandItem.isEmpty
            VANILLA_NAME -> player.mainHandItem.customName == null
            NOT_BREAKING -> mc.gameMode?.isDestroying == false
        }
}

/**
 * Check if the item is a weapon.
 */
private fun ItemStack.isWeapon() = this.isSword || !isOlderThanOrEqual1_8 && this.isAxe
    || this.item is MaceItem || this.getEnchantment(Enchantments.KNOCKBACK) > 0
