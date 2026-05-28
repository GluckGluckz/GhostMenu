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

package menu.ghost.ghostmenu.injection.mixins.minecraft.entity;

import menu.ghost.ghostmenu.event.EventManager;
import menu.ghost.ghostmenu.event.events.PlayerStrideEvent;
import net.minecraft.client.entity.ClientAvatarState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientAvatarState.class)
public abstract class MixinClientAvatarState {

    @Shadow
    private float bob;

    /**
     * Hook player stride event
     */
    @Inject(method = "updateBob", at = @At(value = "RETURN"))
    private void hookStrideForce(float movement, CallbackInfo ci) {
        final PlayerStrideEvent event = new PlayerStrideEvent(this.bob);
        EventManager.INSTANCE.callEvent(event);
        this.bob = event.getStrideForce();
    }

}
