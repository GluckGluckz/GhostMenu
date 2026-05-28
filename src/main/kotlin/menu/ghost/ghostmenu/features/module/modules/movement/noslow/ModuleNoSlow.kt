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
package menu.ghost.ghostmenu.features.module.modules.movement.noslow

import menu.ghost.ghostmenu.event.events.PlayerUseMultiplier
import menu.ghost.ghostmenu.event.handler
import menu.ghost.ghostmenu.features.module.ClientModule
import menu.ghost.ghostmenu.features.module.ModuleCategories
import menu.ghost.ghostmenu.features.module.modules.movement.noslow.modes.blocking.NoSlowBlock
import menu.ghost.ghostmenu.features.module.modules.movement.noslow.modes.bow.NoSlowBow
import menu.ghost.ghostmenu.features.module.modules.movement.noslow.modes.bundle.NoSlowBundle
import menu.ghost.ghostmenu.features.module.modules.movement.noslow.modes.consume.NoSlowConsume
import menu.ghost.ghostmenu.features.module.modules.movement.noslow.modes.fluid.NoSlowFluid
import menu.ghost.ghostmenu.features.module.modules.movement.noslow.modes.honey.NoSlowHoney
import menu.ghost.ghostmenu.features.module.modules.movement.noslow.modes.powdersnow.NoSlowPowderSnow
import menu.ghost.ghostmenu.features.module.modules.movement.noslow.modes.slime.NoSlowSlime
import menu.ghost.ghostmenu.features.module.modules.movement.noslow.modes.slowness.NoSlowSlowness
import menu.ghost.ghostmenu.features.module.modules.movement.noslow.modes.sneaking.NoSlowSneaking
import menu.ghost.ghostmenu.features.module.modules.movement.noslow.modes.soulsand.NoSlowSoulsand
import menu.ghost.ghostmenu.utils.entity.isBlockingServerside
import net.minecraft.world.item.ItemUseAnimation
import net.minecraft.world.phys.Vec2

/**
 * NoSlow module
 *
 * Cancels slowness effects caused by blocks and using items.
 */
object ModuleNoSlow : ClientModule("NoSlow", ModuleCategories.MOVEMENT) {

    init {
        tree(NoSlowBlock)
        tree(NoSlowConsume)
        tree(NoSlowBow)
        tree(NoSlowBundle)
        tree(NoSlowSneaking)
        tree(NoSlowSoulsand)
        tree(NoSlowSlime)
        tree(NoSlowHoney)
        tree(NoSlowPowderSnow)
        tree(NoSlowFluid)
        tree(NoSlowSlowness)
    }

    @Suppress("unused")
    private val multiplierHandler = handler<PlayerUseMultiplier> { event ->
        val mul = multiplier(event.forward, event.sideways)

        event.forward = mul.x
        event.sideways = mul.y
    }

    private fun multiplier(forward: Float, sideways: Float): Vec2 {
        val itemStack = player.useItem
        if (player.isBlockingServerside) {
            return NoSlowBlock.getMultiplier(
                forward,
                sideways
            )
        }

        return when (itemStack.useAnimation) {
            ItemUseAnimation.NONE -> Vec2(forward, sideways)
            ItemUseAnimation.EAT, ItemUseAnimation.DRINK -> NoSlowConsume.getMultiplier(forward, sideways)
            ItemUseAnimation.BLOCK, ItemUseAnimation.SPYGLASS,
            ItemUseAnimation.TOOT_HORN, ItemUseAnimation.BRUSH -> NoSlowBlock.getMultiplier(
                forward,
                sideways
            )

            ItemUseAnimation.BOW, ItemUseAnimation.TRIDENT,
            ItemUseAnimation.CROSSBOW -> NoSlowBow.getMultiplier(
                forward,
                sideways
            )

            ItemUseAnimation.BUNDLE -> NoSlowBundle.getMultiplier(forward, sideways)

            // Vanilla spear doesn't make player slow down
            ItemUseAnimation.SPEAR -> Vec2.ONE
        }
    }

}
