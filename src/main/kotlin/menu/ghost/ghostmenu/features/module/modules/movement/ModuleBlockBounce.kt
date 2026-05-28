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
package menu.ghost.ghostmenu.features.module.modules.movement

import menu.ghost.ghostmenu.event.events.PlayerJumpEvent
import menu.ghost.ghostmenu.event.handler
import menu.ghost.ghostmenu.features.module.ClientModule
import menu.ghost.ghostmenu.features.module.ModuleCategories
import menu.ghost.ghostmenu.utils.block.isBlockAtPosition
import menu.ghost.ghostmenu.utils.entity.box
import net.minecraft.world.level.block.BedBlock
import net.minecraft.world.level.block.HoneyBlock
import net.minecraft.world.level.block.SlimeBlock

/**
 * BlockBounce module
 *
 * Allows you to bounce higher on bouncy blocks.
 */
object ModuleBlockBounce : ClientModule("BlockBounce", ModuleCategories.MOVEMENT) {

    private val motion by float("Motion", 0.42f, 0.2f..2f)

    @Suppress("unused")
    val jumpHandler = handler<PlayerJumpEvent> { event ->
        if (standingOnBouncyBlock()) {
            event.motion += motion
        }
    }

    private fun standingOnBouncyBlock(): Boolean {
        val boundingBox = player.box
        val detectionBox = boundingBox.setMinY(boundingBox.minY - 0.01)

        return detectionBox.isBlockAtPosition { block ->
            block is SlimeBlock || block is BedBlock || block is HoneyBlock
        }
    }
}
