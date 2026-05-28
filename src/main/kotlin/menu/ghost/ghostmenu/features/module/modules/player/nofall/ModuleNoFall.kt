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
package menu.ghost.ghostmenu.features.module.modules.player.nofall

import menu.ghost.ghostmenu.config.types.list.Tagged
import menu.ghost.ghostmenu.features.module.ClientModule
import menu.ghost.ghostmenu.features.module.ModuleCategories
import menu.ghost.ghostmenu.features.module.modules.player.nofall.modes.NoFallBlink
import menu.ghost.ghostmenu.features.module.modules.player.nofall.modes.NoFallBlocksMC
import menu.ghost.ghostmenu.features.module.modules.player.nofall.modes.NoFallCancel
import menu.ghost.ghostmenu.features.module.modules.player.nofall.modes.NoFallForceJump
import menu.ghost.ghostmenu.features.module.modules.player.nofall.modes.NoFallGrim2371
import menu.ghost.ghostmenu.features.module.modules.player.nofall.modes.NoFallHypixel
import menu.ghost.ghostmenu.features.module.modules.player.nofall.modes.NoFallHypixelPacket
import menu.ghost.ghostmenu.features.module.modules.player.nofall.modes.NoFallMLG
import menu.ghost.ghostmenu.features.module.modules.player.nofall.modes.NoFallNoGround
import menu.ghost.ghostmenu.features.module.modules.player.nofall.modes.NoFallPacket
import menu.ghost.ghostmenu.features.module.modules.player.nofall.modes.NoFallPacketJump
import menu.ghost.ghostmenu.features.module.modules.player.nofall.modes.NoFallRettungsplatform
import menu.ghost.ghostmenu.features.module.modules.player.nofall.modes.NoFallSpartan524Flag
import menu.ghost.ghostmenu.features.module.modules.player.nofall.modes.NoFallSpoofGround
import menu.ghost.ghostmenu.features.module.modules.player.nofall.modes.NoFallSpoofLanding
import menu.ghost.ghostmenu.features.module.modules.player.nofall.modes.NoFallMount
import menu.ghost.ghostmenu.features.module.modules.player.nofall.modes.NoFallVerus
import menu.ghost.ghostmenu.features.module.modules.player.nofall.modes.NoFallVulcan
import menu.ghost.ghostmenu.features.module.modules.player.nofall.modes.NoFallVulcanTP
import net.minecraft.world.entity.Pose
import net.minecraft.world.item.Items
import java.util.function.BooleanSupplier

/**
 * NoFall module
 *
 * Protects you from taking fall damage.
 */
object ModuleNoFall : ClientModule("NoFall", ModuleCategories.PLAYER) {
    internal val modes = choices(
        "Mode", NoFallSpoofGround, arrayOf(
            NoFallSpoofGround,
            NoFallSpoofLanding,
            NoFallNoGround,
            NoFallPacket,
            NoFallPacketJump,
            NoFallMLG,
            NoFallMount,
            NoFallRettungsplatform,
            NoFallSpartan524Flag,
            NoFallVulcan,
            NoFallVulcanTP,
            NoFallVerus,
            NoFallForceJump,
            NoFallCancel,
            NoFallBlink,
            NoFallHypixelPacket,
            NoFallHypixel,
            NoFallBlocksMC,
            NoFallGrim2371
        )
    ).apply(::tagBy)

    private val notConditions by multiEnumChoice<NotCondition>("Not")

    override val running: Boolean
        get() = when {
            !super.running -> false

            // In creative mode, we don't need to reduce fall damage
            player.isCreative || player.isSpectator -> false

            // Check if we are invulnerable or flying
            player.abilities.invulnerable || player.abilities.flying -> false

            // Test other conditions
            else -> notConditions.none { it.asBoolean }
        }

    @Suppress("unused")
    private enum class NotCondition(
        override val tag: String,
    ) : Tagged, BooleanSupplier {
        /**
         * With Elytra - we don't want to reduce fall damage.
         */
        WHILE_GLIDING("WhileGliding") {
            override fun getAsBoolean() = player.isFallFlying && player.hasPose(Pose.FALL_FLYING)
        },

        /**
         * Check if we are holding a mace
         */
        WITH_MACE("WithMace") {
            override fun getAsBoolean() = player.mainHandItem.item == Items.MACE
        };
    }
}
