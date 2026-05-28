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

package menu.ghost.ghostmenu.features.module.modules.player

import net.ccbluex.fastutil.objectRBTreeSetOf
import menu.ghost.ghostmenu.features.module.ClientModule
import menu.ghost.ghostmenu.features.module.ModuleCategories
import menu.ghost.ghostmenu.utils.collection.Filter
import menu.ghost.ghostmenu.utils.collection.asComparator
import menu.ghost.ghostmenu.utils.collection.itemSortedSetOf
import menu.ghost.ghostmenu.utils.item.isMiningTool
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.entity.EntityType
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStackTemplate
import net.minecraft.world.item.Items
import net.minecraft.world.phys.EntityHitResult
import java.util.SequencedSet

/**
 * Skip crosshair entity targets.
 */
object ModuleNoEntityInteract : ClientModule("NoEntityInteract", ModuleCategories.PLAYER) {

    private fun defaultEntityTypes(): SequencedSet<EntityType<*>> {
        return objectRBTreeSetOf(
            BuiltInRegistries.ENTITY_TYPE.asComparator(),
            EntityType.VILLAGER, EntityType.ARMOR_STAND
        )
    }

    private fun defaultHoldingItems(): SequencedSet<Item> {
        val set = itemSortedSetOf(
            Items.AIR, Items.SHEARS, Items.TNT, Items.WATER_BUCKET, Items.LAVA_BUCKET, Items.COBWEB
        )
        BuiltInRegistries.ITEM.filterTo(set) {
            it !in set && ItemStackTemplate(it).isMiningTool
        }
        return set
    }

    private val entityTypeFilter by enumChoice("EntityTypeFilter", Filter.BLACKLIST)
    private val entityTypes by entityTypes("EntityTypes", defaultEntityTypes())

    private val holdingItemFilter by enumChoice("HoldingItemFilter", Filter.WHITELIST)
    private val holdingItems by items("HoldingItems", defaultHoldingItems())

    fun test(entity: EntityHitResult): Boolean {
        return !running ||
            entityTypeFilter(entity.entity, entityTypes) &&
            holdingItemFilter(player.mainHandItem.item, holdingItems)
    }

}
