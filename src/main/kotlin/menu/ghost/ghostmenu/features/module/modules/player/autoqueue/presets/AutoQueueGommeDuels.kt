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
package menu.ghost.ghostmenu.features.module.modules.player.autoqueue.presets

import menu.ghost.ghostmenu.config.types.group.Mode
import menu.ghost.ghostmenu.config.types.group.ModeValueGroup
import menu.ghost.ghostmenu.event.events.ChatReceiveEvent
import menu.ghost.ghostmenu.event.events.NotificationEvent
import menu.ghost.ghostmenu.event.sequenceHandler
import menu.ghost.ghostmenu.event.tickHandler
import menu.ghost.ghostmenu.event.waitSeconds
import menu.ghost.ghostmenu.event.waitTicks
import menu.ghost.ghostmenu.features.module.modules.combat.killaura.ModuleKillAura
import menu.ghost.ghostmenu.features.module.modules.player.autoqueue.ModuleAutoQueue
import menu.ghost.ghostmenu.features.module.modules.player.autoqueue.ModuleAutoQueue.presets
import menu.ghost.ghostmenu.utils.client.SilentHotbar
import menu.ghost.ghostmenu.utils.client.chat
import menu.ghost.ghostmenu.utils.client.notification
import menu.ghost.ghostmenu.utils.client.regular
import menu.ghost.ghostmenu.utils.entity.boxedDistanceTo
import menu.ghost.ghostmenu.utils.entity.interactEntity
import menu.ghost.ghostmenu.utils.inventory.Slots
import net.minecraft.network.protocol.game.ServerboundUseItemPacket
import net.minecraft.world.InteractionHand
import net.minecraft.world.entity.decoration.ArmorStand
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Items

object AutoQueueGommeDuels : Mode("GommeDuels") {

    private var inMatch = false

    private var winMessage by text("WinMessage", "GG, nice try")
    private var loseMessage by text("LoseMessage", "GG, bist wohl besser als ich!")

    private var controlKillAura by boolean("ControlKillAura", true)

    override val parent: ModeValueGroup<*>
        get() = presets

    override fun enable() {
        chat(regular("Please set your server language to German (DE) to use AutoPlay"))
        chat(regular("AutoPlay will automatically queue for Duels and re-join if you get disconnected"))
        super.enable()
    }

    val repeatable = tickHandler {
        if (ModuleAutoQueue.shouldPause) {
            return@tickHandler
        }

        val inGameHud = mc.gui ?: return@tickHandler
        val playerListHeader = inGameHud.tabList.header

        if (playerListHeader == null) {
            inMatch = false
            return@tickHandler
        }

        // Check if we are on GommeHD.net
        val headerText = playerListHeader.string
        if (!headerText.contains("GommeHD.net")) {
            inMatch = false

            notification("AutoPlay", "Not on GommeHD.net", NotificationEvent.Severity.ERROR)
            waitTicks(20)
            return@tickHandler
        }

        // Check in which situation we are
        if (headerText.contains("Lobby")) {
            handleLobbySituation()
        } else if (headerText.contains("Duels")) {
            handleDuelsSituation()
        } else {
            inMatch = false
        }
    }

    @Suppress("unused")
    val chatReceiveEvent = sequenceHandler<ChatReceiveEvent> { ev ->
        // Only handle game messages. It is unlikely that any server will use a player for the chat game.
        if (ev.type != ChatReceiveEvent.ChatType.GAME_MESSAGE) {
            return@sequenceHandler
        }

        if (ev.message.contains("Du hast deine zuletzt genutzte Warteschlange für das Kit")) {
            notification("AutoPlay", "Queue started", NotificationEvent.Severity.INFO)
        } else if (ev.message.contains("Du bist bereits in einer Warteschlange")) {
            notification("AutoPlay", "Already in queue", NotificationEvent.Severity.ERROR)
        } else if (ev.message.contains("Das Match kann beginnen")) {
            notification("AutoPlay", "Match started", NotificationEvent.Severity.INFO)
            inMatch = true
        } else if (ev.message.contains("und das Match gewonnen")) {
            notification("AutoPlay", "Match won", NotificationEvent.Severity.INFO)
            inMatch = false

            waitSeconds(2)
            network.sendChat(winMessage)
        } else if (ev.message.contains("Du wurdest von") && ev.message.contains("getötet")) {
            notification("AutoPlay", "Match lost", NotificationEvent.Severity.INFO)
            inMatch = false

            waitSeconds(2)
            network.sendChat(loseMessage)
        }
    }

    override fun disable() {
        SilentHotbar.resetSlot(this)
        super.disable()

        inMatch = false
    }

    private suspend fun handleLobbySituation() {
        inMatch = false

        val duelsEntity = world.entitiesForRendering().find {
            it is ArmorStand && it.boxedDistanceTo(player) < 5 && it.displayName?.string?.contains("Duels") == true
        }?.let { armorStand ->
            world.entitiesForRendering().find {
                it is Player && it.boxedDistanceTo(player) < 5 &&
                    it.position() == armorStand.position().subtract(0.0, 2.0, 0.0)
            }
        }

        if (duelsEntity == null) {
            notification("AutoPlay", "Could not find Duels NPC", NotificationEvent.Severity.ERROR)
        } else {
            // I mean, we do not need any rotation for the lobby, right?
            interactEntity(duelsEntity)
            notification("AutoPlay", "Interacted with Duels NPC", NotificationEvent.Severity.INFO)
        }

        waitSeconds(5)
    }

    private suspend fun handleDuelsSituation() {
        // Check if player inventory has a head
        if (!inMatch) {
            if (controlKillAura) {
                ModuleKillAura.enabled = false
            }

            val headSlot = Slots.Hotbar.findSlot(Items.PLAYER_HEAD)?.inventorySlot ?: return

            if (headSlot != player.inventory.selectedSlot) {
                SilentHotbar.selectSlotSilently(this, headSlot, 20)
            }

            waitTicks(5)

            // Use head
            interaction.startPrediction(world) { sequence ->
                ServerboundUseItemPacket(InteractionHand.MAIN_HAND, sequence, player.yRot, player.xRot)
            }
            waitTicks(20)
        } else if (!ModuleKillAura.running && controlKillAura) {
            ModuleKillAura.enabled = true
        }
    }

}
