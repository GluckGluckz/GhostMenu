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
package menu.ghost.ghostmenu.features.module.modules.player.autoshop.serializable.conditions

import com.google.gson.JsonDeserializer
import com.google.gson.JsonParseException
import menu.ghost.ghostmenu.config.gson.util.deserialize

sealed interface ConditionNode {
    companion object {
        @JvmField
        val Deserializer = JsonDeserializer<ConditionNode> { json, _, context ->
            if (json == null || !json.isJsonObject) {
                throw JsonParseException("Invalid JSON: Expected a JsonObject")
            }

            val jsonObject = json.asJsonObject

            when {
                jsonObject.has("id") -> context.deserialize<ItemConditionNode>(json)
                jsonObject.has("any") -> context.deserialize<AnyConditionNode>(json)
                jsonObject.has("all") -> context.deserialize<AllConditionNode>(json)
                else -> throw JsonParseException("Unknown ConditionNode type: Missing or invalid discriminator")
            }
        }
    }
}
