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

import it.unimi.dsi.fastutil.ints.IntLongPair
import net.ccbluex.fastutil.component1
import net.ccbluex.fastutil.component2
import menu.ghost.ghostmenu.event.events.RotationUpdateEvent
import menu.ghost.ghostmenu.event.handler
import menu.ghost.ghostmenu.features.module.ClientModule
import menu.ghost.ghostmenu.features.module.ModuleCategories
import menu.ghost.ghostmenu.features.module.modules.render.ModuleDebug
import menu.ghost.ghostmenu.features.module.modules.render.ModuleDebug.debugGeometry
import menu.ghost.ghostmenu.render.engine.type.Color4b
import menu.ghost.ghostmenu.utils.block.bed.isSelfBedChoices
import menu.ghost.ghostmenu.utils.block.placer.BlockPlacer
import menu.ghost.ghostmenu.utils.block.searchBedLayer
import menu.ghost.ghostmenu.utils.block.searchBlocksInCuboid
import menu.ghost.ghostmenu.utils.inventory.HotbarItemSlot
import menu.ghost.ghostmenu.utils.inventory.ItemSlot
import menu.ghost.ghostmenu.utils.inventory.Slots
import menu.ghost.ghostmenu.utils.item.isAnyChest
import menu.ghost.ghostmenu.utils.item.isFullBlock
import menu.ghost.ghostmenu.utils.kotlin.Priority
import menu.ghost.ghostmenu.utils.math.distanceToCenterSqr
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
import net.minecraft.core.BlockPos
import net.minecraft.world.item.BlockItem
import net.minecraft.world.level.block.BedBlock

object ModuleBedDefender : ClientModule("BedDefender", category = ModuleCategories.WORLD) {

    private val maxLayers by int("MaxLayers", 1, 1..5)
    private val allowChests by boolean("AllowChests", false)

    private val isSelfBedMode = choices("SelfBed", 0, ::isSelfBedChoices)

    private fun blockHardness(slot: HotbarItemSlot): Float =
        (slot.itemStack.item as BlockItem).block.defaultDestroyTime()

    private val blockSlotComparator =
        compareByDescending<HotbarItemSlot> { blockHardness(it) == -1f }
            .thenByDescending { blockHardness(it) }
            .then(ItemSlot.PREFER_MORE_ITEM)
            .then(HotbarItemSlot.PREFER_NEARBY)

    private fun findBestBlockSlot(): HotbarItemSlot? {
        return Slots.OffhandWithHotbar
            .filter {
                val itemStack = it.itemStack
                itemStack.isFullBlock() || allowChests && itemStack.isAnyChest
            }
            .minWithOrNull(blockSlotComparator)
    }

    private val placer = tree(BlockPlacer("Place", this, Priority.NOT_IMPORTANT, {
        findBestBlockSlot()
    }, false))

    private val requiresSneak by boolean("RequiresSneak", false)

    @Suppress("unused")
    private val targetUpdater = handler<RotationUpdateEvent> {
        if (!placer.ignoreOpenInventory && mc.screen is AbstractContainerScreen<*>) {
            return@handler
        }

        if (!placer.ignoreUsingItem && player.isUsingItem) {
            return@handler
        }

        if (requiresSneak && !player.isShiftKeyDown) {
            return@handler
        }

        placer.slotFinder(null) ?: return@handler

        val eyesPos = player.eyePosition
        val rangeSq = placer.range * placer.range

        // The bed that need to be defended may be already covered, so we search further
        val bedBlocks = eyesPos.searchBlocksInCuboid(placer.range + maxLayers + 1) { pos, state ->
            val block = state.block
            when {
                block !is BedBlock -> false
                else -> isSelfBedMode.activeMode.shouldDefend(block, pos)
            }
        }

        // Get the closest bed block
        val (blockPos, state) = bedBlocks.minByOrNull {
            (blockPos, _) -> blockPos.distToCenterSqr(eyesPos)
        } ?: return@handler

        val placementPositions = blockPos.searchBedLayer(state, maxLayers)
            .filterTo(mutableListOf()) { (_, pos) ->
                eyesPos.distanceToCenterSqr(pos) <= rangeSq
            }

        if (placementPositions.isEmpty()) {
            return@handler
        }

        val updatePositions = placementPositions.apply {
            // Layer(ASC) Center Distance(DESC)
            sortWith(
                Comparator.comparingInt<IntLongPair> { it.leftInt() }
                    .thenComparingDouble {
                        eyesPos.distanceToCenterSqr(it.rightLong())
                    }
            )
        }

        debugGeometry("PlacementPositions") {
            ModuleDebug.DebugCollection(
                updatePositions.map { (_, pos) ->
                    ModuleDebug.DebuggedPoint(BlockPos.of(pos).center, Color4b.RED.with(a = 100))
                }
            )
        }

        // Need ordered set (like TreeSet/LinkedHashSet)
        placer.update(updatePositions.mapTo(linkedSetOf()) { BlockPos.of(it.rightLong()) })
    }

    override fun onDisabled() {
        placer.disable()
    }

}
