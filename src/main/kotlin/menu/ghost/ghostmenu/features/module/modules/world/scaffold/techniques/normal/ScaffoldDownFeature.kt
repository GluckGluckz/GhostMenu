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
package menu.ghost.ghostmenu.features.module.modules.world.scaffold.techniques.normal

import menu.ghost.ghostmenu.config.types.group.ToggleableValueGroup
import menu.ghost.ghostmenu.event.events.MovementInputEvent
import menu.ghost.ghostmenu.event.events.PlayerSafeWalkEvent
import menu.ghost.ghostmenu.event.handler
import menu.ghost.ghostmenu.features.module.modules.world.scaffold.techniques.ScaffoldNormalTechnique
import menu.ghost.ghostmenu.utils.block.canStandOn
import menu.ghost.ghostmenu.utils.kotlin.EventPriorityConvention

object ScaffoldDownFeature : ToggleableValueGroup(ScaffoldNormalTechnique, "Down", false) {

    val handleMoveInput = handler<MovementInputEvent>(priority = EventPriorityConvention.OBJECTION_AGAINST_EVERYTHING) {
        if (shouldFallOffBlock()) {
            it.sneak = false
        }
    }

    @Suppress("unused")
    val handleSafeWalk = handler<PlayerSafeWalkEvent>(priority = EventPriorityConvention.OBJECTION_AGAINST_EVERYTHING) {
        if (shouldFallOffBlock()) {
            it.isSafeWalk = false
        }
    }

    val shouldGoDown: Boolean
        get() = enabled && mc.options.keyShift.isDown

    /**
     * When we are using the down scaffold, we want to jump down on the next block in some situations
     */
    internal fun shouldFallOffBlock() = shouldGoDown && player.blockPosition().offset(0, -2, 0).canStandOn()
}
