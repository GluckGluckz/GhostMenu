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
package menu.ghost.ghostmenu.features.module.modules.world

import menu.ghost.ghostmenu.config.types.group.ToggleableValueGroup
import menu.ghost.ghostmenu.event.events.GameTickEvent
import menu.ghost.ghostmenu.event.events.RotationUpdateEvent
import menu.ghost.ghostmenu.event.events.WorldChangeEvent
import menu.ghost.ghostmenu.event.handler
import menu.ghost.ghostmenu.features.module.ClientModule
import menu.ghost.ghostmenu.features.module.ModuleCategories
import menu.ghost.ghostmenu.utils.aiming.RotationManager
import menu.ghost.ghostmenu.utils.aiming.RotationsValueGroup
import menu.ghost.ghostmenu.utils.block.doPlacement
import menu.ghost.ghostmenu.utils.block.liquid.TimedPickupTracker
import menu.ghost.ghostmenu.utils.block.liquid.planPlacementAtPos
import menu.ghost.ghostmenu.utils.block.targetfinding.PlacementPlan
import menu.ghost.ghostmenu.utils.client.Chronometer
import menu.ghost.ghostmenu.utils.client.SilentHotbar
import menu.ghost.ghostmenu.utils.combat.CombatManager
import menu.ghost.ghostmenu.utils.entity.PlayerSimulationCache
import menu.ghost.ghostmenu.utils.inventory.Slots
import menu.ghost.ghostmenu.utils.inventory.findClosestSlot
import menu.ghost.ghostmenu.utils.kotlin.Priority
import menu.ghost.ghostmenu.utils.math.toBlockPos
import menu.ghost.ghostmenu.utils.raytracing.traceFromPlayer
import menu.ghost.ghostmenu.utils.world.waterEvaporates
import net.minecraft.core.BlockPos
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.item.Items

/**
 * Module Extinguish
 *
 * Automatically extinguishes yourself when you're burning.
 */
object ModuleExtinguish: ClientModule("Extinguish", ModuleCategories.WORLD) {

    private val cooldown by float("Cooldown", 1.0F, 0.0F..20.0F, "s")
    private val notDuringCombat by boolean("NotDuringCombat", true)

    private object Pickup : ToggleableValueGroup(ModuleExtinguish, "Pickup", true) {
        val pickupSpan by floatRange("PickupSpan", 0.1F..10.0F, 0.0F..20.0F, "s")
    }

    init {
        tree(Pickup)
    }

    private var currentTarget: PlacementPlan? = null

    private val rotations = tree(RotationsValueGroup(this))

    private val cooldownTimer = Chronometer()
    private val pickupTracker = TimedPickupTracker(capacity = 1)

    override fun onEnabled() {
        currentTarget = null
        pickupTracker.clear()
    }

    override fun onDisabled() {
        SilentHotbar.resetSlot(this)
    }

    @Suppress("unused")
    private val rotationUpdateHandler = handler<RotationUpdateEvent> {
        // we can't place water in the nether
        if (world.waterEvaporates) {
            return@handler
        }

        this.currentTarget = null

        val target = findAction() ?: return@handler

        this.currentTarget = target

        RotationManager.setRotationTarget(
            target.placementTarget.rotation,
            valueGroup = rotations,
            priority = Priority.IMPORTANT_FOR_PLAYER_LIFE,
            provider = ModuleExtinguish
        )
    }

    @Suppress("unused")
    private val worldChangeHandler = handler<WorldChangeEvent> {
        currentTarget = null
    }

    private fun findAction(): PlacementPlan? {
        val pickupSpanStart = (Pickup.pickupSpan.start * 1000.0F).toLong()
        val pickupSpanEnd = (Pickup.pickupSpan.endInclusive * 1000.0F).toLong()

        pickupTracker.prune(pickupSpanEnd) { true }

        if (player.hasEffect(MobEffects.FIRE_RESISTANCE) || (notDuringCombat && CombatManager.isInCombat)) {
            return null
        }

        val pickupPos = pickupTracker.firstEligible(pickupSpanStart)

        if (pickupPos != null && Pickup.enabled) {
            planPickup(pickupPos)?.let {
                return it
            }
        }

        if (!player.isOnFire || !cooldownTimer.hasElapsed()) {
            return null
        }

        return planExtinguishing()
    }

    @Suppress("unused")
    private val tickHandler = handler<GameTickEvent> {
        val target = currentTarget ?: return@handler

        val rayTraceResult = traceFromPlayer()

        if (!target.doesCorrespondTo(rayTraceResult)) {
            return@handler
        }

        SilentHotbar.selectSlotSilently(this, target.hotbarItemSlot, 1)

        val successFunction = {
            cooldownTimer.waitForAtLeast((cooldown * 1000.0F).toLong())
            pickupTracker.record(target.placementTarget.placedBlock)

            true
        }

        doPlacement(rayTraceResult, hand = target.hotbarItemSlot.useHand,
            onItemUseSuccess = successFunction, onPlacementSuccess = successFunction)
    }

    private fun planExtinguishing(): PlacementPlan? {
        val waterBucketSlot = Slots.OffhandWithHotbar.findClosestSlot(Items.WATER_BUCKET) ?: return null

        val simulation = PlayerSimulationCache.getSimulationForLocalPlayer()

        val frameOnGround = simulation.simulateBetween(0..20).firstOrNull {
            it.onGround
        } ?: return null

        val playerPos = frameOnGround.pos.toBlockPos()
        return planPlacementAtPos(playerPos, waterBucketSlot, frameOnGround.pos)
    }

    private fun planPickup(blockPos: BlockPos): PlacementPlan? {
        val bucket = Slots.OffhandWithHotbar.findClosestSlot(Items.BUCKET) ?: return null
        return planPlacementAtPos(blockPos, bucket)
    }

}
