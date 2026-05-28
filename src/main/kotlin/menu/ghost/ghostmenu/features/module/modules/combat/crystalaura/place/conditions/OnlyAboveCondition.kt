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
package menu.ghost.ghostmenu.features.module.modules.combat.crystalaura.place.conditions

import menu.ghost.ghostmenu.features.module.modules.combat.crystalaura.place.CandidateCache
import menu.ghost.ghostmenu.features.module.modules.combat.crystalaura.place.PlacementCondition
import menu.ghost.ghostmenu.features.module.modules.combat.crystalaura.place.PlacementContext
import menu.ghost.ghostmenu.features.module.modules.combat.crystalaura.place.SubmoduleCrystalPlacer
import menu.ghost.ghostmenu.utils.aiming.utils.canSeeUpperBlockSide
import net.minecraft.core.BlockPos

/**
 * Depending on the settings, we only take upper block sides but is the checked side in range (and visible)?
 */
object OnlyAboveCondition : PlacementCondition {

    override fun isValid(context: PlacementContext, cache: CandidateCache, candidate: BlockPos): Boolean {
        return !SubmoduleCrystalPlacer.onlyAbove || canSeeUpperBlockSide(
            context.eyePos,
            candidate,
            context.range,
            context.wallsRange
        )
    }

}
