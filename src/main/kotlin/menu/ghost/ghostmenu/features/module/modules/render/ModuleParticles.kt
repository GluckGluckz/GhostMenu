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
package menu.ghost.ghostmenu.features.module.modules.render

import net.ccbluex.fastutil.enumSetOf
import menu.ghost.ghostmenu.GhostMenu
import menu.ghost.ghostmenu.config.types.group.ValueGroup
import menu.ghost.ghostmenu.config.types.list.Tagged
import menu.ghost.ghostmenu.event.events.AttackEntityEvent
import menu.ghost.ghostmenu.event.events.GameTickEvent
import menu.ghost.ghostmenu.event.events.WorldChangeEvent
import menu.ghost.ghostmenu.event.events.WorldRenderEvent
import menu.ghost.ghostmenu.event.handler
import menu.ghost.ghostmenu.features.module.ClientModule
import menu.ghost.ghostmenu.features.module.ModuleCategories
import menu.ghost.ghostmenu.render.WorldRenderEnvironment
import menu.ghost.ghostmenu.render.drawSquareTexture
import menu.ghost.ghostmenu.render.engine.type.Color4b
import menu.ghost.ghostmenu.render.renderEnvironmentForWorld
import menu.ghost.ghostmenu.render.withPositionRelativeToCamera
import menu.ghost.ghostmenu.utils.aiming.RotationManager
import menu.ghost.ghostmenu.utils.block.collisionShape
import menu.ghost.ghostmenu.utils.client.Chronometer
import menu.ghost.ghostmenu.utils.combat.shouldBeShown
import menu.ghost.ghostmenu.utils.entity.rotation
import menu.ghost.ghostmenu.utils.kotlin.random
import menu.ghost.ghostmenu.utils.math.copy
import menu.ghost.ghostmenu.utils.math.fma
import menu.ghost.ghostmenu.utils.math.toBlockPos
import menu.ghost.ghostmenu.utils.raytracing.hasLineOfSight
import menu.ghost.ghostmenu.utils.render.asTexture
import menu.ghost.ghostmenu.utils.render.readNativeImage
import net.minecraft.util.Mth
import net.minecraft.world.phys.Vec3
import org.joml.Quaternionf
import kotlin.math.max

/**
 * Particles
 *
 * Displays particles when attacking an entity.
 *
 * @author sqlerrorthing
 */
object ModuleParticles : ClientModule("Particles", category = ModuleCategories.RENDER) {

    private val particleSize by float("Size", 1f, 0.5f..2f)
    private val count by intRange("Count", 2..10, 2..30, "particles")
    private val rotate by boolean("RandomParticleRotation", true)
    private class Physical : ValueGroup("Physical") {
        val motion by float("Motion", 15f, 1f..30f)
        val bounceX by float("BounceX", 0.8f, 0.0f..1.0f)
        val bounceY by float("BounceY", 0.6f, 0.0f..1.0f)
        val bounceZ by float("BounceZ", 0.8f, 0.0f..1.0f)
        val drag by float("Drag", 0.99f, 0.0f..1.0f)
        val gravityFactor by float("GravityFactor", 0.8f, 0.0f..1f)
    }

    private val physicalSettings = Physical()
    init {
        tree(physicalSettings)
    }

    private val color by color("Color", Color4b.RED)
    private val builtinParticles by multiEnumChoice("Particle", enumSetOf(BuiltinParticle.STAR), canBeNone = false)
    private val particles = mutableListOf<Particle>()
    private val chronometer = Chronometer()

    private val gravity: Double
        get() = physicalSettings.gravityFactor.toDouble() * 0.03125

    override fun onDisabled() {
        particles.clear()
        super.onDisabled()
    }

    @Suppress("unused")
    private val worldHandler = handler<WorldChangeEvent> {
        particles.clear()
    }

    @Suppress("unused")
    private val tickHandler = handler<GameTickEvent> {
        val cameraPos = mc.gameRenderer.mainCamera.position()
        particles.removeIf { particle ->
            if (particle.alpha <= 0 || cameraPos.distanceToSqr(particle.pos) > 30 * 30) {
                true
            } else {
                particle.update(cameraPos)
                false
            }
        }
    }

    @Suppress("unused")
    private val attackEvent = handler<AttackEntityEvent> { event ->
        if (!event.entity.shouldBeShown() || !chronometer.hasElapsed(230)) {
            return@handler
        }

        chronometer.reset()

        val directionVector = (RotationManager.currentRotation ?: player.rotation).directionVector
        val pos = player.eyePosition.fma(player.distanceTo(event.entity).toDouble(), directionVector)

        repeat(count.random()) {
            particles.add(Particle(pos, builtinParticles.random()))
        }
    }

    @Suppress("unused")
    private val displayHandler = handler<WorldRenderEvent> { event ->
        renderEnvironmentForWorld(event.matrixStack) {
            for (particle in particles) {
                if (!particle.visible) continue

                particle.render(event.partialTicks)
            }
        }
    }

    @Suppress("UNUSED")
    private enum class BuiltinParticle(
        override val tag: String,
        fileName: String,
    ) : Tagged {
        /**
         * Original: IDK (first: https://github.com/GluckGluckz/GhostMenu/pull/4976)
         */
        ORBIZ("Orbiz", "glow"),

        /**
         * Original: https://www.svgrepo.com/svg/528677/stars-minimalistic
         * Modified: @sqlerrorthing
         */
        STAR("Star", "star"),

        /**
         * Original: https://www.svgrepo.com/svg/487288/dollar?edit=true
         * Modified: @sqlerrorthing
         */
        DOLLAR("Dollar", "dollar"),

        CROWN("Crown", "crown"),
        HEART("Heart", "heart"),
        LIGHTNING("Lightning", "lightning"),
        LINE("Line", "line"),
        POINT("Point", "point"),
        RHOMBUS("Rhombus", "rhombus"),
        SNOWFLAKE("Snowflake", "snowflake"),
        SPARK("Spark", "spark");

        val image = GhostMenu.resource("particles/$fileName.png").readNativeImage()
        val texture = this.image.asTexture { "Builtin Particle $tag" }
    }

    private class Particle(var pos: Vec3, val builtinParticle: BuiltinParticle) {
        private var prevPos = pos
        private var velocity = Vec3(
            (-0.01..0.01).random(),
            (0.01..0.02).random(),
            (-0.01..0.01).random()
        )
        @JvmField var alpha = 1f
        @JvmField var visible = true
        private val rotation = (0f..360f).random()
        private val spawnTime = System.currentTimeMillis()
        private var collisionTime = -1L

        fun update(cameraPos: Vec3) {
            prevPos = pos

            if (collisionTime != -1L) {
                val timeSinceCollision = System.currentTimeMillis() - collisionTime
                alpha = max(0f, 1f - (timeSinceCollision / 3000f))
            }

            val speedMultiplier = physicalSettings.motion.toDouble()
            velocity = velocity.add(0.0, -gravity, 0.0)
            var nextPos = pos.add(velocity.multiply(speedMultiplier, 1.0, speedMultiplier))

            if (!nextPos.toBlockPos().collisionShape.isEmpty) {
                if (collisionTime == -1L) {
                    collisionTime = System.currentTimeMillis()
                }

                when {
                    !pos.toBlockPos(xOffset = velocity.x * speedMultiplier).collisionShape.isEmpty -> {
                        velocity = velocity.copy(x = -velocity.x * physicalSettings.bounceX)
                    }
                    !pos.toBlockPos(yOffset = velocity.y).collisionShape.isEmpty -> {
                        velocity = velocity.copy(
                            x = velocity.x * physicalSettings.drag,
                            y = -velocity.y * physicalSettings.bounceY,
                            z = velocity.z * physicalSettings.drag
                        )
                    }
                    !pos.toBlockPos(zOffset = velocity.z * speedMultiplier).collisionShape.isEmpty -> {
                        velocity = velocity.copy(z = -velocity.z * physicalSettings.bounceZ)
                    }
                }

                nextPos = pos.add(velocity.multiply(speedMultiplier, 1.0, speedMultiplier))
            }

            pos = nextPos
            visible = hasLineOfSight(cameraPos, pos)
        }

        context(env: WorldRenderEnvironment)
        fun render(partialTicks: Float) {
            val interpPos = prevPos.lerp(pos, partialTicks.toDouble())
            env.withPositionRelativeToCamera(interpPos) {
                val size = particleSize * 0.25f * (1 - (System.currentTimeMillis() - spawnTime) / 12000f)
                val rotation = if (rotate) {
                    (rotation + 90f) % 360f
                } else {
                    90f
                }

                with(poseStack) {
                    translate(-size / 2.0, -size / 2.0, 0.0)
                    mulPose(mc.gameRenderer.mainCamera.rotation())
                    scale(-1.0f, 1.0f, -1.0f)
                    mulPose(Quaternionf().fromAxisAngleDeg(0.0f, 0.0f, 1.0f, rotation))
                    translate(size / 2.0, size / 2.0, 0.0)
                }

                val renderColor = color.alpha(
                    Mth.clamp(
                        (alpha * color.a.toFloat()).toInt(),
                        0, color.a
                    )
                )

                drawSquareTexture(builtinParticle.texture, size, renderColor.argb)
            }
        }
    }

}
