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
import menu.ghost.ghostmenu.event.events.MouseButtonEvent
import menu.ghost.ghostmenu.event.events.PacketEvent
import menu.ghost.ghostmenu.event.handler
import menu.ghost.ghostmenu.features.module.modules.misc.debugrecorder.ModuleDebugRecorder
import net.minecraft.network.protocol.game.ServerboundSwingPacket
import org.lwjgl.glfw.GLFW

object DebugCPSRecorder : ModuleDebugRecorder.DebugRecorderMode<JsonObject>("CPS") {

    val packetHandler = handler<PacketEvent> { event ->
        if (event.packet !is ServerboundSwingPacket) {
            return@handler
        }

        recordPacket(JsonObject().apply {
            addProperty("type", "swingPacket")
            addProperty("time", System.currentTimeMillis())
        })
    }
    val mouseHandler = handler<MouseButtonEvent> { event ->
        if (event.button == 0 && event.action == GLFW.GLFW_PRESS) {
            recordPacket(JsonObject().apply {
                addProperty("type", "mousePress")
                addProperty("time", System.currentTimeMillis())
            })
        }
    }
}
