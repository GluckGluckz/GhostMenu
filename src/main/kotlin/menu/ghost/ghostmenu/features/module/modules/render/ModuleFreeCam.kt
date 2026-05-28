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
@file:Suppress("detekt:TooManyFunctions")

package menu.ghost.ghostmenu.features.module.modules.render

import com.mojang.blaze3d.platform.InputConstants
import net.ccbluex.fastutil.enumSetOf
import menu.ghost.ghostmenu.config.types.group.ToggleableValueGroup
import menu.ghost.ghostmenu.config.types.list.Tagged
import menu.ghost.ghostmenu.event.Event
import menu.ghost.ghostmenu.event.EventManager
import menu.ghost.ghostmenu.event.events.HealthUpdateEvent
import menu.ghost.ghostmenu.event.events.MouseButtonEvent
import menu.ghost.ghostmenu.event.events.MovementInputEvent
import menu.ghost.ghostmenu.event.events.PacketEvent
import menu.ghost.ghostmenu.event.events.PerspectiveEvent
import menu.ghost.ghostmenu.event.events.PlayerMoveEvent
import menu.ghost.ghostmenu.event.events.PlayerTickEvent
import menu.ghost.ghostmenu.event.events.RotationUpdateEvent
import menu.ghost.ghostmenu.event.events.WorldChangeEvent
import menu.ghost.ghostmenu.event.handler
import menu.ghost.ghostmenu.event.newEventHook
import menu.ghost.ghostmenu.features.module.ClientModule
import menu.ghost.ghostmenu.features.module.ModuleCategories
import menu.ghost.ghostmenu.utils.aiming.RotationManager
import menu.ghost.ghostmenu.utils.aiming.RotationsValueGroup
import menu.ghost.ghostmenu.utils.aiming.data.Rotation
import menu.ghost.ghostmenu.utils.entity.rotation
import menu.ghost.ghostmenu.utils.entity.withStrafe
import menu.ghost.ghostmenu.utils.input.isPressed
import menu.ghost.ghostmenu.utils.kotlin.EventPriorityConvention.FIRST_PRIORITY
import menu.ghost.ghostmenu.utils.kotlin.EventPriorityConvention.OBJECTION_AGAINST_EVERYTHING
import menu.ghost.ghostmenu.utils.kotlin.Priority
import menu.ghost.ghostmenu.utils.math.plus
import menu.ghost.ghostmenu.utils.movement.DirectionalInput
import menu.ghost.ghostmenu.utils.navigation.NavigationBaseValueGroup
import menu.ghost.ghostmenu.utils.raytracing.traceFromPoint
import net.minecraft.client.CameraType
import net.minecraft.client.player.LocalPlayer
import net.minecraft.core.Direction
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.phys.Vec3
import org.lwjgl.glfw.GLFW
import java.util.function.Predicate
import kotlin.math.abs

/**
 * FreeCam module
 *
 * Allows you to move out of your body.
 */
object ModuleFreeCam : ClientModule("FreeCam", ModuleCategories.RENDER, disableOnQuit = true) {

    private val speed by float("Speed", 1f, 0.1f..2f)

    /**
     * Allows to interact from the camera perspective. This is very useful to interact with blocks that
     * are behind the player or walls. Similar functionality to the GhostBlock module.
     */
    private object CameraInteract : ToggleableValueGroup(ModuleFreeCam, "AllowCameraInteract", true) {
        val lookAt by boolean("LookAt", true)
    }

    private class CancelTrigger<E : Event>(val eventType: Class<E>, val predicate: Predicate<E>)
    private inline fun <reified E : Event> cancelTrigger(predicate: Predicate<E>) =
        CancelTrigger(E::class.java, predicate)

    /**
     * This is useful for cancelling FreeCam on certain events.
     * For example, when the player takes damage.
     */
    private enum class CancelOn(
        override val tag: String,
        private val trigger: CancelTrigger<out Event>,
    ) : Tagged {
        DAMAGE("Damage", cancelTrigger<HealthUpdateEvent> { event ->
            event.health < event.previousHealth
        }),
        TELEPORT("Teleport", cancelTrigger<PacketEvent> { event ->
            // ClientboundPlayerPositionPacket not trigger PlayerMoveEvent
            event.packet is ClientboundPlayerPositionPacket
        }),
        MOVE("Move", cancelTrigger<PlayerMoveEvent> { event ->
            // Don't check movement.y because it's gravity / falling motion
            abs(event.movement.x) > 0 || abs(event.movement.z) > 0
        }),
        LIQUID("Liquid", cancelTrigger<PlayerTickEvent> {
            player.isInLiquid
        });

        init {
            EventManager.registerEventHook(
                this.trigger.eventType,
                @Suppress("UNCHECKED_CAST")
                newEventHook { event ->
                    if (this in cancelOn && (this.trigger.predicate as Predicate<Event>).test(event)) {
                        ModuleFreeCam.enabled = false
                    }
                }
            )
        }
    }

    private val cancelOn by multiEnumChoice("CancelOn", enumSetOf<CancelOn>())

    /**
     * Navigation configuration for the FreeCam module
     */
    private object Navigation : NavigationBaseValueGroup<Unit>(ModuleFreeCam, "Navigation", false) {

        private val controlKey by key("Key", InputConstants.KEY_LCONTROL)

        val shouldBeGoing
            get() = running && controlKey != InputConstants.UNKNOWN && controlKey.isPressed

        /**
         * Creates context for navigation
         */
        override fun createNavigationContext() {
            // Nothing to do
        }

        /**
         * Calculates the desired position to move towards
         *
         * @return Target position as [Vec3]
         */
        override fun calculateGoalPosition(context: Unit): Vec3? {
            return if (shouldBeGoing) {
                getCameraLookingAt()
            } else {
                null
            }
        }

    }

    private val midClickCameraTeleport by boolean("MidClickCameraTeleport", false)

    private val keepSneaking by boolean("KeepSneaking", false)

    private val rotations = tree(RotationsValueGroup(this))

    init {
        tree(CameraInteract)
        tree(Navigation)
    }

    private object PositionState {
        var available: Boolean = false
            set(value) {
                if (value) {
                    pos = player.eyePosition
                    lastPos = pos
                } else {
                    pos = Vec3.ZERO
                    lastPos = Vec3.ZERO
                }
                field = value
            }

        var pos: Vec3 = Vec3.ZERO
            private set
        private var lastPos: Vec3 = Vec3.ZERO

        fun set(target: Vec3) {
            lastPos = pos
            pos = target
        }

        fun update(velocity: Vec3) = set(pos + velocity)

        fun interpolate(partialTicks: Float) = lastPos.lerp(pos, partialTicks.toDouble())
    }

    override fun onEnabled() {
        PositionState.available = true
        super.onEnabled()
    }

    override fun onDisabled() {
        PositionState.available = false

        // Reset player rotation
        val rotation = RotationManager.currentRotation ?: RotationManager.serverRotation
        player.yRot = rotation.yaw
        player.xRot = rotation.pitch
        super.onDisabled()
    }

    @Suppress("unused")
    private val mouseHandler = handler<MouseButtonEvent> { event ->
        if (midClickCameraTeleport &&
            event.action == GLFW.GLFW_PRESS && event.button == GLFW.GLFW_MOUSE_BUTTON_MIDDLE) {
            val target = getCameraLookingAt() ?: return@handler

            // interpolate to prevent tp into block
            PositionState.set(PositionState.pos.lerp(target, 0.9))
        }
    }

    @Suppress("unused")
    private val inputHandler = handler<MovementInputEvent>(priority = FIRST_PRIORITY) { event ->
        val speed = this.speed.toDouble()
        val yAxisMovement = when {
            event.jump -> 1.0f
            event.sneak -> -1.0f
            else -> 0.0f
        }

        ModuleDebug.debugParameter(this, "DirectionalInput", event.directionalInput)
        val velocity = Vec3.ZERO
            .withStrafe(speed, input = event.directionalInput)
            .with(Direction.Axis.Y, yAxisMovement * speed)
        ModuleDebug.debugParameter(this, "Velocity", velocity)
        PositionState.update(velocity)

        event.directionalInput = DirectionalInput.NONE
        event.jump = false
        event.sneak = false
    }

    @Suppress("unused")
    private val forceSneakHandler = handler<MovementInputEvent>(priority = OBJECTION_AGAINST_EVERYTHING) { event ->
        if (keepSneaking) {
            event.sneak = true
        }
    }

    @Suppress("unused")
    private val perspectiveHandler = handler<PerspectiveEvent> { event ->
        event.perspective = CameraType.FIRST_PERSON
    }

    @Suppress("unused")
    private val rotationHandler = handler<RotationUpdateEvent> {
        val lookAt = if (Navigation.shouldBeGoing) {
            // Look at target position
            Navigation.getMovementRotation()
        } else if (CameraInteract.running && CameraInteract.lookAt) {
            // Aim at crosshair target
            val crosshairTarget = mc.hitResult ?: return@handler
            Rotation.lookingAt(crosshairTarget.location, player.eyePosition)
        } else {
            return@handler
        }

        RotationManager.setRotationTarget(rotations.toRotationTarget(lookAt),
            Priority.NOT_IMPORTANT, ModuleFreeCam)
    }

    @Suppress("unused")
    private val alwaysCancelOnHandler = handler<WorldChangeEvent> {
        // If not, will get stuck when world change
        enabled = false
    }

    fun applyCameraPosition(entity: Entity?, partialTicks: Float) {
        if (!running || entity != player || !PositionState.available) {
            return
        }

        val camera = mc.gameRenderer.mainCamera

        return camera.setPosition(PositionState.interpolate(partialTicks))
    }

    fun renderPlayerFromAllPerspectives(entity: LivingEntity): Boolean {
        if (!running || entity != player) {
            return entity.isSleeping
        }

        return entity.isSleeping || !mc.gameRenderer.mainCamera.isDetached
    }

    /**
     * Modify the raycast position
     */
    fun modifyRaycast(original: Vec3, entity: Entity, tickDelta: Float): Vec3 {
        if (!running || entity !is LocalPlayer || !CameraInteract.running || !PositionState.available) {
            return original
        }

        return PositionState.interpolate(tickDelta)
    }

    fun shouldDisableCameraInteract() = running && !CameraInteract.running

    private fun getCameraLookingAt(): Vec3? {
        if (!PositionState.available) return null

        val cameraPosition = PositionState.interpolate(1f)
        val target = traceFromPoint(
            range = 200.0,
            start = cameraPosition,
            direction = mc.cameraEntity?.rotation?.directionVector ?: return null
        )

        return target.location
    }

}
