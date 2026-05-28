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

package menu.ghost.ghostmenu.features.module.modules.misc.debugrecorder.modes

import com.google.gson.JsonObject
import menu.ghost.ghostmenu.event.tickHandler
import menu.ghost.ghostmenu.features.module.modules.misc.debugrecorder.ModuleDebugRecorder
import menu.ghost.ghostmenu.utils.combat.shouldBeAttacked
import menu.ghost.ghostmenu.utils.entity.box
import menu.ghost.ghostmenu.utils.math.minus
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.world.phys.HitResult

object BoxDebugRecorder : ModuleDebugRecorder.DebugRecorderMode<JsonObject>("Box") {

    val repeatable = tickHandler {
        val crosshairTarget = mc.hitResult

        if (crosshairTarget?.type != HitResult.Type.ENTITY || crosshairTarget !is EntityHitResult) {
            return@tickHandler
        }

        recordPacket(JsonObject().apply {
            world.entitiesForRendering().filter {
                it.shouldBeAttacked() && it.distanceTo(player) < 10.0f && crosshairTarget.entity.id == it.id
            }.minByOrNull {
                it.distanceTo(player)
            }?.let {
                val vector = it.box.center - crosshairTarget.location
                add("vec", JsonObject().apply {
                    addProperty("x", vector.x)
                    addProperty("y", vector.y)
                    addProperty("z", vector.z)
                })
            }
        })
    }

}
