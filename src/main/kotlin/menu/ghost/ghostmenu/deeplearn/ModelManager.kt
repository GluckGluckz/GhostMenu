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

package menu.ghost.ghostmenu.deeplearn

import net.ccbluex.fastutil.mapToArray
import menu.ghost.ghostmenu.config.types.group.ValueGroup
import menu.ghost.ghostmenu.deeplearn.DeepLearningEngine.modelsFolder
import menu.ghost.ghostmenu.deeplearn.models.TwoDimensionalRegressionModel
import menu.ghost.ghostmenu.event.EventListener
import menu.ghost.ghostmenu.features.module.modules.render.ModuleClickGui
import menu.ghost.ghostmenu.utils.client.clientLogger
import kotlin.time.measureTime

object ModelManager : EventListener, ValueGroup("AI") {

    private val logger = clientLogger("AI/ModelManager")

    /**
     * Base models that are always available
     * and are included in the Ghost Menu JAR.
     *
     * The name can contain uppercase characters,
     * but the file should always be lowercase.
     */
    val combatModels = arrayOf(
        "21KC11KP",
        "19KC8KP"
    )

    /**
     * Available models from the models folder
     */
    private val availableCombatModels: List<String>
        get() = modelsFolder
            .listFiles { file -> file.isDirectory }
            ?.map { file -> file.nameWithoutExtension } ?: emptyList()

    private val allCombatModels: Array<String>
        get() = combatModels + availableCombatModels

    val models = modes(this, "Model", 0) { modeValueGroup ->
        // Empty models for start-up initialization.
        // These will be replaced later on at [load].
        allCombatModels.mapToArray { name ->
            TwoDimensionalRegressionModel(name, modeValueGroup)
        }
    }

    /**
     * Load models from the models folder. This only has to be triggered
     * when reloading the models. Otherwise, the models are loaded on startup
     * through the choice initialization.
     */
    fun load() {
        logger.info("Loading models...")
        val choices = allCombatModels.mapToArray { name ->
            TwoDimensionalRegressionModel(name, models)
        }

        for (model in choices) {
            runCatching {
                measureTime {
                    model.load()
                }
            }.onFailure { error ->
                logger.error("Failed to load model '${model.name}'.", error)
            }.onSuccess { time ->
                logger.info("Loaded model '${model.name}' in ${time.inWholeMilliseconds}ms.")
            }
        }

        models.modes = choices.toMutableList()
        models.setByString(models.activeMode.name)
        ModuleClickGui.sync()
    }

    /**
     * Unload all models.
     */
    fun unload() {
        models.modes.forEach { it.close() }
        models.modes.clear()
    }

    /**
     * Clear out all models and load-in the models again.
     */
    fun reload() {
        unload()
        load()
    }

}
