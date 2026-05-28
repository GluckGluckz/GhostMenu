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

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.blaze3d.platform.GLX;
import menu.ghost.ghostmenu.integration.backend.BrowserBackendManagerKt;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(GLX.class)
public abstract class MixinGLX {

    @ModifyExpressionValue(method = "_initGlfw", at = @At(value = "FIELD", target = "Lnet/minecraft/SharedConstants;DEBUG_PREFER_WAYLAND:Z", opcode = Opcodes.GETSTATIC))
    private static boolean isWaylandPreferred(boolean original) {
        // Native GLFW Wayland is opt-in via GM_NATIVE_WAYLAND=true (or the JVM property).
        // Forcing it by default causes invisible windows on many Wayland setups
        // (Hyprland, NVIDIA, etc.) because the native GLFW Wayland backend silently
        // fails to render while the game logic and audio continue normally.
        // Users who need native Wayland for MCEF accelerated-paint can explicitly
        // opt in; everyone else falls through to XWayland/X11 which renders correctly.
        String nativeWayland = System.getProperty(
            "menu.ghost.ghostmenu.browser.nativeWayland",
            System.getenv("GM_NATIVE_WAYLAND")
        );
        if (!"true".equalsIgnoreCase(nativeWayland)) {
            return original;
        }
        return original || !BrowserBackendManagerKt.isBrowserDisabled()
            && !BrowserBackendManagerKt.getBrowserBackend().equalsIgnoreCase("none")
            && !BrowserBackendManagerKt.isBrowserAccelerationDisabled();
    }

}
