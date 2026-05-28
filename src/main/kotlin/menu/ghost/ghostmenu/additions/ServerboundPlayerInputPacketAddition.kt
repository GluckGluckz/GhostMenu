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

@file:Suppress("FunctionName", "PropertyName", "NOTHING_TO_INLINE", "CAST_NEVER_SUCCEEDS")

package menu.ghost.ghostmenu.additions

import net.minecraft.network.protocol.game.ServerboundPlayerInputPacket
import net.minecraft.world.entity.player.Input

interface ServerboundPlayerInputPacketAddition {
    var `ghostMenu$forceSneak`: Boolean

    fun `ghostMenu$getRawInput`(): Input
}

/**
 * Changes the return value of record component [ServerboundPlayerInputPacket.input].
 */
inline var ServerboundPlayerInputPacket.forceSneak: Boolean
    get() = (this as ServerboundPlayerInputPacketAddition).`ghostMenu$forceSneak`
    set(value) {
        (this as ServerboundPlayerInputPacketAddition).`ghostMenu$forceSneak` = value
    }

inline val ServerboundPlayerInputPacket.rawInput: Input
    get() = (this as ServerboundPlayerInputPacketAddition).`ghostMenu$getRawInput`()
