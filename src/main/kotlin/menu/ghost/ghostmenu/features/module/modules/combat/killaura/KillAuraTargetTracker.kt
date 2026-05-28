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
package menu.ghost.ghostmenu.features.module.modules.combat.killaura

import menu.ghost.ghostmenu.features.module.modules.combat.ModuleAutoWeapon
import menu.ghost.ghostmenu.utils.client.isOlderThanOrEqual1_8
import menu.ghost.ghostmenu.utils.client.player
import menu.ghost.ghostmenu.utils.combat.TargetTracker
import menu.ghost.ghostmenu.utils.entity.wouldBlockHit
import menu.ghost.ghostmenu.utils.item.isAxe
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player

object KillAuraTargetTracker : TargetTracker() {

    /**
     * Allows to ignore when the target is holding a shield,
     * which would normally block attacks.
     */
    private val ignoreShield by boolean("IgnoreShield", true)

    override fun validate(entity: LivingEntity): Boolean {
        return super.validate(entity) && validateShield(entity)
    }

    /**
     * Check if the entity is holding a shield and if the shield would block the attack.
     */
    private fun validateShield(entity: LivingEntity): Boolean {
        if (ignoreShield || entity !is Player || isOlderThanOrEqual1_8) {
            return true
        }

        if (player.mainHandItem.isAxe || ModuleAutoWeapon.willShieldBreak) {
            return true
        }

        return !entity.wouldBlockHit
    }

}
