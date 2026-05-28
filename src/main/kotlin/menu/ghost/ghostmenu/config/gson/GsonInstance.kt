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

package menu.ghost.ghostmenu.config.gson

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.mojang.blaze3d.platform.InputConstants
import net.ccbluex.liquidbounce.authlib.account.MinecraftAccount
import menu.ghost.ghostmenu.config.gson.adapter.AlignmentAdapter
import menu.ghost.ghostmenu.config.gson.adapter.CodecBasedAdapter
import menu.ghost.ghostmenu.config.gson.adapter.ColorAdapter
import menu.ghost.ghostmenu.config.gson.adapter.IdentifierWithRegistryAdapter
import menu.ghost.ghostmenu.config.gson.adapter.InputBindAdapter
import menu.ghost.ghostmenu.config.gson.adapter.InstantAdapter
import menu.ghost.ghostmenu.config.gson.adapter.IntRangeAdapter
import menu.ghost.ghostmenu.config.gson.adapter.LocalDateAdapter
import menu.ghost.ghostmenu.config.gson.adapter.LocalDateTimeAdapter
import menu.ghost.ghostmenu.config.gson.adapter.MinecraftAccountAdapter
import menu.ghost.ghostmenu.config.gson.adapter.OffsetDateTimeAdapter
import menu.ghost.ghostmenu.config.gson.adapter.OptionalAdapter
import menu.ghost.ghostmenu.config.gson.adapter.RangeAdapter
import menu.ghost.ghostmenu.config.gson.adapter.SimpleStringTypeAdapter
import menu.ghost.ghostmenu.config.gson.adapter.Vec2fAdapter
import menu.ghost.ghostmenu.config.gson.adapter.Vec3dAdapter
import menu.ghost.ghostmenu.config.gson.adapter.Vec3iAdapter
import menu.ghost.ghostmenu.config.gson.adapter.Vector2fcAdapter
import menu.ghost.ghostmenu.config.gson.serializer.ModeValueGroupSerializer
import menu.ghost.ghostmenu.config.gson.serializer.ReadOnlyComponentSerializer
import menu.ghost.ghostmenu.config.gson.serializer.ReadOnlyThemeSerializer
import menu.ghost.ghostmenu.config.gson.serializer.SupplierSerializer
import menu.ghost.ghostmenu.config.gson.serializer.TaggedSerializer
import menu.ghost.ghostmenu.config.gson.serializer.ValueGroupSerializer
import menu.ghost.ghostmenu.config.gson.serializer.minecraft.ItemStackSerializer
import menu.ghost.ghostmenu.config.gson.serializer.minecraft.ScreenSerializer
import menu.ghost.ghostmenu.config.gson.serializer.minecraft.ServerInfoSerializer
import menu.ghost.ghostmenu.config.gson.serializer.minecraft.SessionSerializer
import menu.ghost.ghostmenu.config.gson.serializer.minecraft.StatusEffectInstanceSerializer
import menu.ghost.ghostmenu.config.gson.serializer.minecraft.StringRepresentableSerializer
import menu.ghost.ghostmenu.config.gson.stategies.ExcludeStrategy
import menu.ghost.ghostmenu.config.gson.stategies.ProtocolExcludeStrategy
import menu.ghost.ghostmenu.config.types.group.ModeValueGroup
import menu.ghost.ghostmenu.config.types.group.ValueGroup
import menu.ghost.ghostmenu.config.types.list.Tagged
import menu.ghost.ghostmenu.integration.theme.Theme
import menu.ghost.ghostmenu.integration.theme.component.HudComponent
import menu.ghost.ghostmenu.render.engine.type.Color4b
import menu.ghost.ghostmenu.utils.input.InputBind
import menu.ghost.ghostmenu.utils.render.Alignment
import net.minecraft.client.User
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.multiplayer.ServerData
import net.minecraft.core.Vec3i
import net.minecraft.core.component.DataComponentPatch
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier
import net.minecraft.sounds.SoundEvent
import net.minecraft.util.StringRepresentable
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.entity.EntityType
import net.minecraft.world.inventory.MenuType
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.block.Block
import net.minecraft.world.phys.Vec2
import net.minecraft.world.phys.Vec3
import org.joml.Vector2fc
import java.io.File
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.util.function.Supplier

/**
 * A GSON instance which is used for local files.
 */
val fileGson: Gson = GsonBuilder()
    .addSerializationExclusionStrategy(ExcludeStrategy)
    .registerCommonTypeAdapters()
    .registerTypeAdapter(ModeValueGroup::class.java, ModeValueGroupSerializer.FILE_SERIALIZER)
    .registerTypeHierarchyAdapter(ValueGroup::class.java, ValueGroupSerializer.FILE_SERIALIZER)
    .create()

/**
 * A GSON instance which is used for JSON that is distributed to other players.
 */
val publicGson: Gson = GsonBuilder()
    .setPrettyPrinting()
    .addSerializationExclusionStrategy(ExcludeStrategy)
    .registerCommonTypeAdapters()
    .registerTypeAdapter(ModeValueGroup::class.java, ModeValueGroupSerializer.FILE_SERIALIZER)
    .registerTypeHierarchyAdapter(ValueGroup::class.java, ValueGroupSerializer.PUBLIC_SERIALIZER)
    .create()

/**
 * This GSON instance is used for interop communication.
 */
internal val interopGson: Gson = GsonBuilder()
    .addSerializationExclusionStrategy(ProtocolExcludeStrategy)
    .registerCommonTypeAdapters()
    .registerTypeAdapter(ModeValueGroup::class.java, ModeValueGroupSerializer.INTEROP_SERIALIZER)
    .registerTypeHierarchyAdapter(ValueGroup::class.java, ValueGroupSerializer.INTEROP_SERIALIZER)
    .create()

/**
 * This GSON instance is used for serializing objects as accessible JSON which means it is READ-ONLY (!)
 * and often comes with an easier syntax to use in other programming languages like JavaScript.
 */
internal val accessibleInteropGson: Gson = GsonBuilder()
    .addSerializationExclusionStrategy(ProtocolExcludeStrategy)
    .registerCommonTypeAdapters()
    .registerTypeAdapter(ModeValueGroup::class.java, ModeValueGroupSerializer.INTEROP_SERIALIZER)
    .registerTypeHierarchyAdapter(ValueGroup::class.java, ValueGroupSerializer.INTEROP_SERIALIZER)
    .registerTypeHierarchyAdapter(Theme::class.javaObjectType, ReadOnlyThemeSerializer)
    .registerTypeHierarchyAdapter(HudComponent::class.javaObjectType, ReadOnlyComponentSerializer)
    .registerTypeHierarchyAdapter(Alignment::class.javaObjectType, AlignmentAdapter)
    .create()

/**
 * Register common type adapters
 * These adapters include anything from Kotlin classes to Minecraft and GhostMenu types
 * They are safe to use on any GSON instance. (clientGson, autoConfigGson, ...)
 * It does not include any configurable serializers, which means you need to add them yourself if needed!
 *
 * @see GsonBuilder.registerTypeHierarchyAdapter
 * @see GsonBuilder.registerTypeAdapter
 */
private fun GsonBuilder.registerCommonTypeAdapters() =
    registerTypeAdapter(LocalDate::class.java, LocalDateAdapter)
        .registerTypeAdapter(LocalDateTime::class.java, LocalDateTimeAdapter)
        .registerTypeAdapter(OffsetDateTime::class.java, OffsetDateTimeAdapter)
        .registerTypeAdapter(Instant::class.java, InstantAdapter)
        .registerTypeAdapter(Regex::class.java, SimpleStringTypeAdapter.KT_REGEX)
        .registerTypeHierarchyAdapter(ClosedRange::class.javaObjectType, RangeAdapter)
        .registerTypeHierarchyAdapter(IntRange::class.javaObjectType, IntRangeAdapter)
        .registerTypeHierarchyAdapter(File::class.java, SimpleStringTypeAdapter.FILE)
        .registerTypeHierarchyAdapter(EntityType::class.java, IdentifierWithRegistryAdapter.ENTITY_TYPE)
        .registerTypeHierarchyAdapter(Item::class.javaObjectType, IdentifierWithRegistryAdapter.ITEM)
        .registerTypeAdapter(DataComponentPatch::class.java, CodecBasedAdapter.DATA_COMPONENT_PATCH)
        .registerTypeHierarchyAdapter(SoundEvent::class.javaObjectType, IdentifierWithRegistryAdapter.SOUND_EVENT)
        .registerTypeHierarchyAdapter(MobEffect::class.javaObjectType, IdentifierWithRegistryAdapter.STATUS_EFFECT)
        .registerTypeHierarchyAdapter(MenuType::class.java, IdentifierWithRegistryAdapter.SCREEN_HANDLER)
        .registerTypeHierarchyAdapter(Color4b::class.javaObjectType, ColorAdapter)
        .registerTypeHierarchyAdapter(Vec3::class.javaObjectType, Vec3dAdapter)
        .registerTypeHierarchyAdapter(Vec3i::class.javaObjectType, Vec3iAdapter)
        .registerTypeHierarchyAdapter(Vec2::class.javaObjectType, Vec2fAdapter)
        .registerTypeHierarchyAdapter(Vector2fc::class.java, Vector2fcAdapter)
        .registerTypeHierarchyAdapter(Block::class.javaObjectType, IdentifierWithRegistryAdapter.BLOCK)
        .registerTypeHierarchyAdapter(InputConstants.Key::class.javaObjectType, SimpleStringTypeAdapter.INPUT_KEY)
        .registerTypeHierarchyAdapter(InputBind::class.javaObjectType, InputBindAdapter)
        .registerTypeHierarchyAdapter(Tagged::class.javaObjectType, TaggedSerializer)
        .registerTypeHierarchyAdapter(MinecraftAccount::class.javaObjectType, MinecraftAccountAdapter)
        .registerTypeHierarchyAdapter(Component::class.javaObjectType, CodecBasedAdapter.TRANSLATED_COMPONENT)
        .registerTypeHierarchyAdapter(Screen::class.javaObjectType, ScreenSerializer)
        .registerTypeHierarchyAdapter(User::class.javaObjectType, SessionSerializer)
        .registerTypeAdapter(ServerData::class.javaObjectType, ServerInfoSerializer)
        .registerTypeHierarchyAdapter(StringRepresentable::class.java, StringRepresentableSerializer)
        .registerTypeAdapter(ItemStack::class.javaObjectType, ItemStackSerializer)
        .registerTypeAdapter(Identifier::class.javaObjectType, SimpleStringTypeAdapter.IDENTIFIER)
        .registerTypeAdapter(MobEffectInstance::class.javaObjectType, StatusEffectInstanceSerializer)
        .registerTypeHierarchyAdapter(Supplier::class.javaObjectType, SupplierSerializer)
        .registerTypeAdapterFactory(OptionalAdapter)
