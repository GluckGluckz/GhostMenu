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
package menu.ghost.ghostmenu.integration.backend.input

/**
 * Interface for browsers that can handle input events
 */
interface InputHandler {

    /**
     * Handles mouse click events
     */
    fun mouseClicked(mouseX: Double, mouseY: Double, mouseButton: Int)

    /**
     * Handles mouse release events
     */
    fun mouseReleased(mouseX: Double, mouseY: Double, mouseButton: Int)

    /**
     * Handles mouse movement events
     */
    fun mouseMoved(mouseX: Double, mouseY: Double)

    /**
     * Handles mouse scroll events
     */
    fun mouseScrolled(mouseX: Double, mouseY: Double, delta: Double)

    /**
     * Handles key press events
     */
    fun keyPressed(keyCode: Int, scanCode: Int, modifiers: Int)

    /**
     * Handles key release events
     */
    fun keyReleased(keyCode: Int, scanCode: Int, modifiers: Int)

    /**
     * Handles character typed events
     */
    fun charTyped(codepoint: Int)
}
