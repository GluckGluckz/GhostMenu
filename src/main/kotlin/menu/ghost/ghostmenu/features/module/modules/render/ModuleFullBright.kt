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
package menu.ghost.ghostmenu.features.module.modules.render

import menu.ghost.ghostmenu.config.types.group.Mode
import menu.ghost.ghostmenu.config.types.group.ModeValueGroup
import menu.ghost.ghostmenu.event.events.PlayerPostTickEvent
import menu.ghost.ghostmenu.event.handler
import menu.ghost.ghostmenu.features.module.ClientModule
import menu.ghost.ghostmenu.features.module.ModuleCategories
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects

/**
 * A full bright module
 *
 * Allows you to see in the dark.
 */
object ModuleFullBright : ClientModule("FullBright", ModuleCategories.RENDER) {

    private val modes = choices(
        "Mode", FullBrightGamma, arrayOf(
            FullBrightGamma, FullBrightNightVision
        )
    )

    object FullBrightGamma : Mode("Gamma") {

        override val parent: ModeValueGroup<Mode>
            get() = modes

        val brightness by int("Brightness", 15, 1..15)

        var gamma = 0.0

        override fun enable() {
            gamma = mc.options.gamma().get()
        }

        val tickHandler = handler<PlayerPostTickEvent> {
            if (gamma < brightness) {
                gamma = (gamma + 0.1).coerceAtMost(brightness.toDouble())
            }
        }

    }

    private object FullBrightNightVision : Mode("NightVision") {

        override val parent: ModeValueGroup<Mode>
            get() = modes

        @Suppress("unused")
        val tickHandler = handler<PlayerPostTickEvent> {
            player.addEffect(MobEffectInstance(MobEffects.NIGHT_VISION, 1337))
        }

        override fun disable() {
            player.removeEffect(MobEffects.NIGHT_VISION)
        }

    }

}
