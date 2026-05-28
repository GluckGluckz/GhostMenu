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

package menu.ghost.ghostmenu.utils.render.trajectory

import menu.ghost.ghostmenu.features.module.modules.movement.ModuleFreeze
import menu.ghost.ghostmenu.render.WorldRenderEnvironment
import menu.ghost.ghostmenu.render.drawBox
import menu.ghost.ghostmenu.render.drawBoxSide
import menu.ghost.ghostmenu.render.drawLineStripAsLines
import menu.ghost.ghostmenu.render.engine.type.Color4b
import menu.ghost.ghostmenu.render.withPositionRelativeToCamera
import menu.ghost.ghostmenu.utils.aiming.data.Rotation
import menu.ghost.ghostmenu.utils.block.stateOrEmpty
import menu.ghost.ghostmenu.utils.client.mc
import menu.ghost.ghostmenu.utils.client.player
import menu.ghost.ghostmenu.utils.math.toRadians
import menu.ghost.ghostmenu.utils.client.world
import menu.ghost.ghostmenu.utils.entity.box
import menu.ghost.ghostmenu.utils.entity.interpolateCurrentPosition
import menu.ghost.ghostmenu.utils.kotlin.subList
import menu.ghost.ghostmenu.utils.math.copy
import menu.ghost.ghostmenu.utils.math.minus
import menu.ghost.ghostmenu.utils.math.move
import menu.ghost.ghostmenu.utils.math.scaleMut
import menu.ghost.ghostmenu.utils.math.set
import menu.ghost.ghostmenu.utils.math.withLength
import menu.ghost.ghostmenu.utils.render.trajectory.TrajectoryInfoRenderer.Companion.getHypotheticalTrajectory
import net.minecraft.core.BlockPos
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.entity.projectile.ProjectileUtil
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.ClipContext
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.world.phys.HitResult
import net.minecraft.world.phys.Vec3
import net.minecraft.world.phys.shapes.CollisionContext
import kotlin.jvm.optionals.getOrNull
import kotlin.math.cos
import kotlin.math.sin

class TrajectoryInfoRenderer @Suppress("LongParameterList") constructor(
    val owner: Entity,
    val icon: ItemStack,
    velocity: Vec3,
    pos: Vec3,
    val trajectoryInfo: TrajectoryInfo,
    val trajectoryType: TrajectoryType,
    /**
     * Only used for rendering. No effect on simulation.
     */
    val type: Type,
    /**
     * The visualization should be what-you-see-is-what-you-get, so we use the actual current position of the player
     * for simulation. Since the trajectory line should follow the player smoothly, we offset it by some amount.
     */
    private val renderOffset: Vec3
) {
    enum class Type {
        /**
         * From the entity holding items.
         *
         * @see [getHypotheticalTrajectory]
         */
        HYPOTHETICAL,

        /**
         * From a moving entity, such as [net.minecraft.world.entity.projectile.Projectile].
         */
        REAL,
    }

    companion object {
        @JvmStatic
        @JvmOverloads
        fun getHypotheticalTrajectory(
            owner: Entity,
            trajectoryInfo: TrajectoryInfo,
            trajectoryType: TrajectoryType,
            rotation: Rotation,
            icon: ItemStack = ItemStack.EMPTY,
            partialTicks: Float = mc.deltaTracker.getGameTimeDeltaPartialTick(true),
        ): TrajectoryInfoRenderer {
            val yawRadians = rotation.yaw.toRadians()
            val pitchRadians = rotation.pitch.toRadians()

            val interpolatedOffset = owner.interpolateCurrentPosition(partialTicks) - owner.position()

            val pos = Vec3(
                owner.x,
                owner.eyeY - 0.10000000149011612,
                owner.z
            )

            var velocity = Vec3(
                -sin(yawRadians) * cos(pitchRadians).toDouble(),
                -sin((rotation.pitch + trajectoryInfo.roll).toRadians()).toDouble(),
                cos(yawRadians) * cos(pitchRadians).toDouble()
            ).withLength(trajectoryInfo.initialVelocity)

            //In Freeze, this momentum is the residual value before freezing.
            if (trajectoryInfo.copiesPlayerVelocity && !ModuleFreeze.running) {
                velocity = velocity.add(
                    owner.deltaMovement.x,
                    if (owner.onGround()) 0.0 else owner.deltaMovement.y,
                    owner.deltaMovement.z
                )
            }

            return TrajectoryInfoRenderer(
                owner = owner,
                icon = icon,
                velocity = velocity,
                pos = pos,
                trajectoryInfo = trajectoryInfo,
                trajectoryType = trajectoryType,
                type = Type.HYPOTHETICAL,
                renderOffset = interpolatedOffset.add(-cos(yawRadians) * 0.16, 0.0, -sin(yawRadians) * 0.16)
            )
        }
    }

    private val velocity = velocity.copy() // Used as mutable
    private val pos = pos.copy() // Used as mutable

    private val hitbox = trajectoryInfo.hitbox()
    private val mutableBlockPos = BlockPos.MutableBlockPos()

    fun runSimulation(
        maxTicks: Int,
    ): SimulationResult {
        fun tickVelocity() {
            val blockState = world.getBlockState(mutableBlockPos.set(pos.x, pos.y, pos.z))
            // Check is next position water
            val drag = if (!blockState.fluidState.isEmpty) {
                trajectoryInfo.dragInWater
            } else {
                trajectoryInfo.drag
            }

            velocity.scaleMut(drag).move(y = -trajectoryInfo.gravity)
        }

        val positions = mutableListOf<Vec3>()
        val requiresInitialTickCorrection = this.trajectoryType.requiresInitialTickCorrection

        // Apply first-tick physics to velocity only, mimicking server spawn reset
        if (requiresInitialTickCorrection) {
            tickVelocity()
        }

        // Now start normal simulation, starting from currTicks = 1
        val prevPos = pos.copy()
        var currTicks = if (requiresInitialTickCorrection) 1 else 0

        while (currTicks < maxTicks) {
            if (pos.y < world.minY) {
                break
            }

            val hitResult = checkForHits(prevPos.set(pos), pos.move(velocity))

            if (hitResult != null) {
                hitResult.second?.let {
                    positions += it
                }

                return SimulationResult(hitResult.first, positions)
            }

            tickVelocity()

            // Draw path
            positions += pos.copy()

            currTicks++
        }

        if (positions.isEmpty()) {
            positions += pos
        }

        return SimulationResult(null, positions)
    }

    private fun checkForHits(
        posBefore: Vec3,
        posAfter: Vec3
    ): Pair<HitResult, Vec3?>? {
        val blockHitResult = world.clip(
            ClipContext(
                posBefore,
                posAfter,
                ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE,
                owner
            )
        )
        if (blockHitResult.type != HitResult.Type.MISS) {
            return blockHitResult to blockHitResult.location
        }

        val entityHitResult = ProjectileUtil.getEntityHitResult(
            world,
            owner,
            posBefore,
            posAfter,
            hitbox.move(posBefore).expandTowards(posAfter - posBefore).inflate(1.0),
            {
                val canCollide = !it.isSpectator && it.isAlive
                val shouldCollide = it.isPickable || owner !== player && it === player

                return@getEntityHitResult canCollide && shouldCollide && !owner.isPassengerOfSameVehicle(it)
            },
            if (owner is Projectile) ProjectileUtil.computeMargin(owner) else 0f,
        )

        return if (entityHitResult != null && entityHitResult.type != HitResult.Type.MISS) {
            val hitPos = entityHitResult.entity.box.inflate(trajectoryInfo.hitboxRadius).clip(posBefore, posAfter)

            entityHitResult to hitPos.getOrNull()
        } else {
            null
        }
    }

    context(env: WorldRenderEnvironment)
    fun drawTrajectoryForProjectile(
        maxTicks: Int,
        partialTicks: Float,
        trajectoryColor: Color4b,
        blockHitColor: Color4b?,
        entityHitColor: Color4b?,
    ): SimulationResult {
        val simulationResult = runSimulation(maxTicks)

        val (landingPosition, positions) = simulationResult

        env.drawTrajectoryForProjectile(positions, trajectoryColor.argb)

        when (landingPosition) {
            null -> return simulationResult
            is BlockHitResult -> if (blockHitColor != null) {
                env.renderHitBlockFace(landingPosition, blockHitColor)
            }
            is EntityHitResult -> if (entityHitColor != null) {
                val entities = listOf(landingPosition.entity)

                env.drawHitEntities(entityHitColor, entities, partialTicks)
            }
            else -> error("Unexpected HitResult type: ${landingPosition::class.java.name}")
        }

        if (trajectoryInfo == TrajectoryInfo.POTION && entityHitColor != null) {
            env.drawSplashPotionTargets(landingPosition.location, trajectoryInfo, partialTicks, entityHitColor)
        }

        return simulationResult
    }

    private fun WorldRenderEnvironment.drawTrajectoryForProjectile(positions: List<Vec3>, argb: Int) {
        val renderedPositions = if (positions.size and 1 != 0) positions.subList(1) else positions
        val origin = renderedPositions.firstOrNull() ?: return

        // Don't use LineStrip because in batch mode
        poseStack.pushPose()
        poseStack.translate(origin.add(renderOffset).subtract(camera.position()))
        drawLineStripAsLines(argb, renderedPositions.map { it - origin })
        poseStack.popPose()
    }

    @JvmRecord
    data class SimulationResult(
        val hitResult: HitResult?,
        val positions: List<Vec3>,
    )
}

private fun WorldRenderEnvironment.drawSplashPotionTargets(
    landingPosition: Vec3,
    trajectoryInfo: TrajectoryInfo,
    partialTicks: Float,
    entityHitColor: Color4b,
) {
    val box: AABB = trajectoryInfo.hitbox(landingPosition).inflate(4.0, 2.0, 4.0)

    val hitTargets =
        world.getEntitiesOfClass(LivingEntity::class.java, box) {
            it.distanceToSqr(landingPosition) <= 16.0 && it.isAffectedByPotions
        }

    drawHitEntities(entityHitColor, hitTargets, partialTicks)
}

private fun WorldRenderEnvironment.drawHitEntities(
    entityHitColor: Color4b,
    entities: List<Entity>,
    partialTicks: Float
) {
    for (entity in entities) {
        if (entity === player) {
            continue
        }

        val pos = entity.interpolateCurrentPosition(partialTicks)

        withPositionRelativeToCamera(pos) {
            drawBox(
                entity
                    .getDimensions(entity.pose)
                    .makeBoundingBox(Vec3.ZERO),
                entityHitColor,
            )
        }
    }
}

private fun WorldRenderEnvironment.renderHitBlockFace(blockHitResult: BlockHitResult, color: Color4b) {
    val currPos = blockHitResult.blockPos
    val currState = currPos.stateOrEmpty

    val bestBox = currState.getShape(world, currPos, CollisionContext.of(player)).toAabbs()
        .filter { blockHitResult.location in it.inflate(0.01).move(currPos) }
        .minByOrNull { it.distanceToSqr(blockHitResult.location) }

    if (bestBox != null) {
        withPositionRelativeToCamera(currPos) {
            drawBoxSide(
                bestBox,
                side = blockHitResult.direction,
                faceColor = color,
            )
        }
    }
}
