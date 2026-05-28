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
package menu.ghost.ghostmenu.injection.mixins.blaze3d;

import com.mojang.blaze3d.platform.IconSet;
import com.mojang.blaze3d.platform.Window;
import menu.ghost.ghostmenu.GhostMenu;
import menu.ghost.ghostmenu.event.EventManager;
import menu.ghost.ghostmenu.event.events.FramebufferResizeEvent;
import menu.ghost.ghostmenu.event.events.ScaleFactorChangeEvent;
import menu.ghost.ghostmenu.event.events.WindowResizeEvent;
import menu.ghost.ghostmenu.features.misc.HideAppearance;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.resources.IoSupplier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

@Mixin(Window.class)
public abstract class MixinWindow {

    @Shadow
    @Final
    private long handle;

    /**
     * Set the window icon to our client icon.
     *
     * @return modified game icon
     */
    @Redirect(method = "setIcon", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/IconSet;getStandardIcons(Lnet/minecraft/server/packs/PackResources;)Ljava/util/List;"))
    private List<IoSupplier<InputStream>> setupIcon(IconSet instance, PackResources resourcePack) throws IOException {
        if (HideAppearance.INSTANCE.isHidingNow()) {
            return instance.getStandardIcons(resourcePack);
        }

        GhostMenu.INSTANCE.getLogger().debug("Loading client icons");

        // Find client icons
        final InputStream stream16 = GhostMenu.class.getResourceAsStream("/resources/ghostmenu/icon_16x16.png");
        final InputStream stream32 = GhostMenu.class.getResourceAsStream("/resources/ghostmenu/icon_32x32.png");

        // In case one of the icons was not found
        if (stream16 == null || stream32 == null) {
            GhostMenu.INSTANCE.getLogger().error("Unable to find client icons.");

            // Load default icons
            return instance.getStandardIcons(resourcePack);
        }

        return List.of(() -> stream16, () -> stream32);
    }

    /**
     * Hook window resize
     */
    @Inject(method = "onResize", at = @At("RETURN"))
    public void hookResize(long window, int width, int height, CallbackInfo callbackInfo) {
        if (window == handle) {
            EventManager.INSTANCE.callEvent(new WindowResizeEvent(width, height));
        }
    }

    @Inject(method = "onFramebufferResize", at = @At("RETURN"))
    public void hookFramebufferResize(long window, int width, int height, CallbackInfo callbackInfo) {
        if (window == handle) {
            EventManager.INSTANCE.callEvent(new FramebufferResizeEvent(width, height));
        }
    }

    @Inject(method = "setGuiScale", at = @At("RETURN"))
    public void hookScaleFactor(int scaleFactor, CallbackInfo ci) {
        EventManager.INSTANCE.callEvent(new ScaleFactorChangeEvent(scaleFactor));
    }

}
