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

package menu.ghost.ghostmenu.utils.collection;

import net.ccbluex.fastutil.Pool;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;

/**
 * This should only be used in render thread!
 */
@SuppressWarnings("rawtypes")
public final class GenericPools {
    private GenericPools() {
    }

    public static final Pool<ArrayList> ARRAY_LIST = Pool.create(ArrayList::new, ArrayList::clear);

    public static final Pool<HashMap> HASH_MAP = Pool.create(HashMap::new, HashMap::clear);

    public static final Pool<HashSet> HASH_SET = Pool.create(HashSet::new, HashSet::clear);
}
