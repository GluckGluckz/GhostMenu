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
package menu.ghost.ghostmenu.features.module.modules.movement.noslow.modes.slime

import menu.ghost.ghostmenu.config.types.group.ToggleableValueGroup
import menu.ghost.ghostmenu.event.events.BlockSlipperinessMultiplierEvent
import menu.ghost.ghostmenu.event.events.BlockVelocityMultiplierEvent
import menu.ghost.ghostmenu.event.handler
import menu.ghost.ghostmenu.features.module.modules.movement.noslow.ModuleNoSlow
import net.minecraft.world.level.block.SlimeBlock

internal object NoSlowSlime : ToggleableValueGroup(ModuleNoSlow, "SlimeBlock", true) {

    private val multiplier by float("Multiplier", 1f, 0.4f..2f)

    @Suppress("unused")
    val blockSlipperinessMultiplierHandler = handler<BlockSlipperinessMultiplierEvent> { event ->
        if (event.block is SlimeBlock) {
            event.slipperiness = 0.6f
        }
    }

    @Suppress("unused")
    val blockVelocityHandler = handler<BlockVelocityMultiplierEvent> { event ->
        if (event.block is SlimeBlock) {
            event.multiplier = multiplier
        }
    }
}
