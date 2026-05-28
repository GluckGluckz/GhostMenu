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

package menu.ghost.ghostmenu.features.module.modules.player.autobuff.features

import menu.ghost.ghostmenu.event.tickUntil
import menu.ghost.ghostmenu.event.waitTicks
import menu.ghost.ghostmenu.features.module.modules.player.autobuff.ModuleAutoBuff
import menu.ghost.ghostmenu.features.module.modules.player.autobuff.ModuleAutoBuff.Rotations.RotationTimingMode.NORMAL
import menu.ghost.ghostmenu.features.module.modules.player.autobuff.ModuleAutoBuff.Rotations.RotationTimingMode.ON_TICK
import menu.ghost.ghostmenu.features.module.modules.player.autobuff.ModuleAutoBuff.Rotations.RotationTimingMode.ON_USE
import menu.ghost.ghostmenu.features.module.modules.player.autobuff.StatusEffectBasedBuff
import menu.ghost.ghostmenu.utils.aiming.RotationManager
import menu.ghost.ghostmenu.utils.aiming.RotationManager.currentRotation
import menu.ghost.ghostmenu.utils.aiming.data.Rotation
import menu.ghost.ghostmenu.utils.aiming.utils.withFixedYaw
import menu.ghost.ghostmenu.utils.network.MovePacketType
import menu.ghost.ghostmenu.utils.client.inGame
import menu.ghost.ghostmenu.utils.combat.shouldBeAttacked
import menu.ghost.ghostmenu.utils.entity.FallingPlayer
import menu.ghost.ghostmenu.utils.entity.rotation
import menu.ghost.ghostmenu.utils.inventory.HotbarItemSlot
import menu.ghost.ghostmenu.utils.inventory.useHotbarSlotOrOffhand
import menu.ghost.ghostmenu.utils.kotlin.Priority
import menu.ghost.ghostmenu.utils.kotlin.random
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.AreaEffectCloud
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.projectile.throwableitemprojectile.AbstractThrownPotion
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.LingeringPotionItem
import net.minecraft.world.item.SplashPotionItem

internal object Pot : StatusEffectBasedBuff("Pot") {

    private const val BENEFICIAL_SQUARE_RANGE = 16.0

    override val passesRequirements: Boolean
        get() {
            if (doNotBenefitOthers) {
                // Check if there is any entity that we care about that can benefit from the potion
                // This means we will only care about entities that are our enemies and are close enough to us
                // That means we will still throw the potion if there is a friendly friend or team member nearby
                val benefits = world.entitiesForRendering().any {
                    it is LivingEntity && it.shouldBeAttacked() && hasBenefit(it)
                }

                if (benefits) {
                    return false
                }
            }

            if (isStandingInsideLingering()) {
                return false
            }

            val collisionBlock = FallingPlayer.fromPlayer(player).findCollision(20)?.pos
            val isCloseGround = player.y - (collisionBlock?.y ?: 0) <= tillGroundDistance

            // Do not check for health pass requirements, because this is already done in the potion check
            return isCloseGround && !isSplashNearby()
        }

    private val tillGroundDistance by float("TillGroundDistance", 2f, 1f..5f)
    private val doNotBenefitOthers by boolean("DoNotBenefitOthers", true)

    private val allowLingering by boolean("AllowLingering", false)

    override suspend fun execute(slot: HotbarItemSlot) {
        // TODO: Use movement prediction to splash against walls and away from the player
        //   See https://github.com/GluckGluckz/GhostMenu/issues/2051
        var rotation = Rotation(player.yRot, (85f..90f).random())

        when (ModuleAutoBuff.Rotations.rotationTiming) {
            NORMAL -> {
                RotationManager.setRotationTarget(
                    rotation,
                    valueGroup = ModuleAutoBuff.Rotations,
                    provider = ModuleAutoBuff,
                    priority = Priority.IMPORTANT_FOR_PLAYER_LIFE
                )

                tickUntil {
                    !inGame || (currentRotation ?: player.rotation).pitch > 85
                }

                rotation = rotation.normalize()
            }

            ON_TICK -> {
                rotation = rotation.normalize()
                network.send(MovePacketType.FULL.generatePacket().apply {
                    yRot = rotation.yaw
                    xRot = rotation.pitch
                })
            }

            ON_USE -> {
                rotation = rotation.normalize()
            }
        }

        if (!inGame) return // TODO: I think we should edit the continuation interceptor here

        useHotbarSlotOrOffhand(
            slot,
            yRot = rotation.yaw,
            xRot = rotation.pitch,
        )

        when (ModuleAutoBuff.Rotations.rotationTiming) {
            ON_TICK -> {
                network.send(MovePacketType.FULL.generatePacket().apply {
                    yRot = player.withFixedYaw(currentRotation ?: player.rotation)
                    xRot = currentRotation?.pitch ?: player.xRot
                })
            }

            else -> {}
        }

        // Wait at least 1 tick to make sure, we do not continue with something else too early
        waitTicks(1)
    }

    override fun isValidPotion(stack: ItemStack) =
        stack.item is SplashPotionItem || stack.item is LingeringPotionItem && allowLingering

    private fun hasBenefit(entity: LivingEntity): Boolean {
        if (!entity.isAffectedByPotions) {
            return false
        }

        // If we look down about 90 degrees, the closet position of the potion is at the player foot
        val squareRange = entity.distanceToSqr(player)

        if (squareRange > BENEFICIAL_SQUARE_RANGE) {
            return false
        }

        return true

    }

    /**
     * Check if the player is standing inside a lingering potion cloud
     */
    private fun isStandingInsideLingering() =
        world.entitiesForRendering().any {
            it is AreaEffectCloud &&
                it.distanceToSqr(player) <= BENEFICIAL_SQUARE_RANGE &&
                it.potionContents.allEffects.any { effect ->
                effect.effect == MobEffects.REGENERATION || effect.effect == MobEffects.INSTANT_HEALTH
                    || effect.effect == MobEffects.STRENGTH
            }
        }

    /**
     * Check if splash potion is nearby to prevent throwing a potion that is not needed
     */
    private fun isSplashNearby() =
        world.entitiesForRendering().any {
            it is AbstractThrownPotion &&
                it.distanceToSqr(player) <= BENEFICIAL_SQUARE_RANGE
        }

}
