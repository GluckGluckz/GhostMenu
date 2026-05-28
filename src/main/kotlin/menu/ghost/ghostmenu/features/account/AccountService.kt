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

package menu.ghost.ghostmenu.features.account

import net.ccbluex.liquidbounce.authlib.account.AlteningAccount
import net.ccbluex.liquidbounce.authlib.account.CrackedAccount
import net.ccbluex.liquidbounce.authlib.account.MicrosoftAccount
import net.ccbluex.liquidbounce.authlib.account.MinecraftAccount
import net.ccbluex.liquidbounce.authlib.account.SessionAccount
import menu.ghost.ghostmenu.config.types.list.Tagged

enum class AccountService(override val tag: String, val canJoinOnline: Boolean) : Tagged {
    MICROSOFT("Microsoft", true),
    SESSION("Session", true),
    THEALTENING("TheAltening", true),
    CRACKED("Cracked", false);

    companion object {
        fun getService(account: MinecraftAccount) = when (account) {
            is MicrosoftAccount -> MICROSOFT
            is SessionAccount -> SESSION
            is AlteningAccount -> THEALTENING
            is CrackedAccount -> CRACKED
            else -> throw IllegalArgumentException("Unknown account type: ${account::class.java.name}")
        }
    }

}
