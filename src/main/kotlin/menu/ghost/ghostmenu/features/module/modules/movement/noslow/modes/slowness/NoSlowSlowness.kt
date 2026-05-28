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
package menu.ghost.ghostmenu.features.module.modules.movement.noslow.modes.slowness

import menu.ghost.ghostmenu.config.types.group.ToggleableValueGroup
import menu.ghost.ghostmenu.event.tickHandler
import menu.ghost.ghostmenu.features.module.modules.movement.noslow.ModuleNoSlow
import net.minecraft.resources.Identifier
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.ai.attributes.AttributeModifier
import net.minecraft.world.entity.ai.attributes.Attributes

internal object NoSlowSlowness : ToggleableValueGroup(ModuleNoSlow, "Slowness", true) {
    val multiplier by float("PerLevelMultiplier", 0f, 0f..0.15f)

    @Suppress("unused")
    val tickHandler = tickHandler { setSlownessMultiplier(multiplier) }

    private fun setSlownessMultiplier(multiplier: Float) {
        val slowness = player.activeEffectsMap[MobEffects.SLOWNESS]?.amplifier ?: return
        player.attributes.getInstance(Attributes.MOVEMENT_SPEED)?.addOrUpdateTransientModifier(
            AttributeModifier(
                Identifier.parse("effect.slowness"),
                -multiplier * (slowness + 1.0),
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
            )
        )
    }

    override fun onDisabled() {
        setSlownessMultiplier(0.15f)
    }
}
