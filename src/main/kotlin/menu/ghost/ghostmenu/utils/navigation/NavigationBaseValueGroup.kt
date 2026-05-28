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
package menu.ghost.ghostmenu.utils.navigation

import menu.ghost.ghostmenu.config.types.group.ToggleableValueGroup
import menu.ghost.ghostmenu.config.types.list.Tagged
import menu.ghost.ghostmenu.event.EventListener
import menu.ghost.ghostmenu.event.events.AllowAutoJumpEvent
import menu.ghost.ghostmenu.event.events.MovementInputEvent
import menu.ghost.ghostmenu.event.events.SprintEvent
import menu.ghost.ghostmenu.event.handler
import menu.ghost.ghostmenu.features.module.modules.render.ModuleDebug
import menu.ghost.ghostmenu.render.engine.type.Color4b
import menu.ghost.ghostmenu.utils.aiming.data.Rotation
import menu.ghost.ghostmenu.utils.entity.getMovementDirectionOfInput
import menu.ghost.ghostmenu.utils.kotlin.EventPriorityConvention.CRITICAL_MODIFICATION
import menu.ghost.ghostmenu.utils.movement.DirectionalInput
import menu.ghost.ghostmenu.utils.movement.getDegreesRelativeToView
import menu.ghost.ghostmenu.utils.movement.getDirectionalInputForDegrees
import net.minecraft.world.phys.Vec3

/**
 * Base class for navigation-related features that handles common movement functionality
 */
abstract class NavigationBaseValueGroup<T>(
    parent: EventListener? = null,
    name: String,
    enabled: Boolean
) : ToggleableValueGroup(parent, name, enabled) {

    private val autoAction by multiEnumChoice("Auto", AutoAction.entries)

    private inline val autoJump get() = AutoAction.JUMP in autoAction
    private inline val autoSwim get() = AutoAction.SWIM in autoAction
    private inline val autoSprint get() = AutoAction.SPRINT in autoAction

    /**
     * Creates context for navigation
     */
    protected abstract fun createNavigationContext(): T

    /**
     * Calculates the desired position to move towards
     *
     * @return Target position as Vec3d
     */
    protected abstract fun calculateGoalPosition(context: T): Vec3?

    /**
     * Handles additional movement mechanics like swimming and jumping
     *
     * @param event Movement input event to modify
     */
    @Suppress("ComplexCondition")
    protected open fun handleMovementAssist(event: MovementInputEvent, context: T) {
        if ((autoSwim && player.isInWater) || (autoJump && player.horizontalCollision)) {
            event.jump = true
        }
    }

    /**
     * Converts goal position into directional input
     *
     * @param currentInput Current directional input
     * @param goal Target position to move towards
     * @return Calculated directional input
     */
    private fun calculateDirectionalInput(currentInput: DirectionalInput, goal: Vec3): DirectionalInput {
        val degrees = getDegreesRelativeToView(goal.subtract(player.position()), player.yRot)
        return getDirectionalInputForDegrees(currentInput, degrees, deadAngle = 20.0F)
    }

    /**
     * Gets rotation based on movement and target
     *
     * @return Movement rotation
     */
    open fun getMovementRotation(): Rotation {
        val movementYaw = player.getMovementDirectionOfInput()
        val movementPitch = 0.0f

        return Rotation(movementYaw, movementPitch)
    }

    @Suppress("unused")
    private val inputHandler = handler<MovementInputEvent>(
        priority = CRITICAL_MODIFICATION
    ) { event ->
        val context = createNavigationContext()
        val goal = calculateGoalPosition(context) ?: return@handler

        ModuleDebug.debugGeometry(
            this,
            "Goal",
            ModuleDebug.DebuggedPoint(goal, Color4b.BLUE, size = 0.4)
        )

        event.directionalInput = calculateDirectionalInput(event.directionalInput, goal)
        handleMovementAssist(event, context)
    }

    @Suppress("unused")
    private val sprintHandler = handler<SprintEvent>(priority = CRITICAL_MODIFICATION) { event ->
        if (!autoSprint || !event.directionalInput.isMoving) {
            return@handler
        }

        if (event.source == SprintEvent.Source.MOVEMENT_TICK || event.source == SprintEvent.Source.INPUT) {
            event.sprint = true
        }
    }

    @Suppress("unused")
    private val autoJumpHandler = handler<AllowAutoJumpEvent> { event ->
        if (autoJump) {
            event.isAllowed = true
        }
    }

    private enum class AutoAction(override val tag: String) : Tagged {
        JUMP("Jump"),
        SWIM("Swim"),
        SPRINT("Sprint")
    }
}
