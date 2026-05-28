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
package menu.ghost.ghostmenu.utils.aiming

import menu.ghost.ghostmenu.event.EventListener
import menu.ghost.ghostmenu.event.EventManager
import menu.ghost.ghostmenu.event.events.GameTickEvent
import menu.ghost.ghostmenu.event.events.MouseRotationEvent
import menu.ghost.ghostmenu.event.events.PacketEvent
import menu.ghost.ghostmenu.event.events.PlayerVelocityStrafe
import menu.ghost.ghostmenu.event.events.RotationUpdateEvent
import menu.ghost.ghostmenu.event.events.WorldRenderEvent
import menu.ghost.ghostmenu.event.handler
import menu.ghost.ghostmenu.features.blink.BlinkManager
import menu.ghost.ghostmenu.features.module.ClientModule
import menu.ghost.ghostmenu.features.module.modules.combat.backtrack.ModuleBacktrack
import menu.ghost.ghostmenu.features.module.modules.movement.ModuleFreeze
import menu.ghost.ghostmenu.utils.aiming.data.Rotation
import menu.ghost.ghostmenu.utils.aiming.features.MovementCorrection
import menu.ghost.ghostmenu.utils.aiming.utils.setRotation
import menu.ghost.ghostmenu.utils.aiming.utils.withFixedYaw
import menu.ghost.ghostmenu.utils.client.RestrictedSingleUseAction
import menu.ghost.ghostmenu.utils.client.Timer
import menu.ghost.ghostmenu.utils.client.inGame
import menu.ghost.ghostmenu.utils.client.mc
import menu.ghost.ghostmenu.utils.client.player
import menu.ghost.ghostmenu.utils.combat.CombatManager
import menu.ghost.ghostmenu.utils.entity.lastRotation
import menu.ghost.ghostmenu.utils.entity.rotation
import menu.ghost.ghostmenu.utils.inventory.InventoryManager
import menu.ghost.ghostmenu.utils.kotlin.EventPriorityConvention
import menu.ghost.ghostmenu.utils.kotlin.EventPriorityConvention.FIRST_PRIORITY
import menu.ghost.ghostmenu.utils.kotlin.EventPriorityConvention.MODEL_STATE
import menu.ghost.ghostmenu.utils.kotlin.Priority
import menu.ghost.ghostmenu.utils.client.RequestHandler
import net.minecraft.client.gui.screens.inventory.ContainerScreen
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket
import net.minecraft.network.protocol.game.ServerboundUseItemPacket
import net.minecraft.world.entity.Entity

/**
 * A rotation manager
 */
object RotationManager : EventListener {

    /**
     * Our final target rotation. This rotation is only used to define our current rotation.
     */
    private val rotationTarget
        get() = rotationTargetHandler.getActiveRequestValue()
    private val rotationTargetHandler = RequestHandler<RotationTarget>()

    val activeRotationTarget: RotationTarget?
        get() = rotationTarget ?: previousRotationTarget
    internal var previousRotationTarget: RotationTarget? = null
        private set

    /**
     * The rotation we want to aim at. This DOES NOT mean that the server already received this rotation.
     */
    var currentRotation: Rotation? = null
        set(value) {
            previousRotation = if (value == null) {
                null
            } else {
                field ?: mc.player?.rotation ?: Rotation.ZERO
            }

            field = value
        }

    // Used for rotation interpolation
    var playerRotation: Rotation? = null
    var previousRotation: Rotation? = null

    private val fakeLagging
        get() = BlinkManager.isLagging || ModuleBacktrack.isLagging()

    private val freezing
        get() = ModuleFreeze.running

    val serverRotation: Rotation
        get() = if (fakeLagging || freezing) theoreticalServerRotation else actualServerRotation

    /**
     * The rotation that was already sent to the server and is currently active.
     * The value is not being written by the packets, but we gather the Rotation from the last yaw and pitch variables
     * from our player instance handled by the sendMovementPackets() function.
     */
    var actualServerRotation = Rotation.ZERO
        private set

    private var theoreticalServerRotation = Rotation.ZERO

    @Suppress("LongParameterList")
    fun setRotationTarget(
        rotation: Rotation,
        considerInventory: Boolean = true,
        valueGroup: RotationsValueGroup,
        priority: Priority,
        provider: ClientModule,
        whenReached: RestrictedSingleUseAction? = null
    ) {
        setRotationTarget(valueGroup.toRotationTarget(
            rotation, considerInventory = considerInventory, whenReached = whenReached
        ), priority, provider)
    }

    fun setRotationTarget(plan: RotationTarget, priority: Priority, provider: ClientModule) {
        if (!allowedToUpdate()) {
            return
        }

        rotationTargetHandler.request(
            RequestHandler.Request(
                if (plan.movementCorrection == MovementCorrection.CHANGE_LOOK) 1 else plan.ticksUntilReset,
                priority.priority,
                provider,
                plan
            )
        )
    }

    /**
     * Checks if the rotation is allowed to be updated
     */
    fun isRotatingAllowed(rotationTarget: RotationTarget): Boolean {
        if (!allowedToUpdate()) {
            return false
        }

        if (rotationTarget.considerInventory) {
            if (InventoryManager.isInventoryOpen || mc.screen is ContainerScreen) {
                return false
            }
        }

        return true
    }

    /**
     * Update current rotation to a new rotation step
     */
    @Suppress("CognitiveComplexMethod", "NestedBlockDepth")
    fun update() {
        val playerRotation = player.rotation.also { this.playerRotation = it }
        val activeRotationTarget = this.activeRotationTarget ?: return
        val rotationTarget = this.rotationTarget

        // Prevents any rotation changes when inventory is opened
        if (isRotatingAllowed(activeRotationTarget)) {
            val fromRotation = currentRotation ?: playerRotation
            val rotation = activeRotationTarget.towards(fromRotation, rotationTarget == null)
                // After generating the next rotation, we need to normalize it
                .normalize()

            val diff = rotation.angleTo(playerRotation)

            if (rotationTarget == null && (activeRotationTarget.movementCorrection == MovementCorrection.CHANGE_LOOK
                    || activeRotationTarget.processors.isEmpty()
                    || diff <= activeRotationTarget.resetThreshold)) {
                currentRotation?.let { currentRotation ->
                    player.yRot = player.withFixedYaw(currentRotation)
                    player.yBob = player.yRot
                    player.yBobO = player.yRot
                }

                currentRotation = null
                previousRotationTarget = null
            } else {
                currentRotation = rotation
                previousRotationTarget = activeRotationTarget

                rotationTarget?.whenReached?.invoke()
            }
        }

        // Update reset ticks
        rotationTargetHandler.tick()
    }

    @Suppress("unused")
    private val renderHandler = handler<WorldRenderEvent> { event ->
        val activeRotationTarget = this.activeRotationTarget ?: return@handler

        val matrixStack = event.matrixStack
        val partialTicks = event.partialTicks

        if (isRotatingAllowed(activeRotationTarget)
            && activeRotationTarget.movementCorrection == MovementCorrection.CHANGE_LOOK) {
            val playerRotation = playerRotation ?: return@handler
            val currentRotation = currentRotation ?: return@handler
            val timerSpeed = Timer.timerSpeed

            val interpolated = playerRotation.interpolateTo(currentRotation, timerSpeed * partialTicks)
            player.setRotation(interpolated)
        }
    }

    @Suppress("unused", "MagicNumber")
    private val mouseMovement = handler<MouseRotationEvent> { event ->
        val activeRotationTarget = this.activeRotationTarget ?: return@handler
        if (!isRotatingAllowed(activeRotationTarget) ||
            activeRotationTarget.movementCorrection != MovementCorrection.CHANGE_LOOK) {
            return@handler
        }

        val f = event.cursorDeltaY.toFloat() * 0.15f
        val g = event.cursorDeltaX.toFloat() * 0.15f

        fun adjustRotation(rotation: Rotation): Rotation =
            Rotation(yaw = rotation.yaw + g, pitch = (rotation.pitch + f).coerceIn(-90f, 90f))

        playerRotation?.let { rotation ->
            playerRotation = adjustRotation(rotation)
        }

        currentRotation?.let { rotation ->
            currentRotation = adjustRotation(rotation)
        }
    }

    /**
     * Checks if it should update the server-side rotations
     */
    private fun allowedToUpdate() = !CombatManager.shouldPauseRotation

    fun rotationMatchesPreviousRotation(): Boolean {
        val player = mc.player ?: return false

        currentRotation?.let {
            return it == previousRotation
        }

        return player.rotation == player.lastRotation
    }

    @Suppress("unused")
    private val velocityHandler = handler<PlayerVelocityStrafe>(priority = MODEL_STATE) { event ->
        if (activeRotationTarget?.movementCorrection != MovementCorrection.OFF) {
            val rotation = currentRotation ?: return@handler

            event.velocity = Entity.getInputVector(
                event.movementInput,
                event.speed,
                rotation.yaw
            )
        }
    }

    @Suppress("unused")
    private val gameTickHandler = handler<GameTickEvent>(
        priority = FIRST_PRIORITY
    ) { event ->
        EventManager.callEvent(RotationUpdateEvent)
        update()
    }

    /**
     * Track rotation changes
     *
     * We cannot only rely on player.lastYaw and player.lastPitch because
     * sometimes we update the rotation off chain (e.g. on interactItem)
     * and the player.lastYaw and player.lastPitch are not updated.
     */
    @Suppress("unused")
    val packetHandler = handler<PacketEvent>(
        priority = EventPriorityConvention.READ_FINAL_STATE
    ) { event ->
        val rotation = when (val packet = event.packet) {
            is ServerboundMovePlayerPacket -> {
                // If we are not changing the look, we don't need to update the rotation
                if (!packet.hasRot) {
                    return@handler
                }

                // We trust that we have sent a normalized rotation, if not, ... why?
                Rotation(packet.yRot, packet.xRot, isNormalized = true)
            }
            is ClientboundPlayerPositionPacket -> Rotation(packet.change.yRot, packet.change.xRot, isNormalized = true)
            is ServerboundUseItemPacket -> Rotation(packet.yRot, packet.xRot, isNormalized = true)
            else -> return@handler
        }

        // This normally applies to Modules like Blink, BadWifi, etc.
        if (!event.isCancelled) {
            actualServerRotation = rotation
        }
        theoreticalServerRotation = rotation
    }

    override val running: Boolean
        get() = inGame

}
