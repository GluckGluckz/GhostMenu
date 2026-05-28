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

import menu.ghost.ghostmenu.utils.collection.Pools;
import menu.ghost.ghostmenu.render.gui.element.PoseReusableGuiElementRenderState;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.client.renderer.state.gui.ScreenArea;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import static menu.ghost.ghostmenu.utils.collection.GenericPools.ARRAY_LIST;

@SuppressWarnings("rawtypes")
@Mixin(GuiRenderState.class)
public abstract class MixinGuiRenderState {

    @Shadow
    @Final
    private List<GuiRenderState.Node> strata;

    @Inject(method = "reset", at = @At("HEAD"))
    private void clear(CallbackInfo ci) {
        for (GuiRenderState.Node layer : strata) {
            if (layer.elementStates != null) {
                layer.elementStates.forEach(ghost_menu$tryRecycleMatrix3x2f);
                ARRAY_LIST.recycle((ArrayList) layer.elementStates);
                layer.elementStates = null;
            }

            if (layer.glyphStates != null) {
                layer.glyphStates.forEach(ghost_menu$tryRecycleMatrix3x2f);
                ARRAY_LIST.recycle((ArrayList) layer.glyphStates);
                layer.glyphStates = null;
            }

            if (layer.itemStates != null) {
                ARRAY_LIST.recycle((ArrayList) layer.itemStates);
                layer.itemStates = null;
            }

            if (layer.textStates != null) {
                ARRAY_LIST.recycle((ArrayList) layer.textStates);
                layer.textStates = null;
            }

            if (layer.picturesInPictureStates != null) {
                ARRAY_LIST.recycle((ArrayList) layer.picturesInPictureStates);
                layer.picturesInPictureStates = null;
            }
        }
    }

    @Unique
    private static final Consumer<ScreenArea> ghost_menu$tryRecycleMatrix3x2f = element -> {
        if (element instanceof PoseReusableGuiElementRenderState t) {
            Pools.Mat3x2f.recycle(t.pose());
        }
    };

}
