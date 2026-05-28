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
package menu.ghost.ghostmenu.injection.mixins.minecraft.render.entity;

import menu.ghost.ghostmenu.interfaces.EntityRenderStateAddition;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;


@Mixin(EntityRenderState.class)
public abstract class MixinEntityRenderState implements EntityRenderStateAddition {

    @Unique
    private Entity ghost_menu$entity;

    @Unique
    private boolean ghost_menu$isCustom = false;

    @Unique
    @Override
    public void ghost_menu$setEntity(@NotNull Entity entity) {
        this.ghost_menu$entity = entity;
    }

    @Unique
    @Override
    public Entity ghost_menu$getEntity() {
        return ghost_menu$entity;
    }

    @Override
    public boolean ghost_menu$isCustom() {
        return ghost_menu$isCustom;
    }

    @Override
    public void ghost_menu$setCustom(boolean custom) {
        ghost_menu$isCustom = custom;
    }
}
