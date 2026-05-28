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
package menu.ghost.ghostmenu.utils.block.liquid

import menu.ghost.ghostmenu.utils.block.targetfinding.BlockOffsetOptions
import menu.ghost.ghostmenu.utils.block.targetfinding.BlockPlacementTargetFindingOptions
import menu.ghost.ghostmenu.utils.block.targetfinding.CenterTargetPositionFactory
import menu.ghost.ghostmenu.utils.block.targetfinding.FaceHandlingOptions
import menu.ghost.ghostmenu.utils.block.targetfinding.PlacementPlan
import menu.ghost.ghostmenu.utils.block.targetfinding.PlayerLocationOnPlacement
import menu.ghost.ghostmenu.utils.block.targetfinding.findBestBlockPlacementTarget
import menu.ghost.ghostmenu.utils.client.player
import menu.ghost.ghostmenu.utils.inventory.HotbarItemSlot
import net.minecraft.core.BlockPos
import net.minecraft.world.phys.Vec3

internal fun planPlacementAtPos(
    pos: BlockPos,
    slot: HotbarItemSlot,
    placementPlayerPos: Vec3 = player.position(),
): PlacementPlan? {
    val options = BlockPlacementTargetFindingOptions(
        BlockOffsetOptions.Default,
        FaceHandlingOptions(CenterTargetPositionFactory),
        stackToPlaceWith = slot.itemStack,
        PlayerLocationOnPlacement(position = placementPlayerPos),
    )

    val bestPlacementPlan = findBestBlockPlacementTarget(pos, options) ?: return null

    return PlacementPlan(pos, bestPlacementPlan, slot)
}
