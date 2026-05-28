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
package menu.ghost.ghostmenu.injection.mixins.minecraft.block;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import menu.ghost.ghostmenu.event.EventManager;
import menu.ghost.ghostmenu.event.events.BlockSlipperinessMultiplierEvent;
import menu.ghost.ghostmenu.event.events.BlockVelocityMultiplierEvent;
import menu.ghost.ghostmenu.features.module.modules.render.ModuleXRay;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Block.class)
public abstract class MixinBlock {

    @ModifyReturnValue(method = "shouldRenderFace", at = @At("RETURN"))
    private static boolean injectXRay(boolean original, BlockState state, BlockState otherState, Direction side) {
        var xRay = ModuleXRay.INSTANCE;
        if (xRay.getRunning()) {
            return xRay.shouldRender(state, otherState, side);
        }

        return original;
    }

    /**
     * Hook velocity multiplier event
     */
    @ModifyReturnValue(method = "getSpeedFactor", at = @At("RETURN"))
    private float hookVelocityMultiplier(float original) {
        final var multiplierEvent = EventManager.INSTANCE.callEvent(new BlockVelocityMultiplierEvent((Block) (Object) this, original));
        return multiplierEvent.getMultiplier();
    }

    /**
     * Hook slipperiness multiplier event
     */
    @ModifyReturnValue(method = "getFriction", at = @At("RETURN"))
    private float hookSlipperinessMultiplier(float original) {
        final var slipperinessEvent = EventManager.INSTANCE.callEvent(new BlockSlipperinessMultiplierEvent((Block) (Object) this, original));
        return slipperinessEvent.getSlipperiness();
    }
}
