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
package menu.ghost.ghostmenu.features.module.modules.world

import menu.ghost.ghostmenu.config.types.list.Tagged
import menu.ghost.ghostmenu.event.events.PacketEvent
import menu.ghost.ghostmenu.event.events.RotationUpdateEvent
import menu.ghost.ghostmenu.event.handler
import menu.ghost.ghostmenu.features.module.ClientModule
import menu.ghost.ghostmenu.features.module.ModuleCategories
import menu.ghost.ghostmenu.utils.block.placer.BlockPlacer
import menu.ghost.ghostmenu.utils.block.placer.placeInstantOnBlockUpdate
import menu.ghost.ghostmenu.utils.client.FloatValueProvider
import menu.ghost.ghostmenu.utils.collection.Filter
import menu.ghost.ghostmenu.utils.collection.blockSortedSetOf
import menu.ghost.ghostmenu.utils.collection.getSlot
import menu.ghost.ghostmenu.utils.combat.TargetPriority
import menu.ghost.ghostmenu.utils.combat.TargetTracker
import menu.ghost.ghostmenu.utils.kotlin.Priority
import menu.ghost.ghostmenu.utils.kotlin.range
import menu.ghost.ghostmenu.utils.render.TargetRenderer
import net.minecraft.core.BlockPos
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import kotlin.math.max
import kotlin.math.min

/**
 * Module BlockTrap
 *
 * Traps enemies in blocks.
 *
 * @author ccetl
 */
@Suppress("MagicNumber")
object ModuleBlockTrap : ClientModule("BlockTrap", ModuleCategories.WORLD) {

    private val doublePlace by multiEnumChoice<DoublePlace>("DoublePlace")

    private val placeAt by multiEnumChoice("PlaceAt", PlaceAt.entries)

    /**
     * Replaces broken blocks instantly.
     *
     * Requires the rotation mode "None" in the block placer.
     */
    private val instant by boolean("Instant", true)

    private val filter by enumChoice("Filter", Filter.BLACKLIST)
    private val blocks by blocks("Blocks", blockSortedSetOf())
    private val placePriority by enumChoice("PlacePriority", PlacePriority.FURTHEST)
    private val placer = tree(BlockPlacer("Place", this, Priority.NORMAL, { filter.getSlot(blocks) }))
    private val targetTracker = tree(TargetTracker(
        TargetPriority.DIRECTION,
        FloatValueProvider("Range", 4f, 1f..6f)
    ))

    init {
        tree(TargetRenderer(this, targetTracker))
    }

    override fun onDisabled() {
        placer.disable()
    }

    @Suppress("unused")
    private val rotationUpdateHandler = handler<RotationUpdateEvent> {
        targetTracker.selectFirst()
        val target = targetTracker.target ?: run {
            if (!placer.isDone()) {
                placer.clear()
            }

            return@handler
        }

        val plan = findTrapPlan(target)
        placer.update(plan.sortedWith(placePriority.comparator).toSet())
    }

    @Suppress("unused")
    private val blockUpdateHandler = handler<PacketEvent> {
        if (!instant) {
            return@handler
        }

        placer.placeInstantOnBlockUpdate(it)
    }

    @Suppress("ComplexCondition")
    private fun findTrapPlan(target: Entity): Set<BlockPos> {
        var highestY = Int.MIN_VALUE
        var lowestY = Int.MAX_VALUE

        // step one: find all block positions to around the bounding box
        val boundingBox = target.boundingBox
        val result = mutableSetOf<BlockPos>()
        val xRange = Mth.floor(boundingBox.minX - 1.0)..Mth.floor(boundingBox.maxX + 1.0)
        val yRange = Mth.floor(boundingBox.minY - 1.0)..Mth.floor(boundingBox.maxY + 1.0)
        val zRange = Mth.floor(boundingBox.minZ - 1.0)..Mth.floor(boundingBox.maxZ + 1.0)

        // ranges used to check if a position is in the bounding box
        val bbXRange = Mth.floor(boundingBox.minX)..Mth.floor(boundingBox.maxX)
        val bbYRange = Mth.floor(boundingBox.minY)..Mth.floor(boundingBox.maxY)
        val bbZRange = Mth.floor(boundingBox.minZ)..Mth.floor(boundingBox.maxZ)

        range(xRange step 1, yRange step 1, zRange step 1) { x, y, z ->
            // continue if the position is in the box or outside on two or more axes
            val inBb = x in bbXRange && y in bbYRange && z in bbZRange
            val onlyZIn = x !in bbXRange && y !in bbYRange
            val onlyXIn = y !in bbYRange && z !in bbZRange
            val onlyYIn = z !in bbZRange && x !in bbXRange
            if (inBb || onlyZIn || onlyXIn || onlyYIn) {
                return@range
            }

            val blockPos = BlockPos(x, y, z)
            result += blockPos
            highestY = max(highestY, blockPos.y)
            lowestY = min(lowestY, blockPos.y)
        }

        return tweakPlan(result, lowestY, highestY)
    }

    private fun tweakPlan(currentPlan: Set<BlockPos>, lowestY: Int, highestY: Int): Set<BlockPos> {
        // step two tweaking with options
        val shouldFilterLegsOut = PlaceAt.LEGS !in placeAt // && highestY - lowestY > 3
        val shouldFilterFloorOut = PlaceAt.FLOOR !in placeAt
        val filteredList = currentPlan.filterNot {
            shouldFilterLegsOut && it.y == lowestY + 1 || shouldFilterFloorOut && it.y == lowestY
        }

        val additions = mutableListOf<BlockPos>()
        filteredList.forEach { pos ->
            when {
                DoublePlace.BELOW in doublePlace
                    && PlaceAt.FLOOR in placeAt
                    && pos.y == lowestY -> additions.add(pos.below())

                DoublePlace.ABOVE in doublePlace
                    && pos.y == highestY -> additions.add(pos.above())
            }
        }

        return (filteredList + additions).toSet()
    }

    /**
     * Determines how the blocks are added to the placement queue.
     */
    @Suppress("unused")
    private enum class PlacePriority(
        override val tag: String,
        val comparator: Comparator<BlockPos>
    ) : Tagged {
        CLOSEST("Closest", compareBy { it.distToCenterSqr(player.position()) }),
        FURTHEST("Furthest", compareByDescending { it.distToCenterSqr(player.position()) }),
        HIGHEST("Highest", compareByDescending { it.y }),
        LOWEST("Lowest", compareBy { it.y })
    }

    private enum class PlaceAt(
        override val tag: String
    ) : Tagged {
        /**
         * Allows placing crystals next to their legs and keep them at the spot when disabled.
         */
        LEGS("Legs"),

        /**
         * Allows placing crystals next to floor and keep them at the spot when disabled.
         */
        FLOOR("Floor")
    }

    private enum class DoublePlace(
        override val tag: String
    ) : Tagged {
        /**
         * Places two blocks above the target's head so that they can't mine the block and at the same time tower up to
         * escape.
         */
        ABOVE("Above"),

        /**
         * Places two layers below the target so they can't mine the block below them and possible fall down.
         *
         * Requires [PlaceAt.FLOOR] to be enabled.
         */
        BELOW("Below")
    }
}
