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

package menu.ghost.ghostmenu.config.types

import menu.ghost.ghostmenu.config.utils.AutoCompletionProvider
import menu.ghost.ghostmenu.utils.input.HumanInputDeserializer
import menu.ghost.ghostmenu.utils.input.HumanInputDeserializer.registryItemDeserializer
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries

enum class ValueType(
    val deserializer: HumanInputDeserializer.StringDeserializer<*>? = null,
    val completer: AutoCompletionProvider = AutoCompletionProvider.Default
) {

    // Primitive Types
    BOOLEAN(HumanInputDeserializer.booleanDeserializer, AutoCompletionProvider.booleanCompleter),
    FLOAT(HumanInputDeserializer.floatDeserializer, AutoCompletionProvider.rangedCompleter),
    FLOAT_RANGE(HumanInputDeserializer.floatRangeDeserializer, AutoCompletionProvider.rangedCompleter),
    INT(HumanInputDeserializer.intDeserializer, AutoCompletionProvider.rangedCompleter),
    INT_RANGE(HumanInputDeserializer.intRangeDeserializer, AutoCompletionProvider.rangedCompleter),
    TEXT(HumanInputDeserializer.textDeserializer),
    COLOR(HumanInputDeserializer.colorDeserializer),

    // Registry Types
    BLOCK(registryItemDeserializer(BuiltInRegistries.BLOCK)),
    ITEM(registryItemDeserializer(BuiltInRegistries.ITEM)),
    ENCHANTMENT(registryItemDeserializer(Registries.ENCHANTMENT)),
    SOUND_EVENT(registryItemDeserializer(BuiltInRegistries.SOUND_EVENT)),
    MOB_EFFECT(registryItemDeserializer(BuiltInRegistries.MOB_EFFECT)),
    MENU(registryItemDeserializer(BuiltInRegistries.MENU)),
    ENTITY_TYPE(registryItemDeserializer(BuiltInRegistries.ENTITY_TYPE)),
    C2S_PACKET,
    S2C_PACKET,
    CLIENT_MODULE(HumanInputDeserializer.clientModuleDeserializer),

    KEY(HumanInputDeserializer.keyDeserializer),
    FILE(HumanInputDeserializer.fileDeserializer),
    BIND,
    VECTOR3_I,
    VECTOR3_D,
    VECTOR2_F,

    // Lists
    LIST,
    // todo: rename to CHOICE_LIST
    CHOOSE(completer = AutoCompletionProvider.choiceListCompleter),
    // todo: rename to MULTI_CHOICE_LIST
    MULTI_CHOOSE(HumanInputDeserializer.textArrayDeserializer, AutoCompletionProvider.multiChoiceCompleter),
    MUTABLE_LIST,
    NAMED_ITEM_LIST,
    REGISTRY_LIST,
    CURVE,

    // Groups
    // todo: rename to VALUE_GROUP
    CONFIGURABLE,
    // todo: rename to TOGGLEABLE_GROUP
    TOGGLEABLE,
    // todo: rename to MODE_GROUP
    CHOICE(completer = AutoCompletionProvider.modeGroupCompleter),

    // Client Types
    FRIEND,
    PROXY,
    ACCOUNT,
    SUBSCRIBED_ITEM,

    // Invalid type
    INVALID
}
