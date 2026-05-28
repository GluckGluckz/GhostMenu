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
package menu.ghost.ghostmenu.features.module.modules.world.packetmine.tool

import menu.ghost.ghostmenu.config.types.list.Tagged
import menu.ghost.ghostmenu.features.module.MinecraftShortcuts
import menu.ghost.ghostmenu.features.module.modules.world.ModuleAutoTool
import menu.ghost.ghostmenu.features.module.modules.world.packetmine.MineTarget
import menu.ghost.ghostmenu.features.module.modules.world.packetmine.ModulePacketMine
import menu.ghost.ghostmenu.utils.client.SilentHotbar
import menu.ghost.ghostmenu.utils.client.chat
import menu.ghost.ghostmenu.utils.client.markAsError
import menu.ghost.ghostmenu.utils.client.usesViaFabricPlus
import menu.ghost.ghostmenu.utils.client.warning
import menu.ghost.ghostmenu.utils.inventory.HotbarItemSlot
import menu.ghost.ghostmenu.utils.inventory.InventoryAction
import menu.ghost.ghostmenu.utils.inventory.Slots
import menu.ghost.ghostmenu.utils.network.PickFromInventoryPacket
import menu.ghost.ghostmenu.utils.network.sendPacket

enum class SwitchMethod(override val tag: String, val shouldSync: Boolean) : Tagged, MinecraftShortcuts {

    NORMAL("Normal", true) {

        override fun switch(slot: HotbarItemSlot, mineTarget: MineTarget) {
            if (ModuleAutoTool.running) {
                ModuleAutoTool.switchToBreakBlock(mineTarget.targetPos)
                return
            }

            SilentHotbar.selectSlotSilently(ModulePacketMine, slot.inventorySlot, 1)
        }

        override fun switchBack() {
            // nothing, handled by SilentHotbar
        }

    },

    @Suppress("unused")
    SWAP("Swap", false) {

        override fun switch(slot: HotbarItemSlot, mineTarget: MineTarget) {
            val selectedSlot = SilentHotbar.serversideSlot
            val desiredSlot = slot.inventorySlot
            if (selectedSlot == desiredSlot) {
                return
            }

            exchanged = desiredSlot
            InventoryAction.Click.performSwap(
                from = Slots.Hotbar[desiredSlot],
                to = Slots.Hotbar[selectedSlot]
            ).performAction()
        }

        override fun switchBack() {
            val desiredSlot = exchanged ?: return
            val selectedSlot = SilentHotbar.serversideSlot
            exchanged = null
            InventoryAction.Click.performSwap(
                from = Slots.Hotbar[desiredSlot],
                to = Slots.Hotbar[selectedSlot]
            ).performAction()
        }

    },

    /**
     * Only works before 1.21.3.
     */
    @Suppress("unused")
    PICK("Pick", false) {

        override fun switch(slot: HotbarItemSlot, mineTarget: MineTarget) {
            if (!usesViaFabricPlus) {
                chat(warning(ModulePacketMine.message("noVfp")))
                ModulePacketMine.onDisabled()
                return
            }

            exchanged = slot.hotbarIndex ?: return
            network.sendPacket(
                PickFromInventoryPacket(slot.hotbarIndex),
                onFailure = {
                    chat(
                        markAsError(
                            "Failed to pick an item from your inventory using ViaFabricPlus, report to developers!"
                        )
                    )
                    exchanged = null
                }
            )
        }

        override fun switchBack() {
            if (!usesViaFabricPlus) {
                return
            }

            // TODO make it not mess up the hotbar
            exchanged?.let { network.sendPacket(PickFromInventoryPacket(it)) }
            exchanged = null
        }

    };

    var exchanged: Int? = null

    abstract fun switch(slot: HotbarItemSlot, mineTarget: MineTarget)

    abstract fun switchBack()

    fun reset() {
        exchanged = null
    }

}
