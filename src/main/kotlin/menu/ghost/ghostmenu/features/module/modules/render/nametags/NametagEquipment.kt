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

import net.ccbluex.fastutil.objectLinkedSetOf
import menu.ghost.ghostmenu.config.types.group.ToggleableValueGroup
import menu.ghost.ghostmenu.config.types.group.ValueGroup
import menu.ghost.ghostmenu.render.drawQuad
import menu.ghost.ghostmenu.render.engine.type.Color4b
import menu.ghost.ghostmenu.utils.entity.usingItemOrNull
import menu.ghost.ghostmenu.utils.inventory.EquipmentSlotChoice
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.render.GuiRenderer.DEFAULT_ITEM_SIZE
import net.minecraft.world.entity.LivingEntity

internal object NametagEquipment : ValueGroup("Equipment") {

    private val slots by multiEnumChoice(
        "Slots",
        objectLinkedSetOf(
            EquipmentSlotChoice.MAINHAND, EquipmentSlotChoice.HEAD, EquipmentSlotChoice.CHEST,
            EquipmentSlotChoice.LEGS, EquipmentSlotChoice.FEET, EquipmentSlotChoice.OFFHAND,
        ),
        canBeNone = true
    )
    private val skipEmptySlot by boolean("SkipEmptySlot", true)
    val showInfo by boolean("ShowInfo", true)

    object HighlightItemInUse : ToggleableValueGroup(ModuleNametags, "HighlightItemInUse", false) {
        private val fillColor by color("FillColor", Color4b.RED.alpha(100))
        private val outlineColor by color("OutlineColor", Color4b.TRANSPARENT)

        context(guiGraphics: GuiGraphicsExtractor)
        fun draw(x: Float, y: Float) {
            if (!this.running) return

            guiGraphics.drawQuad(
                x1 = x,
                y1 = y,
                x2 = x + DEFAULT_ITEM_SIZE,
                y2 = y + DEFAULT_ITEM_SIZE,
                fillColor = fillColor,
                outlineColor = outlineColor,
            )
        }
    }

    init {
        tree(NametagEnchantmentRenderer)
        tree(HighlightItemInUse)
    }

    /**
     * Creates a list of items that should be rendered above the name tag.
     */
    fun update(entity: LivingEntity, equipments: NametagRenderState.Equipments) {
        equipments.reset()

        for (slotChoice in this.slots) {
            val itemStack = entity.getItemBySlot(slotChoice.slot)
            if (itemStack.isEmpty && skipEmptySlot) continue

            equipments.slotOrder.add(slotChoice.slot)
            equipments.equipment.set(slotChoice.slot, itemStack)
        }

        equipments.highlightStackRef = entity.usingItemOrNull
    }
}
