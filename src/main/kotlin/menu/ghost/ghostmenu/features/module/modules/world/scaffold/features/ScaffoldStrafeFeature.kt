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
package menu.ghost.ghostmenu.features.module.modules.world.scaffold.features

import menu.ghost.ghostmenu.config.types.group.ToggleableValueGroup
import menu.ghost.ghostmenu.event.tickHandler
import menu.ghost.ghostmenu.features.module.modules.world.scaffold.ModuleScaffold
import menu.ghost.ghostmenu.utils.entity.moving
import menu.ghost.ghostmenu.utils.entity.withStrafe
import net.minecraft.world.effect.MobEffects

object ScaffoldStrafeFeature : ToggleableValueGroup(ModuleScaffold, "Strafe", false) {

    private val speed by float("Speed", 0.247f, 0.0f..5.0f)
    private val hypixel by boolean("Hypixel", false)
    private val onlyOnGround by boolean("OnlyOnGround", false)

    private var moveTicks = 0

    override fun onEnabled() {
        moveTicks = 0
        super.onEnabled()
    }

    override fun onDisabled() {
        if (!hypixel) {
            return
        }
        player.deltaMovement = player.deltaMovement.multiply(
            0.5,
            1.0,
            0.5
        )
        super.onDisabled()
    }

    @Suppress("unused")
    private val moveTickHandler = tickHandler {
        if (player.moving) {
            moveTicks++
            return@tickHandler
        }
        moveTicks = 0
    }

    @Suppress("unused")
    private val strafeHandler = tickHandler {
        if (onlyOnGround && !player.onGround()) {
            return@tickHandler
        }

        if (hypixel) {
            var speed = 0.207

            if ((player.getEffect(MobEffects.SPEED)?.amplifier ?: -1) >= 0) {
                speed = 0.295
            }

            if (player.tickCount % 20 == 0 || moveTicks <= 7) {
                speed = 0.09800000190734863
            }

            player.deltaMovement = player.deltaMovement.withStrafe(speed = speed)
        } else {
            player.deltaMovement = player.deltaMovement.withStrafe(speed = speed.toDouble())
        }
    }
}
