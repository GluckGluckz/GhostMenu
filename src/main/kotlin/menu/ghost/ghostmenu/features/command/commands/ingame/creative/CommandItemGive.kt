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
package menu.ghost.ghostmenu.features.command.commands.ingame.creative

import menu.ghost.ghostmenu.features.command.Command
import menu.ghost.ghostmenu.features.command.CommandException
import menu.ghost.ghostmenu.features.command.builder.CommandBuilder
import menu.ghost.ghostmenu.features.command.builder.ParameterBuilder
import menu.ghost.ghostmenu.features.command.builder.item
import menu.ghost.ghostmenu.utils.client.chat
import menu.ghost.ghostmenu.utils.client.player
import menu.ghost.ghostmenu.utils.client.regular
import menu.ghost.ghostmenu.utils.client.variable
import menu.ghost.ghostmenu.utils.client.world
import menu.ghost.ghostmenu.utils.item.createItem
import menu.ghost.ghostmenu.utils.item.setInventoryItemCreative
import net.minecraft.client.player.LocalPlayer
import net.minecraft.world.item.ItemStack
import kotlin.math.min

/**
 * ItemGive Command
 *
 * Allows you to give items to the player.
 */
object CommandItemGive : Command.Factory {

    override fun createCommand(): Command {
        return CommandBuilder
            .begin("give")
            .requiresIngame()
            .parameter(ParameterBuilder.item().required().build())
            .parameter(
                ParameterBuilder
                    .begin<Int>("amount")
                    .verifiedBy(ParameterBuilder.POSITIVE_INTEGER_VALIDATOR)
                    .optional()
                    .build()
            )
            .handler {
                if (!player.hasInfiniteMaterials()) {
                    throw CommandException(command.result("mustBeCreative"))
                }

                val item = args[0] as String
                val amount = args.getOrElse(1, defaultValue = { 1 }) as Int // default one

                val itemStack = world.createItem(item)
                val giveAmount = player.giveItem(itemStack, amount)
                if (giveAmount == 0) throw CommandException(command.result("noEmptySlot"))

                chat(
                    regular(
                        command.result(
                            "itemGiven",
                            itemStack.displayName,
                            variable(giveAmount.toString())
                        )
                    )
                )
            }
            .build()
    }

    fun LocalPlayer.giveItem(item: ItemStack, amount: Int): Int {
        var remaining = amount

        while (remaining > 0) {
            val slot = inventory.getSlotWithRemainingSpace(item).takeUnless { it == -1 }
                ?: inventory.freeSlot.takeUnless { it == -1 }
                ?: break

            val selectItemStack = inventory.getItem(slot)
                .takeUnless { it.isEmpty }
                ?: item.copyWithCount(0).also { inventory.setItem(slot, it) }

            val maxToAdd = inventory.getMaxStackSize(selectItemStack) - selectItemStack.count
            val toAdd = min(maxToAdd, remaining)

            if (toAdd > 0) {
                remaining -= toAdd
                selectItemStack.grow(toAdd)
                selectItemStack.popTime = 5
            }

            setInventoryItemCreative(slot, selectItemStack)
        }

        return amount - remaining
    }

}
