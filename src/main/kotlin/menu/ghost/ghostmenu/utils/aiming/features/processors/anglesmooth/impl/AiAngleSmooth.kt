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
package menu.ghost.ghostmenu.utils.aiming.features.processors.anglesmooth.impl

import menu.ghost.ghostmenu.config.types.group.ModeValueGroup
import menu.ghost.ghostmenu.config.types.group.ValueGroup
import menu.ghost.ghostmenu.deeplearn.DeepLearningEngine
import menu.ghost.ghostmenu.deeplearn.ModelManager.models
import menu.ghost.ghostmenu.deeplearn.data.CombatSample
import menu.ghost.ghostmenu.features.module.modules.render.ModuleDebug
import menu.ghost.ghostmenu.lang.translation
import menu.ghost.ghostmenu.utils.aiming.RotationManager
import menu.ghost.ghostmenu.utils.aiming.RotationTarget
import menu.ghost.ghostmenu.utils.aiming.data.Rotation
import menu.ghost.ghostmenu.utils.aiming.features.processors.anglesmooth.AngleSmooth
import menu.ghost.ghostmenu.utils.aiming.features.processors.anglesmooth.NoneAngleSmooth
import menu.ghost.ghostmenu.utils.client.Chronometer
import menu.ghost.ghostmenu.utils.client.chat
import menu.ghost.ghostmenu.utils.client.markAsError
import menu.ghost.ghostmenu.utils.entity.lastPos
import menu.ghost.ghostmenu.utils.entity.lastRotation
import menu.ghost.ghostmenu.utils.entity.squaredBoxedDistanceTo
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.phys.Vec3
import kotlin.time.DurationUnit
import kotlin.time.measureTimedValue

/**
 * Record using
 * - [menu.ghost.ghostmenu.features.module.modules.misc.debugrecorder.modes.DebugCombatRecorder]
 * - [menu.ghost.ghostmenu.features.module.modules.misc.debugrecorder.modes.DebugCombatTrainerRecorder]
 * and then train a model - after that you will be able to use it with
 * [menu.ghost.ghostmenu.utils.aiming.features.processors.anglesmooth.impl.AiAngleSmooth].
 */
class AiAngleSmooth(
    parent: ModeValueGroup<*>,
    val fallback: AngleSmooth
) : AngleSmooth("AI", parent, arrayListOf("Minarai")) {

    private val choices = modes("Model", 0) { local ->
        models.onChanged { _ ->
            local.modes = models.modes
        }

        models.modes.toTypedArray()
    }

    private class OutputMultiplier : ValueGroup("OutputMultiplier") {
        var yawMultiplier by float("Yaw", 1.5f, 0.5f..2f)
        var pitchMultiplier by float("Pitch", 1f, 0.5f..2f)
    }

    private var correctionMode = modes(this, "Correction") {
        arrayOf(
            /**
             * Works best with the model, as it allows for the most natural movement.
             */
            InterpolationAngleSmooth(it, 2..5, 2..5, 95..100),
            /**
             * Not recommended to use this one, as it completely eliminates any acceleration
             * effects from the model.
             */
            LinearAngleSmooth(it,
                horizontalTurnSpeed = 5f..5f,
                verticalTurnSpeed = 5f..5f
            ),
            NoneAngleSmooth(it)
        )
    }

    private val outputMultiplier = tree(OutputMultiplier())

    companion object {
        private const val UNSUPPORTED_NOTIFICATION_TIME = 5000L
        private val notificationChronometer = Chronometer()
    }

    override fun process(
        rotationTarget: RotationTarget,
        currentRotation: Rotation,
        targetRotation: Rotation
    ): Rotation {
        if (!DeepLearningEngine.isInitialized) {
            if (notificationChronometer.hasElapsed(UNSUPPORTED_NOTIFICATION_TIME)) {
                chat(markAsError(translation("ghostmenu.unsupportedDeepLearning")))
                chat(markAsError(translation(
                    "ghostmenu.rotationSystem.angleSmooth.ai.fallback",
                    fallback.name
                )))
                notificationChronometer.reset()
            }

            return fallback.process(rotationTarget, currentRotation, targetRotation)
        }

        val entity = rotationTarget.entity as? LivingEntity
        val prevRotation = RotationManager.previousRotation ?: player.lastRotation
        val totalDelta = currentRotation.rotationDeltaTo(targetRotation)
        val velocityDelta = prevRotation.rotationDeltaTo(currentRotation)

        ModuleDebug.debugParameter(this, "DeltaYaw", totalDelta.deltaYaw)
        ModuleDebug.debugParameter(this, "DeltaPitch", totalDelta.deltaPitch)

        val input = CombatSample(
            currentVector = currentRotation.directionVector,
            previousVector = prevRotation.directionVector,
            targetVector = targetRotation.directionVector,
            velocityDelta = velocityDelta.toVec2f(),

            playerDiff = player.position().subtract(player.lastPos),
            targetDiff = entity?.let { entity.position().subtract(entity.lastPos) } ?: Vec3.ZERO,

            hurtTime = entity?.let {entity.hurtTime } ?: 10,
            distance = entity?.let { player.squaredBoxedDistanceTo(entity).toFloat() } ?: 3f,
            age = 0
        )

        val (output, time) = measureTimedValue {
            choices.activeMode.predict(input.asInput)
        }
        ModuleDebug.debugParameter(this, "Output [0]", output[0])
        ModuleDebug.debugParameter(this, "Output [1]", output[1])
        ModuleDebug.debugParameter(this, "Time", "${time.toString(DurationUnit.MILLISECONDS, 2)} ms")

        val modelOutput = Rotation(
            currentRotation.yaw + output[0] * outputMultiplier.yawMultiplier,
            currentRotation.pitch + output[1] * outputMultiplier.pitchMultiplier
        )

        return correctionMode.activeMode.process(
            rotationTarget,
            modelOutput,
            targetRotation
        )
    }

    override fun calculateTicks(
        currentRotation: Rotation,
        targetRotation: Rotation
    ): Int {
        // TODO: Implement correctly
        return 0
    }

}
