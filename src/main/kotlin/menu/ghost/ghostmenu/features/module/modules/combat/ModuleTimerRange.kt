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
package menu.ghost.ghostmenu.features.module.modules.combat

import menu.ghost.ghostmenu.event.events.PacketEvent
import menu.ghost.ghostmenu.event.handler
import menu.ghost.ghostmenu.event.tickHandler
import menu.ghost.ghostmenu.features.module.ClientModule
import menu.ghost.ghostmenu.features.module.ModuleCategories
import menu.ghost.ghostmenu.features.module.modules.combat.killaura.ModuleKillAura
import menu.ghost.ghostmenu.utils.client.Timer
import menu.ghost.ghostmenu.utils.client.Timer.timerSpeed
import menu.ghost.ghostmenu.utils.combat.findEnemy
import menu.ghost.ghostmenu.utils.kotlin.Priority
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket
import kotlin.random.Random

/**
 * TimerRange module
 *
 * Automatically speeds up when you are near an enemy.
 */

object ModuleTimerRange : ClientModule("TimerRange", ModuleCategories.COMBAT) {

    private val chance by int("Chance", 100, 0..100, "%")
    private val timerBalanceLimit by float("TimerBalanceLimit", 20f, 0f..50f)
    private val normalSpeed by float("NormalSpeed", 0.9F, 0.1F..10F)
    private val inRangeSpeed by float("InRangeSpeed", 0.95F, 0.1F..10F)
    private val balanceLimitSpeed by float("BalanceLimitSpeed", 0.99F, 0.1F..1F)
    private val boostSpeed by float("BoostTimer", 2F, 0.1F..10F).apply { tagBy(this) }
    private val balanceRecoveryIncrement by float("BalanceRecoveryIncrement", 1f, 1f..10f)
    private val distanceToSpeedUp by float("DistanceToSpeedUp", 3.5f, 0f..10f)
    private val distanceToPause by float("DistanceToPause", 3f, 0f..10f)
    private val distanceToStartWorking by float("DistanceToStartWorking", 100f, 0f..500f)
    private val pauseOnFlag by boolean("PauseOnFlag", true)
    private val onlyOnGround by boolean("OnlyOnGround", false)

    private val requiresKillAura by boolean("RequiresKillAura", true)

    private var reachedTheLimit = false
    private var balanceTimer = 0f

    override fun onEnabled() {
        balanceTimer = timerBalanceLimit
        super.onEnabled()
    }

    val repeatable = tickHandler {
        if (onlyOnGround && !player.onGround()) return@tickHandler
        if (requiresKillAura && (!ModuleKillAura.running || ModuleKillAura.targetTracker.target == null)) {
            return@tickHandler
        }

        val newTimerSpeed = updateTimerSpeed()

        if (newTimerSpeed != null) {
            Timer.requestTimerSpeed(newTimerSpeed, Priority.IMPORTANT_FOR_USAGE_1, this@ModuleTimerRange)
        }

        val balanceChange = timerSpeed / balanceRecoveryIncrement - 1
        if ((balanceTimer > 0 || balanceChange > 0) && (balanceTimer < timerBalanceLimit * 2 || balanceChange < 0)) {
            balanceTimer += balanceChange
        }

        if (balanceTimer <= timerBalanceLimit) {
            Timer.requestTimerSpeed(balanceLimitSpeed, Priority.IMPORTANT_FOR_USAGE_1, this@ModuleTimerRange)
        }

        if (balanceTimer <= 0) {
            reachedTheLimit = false
        }
    }

    private fun updateTimerSpeed(): Float? {
        if (world.findEnemy(0f, distanceToPause) != null) {
            return 1.0f
        }

        if (world.findEnemy(0f, distanceToStartWorking) == null
            || chance != 100 && Random.nextInt(100) > chance)
        {
            return null
        }

        if (world.findEnemy(0f, distanceToSpeedUp) == null) {
            return normalSpeed
        }

        return if (balanceTimer < timerBalanceLimit * 2 && !reachedTheLimit) {
            boostSpeed
        } else {
            reachedTheLimit = true

            inRangeSpeed
        }
    }

    val packetHandler = handler<PacketEvent> {
        if (it.packet is ClientboundPlayerPositionPacket && pauseOnFlag) {
            balanceTimer = timerBalanceLimit * 2
        }
        // Stops speeding up when you get flagged
    }

}
