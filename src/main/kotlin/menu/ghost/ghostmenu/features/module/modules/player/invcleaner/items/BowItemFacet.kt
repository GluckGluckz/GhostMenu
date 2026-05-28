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
package menu.ghost.ghostmenu.features.module.modules.player.invcleaner.items

import menu.ghost.ghostmenu.features.module.modules.player.invcleaner.ItemCategory
import menu.ghost.ghostmenu.features.module.modules.player.invcleaner.ItemType
import menu.ghost.ghostmenu.utils.inventory.ItemSlot
import menu.ghost.ghostmenu.utils.item.EnchantmentValueEstimator
import menu.ghost.ghostmenu.utils.item.asHolderComparator
import menu.ghost.ghostmenu.utils.sorting.ComparatorChain
import net.minecraft.world.item.enchantment.Enchantments

class BowItemFacet(itemSlot: ItemSlot) : ItemFacet(itemSlot) {
    companion object {
        private val VALUE_ESTIMATOR =
            EnchantmentValueEstimator(
                EnchantmentValueEstimator.WeightedEnchantment(Enchantments.POWER, 0.25f),
                EnchantmentValueEstimator.WeightedEnchantment(Enchantments.PUNCH, 0.33f),
                EnchantmentValueEstimator.WeightedEnchantment(Enchantments.FLAME, 4.0f * 0.9f),
                EnchantmentValueEstimator.WeightedEnchantment(Enchantments.INFINITY, 4.0f),
                EnchantmentValueEstimator.WeightedEnchantment(Enchantments.UNBREAKING, 0.1f),
                EnchantmentValueEstimator.WeightedEnchantment(Enchantments.VANISHING_CURSE, -0.1f),
                EnchantmentValueEstimator.WeightedEnchantment(Enchantments.MENDING, -0.2f),
            )
        private val COMPARATOR =
            ComparatorChain<BowItemFacet>(
                VALUE_ESTIMATOR.asHolderComparator(),
                PREFER_ITEMS_IN_HOTBAR,
                STABILIZE_COMPARISON,
            )
    }

    override val category: ItemCategory
        get() = ItemType.BOW.defaultCategory

    override fun compareTo(other: ItemFacet): Int {
        return COMPARATOR.compare(this, other as BowItemFacet)
    }
}
