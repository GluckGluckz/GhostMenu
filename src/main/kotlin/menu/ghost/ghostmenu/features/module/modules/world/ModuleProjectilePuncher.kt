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

import menu.ghost.ghostmenu.event.events.RotationUpdateEvent
import menu.ghost.ghostmenu.event.handler
import menu.ghost.ghostmenu.event.tickHandler
import menu.ghost.ghostmenu.features.module.ClientModule
import menu.ghost.ghostmenu.features.module.ModuleCategories
import menu.ghost.ghostmenu.utils.aiming.RotationManager
import menu.ghost.ghostmenu.utils.aiming.RotationsValueGroup
import menu.ghost.ghostmenu.utils.aiming.utils.raytraceBox
import menu.ghost.ghostmenu.utils.block.SwingMode
import menu.ghost.ghostmenu.utils.clicking.Clicker
import menu.ghost.ghostmenu.utils.combat.attackEntity
import menu.ghost.ghostmenu.utils.entity.box
import menu.ghost.ghostmenu.utils.entity.lastPos
import menu.ghost.ghostmenu.utils.entity.squaredBoxedDistanceTo
import menu.ghost.ghostmenu.utils.kotlin.Priority
import menu.ghost.ghostmenu.utils.math.isLikelyZero
import menu.ghost.ghostmenu.utils.math.minus
import menu.ghost.ghostmenu.utils.math.plus
import menu.ghost.ghostmenu.utils.math.times
import menu.ghost.ghostmenu.utils.raytracing.isLookingAtEntity
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.projectile.ShulkerBullet
import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball

/**
 * ProjectilePuncher module
 *
 * Shoots back incoming projectiles around you.
 */
object ModuleProjectilePuncher : ClientModule(
    "ProjectilePuncher",
    ModuleCategories.WORLD,
    aliases = listOf("AntiFireball")
) {

    private val clicker = tree(Clicker(ModuleProjectilePuncher, mc.options.keyAttack, null))

    private val range by float("Range", 3f, 3f..6f)
    private val swingMode by enumChoice("SwingMode", SwingMode.DO_NOT_HIDE)
    private val ignoreOpenInventory by boolean("IgnoreOpenInventory", true)

    // Target
    private var target: Entity? = null

    // Rotation
    private val rotations = tree(RotationsValueGroup(this))

    override fun onDisabled() {
        target = null
    }

    val tickHandler = handler<RotationUpdateEvent> {
        if (player.isSpectator) {
            return@handler
        }

        updateTarget()
    }

    /**
     * Tries to punch the current projectile target when it is in range and the server-side rotation already faces it.
     */
    val repeatable = tickHandler {
        val target = target ?: return@tickHandler

        if (target.squaredBoxedDistanceTo(player) > range * range ||
            isLookingAtEntity(
                toEntity = target,
                rotation = RotationManager.serverRotation,
                range = range.toDouble(),
                throughWallsRange = 0.0
            ) == null) {
            return@tickHandler
        }

        clicker.click {
            attackEntity(target, swingMode)
            true
        }
    }

    private fun updateTarget() {
        val rangeSquared = range * range

        target = null

        for (entity in world.entitiesForRendering().sortedBy { it.squaredBoxedDistanceTo(player) }) {
            if (!shouldAttack(entity)) {
                continue
            }

            val nextTickFireballPosition = entity.position() + entity.position() - entity.lastPos

            val entityBox = entity.dimensions.makeBoundingBox(nextTickFireballPosition)
            val distanceSquared = entityBox.distanceToSqr(player.eyePosition)

            if (distanceSquared > rangeSquared) {
                continue
            }

            // find best spot
            val spot = raytraceBox(
                player.eyePosition, entity.box, range = range.toDouble(), wallsRange = 0.0
            ) ?: continue

            target = entity

            // aim at target
            RotationManager.setRotationTarget(
                spot.rotation,
                considerInventory = !ignoreOpenInventory,
                valueGroup = rotations,
                Priority.IMPORTANT_FOR_USER_SAFETY,
                this@ModuleProjectilePuncher
            )
            break
        }
    }

    private fun shouldAttack(entity: Entity): Boolean {
        if (entity !is LargeFireball && entity !is ShulkerBullet) {
            return false
        }

        val fireballVelocity = entity.position() - entity.lastPos

        // If the fireball is not moving the player can obviously not be hit. Additionally, the code below only works if
        // the fireball is moving.
        if (fireballVelocity.isLikelyZero) {
            return false
        }

        // Check if the fireball is going towards the player
        val vecToPlayer = player.box.center - entity.position()

        val dot = vecToPlayer.dot(fireballVelocity)

        // if angle less than PI/3 (60 degrees) then
        val isMovingTowardsPlayer = dot > 0.5 * fireballVelocity.length() * vecToPlayer.length()

        val extendedHitbox = player.box.inflate(entity.box.xsize / 2.0)

        // If the fireball was already inside the player's hitbox, but would be moving away from the player, this
        // would unnecessarily trigger the player to attack the fireball.
        val touchesHitbox = extendedHitbox.clip(entity.position(), fireballVelocity * 20.0).isPresent
        val willHitPlayer = !extendedHitbox.contains(entity.position()) && touchesHitbox

        // We need two checks in order to prevent following situation: The fireball is very close to the player and
        // moving towards their feet. The moving towards player check would fail since the velocity line is not similar
        // enough to the vector to the player. This situation is covered by the second check.
        return isMovingTowardsPlayer || willHitPlayer
    }

}
