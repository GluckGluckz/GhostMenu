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

package menu.ghost.ghostmenu.features.module.modules.movement.fly.modes.fireball.techniques

import menu.ghost.ghostmenu.config.types.group.Mode
import menu.ghost.ghostmenu.config.types.group.ModeValueGroup
import menu.ghost.ghostmenu.config.types.group.ToggleableValueGroup
import menu.ghost.ghostmenu.event.events.MovementInputEvent
import menu.ghost.ghostmenu.event.events.RotationUpdateEvent
import menu.ghost.ghostmenu.event.handler
import menu.ghost.ghostmenu.event.tickHandler
import menu.ghost.ghostmenu.event.tickUntil
import menu.ghost.ghostmenu.event.waitTicks
import menu.ghost.ghostmenu.features.module.modules.movement.fly.ModuleFly
import menu.ghost.ghostmenu.features.module.modules.movement.fly.modes.fireball.FlyFireball
import menu.ghost.ghostmenu.utils.aiming.RotationManager
import menu.ghost.ghostmenu.utils.aiming.RotationsValueGroup
import menu.ghost.ghostmenu.utils.aiming.data.Rotation
import menu.ghost.ghostmenu.utils.kotlin.Priority
import menu.ghost.ghostmenu.utils.movement.DirectionalInput
import net.minecraft.util.Mth

object FlyFireballLegitTechnique : Mode("Legit") {

    override val parent: ModeValueGroup<Mode>
        get() = FlyFireball.technique

    private object Jump : ToggleableValueGroup(this, "Jump", true) {
        val delay by int("Delay", 3, 0..20, "ticks")
    }

    private val sprint by boolean("Sprint", true)

    // Stop moving when module is active to avoid falling off, for example a bridge.
    private val stopMove by boolean("StopMove", true)

    private var canMove = true

    private object Rotations : RotationsValueGroup(this) {
        val pitch by float("Pitch", 90f, 0f..90f)
        val backwards by boolean("Backwards", true)
    }

    init {
        tree(Jump)
        tree(Rotations)
    }

    @Suppress("unused")
    private val rotationUpdateHandler = handler<RotationUpdateEvent> {
        RotationManager.setRotationTarget(
            Rotation(if (Rotations.backwards) this.invertYaw(player.yRot) else player.yRot, Rotations.pitch),
            valueGroup = Rotations,
            priority = Priority.IMPORTANT_FOR_PLAYER_LIFE,
            provider = ModuleFly
        )
    }

    private var shouldJump = false

    @Suppress("unused")
    private val movementInputHandler = handler<MovementInputEvent> { event ->
        if (stopMove && !canMove) {
            event.directionalInput = DirectionalInput.BACKWARDS // Cancel out movement.
        }

        if (shouldJump) {
            event.jump = true
            shouldJump = false
        }
    }

    @Suppress("unused")
    private val repeatable = tickHandler {
        if (FlyFireball.wasTriggered) {
            canMove = !stopMove

            if (Jump.enabled) {
                if (player.onGround()) {
                    shouldJump = true
                    tickUntil { !shouldJump }
                }
                waitTicks(Jump.delay)
            }

            FlyFireball.throwFireball()

            if (sprint) {
                player.isSprinting = true
            }

            ModuleFly.enabled = false // Disable after the fireball was thrown
            canMove = true
            FlyFireball.wasTriggered = false
        }
    }

    /**
     * Inverts yaw (-180 to 180)
     */
    private fun invertYaw(yaw: Float): Float {
        return Mth.wrapDegrees(yaw + 180)
    }

}
