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
package menu.ghost.ghostmenu.features.module.modules.movement.fly

import menu.ghost.ghostmenu.config.types.group.ToggleableValueGroup
import menu.ghost.ghostmenu.event.events.PacketEvent
import menu.ghost.ghostmenu.event.events.PlayerStrideEvent
import menu.ghost.ghostmenu.event.handler
import menu.ghost.ghostmenu.features.module.ClientModule
import menu.ghost.ghostmenu.features.module.ModuleCategories
import menu.ghost.ghostmenu.features.module.modules.movement.fly.modes.FlyAirWalk
import menu.ghost.ghostmenu.features.module.modules.movement.fly.modes.FlyCreative
import menu.ghost.ghostmenu.features.module.modules.movement.fly.modes.FlyEnderpearl
import menu.ghost.ghostmenu.features.module.modules.movement.fly.modes.FlyExplosion
import menu.ghost.ghostmenu.features.module.modules.movement.fly.modes.FlyJetpack
import menu.ghost.ghostmenu.features.module.modules.movement.fly.modes.FlyVanilla
import menu.ghost.ghostmenu.features.module.modules.movement.fly.modes.fireball.FlyFireball
import menu.ghost.ghostmenu.features.module.modules.movement.fly.modes.grim.FlyGrim2373Jan15
import menu.ghost.ghostmenu.features.module.modules.movement.fly.modes.grim.FlyGrim2859V
import menu.ghost.ghostmenu.features.module.modules.movement.fly.modes.hypixel.FlyHypixel
import menu.ghost.ghostmenu.features.module.modules.movement.fly.modes.hypixel.FlyHypixelFlat
import menu.ghost.ghostmenu.features.module.modules.movement.fly.modes.polar.FlyHycraftDamage
import menu.ghost.ghostmenu.features.module.modules.movement.fly.modes.sentinel.FlySentinel10thMar
import menu.ghost.ghostmenu.features.module.modules.movement.fly.modes.sentinel.FlySentinel20thApr
import menu.ghost.ghostmenu.features.module.modules.movement.fly.modes.sentinel.FlySentinel26thDec
import menu.ghost.ghostmenu.features.module.modules.movement.fly.modes.sentinel.FlySentinel27thJan
import menu.ghost.ghostmenu.features.module.modules.movement.fly.modes.spartan.FlySpartan524
import menu.ghost.ghostmenu.features.module.modules.movement.fly.modes.specific.FlyNcpClip
import menu.ghost.ghostmenu.features.module.modules.movement.fly.modes.verus.FlyVerusB3869Flat
import menu.ghost.ghostmenu.features.module.modules.movement.fly.modes.verus.FlyVerusB3896Damage
import menu.ghost.ghostmenu.features.module.modules.movement.fly.modes.vulcan.FlyVulcan277
import menu.ghost.ghostmenu.features.module.modules.movement.fly.modes.vulcan.FlyVulcan286
import menu.ghost.ghostmenu.features.module.modules.movement.fly.modes.vulcan.FlyVulcan286MC18
import menu.ghost.ghostmenu.features.module.modules.movement.fly.modes.vulcan.FlyVulcan286Teleport
import menu.ghost.ghostmenu.utils.client.chat
import menu.ghost.ghostmenu.utils.client.markAsError
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket

/**
 * Fly module
 *
 * Allows you to fly.
 */

object ModuleFly : ClientModule("Fly", ModuleCategories.MOVEMENT, aliases = listOf("Glide", "Jetpack")) {

    internal val modes = choices(
        "Mode", FlyVanilla, arrayOf(
            // Generic fly modes
            FlyVanilla,
            FlyCreative,
            FlyJetpack,
            FlyEnderpearl,
            FlyAirWalk,
            FlyExplosion,
            FlyFireball,

            // Anti-cheat specific fly modes
            FlyVulcan277,
            FlyVulcan286,
            FlyVulcan286MC18,
            FlyVulcan286Teleport,
            FlyGrim2859V,
            FlyGrim2373Jan15,
            FlySpartan524,

            // Server specific fly modes
            FlySentinel20thApr,
            FlySentinel27thJan,
            FlySentinel10thMar,
            FlySentinel26thDec,

            FlyVerusB3896Damage,
            FlyVerusB3869Flat,
            FlyNcpClip,

            FlyHypixel,
            FlyHypixelFlat,

            FlyHycraftDamage
        )
    ).apply { tagBy(this) }

    private object Visuals : ToggleableValueGroup(this, "Visuals", true) {

        private val stride by boolean("Stride", true)

        @Suppress("unused")
        val strideHandler = handler<PlayerStrideEvent> { event ->
            if (stride) {
                event.strideForce = 0.1.coerceAtMost(player.deltaMovement.horizontalDistance()).toFloat()
            }

        }

    }

    init {
        tree(Visuals)
    }

    private val disableOnSetback by boolean("DisableOnSetback", false)

    @Suppress("unused")
    private val packetHandler = handler<PacketEvent> { event ->
        // Setback detection
        if (event.packet is ClientboundPlayerPositionPacket && disableOnSetback) {
            chat(markAsError(message("setbackDetected")))
            enabled = false
        }
    }

}
