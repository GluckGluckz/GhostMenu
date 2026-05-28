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
package menu.ghost.ghostmenu.features.module.modules.movement.liquidwalk

import menu.ghost.ghostmenu.features.module.ClientModule
import menu.ghost.ghostmenu.features.module.ModuleCategories
import menu.ghost.ghostmenu.features.module.modules.movement.liquidwalk.modes.LiquidWalkNoCheatPlus
import menu.ghost.ghostmenu.features.module.modules.movement.liquidwalk.modes.LiquidWalkVanilla
import menu.ghost.ghostmenu.features.module.modules.movement.liquidwalk.modes.LiquidWalkVerusB3901
import menu.ghost.ghostmenu.features.module.modules.movement.liquidwalk.modes.LiquidWalkVulcan291
import menu.ghost.ghostmenu.utils.block.collideBlockIntersects
import menu.ghost.ghostmenu.utils.block.isBlockAtPosition
import menu.ghost.ghostmenu.utils.entity.box
import net.minecraft.world.level.block.LiquidBlock

/**
 * LiquidWalk module
 *
 * Allows you to walk on water like jesus. Also known as Jesus module.
 */
object ModuleLiquidWalk : ClientModule(
    "LiquidWalk",
    ModuleCategories.MOVEMENT,
    aliases = listOf("Jesus", "WaterWalk")
) {

    internal val modes = choices("Mode", LiquidWalkVanilla, arrayOf(
        LiquidWalkVanilla,
        LiquidWalkNoCheatPlus,
        LiquidWalkVerusB3901,
        LiquidWalkVulcan291,
    )).apply { tagBy(this) }

    /**
     * Check if player is standing on water
     */
    fun standingOnWater(): Boolean {
        val boundingBox = player.box
        val detectionBox = boundingBox.setMinY(boundingBox.minY - 0.01)

        return detectionBox.isBlockAtPosition { it is LiquidBlock }
    }

    fun collidesWithAnythingElse(): Boolean {
        val boundingBox = player.box
        val detectionBox = boundingBox.setMinY(boundingBox.minY - 0.5)

        return detectionBox.collideBlockIntersects { it !is LiquidBlock }
    }

}
