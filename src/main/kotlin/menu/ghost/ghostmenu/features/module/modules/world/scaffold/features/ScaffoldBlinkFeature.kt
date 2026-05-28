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
import menu.ghost.ghostmenu.config.types.list.Tagged
import menu.ghost.ghostmenu.event.events.BlinkPacketEvent
import menu.ghost.ghostmenu.event.events.TransferOrigin
import menu.ghost.ghostmenu.event.handler
import menu.ghost.ghostmenu.features.blink.BlinkManager
import menu.ghost.ghostmenu.features.module.modules.world.scaffold.ModuleScaffold
import menu.ghost.ghostmenu.utils.client.Chronometer
import menu.ghost.ghostmenu.utils.kotlin.matchesAny
import net.minecraft.network.protocol.Packet
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket
import java.util.function.Predicate

object ScaffoldBlinkFeature : ToggleableValueGroup(ModuleScaffold, "Blink", false) {

    private val time by intRange("Time", 50..250, 0..3000, "ms")
    private val flushOn by multiEnumChoice<FlushOn>("FlushOn")

    private var pulseTime = 0L
    private val pulseTimer = Chronometer()

    fun onBlockPlacement() {
        pulseTime = time.random().toLong()
    }

    @Suppress("unused")
    private val fakeLagHandler = handler<BlinkPacketEvent> { event ->
        if (event.origin != TransferOrigin.OUTGOING) {
            return@handler
        }

        if (pulseTimer.hasElapsed(pulseTime) || flushOn.matchesAny(event.packet)) {
            pulseTimer.reset()
            return@handler
        }

        if (!player.onGround() || !pulseTimer.hasElapsed(pulseTime)) {
            event.action = BlinkManager.Action.QUEUE
        }
    }

    @Suppress("unused")
    private enum class FlushOn(
        override val tag: String,
        private val cond: Predicate<Packet<*>?>,
    ) : Tagged, Predicate<Packet<*>?> by cond {
        PLACE("Place", { packet ->
            packet is ServerboundUseItemOnPacket
        }),
        TOWERING("Towering", {
            ModuleScaffold.isTowering
        }),
        SNEAKING("Sneaking", {
            player.isShiftKeyDown
        }),
        NOT_SNEAKING("NotSneaking", {
            !player.isShiftKeyDown
        }),
        ON_GROUND("OnGround", {
            player.onGround()
        }),
        IN_AIR("InAir", {
            !player.onGround()
        })
    }

}
