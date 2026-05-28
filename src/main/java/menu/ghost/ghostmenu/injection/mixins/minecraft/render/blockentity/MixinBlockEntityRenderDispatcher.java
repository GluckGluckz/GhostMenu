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
package menu.ghost.ghostmenu.injection.mixins.minecraft.render.blockentity;

import menu.ghost.ghostmenu.common.OutlineFlag;
import menu.ghost.ghostmenu.features.module.modules.render.ModuleStorageESP;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(BlockEntityRenderDispatcher.class)
public abstract class MixinBlockEntityRenderDispatcher {

    /**
     * Inject StorageESP glow effect
     *
     * @author 1zuna
     */
    @ModifyArg(
            method = "submit",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/blockentity/BlockEntityRenderer;submit(Lnet/minecraft/client/renderer/blockentity/state/BlockEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V")
    )
    private static <S extends BlockEntityRenderState> S render(S state) {
        var client = Minecraft.getInstance();
        if (ModuleStorageESP.GlowMode.INSTANCE.getRunning() && client.level != null) {
            var type = ModuleStorageESP.categorize(client.level.getBlockEntity(state.blockPos));

            if (type != null && type.shouldRender(state.blockPos)) {
                var color = type.getColor();

                if (!color.isTransparent()) {
                    var outlineVertexConsumerProvider = client.renderBuffers()
                        .outlineBufferSource();
                    outlineVertexConsumerProvider.setColor(color.argb());
                    OutlineFlag.drawOutline = true;
                    return state;
                }
            }
        }

        return state;
    }

}
