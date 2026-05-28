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

@file:Suppress("FunctionName", "NOTHING_TO_INLINE")

package menu.ghost.ghostmenu.additions

import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.world.item.ItemStack

/**
 * Addition to [net.minecraft.client.gui.GuiGraphicsExtractor].
 */
interface GuiGraphicsExtractorAddition {

    fun `ghostmenu$drawItemBar`(stack: ItemStack, x: Int, y: Int)

    fun `ghostmenu$drawStackCount`(
        textRenderer: Font,
        stack: ItemStack,
        x: Int,
        y: Int,
        stackCountText: String?,
    )

    fun `ghostmenu$drawCooldownProgress`(stack: ItemStack, x: Int, y: Int)

}

internal inline fun GuiGraphicsExtractor.drawItemBar(stack: ItemStack, x: Int, y: Int) =
    (this as GuiGraphicsExtractorAddition).`ghostmenu$drawItemBar`(stack, x, y)

internal inline fun GuiGraphicsExtractor.drawStackCount(
    textRenderer: Font,
    stack: ItemStack,
    x: Int,
    y: Int,
    stackCountText: String?,
) =
    (this as GuiGraphicsExtractorAddition).`ghostmenu$drawStackCount`(textRenderer, stack, x, y, stackCountText)

internal inline fun GuiGraphicsExtractor.drawCooldownProgress(stack: ItemStack, x: Int, y: Int) =
    (this as GuiGraphicsExtractorAddition).`ghostmenu$drawCooldownProgress`(stack, x, y)

// Removed in 1.21.9, copied from 1.21.8
fun GuiGraphicsExtractor.drawBorder(x: Int, y: Int, width: Int, height: Int, color: Int) {
    fill(x, y, x + width, y + 1, color)
    fill(x, y + height - 1, x + width, y + height, color)
    fill(x, y + 1, x + 1, y + height - 1, color)
    fill(x + width - 1, y + 1, x + width, y + height - 1, color)
}
