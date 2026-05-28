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
package menu.ghost.ghostmenu.features.module.modules.movement.longjump

import menu.ghost.ghostmenu.event.events.MovementInputEvent
import menu.ghost.ghostmenu.event.events.PlayerJumpEvent
import menu.ghost.ghostmenu.event.handler
import menu.ghost.ghostmenu.features.module.ClientModule
import menu.ghost.ghostmenu.features.module.ModuleCategories
import menu.ghost.ghostmenu.features.module.modules.movement.longjump.modes.Matrix7145FlagLongJump
import menu.ghost.ghostmenu.features.module.modules.movement.longjump.modes.VulcanLongJump
import menu.ghost.ghostmenu.features.module.modules.movement.longjump.modes.nocheatplus.NoCheatPlusBoost
import menu.ghost.ghostmenu.features.module.modules.movement.longjump.modes.nocheatplus.NoCheatPlusBow
import menu.ghost.ghostmenu.utils.entity.moving

object ModuleLongJump : ClientModule("LongJump", ModuleCategories.MOVEMENT) {

    val mode = choices(
        "Mode", NoCheatPlusBoost, arrayOf(
            // NoCheatPlus
            NoCheatPlusBoost,
            NoCheatPlusBow,
            VulcanLongJump,
            Matrix7145FlagLongJump
        )
    ).apply { tagBy(this) }
    private val autoJump by boolean("AutoJump", false)
    val autoDisable by boolean("DisableAfterFinished", false)

    var jumped = false
    var canBoost = false
    var boosted = false

    val tickHandler = handler<MovementInputEvent> {
        if (jumped) {
            if (player.onGround() || player.abilities.flying) {
                if (autoDisable && boosted) {
                    enabled = false
                }

                jumped = false
            }
        }

        // AutoJump
        if (autoJump && player.onGround() && player.moving
            && mode.activeMode != NoCheatPlusBow) {
            player.jumpFromGround()
            jumped = true
        }
    }

    @Suppress("unused")
    val manualJumpHandler = handler<PlayerJumpEvent> {
        jumped = true
        canBoost = true
    }
}
