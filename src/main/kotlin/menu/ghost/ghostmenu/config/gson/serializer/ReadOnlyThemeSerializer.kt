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

package menu.ghost.ghostmenu.config.gson.serializer

import com.google.gson.JsonObject
import com.google.gson.JsonSerializationContext
import com.google.gson.JsonSerializer
import menu.ghost.ghostmenu.config.gson.serializer.ValueGroupSerializer.Companion.serializeReadOnly
import menu.ghost.ghostmenu.integration.theme.Theme
import java.lang.reflect.Type

object ReadOnlyThemeSerializer : JsonSerializer<Theme> {

    override fun serialize(
        src: Theme,
        typeOfSrc: Type,
        context: JsonSerializationContext
    ) = JsonObject().apply {
        addProperty("name", src.metadata.name)
        addProperty("id", src.metadata.id)
        add("colors", serializeReadOnly(src.colors, context))
        add("settings", serializeReadOnly(src.settings, context))
    }

}
