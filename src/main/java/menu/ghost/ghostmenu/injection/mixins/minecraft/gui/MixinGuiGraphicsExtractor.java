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
package menu.ghost.ghostmenu.injection.mixins.minecraft.gui;

import menu.ghost.ghostmenu.additions.GuiGraphicsExtractorAddition;
import menu.ghost.ghostmenu.features.module.modules.render.ModuleBetterInventory;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiGraphicsExtractor.class)
public abstract class MixinGuiGraphicsExtractor implements GuiGraphicsExtractorAddition {

    @Shadow
    protected abstract void itemBar(ItemStack stack, int x, int y);

    @Shadow
    protected abstract void itemCount(Font textRenderer, ItemStack stack, int x, int y,
        @Nullable String stackCountText);

    @Shadow
    protected abstract void itemCooldown(ItemStack stack, int x, int y);

    @Inject(method = "itemCooldown", at = @At("TAIL"))
    private void drawCooldownProgress(ItemStack stack, int x, int y, CallbackInfo ci) {
        ModuleBetterInventory.INSTANCE.drawTextCooldownProgress((GuiGraphicsExtractor) (Object) this, stack, x, y);
    }

    @Override
    public void ghostmenu$drawItemBar(@NotNull ItemStack stack, int x, int y) {
        itemBar(stack, x, y);
    }

    @Override
    public void ghostmenu$drawStackCount(@NotNull Font textRenderer, @NotNull ItemStack stack, int x, int y,
            @Nullable String stackCountText) {
        itemCount(textRenderer, stack, x, y, stackCountText);
    }

    @Override
    public void ghostmenu$drawCooldownProgress(@NotNull ItemStack stack, int x, int y) {
        itemCooldown(stack, x, y);
    }
}
