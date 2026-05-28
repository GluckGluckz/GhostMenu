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

import menu.ghost.ghostmenu.config.types.list.Tagged
import menu.ghost.ghostmenu.event.events.MouseRotationEvent
import menu.ghost.ghostmenu.event.events.PerspectiveEvent
import menu.ghost.ghostmenu.event.handler
import menu.ghost.ghostmenu.features.module.ClientModule
import menu.ghost.ghostmenu.features.module.ModuleCategories
import menu.ghost.ghostmenu.utils.input.InputBind
import net.minecraft.client.CameraType
import net.minecraft.client.CameraType.THIRD_PERSON_BACK
import net.minecraft.client.CameraType.THIRD_PERSON_FRONT

object ModuleFreeLook : ClientModule(
    "FreeLook", ModuleCategories.RENDER, disableOnQuit = true, bindAction = InputBind.BindAction.HOLD
) {

    private val perspective by enumChoice("Perspective", PerspectiveChoice.BACK)
    private val senseBoost by float("SenseBoost", 1f, 0.1f..2f)
    private val noPitchLimit by boolean("NoPitchLimit", true)

    var cameraYaw = 0f
    var cameraPitch = 0f

    @get:JvmName("isInvertedView")
    val invertedView get() = perspective.perspective == THIRD_PERSON_FRONT

    override fun onEnabled() {
        cameraYaw = player.yRot
        cameraPitch = player.xRot
    }

    @Suppress("unused")
    private val handlePerspective = handler<PerspectiveEvent> { event ->
        event.perspective = perspective.perspective
    }

    @Suppress("unused")
    private val mouseRotationInputHandler = handler<MouseRotationEvent> { event ->
        cameraYaw += event.cursorDeltaX.toFloat() * 0.15f * senseBoost
        cameraPitch += event.cursorDeltaY.toFloat() * 0.15f * senseBoost

        if (!noPitchLimit) {
            cameraPitch = cameraPitch.coerceIn(-90f, 90f)
        }

        event.cancelEvent()
    }

    @Suppress("unused")
    private enum class PerspectiveChoice(
        override val tag: String,
        val perspective: CameraType
    ) : Tagged {
        FRONT("Front", THIRD_PERSON_FRONT),
        BACK("Back", THIRD_PERSON_BACK)
    }
}
