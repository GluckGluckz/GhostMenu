/*
 * This file is part of Ghost Menu (https://github.com/ghost.menu/Ghost Menu)
 *
 * Copyright (c) 2015 - 2025 ghost.menu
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

import type {Screen} from "../integration/types";

export const UNKNOWN_KEY = "key.keyboard.unknown";

export const isClickGuiScreen = (screen: Screen | undefined) =>
    screen !== undefined &&
    screen.class.startsWith("menu.ghost.ghostmenu") &&
    (screen.title === "ClickGUI" || screen.title === "VS-CLICKGUI");

export function isAnniversary() {
    const now = new Date();

    const start = new Date(now.getFullYear(), 2, 31); // March 31
    const end = new Date(now.getFullYear(), 3, 7);   // April 7

    return now >= start && now <= end;
}
