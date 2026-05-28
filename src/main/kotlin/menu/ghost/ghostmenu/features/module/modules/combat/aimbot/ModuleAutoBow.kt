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
package menu.ghost.ghostmenu.features.module.modules.combat.aimbot

import menu.ghost.ghostmenu.features.module.ClientModule
import menu.ghost.ghostmenu.features.module.ModuleCategories
import menu.ghost.ghostmenu.features.module.modules.combat.aimbot.autobow.AutoBowAimbotFeature
import menu.ghost.ghostmenu.features.module.modules.combat.aimbot.autobow.AutoBowAutoShootFeature
import menu.ghost.ghostmenu.features.module.modules.combat.aimbot.autobow.AutoBowFastChargeFeature
import menu.ghost.ghostmenu.utils.client.Chronometer
import net.minecraft.world.item.BowItem
import java.util.Random

/**
 * AutoBow module
 *
 * Automatically shoots with your bow when it's fully charged
 *  + and make it possible to shoot faster
 */
object ModuleAutoBow : ClientModule("AutoBow", ModuleCategories.COMBAT, aliases = listOf("BowAssist", "BowAimbot")) {
    val random = Random()

    /**
     * Keeps track of the last bow shot that has taken place
     */
    val lastShotTimer = Chronometer()

    @JvmStatic
    fun onStopUsingItem() {
        if (player.useItem.item is BowItem) {
            lastShotTimer.reset()
        }
    }

    override fun onDisabled() {
        AutoBowAimbotFeature.targetTracker.reset()
    }

    init {
        tree(AutoBowAutoShootFeature)
        tree(AutoBowAimbotFeature)
        tree(AutoBowFastChargeFeature)
    }
}
