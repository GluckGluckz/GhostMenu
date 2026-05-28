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

package menu.ghost.ghostmenu.features.module.modules.movement.noslow.modes.blocking

import menu.ghost.ghostmenu.config.types.group.Mode
import menu.ghost.ghostmenu.config.types.group.ModeValueGroup
import menu.ghost.ghostmenu.event.events.BlinkPacketEvent
import menu.ghost.ghostmenu.event.events.TransferOrigin
import menu.ghost.ghostmenu.event.handler
import menu.ghost.ghostmenu.features.blink.BlinkManager
import menu.ghost.ghostmenu.features.module.modules.movement.noslow.modes.blocking.NoSlowBlock.modes
import menu.ghost.ghostmenu.utils.entity.isBlockAction
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket

internal object NoSlowBlockingBlink : Mode("Blink") {

    override val parent: ModeValueGroup<Mode>
        get() = modes

    @Suppress("unused")
    private val fakeLagHandler = handler<BlinkPacketEvent> { event ->
        if (event.origin != TransferOrigin.OUTGOING || !player.isBlockAction) {
            return@handler
        }

        event.action = if (event.packet is ServerboundMovePlayerPacket) {
             BlinkManager.Action.QUEUE
        } else if (event.action == BlinkManager.Action.FLUSH) {
            BlinkManager.Action.PASS
        } else {
            return@handler
        }
    }

}
