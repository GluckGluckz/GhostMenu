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
package menu.ghost.ghostmenu.injection.mixins.minecraft.text;

import menu.ghost.ghostmenu.interfaces.GuiMessageAddition;
import menu.ghost.ghostmenu.interfaces.GuiMessageLineAddition;
import net.minecraft.client.multiplayer.chat.GuiMessage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(GuiMessage.class)
public abstract class MixinGuiMessage implements GuiMessageLineAddition, GuiMessageAddition {

    @Unique
    private String ghost_menu$id = null;

    @Unique
    int ghost_menu$count = 1;

    @Unique
    @Override
    public void ghost_menu$setId(String id) {
        this.ghost_menu$id = id;
    }

    @Unique
    @Override
    public String ghost_menu$getId() {
        return ghost_menu$id;
    }

    @Unique
    @Override
    public void ghost_menu$setCount(int count) {
        this.ghost_menu$count = count;
    }

    @Unique
    @Override
    public int ghost_menu$getCount() {
        return ghost_menu$count;
    }

}
