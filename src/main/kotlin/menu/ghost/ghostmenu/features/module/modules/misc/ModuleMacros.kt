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

package menu.ghost.ghostmenu.features.module.modules.misc

import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import menu.ghost.ghostmenu.config.types.group.ValueGroup
import menu.ghost.ghostmenu.config.types.list.Tagged
import menu.ghost.ghostmenu.config.utils.asRefreshable
import menu.ghost.ghostmenu.event.events.KeyEvent
import menu.ghost.ghostmenu.event.suspendHandler
import menu.ghost.ghostmenu.features.command.CommandManager
import menu.ghost.ghostmenu.features.module.ClientModule
import menu.ghost.ghostmenu.features.module.ModuleCategories
import menu.ghost.ghostmenu.utils.block.SwingMode
import menu.ghost.ghostmenu.utils.block.doPlacement
import menu.ghost.ghostmenu.utils.client.SilentHotbar
import menu.ghost.ghostmenu.utils.client.clientStartDurationMs
import menu.ghost.ghostmenu.utils.network.sendChatOrCommand
import menu.ghost.ghostmenu.utils.inventory.SingleItemStackPickMode
import menu.ghost.ghostmenu.utils.inventory.Slots
import menu.ghost.ghostmenu.utils.entity.useItem
import net.minecraft.world.phys.BlockHitResult

/**
 * Macros module
 *
 * Lets you execute chat messages or item actions using custom keybinds.
 */
object ModuleMacros : ClientModule("Macros", ModuleCategories.MISC) {

    /** We don't have mutable value group list yet */
    private const val COUNT = 5

    private val macros: List<Macro>

    init {
        doNotIncludeAlways()

        val macros = ArrayList<Macro>()
        repeat(COUNT) {
            macros += tree(Macro.Chat("Chat-${it + 1}"))
        }
        repeat(COUNT) {
            macros += tree(Macro.UseItem("Item-${it + 1}"))
        }
        this.macros = macros
    }

    @Suppress("unused")
    private val keyboardKeyHandler = suspendHandler<KeyEvent> { event ->
        val now = clientStartDurationMs
        for (macro in macros) {
            if (macro.trigger == event.key && now - macro.lastTriggerTime > macro.triggerDelayMs.current) {
                macro.lastTriggerTime = now
                macro.triggerDelayMs.refresh()
                launch {
                    macro.execute()
                }
            }
        }
    }

    private sealed class Macro(name: String) : ValueGroup(name) {

        var lastTriggerTime = 0L

        val triggerDelayMs = intRange("TriggerDelay", 0..0, 0..15000, "ms").asRefreshable()

        val trigger by key("Trigger")

        abstract suspend fun execute()

        class Chat(name: String) : Macro(name) {

            private val delay by intRange("Delay", 0..0, 0..5000, "ms")

            private val messages by textList("Messages", ArrayList())

            private val useClientCommand by boolean("UseClientCommand", false)

            override suspend fun execute() {
                for (message in messages) {
                    if (useClientCommand && message.startsWith(CommandManager.GlobalSettings.prefix)) {
                        CommandManager.execute(message.substring(CommandManager.GlobalSettings.prefix.length))
                    } else {
                        network.sendChatOrCommand(message)
                    }

                    delay(delay.random().toLong())
                }
            }

        }

        class UseItem(name: String) : Macro(name) {

            private val action by enumChoice("Action", Action.USE_ONLY)

            private val pickMode = modes(ModuleMacros, "PickMode", 0) {
                arrayOf(
                    SingleItemStackPickMode.ByName(it),
                    SingleItemStackPickMode.ByItem(it),
                )
            }

            private val swingMode by enumChoice("SwingMode", SwingMode.DO_NOT_HIDE)
            private val holdTime by intRange("HoldTime", 1..1, 1..20, "ticks")

            private enum class Action(override val tag: String) : Tagged {
                USE_ONLY("UseOnly"),
                PLACE_OR_USE("PlaceOrUse"),
            }

            override suspend fun execute() {
                val slot = Slots.OffhandWithHotbar.findSlot(pickMode.activeMode) ?: return

                SilentHotbar.selectSlotSilently(ModuleMacros, slot, ticksUntilReset = holdTime.random())
                when (action) {
                    Action.USE_ONLY -> useItem(slot.useHand, swingMode = swingMode)

                    Action.PLACE_OR_USE -> {
                        val hitResult = mc.hitResult as? BlockHitResult ?: return
                        doPlacement(hitResult, hand = slot.useHand, swingMode = swingMode)
                    }
                }
            }

        }
    }

    override fun onDisabled() {
        SilentHotbar.resetSlot(this)
        super.onDisabled()
    }

}
