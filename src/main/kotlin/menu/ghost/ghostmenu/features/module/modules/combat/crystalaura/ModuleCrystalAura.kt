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
package menu.ghost.ghostmenu.features.module.modules.combat.crystalaura

import menu.ghost.ghostmenu.config.types.group.ValueGroup
import menu.ghost.ghostmenu.event.events.RotationUpdateEvent
import menu.ghost.ghostmenu.event.handler
import menu.ghost.ghostmenu.features.module.ClientModule
import menu.ghost.ghostmenu.features.module.ModuleCategories
import menu.ghost.ghostmenu.features.module.modules.combat.crystalaura.destroy.SubmoduleCrystalDestroyer
import menu.ghost.ghostmenu.features.module.modules.combat.crystalaura.place.SubmoduleCrystalPlacer
import menu.ghost.ghostmenu.features.module.modules.combat.crystalaura.post.CrystalPostAttackTracker
import menu.ghost.ghostmenu.features.module.modules.combat.crystalaura.post.SubmoduleSetDead
import menu.ghost.ghostmenu.features.module.modules.combat.crystalaura.trigger.CrystalAuraTriggerer
import menu.ghost.ghostmenu.utils.aiming.NoRotationMode
import menu.ghost.ghostmenu.utils.aiming.NormalRotationMode
import menu.ghost.ghostmenu.utils.client.FloatValueProvider
import menu.ghost.ghostmenu.utils.combat.CombatManager
import menu.ghost.ghostmenu.utils.combat.TargetTracker
import menu.ghost.ghostmenu.utils.kotlin.Priority
import menu.ghost.ghostmenu.utils.render.TargetRenderer

/**
 * Module CrystalAura
 *
 * Automatically places and explodes end crystals.
 *
 * @author ccetl
 */
object ModuleCrystalAura : ClientModule(
    "CrystalAura",
    ModuleCategories.COMBAT,
    aliases = listOf("AutoCrystal"),
    disableOnQuit = true
) {

    val targetTracker = tree(TargetTracker(
        rangeValue = FloatValueProvider("Range", 4.5f, 1f..12f)
    ))

    object PredictFeature : ValueGroup("Predict") {
        init {
            treeAll(SelfPredict, TargetPredict)
        }
    }

    init {
        treeAll(
            SubmoduleCrystalPlacer,
            SubmoduleCrystalDestroyer,
            CrystalAuraDamageOptions,
            CrystalAuraTriggerer,
            PredictFeature,
            SubmoduleIdPredict,
            SubmoduleSetDead,
            SubmoduleBasePlace
        )
    }

    init {
        tree(TargetRenderer(this, targetTracker))
    }

    val rotationMode = modes(this, "RotationMode") {
        arrayOf(
            NormalRotationMode(it, this, Priority.IMPORTANT_FOR_USAGE_2, true),
            NoRotationMode(it, this)
        )
    }

    override fun onDisabled() {
        CrystalAuraTriggerer.terminateRunningTasks()
        SubmoduleCrystalPlacer.placementRenderer.clearSilently()
        SubmoduleCrystalDestroyer.postAttackHandlers.forEach(CrystalPostAttackTracker::onToggle)
        SubmoduleBasePlace.onDisabled()
        CrystalAuraDamageOptions.cacheMap.clear()
    }

    override fun onEnabled() {
        SubmoduleCrystalDestroyer.postAttackHandlers.forEach(CrystalPostAttackTracker::onToggle)
    }

    @Suppress("unused")
    private val simulatedTickHandler = handler<RotationUpdateEvent>(1) {
        CrystalAuraDamageOptions.cacheMap.clear()
        if (CombatManager.shouldPauseCombat) {
            return@handler
        }

        targetTracker.selectFirst()
    }

}
