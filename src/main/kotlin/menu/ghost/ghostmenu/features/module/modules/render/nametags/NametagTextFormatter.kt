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
package menu.ghost.ghostmenu.features.module.modules.render.nametags

import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenHashSet
import menu.ghost.ghostmenu.config.types.group.ValueGroup
import menu.ghost.ghostmenu.config.types.list.Tagged
import menu.ghost.ghostmenu.features.module.modules.misc.antibot.ModuleAntiBot
import menu.ghost.ghostmenu.features.module.modules.render.ModuleCombineMobs
import menu.ghost.ghostmenu.utils.text.asPlainText
import menu.ghost.ghostmenu.utils.text.joinToText
import menu.ghost.ghostmenu.utils.client.player
import menu.ghost.ghostmenu.utils.text.textOf
import menu.ghost.ghostmenu.utils.client.withColor
import menu.ghost.ghostmenu.utils.combat.EntityTaggingManager
import menu.ghost.ghostmenu.utils.entity.getActualHealth
import menu.ghost.ghostmenu.utils.entity.hasHealthScoreboard
import menu.ghost.ghostmenu.utils.entity.ping
import menu.ghost.ghostmenu.utils.entity.shortName
import menu.ghost.ghostmenu.utils.text.PlainText
import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.Style
import net.minecraft.network.chat.TextColor
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.GameType
import kotlin.math.roundToInt

internal object NametagTextFormatter : ValueGroup("Text") {

    private val COUNT_STYLE = Style.EMPTY.applyFormats(ChatFormatting.AQUA, ChatFormatting.BOLD)

    private val BOT_STYLE = Style.EMPTY.applyFormats(ChatFormatting.RED, ChatFormatting.BOLD)

    private val BABY_TEXT = "Baby ".asPlainText()

    private val BOT_TEXT = "Bot".asPlainText(BOT_STYLE)

    private val leftBracket = "[".asPlainText(ChatFormatting.GRAY)
    private val rightBracket = "]".asPlainText(ChatFormatting.GRAY)

    private val parts by multiEnumChoice(
        "Parts",
        ObjectLinkedOpenHashSet(Part.entries),
        canBeNone = false
    )

    private enum class Part(override val tag: String) : Tagged {
        DISTANCE("Distance") {
            override fun apply(entity: Entity): Component? {
                if (entity === player) return null

                val playerDistanceRounded = player.distanceTo(entity).roundToInt()
                return "${playerDistanceRounded}m".asPlainText(ChatFormatting.GRAY)
            }
        },

        PING("Ping") {
            override fun apply(entity: Entity): Component? {
                if (entity !is Player) return null

                val playerPing = entity.ping

                val coloringBasedOnPing = when {
                    playerPing > 200 -> ChatFormatting.RED
                    playerPing > 100 -> ChatFormatting.YELLOW
                    else -> ChatFormatting.GREEN
                }

                return textOf(
                    leftBracket,
                    "${playerPing}ms".asPlainText(coloringBasedOnPing),
                    rightBracket,
                )
            }
        },

        NAME("Name") {
            override fun apply(entity: Entity): Component {
                val isBaby = entity is LivingEntity && entity.isBaby

                // Optimized entity.getDisplayName()
                val displayName = entity.team?.getFormattedName(entity.name) ?: entity.name

                val coloredName = entity.nameColor?.let { nameColor ->
                    displayName.copy().withColor(nameColor)
                } ?: displayName

                val count = ModuleCombineMobs.getCombinedCount(entity)
                return when {
                    isBaby && count > 1 -> textOf(BABY_TEXT, coloredName, " ($count)".asPlainText(COUNT_STYLE))
                    isBaby -> textOf(BABY_TEXT, coloredName)
                    count > 1 -> textOf(coloredName, " ($count)".asPlainText(COUNT_STYLE))
                    else -> coloredName
                }
            }
        },

        HEALTH("Health") {
            override fun apply(entity: Entity): Component? {
                if (entity !is LivingEntity) return null

                val actualHealth = (entity.getActualHealth() +
                    if (entity.hasHealthScoreboard()) 0f else entity.absorptionAmount).toInt()

                val healthColor = when {
                    actualHealth >= 14 -> ChatFormatting.GREEN
                    actualHealth >= 8 -> ChatFormatting.YELLOW
                    else -> ChatFormatting.RED
                }

                return "$actualHealth HP".asPlainText(healthColor)
            }
        },

        GAME_MODE("GameMode") {
            override fun apply(entity: Entity): Component? {
                if (entity !is Player) return null

                val gameMode = entity.gameMode() ?: return null

                val gameModeColor = when (gameMode) {
                    GameType.SURVIVAL -> ChatFormatting.GREEN
                    GameType.CREATIVE -> ChatFormatting.RED
                    GameType.ADVENTURE -> ChatFormatting.YELLOW
                    GameType.SPECTATOR -> ChatFormatting.GRAY
                }

                return textOf(
                    leftBracket,
                    gameMode.shortName().asPlainText(gameModeColor),
                    rightBracket,
                )
            }
        },

        BOT_MARK("BotMark") {
            override fun apply(entity: Entity): Component? {
                return if (entity.isBot) BOT_TEXT else null
            }
        };

        abstract fun apply(entity: Entity): Component?
    }

    fun format(entity: Entity): Component {
        return parts.mapNotNull { it.apply(entity) }.joinToText(PlainText.SPACE)
    }

}

private val Entity.isBot get() = ModuleAntiBot.isBot(this)

private val Entity.nameColor: TextColor?
    get() = when {
        isBot -> ChatFormatting.DARK_AQUA.toTextColor()
        isInvisible -> ChatFormatting.GOLD.toTextColor()
        isShiftKeyDown -> ChatFormatting.DARK_RED.toTextColor()
        else -> EntityTaggingManager.getTag(this).color?.toTextColor()
    }

private fun ChatFormatting.toTextColor(): TextColor {
    return TextColor.fromLegacyFormat(this)!!
}
