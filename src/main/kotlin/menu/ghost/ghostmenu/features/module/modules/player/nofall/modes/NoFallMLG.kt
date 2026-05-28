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
package menu.ghost.ghostmenu.features.module.modules.player.nofall.modes

import menu.ghost.ghostmenu.config.types.group.ToggleableValueGroup
import menu.ghost.ghostmenu.event.events.GameTickEvent
import menu.ghost.ghostmenu.event.events.MovementInputEvent
import menu.ghost.ghostmenu.event.events.RotationUpdateEvent
import menu.ghost.ghostmenu.event.handler
import menu.ghost.ghostmenu.event.repeated
import menu.ghost.ghostmenu.features.module.modules.movement.ModuleFreeze
import menu.ghost.ghostmenu.features.module.modules.player.nofall.ModuleNoFall
import menu.ghost.ghostmenu.utils.aiming.RotationManager
import menu.ghost.ghostmenu.utils.aiming.RotationsValueGroup
import menu.ghost.ghostmenu.utils.block.doPlacement
import menu.ghost.ghostmenu.utils.block.isFallDamageBlocking
import menu.ghost.ghostmenu.utils.block.liquid.TimedPickupTracker
import menu.ghost.ghostmenu.utils.block.liquid.planPlacementAtPos
import menu.ghost.ghostmenu.utils.block.targetfinding.PlacementPlan
import menu.ghost.ghostmenu.utils.client.SilentHotbar
import menu.ghost.ghostmenu.utils.entity.FallingPlayer
import menu.ghost.ghostmenu.utils.inventory.Slots
import menu.ghost.ghostmenu.utils.inventory.findClosestSlot
import menu.ghost.ghostmenu.utils.kotlin.Priority
import menu.ghost.ghostmenu.utils.raytracing.traceFromPlayer
import menu.ghost.ghostmenu.utils.world.waterEvaporates
import net.minecraft.world.item.Items

internal object NoFallMLG : NoFallMode("MLG") {
    private const val PICKUP_TRACKER_CAPACITY = 8

    private val minFallDist by float("MinFallDistance", 5f, 2f..50f)

    private object PickupWater : ToggleableValueGroup(NoFallMLG, "PickUpWater", true) {
        /**
         * Don't pick up before the lower bound, don't pick up after the upper bound
         */
        val pickupSpan by intRange("PickupSpan", 200..1000, 0..10000, "ms")
    }

    private val rotations = tree(RotationsValueGroup(this))

    private var currentTarget: PlacementPlan? = null
    private val pickupTracker = TimedPickupTracker(PICKUP_TRACKER_CAPACITY)

    private val netherItems =
        setOf(
            // overworld
            Items.SCAFFOLDING,
            Items.COBWEB,
            Items.POWDER_SNOW_BUCKET,
            Items.HAY_BLOCK,
            Items.SLIME_BLOCK,
            Items.HONEY_BLOCK,
            // nether
            Items.TWISTING_VINES,
        )
    private val normalItems = netherItems + Items.WATER_BUCKET

    private val itemsForMLG
        get() = if (world.waterEvaporates) netherItems else normalItems

    init {
        tree(PickupWater)
    }

    /**
     * We need to sneak for at least 3 ticks to eliminate
     * the fall damage.
     */
    const val SCAFFOLDING_SNEAKING_TICKS = 3

    override val running: Boolean
        get() = super.running && !ModuleFreeze.running

    override fun disable() {
        SilentHotbar.resetSlot(this)
    }

    @Suppress("unused")
    private val tickMovementHandler =
        handler<RotationUpdateEvent> {
            val currentGoal = this.getCurrentGoal()

            this.currentTarget = currentGoal

            if (currentGoal == null) {
                return@handler
            }

            RotationManager.setRotationTarget(
                currentGoal.placementTarget.rotation,
                valueGroup = rotations,
                priority = Priority.IMPORTANT_FOR_PLAYER_LIFE,
                provider = ModuleNoFall,
            )
        }

    @Suppress("unused")
    private val tickHandler = handler<GameTickEvent> {
        val target = currentTarget ?: return@handler

        val rayTraceResult = traceFromPlayer()

        if (!target.doesCorrespondTo(rayTraceResult)) {
            return@handler
        }

        SilentHotbar.selectSlotSilently(this, target.hotbarItemSlot, 1)

        val onSuccess: () -> Boolean = {
            pickupTracker.record(target.targetPos)

            if (target.hotbarItemSlot.itemStack.item == Items.SCAFFOLDING) {
                repeated<MovementInputEvent>(SCAFFOLDING_SNEAKING_TICKS) { event ->
                    event.sneak = true
                }
            }

            true
        }

        doPlacement(
            rayTraceResult,
            hand = target.hotbarItemSlot.useHand,
            onItemUseSuccess = onSuccess,
            onPlacementSuccess = onSuccess,
        )

        currentTarget = null
    }

    /**
     * Finds something to do, either
     * 1. Preventing fall damage by placing something
     * 2. Picking up water which we placed earlier to prevent fall damage
     */
    private fun getCurrentGoal(): PlacementPlan? {
        getCurrentMLGPlacementPlan()?.let {
            return it
        }

        if (PickupWater.enabled) {
            return getCurrentPickupTarget()
        }

        return null
    }

    /**
     * Finds a position to pickup placed water from
     */
    private fun getCurrentPickupTarget(): PlacementPlan? {
        val bestPickupItem = Slots.OffhandWithHotbar.findClosestSlot(Items.BUCKET) ?: return null

        // Remove all time outed/invalid pickup targets from the list
        pickupTracker.prune(PickupWater.pickupSpan.last.toLong(), TimedPickupTracker.PickupFilter.WATER)

        val pickupPos = pickupTracker.firstEligible(PickupWater.pickupSpan.first.toLong()) ?: return null
        return planPlacementAtPos(pickupPos, bestPickupItem)
    }

    /**
     * Find a way to prevent fall damage if we are falling.
     */
    private fun getCurrentMLGPlacementPlan(): PlacementPlan? {
        val itemForMLG = Slots.OffhandWithHotbar.findClosestSlot(items = itemsForMLG)

        if (player.fallDistance <= minFallDist || itemForMLG == null) {
            return null
        }

        val collision = FallingPlayer.fromPlayer(player).findCollision(20)?.pos ?: return null

        if (collision.isFallDamageBlocking()) {
            return null
        }

        return planPlacementAtPos(collision.above(), itemForMLG)
    }
}
