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

import net.ccbluex.fastutil.complement
import net.ccbluex.fastutil.enumSetOf
import menu.ghost.ghostmenu.config.types.list.Tagged
import menu.ghost.ghostmenu.event.computedOn
import menu.ghost.ghostmenu.event.events.GameTickEvent
import menu.ghost.ghostmenu.event.events.RotationUpdateEvent
import menu.ghost.ghostmenu.event.handler
import menu.ghost.ghostmenu.event.tickConditional
import menu.ghost.ghostmenu.event.tickHandler
import menu.ghost.ghostmenu.event.waitTicks
import menu.ghost.ghostmenu.features.module.ClientModule
import menu.ghost.ghostmenu.features.module.ModuleCategories
import menu.ghost.ghostmenu.features.module.modules.combat.killaura.KillAuraRequirements
import menu.ghost.ghostmenu.features.module.modules.movement.ModuleFreeze
import menu.ghost.ghostmenu.features.module.modules.player.ModuleBlink
import menu.ghost.ghostmenu.features.module.modules.render.ModuleDebug.debugParameter
import menu.ghost.ghostmenu.features.module.modules.world.scaffold.ModuleScaffold
import menu.ghost.ghostmenu.utils.aiming.RotationManager
import menu.ghost.ghostmenu.utils.aiming.RotationsValueGroup
import menu.ghost.ghostmenu.utils.aiming.data.Rotation
import menu.ghost.ghostmenu.utils.aiming.point.PointTracker
import menu.ghost.ghostmenu.utils.aiming.projectiles.SituationalProjectileAngleCalculator
import menu.ghost.ghostmenu.utils.block.SwingMode
import menu.ghost.ghostmenu.utils.client.SilentHotbar
import menu.ghost.ghostmenu.utils.network.releaseUsingItemInTickLoop
import menu.ghost.ghostmenu.utils.collection.itemSortedSetOf
import menu.ghost.ghostmenu.utils.combat.TargetPriority
import menu.ghost.ghostmenu.utils.combat.TargetTracker
import menu.ghost.ghostmenu.utils.entity.getActualHealth
import menu.ghost.ghostmenu.utils.inventory.HotbarItemSlot
import menu.ghost.ghostmenu.utils.inventory.InventoryManager
import menu.ghost.ghostmenu.utils.inventory.Slots
import menu.ghost.ghostmenu.utils.inventory.useHotbarSlotOrOffhand
import menu.ghost.ghostmenu.utils.item.isConsumable
import menu.ghost.ghostmenu.utils.kotlin.EventPriorityConvention.FIRST_PRIORITY
import menu.ghost.ghostmenu.utils.kotlin.Priority
import menu.ghost.ghostmenu.utils.kotlin.random
import menu.ghost.ghostmenu.utils.math.sq
import menu.ghost.ghostmenu.utils.render.TargetRenderer
import menu.ghost.ghostmenu.utils.render.trajectory.TrajectoryInfo
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.projectile.FishingHook
import net.minecraft.world.item.Items
import net.minecraft.world.phys.Vec3
import java.util.function.BooleanSupplier

/**
 * Auto use fishing rod for combat.
 */
object ModuleAutoRod : ClientModule("AutoRod", ModuleCategories.COMBAT) {

    private val gravityType by enumChoice("GravityType", GravityType.LINEAR)
    private val range by floatRange("Range", 3.5f..5f, 2f..10f)
    private val scanExtraRange by floatRange("ScanExtraRange", 0.0f..0.0f, 0.0f..5.0f).onChanged { range ->
        currentScanExtraRange = range.random()
    }
    private var currentScanExtraRange: Float = scanExtraRange.random()

    // Requirements
    private val maxEnemiesNearby by int("MaxEnemiesNearby", 1, 0..10) // 0 = no limit
    private val minHealth by float("MinHealth", 10f, 1f..20f)
    private val minTargetHealth by float("MinTargetHealth", 4f, 1f..20f)
    private val requires by multiEnumChoice<KillAuraRequirements>(
        "Requires",
        choices = enumSetOf(KillAuraRequirements.EMPTY_HAND).complement()
    )
    private val ignores by multiEnumChoice<Ignore>("Ignore")
    private val holdingItemsForIgnore by items(
        "HoldingItemsForIgnore",
        itemSortedSetOf(Items.BOW, Items.CROSSBOW, Items.TRIDENT, Items.FIRE_CHARGE, Items.ENDER_PEARL)
    )
    private val targetTracker = tree(TargetTracker(TargetPriority.DISTANCE))
    private val pointTracker = tree(PointTracker(this))

    private val rotations = tree(RotationsValueGroup(this))
    private val aimOffThreshold by float("AimOffThreshold", 5f, 2f..10f)

    private val swingMode by enumChoice("SwingMode", SwingMode.DO_NOT_HIDE)

    init {
        tree(TargetRenderer(this, targetTracker))
    }

    private val hitTimeout by int("HitTimeout", 30, 5..200, "ticks")
    private val pullOnOutOfRange by boolean("PullOnOutOfRange", true)
    private val slotResetDelay by intRange("SlotResetDelay", 0..0, 0..20, "ticks")
    private val cooldown by intRange("Cooldown", 4..8, 1..50, "ticks")

    private val requirementsMet
        get() = requires.all { it.asBoolean }
            && !ignores.any { it.asBoolean }
            && player.health > minHealth
            && availableRodSlot != null
            && player.mainHandItem.item !in holdingItemsForIgnore
            && !ModuleBlink.running
            && !ModuleScaffold.running
            && !ModuleFreeze.running
            && maxEnemiesNearby == 0 || targetTracker.countTargets() <= maxEnemiesNearby

    private var fishingBobberEntity by computedOn<GameTickEvent, FishingHook?>(
        priority = FIRST_PRIORITY,
        initialValue = null,
    ) { _, _ ->
        world.entitiesForRendering().firstOrNull { entity ->
            entity is FishingHook && entity.playerOwner === player
        } as FishingHook?
    }

    private var availableRodSlot by computedOn<GameTickEvent, HotbarItemSlot?>(
        priority = FIRST_PRIORITY,
        initialValue = null,
    ) { _, old ->
        old?.takeIf {
            it.isSelected && it.itemStack.`is`(Items.FISHING_ROD)
        } ?: Slots.OffhandWithHotbar.findSlot(Items.FISHING_ROD)
    }

    @Suppress("unused")
    private val rotationUpdateHandler = handler<RotationUpdateEvent> {
        if (!requirementsMet) {
            targetTracker.reset()
            return@handler
        }

        val maxRangeSq = (range.endInclusive + currentScanExtraRange).sq()
        val minRangeSq = range.start.sq()

        val target = targetTracker.selectFirst { enemy ->
            player.distanceToSqr(enemy) in minRangeSq..maxRangeSq && player.hasLineOfSight(enemy)
                && enemy.getActualHealth() > minTargetHealth
        } ?: return@handler

        val rotation = gravityType.apply(target) ?: return@handler
        RotationManager.setRotationTarget(
            rotations.toRotationTarget(rotation, considerInventory = false),
            Priority.IMPORTANT_FOR_USAGE_1,
            this
        )
    }

    @Suppress("unused")
    private val handleAutoRod = tickHandler {
        debugParameter("fishingBobberEntity.hookedEntity") { fishingBobberEntity?.hookedIn }

        if (!requirementsMet) {
            return@tickHandler
        }

        val slot = availableRodSlot ?: return@tickHandler

        val target = targetTracker.target ?: return@tickHandler

        val rotation = gravityType.apply(target) ?: return@tickHandler
        val rotationDifference = RotationManager.serverRotation.angleTo(rotation)
        if (rotationDifference > aimOffThreshold) return@tickHandler

        // If the player used rod manually, skip use
        if (fishingBobberEntity == null) {
            // 1. select rod
            // 2. push
            if (!useHotbarSlotOrOffhand(
                    slot,
                    // The player should hold the rod util pulling
                    ticksUntilReset = slotResetDelay.last + hitTimeout,
                    swingMode = swingMode
                ).consumesAction()
            ) {
                // Action failed
                return@tickHandler
            }
            currentScanExtraRange = scanExtraRange.random()
        }

        val maxRangeSq = (range.endInclusive + currentScanExtraRange).sq()
        val minRangeSq = range.start.sq()

        // 3. timeout / hit entity / no movement / out of range
        tickConditional(hitTimeout) {
            fishingBobberEntity?.hookedIn != null ||
                fishingBobberEntity?.knownMovement == Vec3.ZERO ||
                pullOnOutOfRange && player.distanceToSqr(target) !in minRangeSq..maxRangeSq
        }

        // 4. pull
        // 5. reset slot (this ticksUntilReset will override prev action)
        useHotbarSlotOrOffhand(slot, slotResetDelay.random(), swingMode = swingMode)

        waitTicks(cooldown.random())
    }

    override fun onDisabled() {
        targetTracker.reset()
        fishingBobberEntity?.let {
            interaction.releaseUsingItemInTickLoop()
            fishingBobberEntity = null
        }
        availableRodSlot = null
        SilentHotbar.resetSlot(this)
    }

    private enum class GravityType(override val tag: String) : Tagged {
        LINEAR("Linear"),
        PROJECTILE("Projectile");

        fun apply(target: LivingEntity): Rotation? = when (this) {
            LINEAR -> {
                val eyes = player.eyePosition
                val point = pointTracker.findPoint(eyes, target, 1)
                Rotation.lookingAt(point.pos, eyes)
            }

            PROJECTILE -> {
                SituationalProjectileAngleCalculator.calculateAngleForEntity(
                    TrajectoryInfo.FISHING_ROD, target
                )
            }
        }
    }

    private enum class Ignore(override val tag: String) : Tagged, BooleanSupplier {
        OPEN_INVENTORY("OpenInventory"),
        USING_ITEM("UsingItem"),
        HOLDING_CONSUMABLE("HoldingConsumable");

        override fun getAsBoolean(): Boolean = when (this) {
            OPEN_INVENTORY -> InventoryManager.isInventoryOpen || mc.screen is AbstractContainerScreen<*>
            USING_ITEM -> player.isUsingItem
            HOLDING_CONSUMABLE -> player.mainHandItem.isConsumable || player.offhandItem.isConsumable
        }
    }

}
