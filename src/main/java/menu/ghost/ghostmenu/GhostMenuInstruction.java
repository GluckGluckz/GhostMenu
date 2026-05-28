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
package menu.ghost.ghostmenu;

import menu.ghost.ghostmenu.utils.client.GitInfo;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;
import java.awt.*;
import java.net.URI;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

/**
 * This class is for manual open of the jar file.
 * It should not use any other external libraries such as Kotlin stdlib, JavaFX or Minecraft
 * because they are not included in the jar.
 */
public final class GhostMenuInstruction {

  private GhostMenuInstruction() {}

  private static @NotNull List<Image> loadIcons() {
    return Stream.of(
            "/resources/ghostmenu/icon_64x64.png",
            "/resources/ghostmenu/icon_32x32.png",
            "/resources/ghostmenu/icon_16x16.png"
        ).map(GhostMenuInstruction.class::getResource)
        .filter(Objects::nonNull)
        .map(it -> new ImageIcon(it).getImage())
        .toList();
  }

  private static boolean browse(@NotNull URI uri) {
    try {
      Desktop.getDesktop().browse(uri);
      return true;
    } catch (Exception e) {
      e.printStackTrace();
      return false;
    }
  }

  public static void main(String[] args) {
    var buttons = new String[]{"Manual installation guide", "Open GitHub", "Open Discord", "Close"};

    var result = JOptionPane.showOptionDialog(
        null,
        """
            Welcome to %s!

            This file is a Fabric mod, you should use it with a launcher and Fabric.

            You can click the button below to open the manual installation guide.
            If you need help, you can join our Discord server for support.
            If you found any bugs or have any feature requests, please report them on our GitHub repository.
            """.formatted(GhostMenu.CLIENT_NAME),
        GhostMenu.CLIENT_NAME + " by " + GhostMenu.CLIENT_AUTHOR + " (" + GitInfo.version() + ")",
        JOptionPane.DEFAULT_OPTION,
        JOptionPane.INFORMATION_MESSAGE,
        loadIcons().stream().findFirst().map(ImageIcon::new).orElse(null),
        buttons,
        buttons[0]
    );

    switch (result) {
      case 0 -> browse(URI.create("https://ghost.menu/docs/get-started/manual-installation"));
      case 1 -> browse(URI.create("https://github.com/GluckGluckz/GhostMenu"));
      case 2 -> browse(URI.create("https://ghost.menu/discord"));
      default -> System.exit(0);
    }
  }

}
